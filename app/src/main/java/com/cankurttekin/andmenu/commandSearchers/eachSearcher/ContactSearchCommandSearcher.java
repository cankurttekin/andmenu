package com.cankurttekin.andmenu.commandSearchers.eachSearcher;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.util.Pair;
import androidx.preference.PreferenceManager;

import com.cankurttekin.andmenu.R;
import com.cankurttekin.andmenu.applicationMain.MainActivity;
import com.cankurttekin.andmenu.commandSearchers.lib.StringMatchStrategy;
import com.cankurttekin.andmenu.commands.contacts.ContactUsageHistory;
import com.cankurttekin.andmenu.interfaces.CandidateEntry;
import com.cankurttekin.andmenu.interfaces.CommandSearcher;
import com.cankurttekin.andmenu.interfaces.EventLauncher;
import com.cankurttekin.andmenu.wrapperForAndroid.ContactsReader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContactSearchCommandSearcher implements CommandSearcher {
    public static final String PREF_CONTACT_SEARCH_ENABLED_KEY = "pref_contact_search_enabled";

    private List <ContactsReader.Contact> contactList = null;
    private boolean preparationCompleted = false;
    private final List<Thread> waitingThreads = new ArrayList<>();

    private Thread loader;

    @Override
    public void refresh(final Context context) {
        this.cancelAnyRefreshJob();

        if (!PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_CONTACT_SEARCH_ENABLED_KEY, false)) {
            this.contactList = new ArrayList<>();
            this.setPreparationCompleted();
            return;
        }

        this.preparationCompleted = false;

        loader = new Thread() {
            @Override
            public void run() {
                refreshDatabase(context);
            }
        };
        loader.start();
    }

    private void refreshDatabase(Context context) {
        try {
            this.contactList = ContactsReader.fetchAllContacts(context);

        } catch (ContactsReader.ContactReadPermissionDenied e) {
            this.contactList = new ArrayList<>();

            SharedPreferences.Editor prefEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
            prefEdit.putBoolean(ContactSearchCommandSearcher.PREF_CONTACT_SEARCH_ENABLED_KEY, false);
            prefEdit.apply();
        }

        this.setPreparationCompleted();
    }

    private synchronized void cancelAnyRefreshJob() {
        for (Thread th: waitingThreads) {
            th.interrupt();
        }
        this.waitingThreads.clear();

        if (loader != null) {
            loader.interrupt();
            loader = null;
        }
    }

    private synchronized void setPreparationCompleted() {
        this.preparationCompleted = true;

        for (Thread th: waitingThreads) {
            th.interrupt();
        }
        this.waitingThreads.clear();
    }

    private synchronized void registerWaitingThread(Thread thread) {
        if (this.preparationCompleted) {
            thread.interrupt();
            return;
        }

        waitingThreads.add(thread);
    }

    @Override
    public void close() {
        this.cancelAnyRefreshJob();
        this.contactList = null;
    }

    @Override
    public boolean isPrepared() {
        return preparationCompleted;
    }

    @Override
    public void waitUntilPrepared() {
        Thread th = new Thread() {
            @Override
            public void run() {
                while (true) {
                    try {
                        //noinspection BusyWait
                        Thread.sleep(Long.MAX_VALUE);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }
        };
        th.start();
        registerWaitingThread(th);
        try {
            th.join();
        } catch (InterruptedException e) {
            // waitingThreads are completed by interrupt, so this is expected behavior
        }
    }

    @NonNull
    @Override
    public List<CandidateEntry> searchCandidateEntries(String query, Context context) {
        if (!PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_CONTACT_SEARCH_ENABLED_KEY, false)) {
            return new ArrayList<>();
        }

        String prefix = PreferenceManager.getDefaultSharedPreferences(context).getString("pref_command_prefix_contacts", "c");
        if (!query.toLowerCase().startsWith(prefix.toLowerCase() + " ")) {
            return new ArrayList<>();
        }

        String actualQuery = query.substring(prefix.length() + 1).trim();
        if (actualQuery.isEmpty()) {
            return new ArrayList<>();
        }

        List<Pair<Integer, ContactsReader.Contact>> resultList = new ArrayList<>();

        for (ContactsReader.Contact contact: contactList) {
            int match = judgeQueryForContact(context, actualQuery, contact);

            if (match >= 0) {
                resultList.add(new Pair<>(match, contact));
            }
        }

        final boolean sortByUsage = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("pref_apps_sort_by_usage", false);

        if (sortByUsage) {
            final Map<String, Integer> usageCache = new HashMap<>();
            for (Pair<Integer, ContactsReader.Contact> pair : resultList) {
                String displayName = pair.second.displayName;
                if (!usageCache.containsKey(displayName)) {
                    usageCache.put(displayName, ContactUsageHistory.getUsageCount(context, displayName));
                }
            }

            Collections.sort(resultList, (o1, o2) -> {
                int scoreCompare = o1.first.compareTo(o2.first);
                if (scoreCompare != 0) {
                    return scoreCompare;
                }
                Integer u1 = usageCache.get(o1.second.displayName);
                Integer u2 = usageCache.get(o2.second.displayName);
                int usage1 = (u1 != null) ? u1 : 0;
                int usage2 = (u2 != null) ? u2 : 0;
                return Integer.compare(usage2, usage1); // Descending
            });
        } else {
            Collections.sort(resultList, (o1, o2) -> o1.first.compareTo(o2.first));
        }

        List<CandidateEntry> ret = new ArrayList<>();
        for (Pair<Integer, ContactsReader.Contact> contactPair: resultList) {
            ContactsReader.Contact contact = contactPair.second;

            ret.add(new ContactCandidateEntry(contact));

            for (String phoneNumber: contact.phoneNumbers) {
                ret.add(new PhoneNumberCandidateEntry(phoneNumber, contact.displayName, context));
            }

            for (String emailAddress: contact.emailAddresses) {
                ret.add(new EmailCandidateEntry(emailAddress, contact.displayName, context));
            }
        }
        return ret;
    }

    private static int judgeQueryForContact(Context context, String query, ContactsReader.Contact contact) {
        int displayNameMatch = StringMatchStrategy.match(context, query, contact.displayName, false);
        if (displayNameMatch >= 0) {
            return displayNameMatch;
        }

        int phoneticNameMatch = StringMatchStrategy.match(context, query, contact.phoneticName, false);
        if (phoneticNameMatch >= 0) {
            return phoneticNameMatch;
        }

        for (String emailAddress: contact.emailAddresses) {
            int match = StringMatchStrategy.match(context, query, emailAddress, false);
            if (match >= 0) {
                return match + 1000000;
            }
        }

        final String queryToUseForPhone = query.replace("(", "").replace(")", "").replace("-", "");
        if (queryToUseForPhone.isEmpty()) {
            return -1;
        }

        for (String phoneNumber: contact.phoneNumbers) {
            int match = StringMatchStrategy.match(context, queryToUseForPhone, phoneNumber.replace("(", "").replace(")", "").replace("-", ""), false);
            if (match >= 0) {
                return match + 2000000;
            }
        }

        return -1;
    }

    private static class ContactCandidateEntry implements CandidateEntry {
        private final ContactsReader.Contact contact;

        private ContactCandidateEntry(ContactsReader.Contact contact) {
            this.contact = contact;
        }

        @NonNull
        @Override
        public String getTitle() {
            return this.contact.displayName;
        }

        @Override
        public View getView(MainActivity mainActivity) {
            return null;
        }

        @Override
        public boolean hasLongView() {
            return false;
        }

        @Override
        public EventLauncher getEventLauncher(Context context) {
            return null;
        }

        @Override
        public Drawable getIcon(Context context) {
            return null;
        }

        @Override
        public boolean hasEvent() {
            return false;
        }

        @Override
        public boolean isSubItem() {
            return false;
        }

        @Override
        public boolean viewIsRecyclable() {
            return true;
        }
    }

    private static class PhoneNumberCandidateEntry implements CandidateEntry {
        private final String phoneNumber;
        private final String contactDisplayName;
        private final String title;

        private PhoneNumberCandidateEntry(String phoneNumber, String contactDisplayName, Context context) {
            this.phoneNumber = phoneNumber;
            this.contactDisplayName = contactDisplayName;
            this.title = String.format(context.getString(R.string.contacts_action_dial_phone_number), this.phoneNumber);
        }

        @NonNull
        @Override
        public String getTitle() {
            return this.title;
        }

        @Override
        public View getView(MainActivity mainActivity) {
            return null;
        }

        @Override
        public boolean hasLongView() {
            return true;
        }

        @Override
        public EventLauncher getEventLauncher(Context context) {
            return activity -> {
                ContactUsageHistory.recordUsage(activity, PhoneNumberCandidateEntry.this.contactDisplayName);
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(PhoneNumberCandidateEntry.this.phoneNumber)));
                activity.startActivity(intent);
            };
        }

        @Override
        public Drawable getIcon(Context context) {
            return null;
        }

        @Override
        public boolean hasEvent() {
            return true;
        }

        @Override
        public boolean isSubItem() {
            return true;
        }

        @Override
        public boolean viewIsRecyclable() {
            return true;
        }
    }

    private static class EmailCandidateEntry implements CandidateEntry {
        private final String emailAddresses;
        private final String contactDisplayName;
        private final String title;

        private EmailCandidateEntry(String emailAddress, String contactDisplayName, Context context) {
            this.emailAddresses = emailAddress;
            this.contactDisplayName = contactDisplayName;
            this.title = String.format(context.getString(R.string.contacts_action_email), this.emailAddresses);
        }

        @NonNull
        @Override
        public String getTitle() {
            return this.title;
        }

        @Override
        public View getView(MainActivity mainActivity) {
            return null;
        }

        @Override
        public boolean hasLongView() {
            return true;
        }

        @Override
        public EventLauncher getEventLauncher(Context context) {
            return activity -> {
                ContactUsageHistory.recordUsage(activity, EmailCandidateEntry.this.contactDisplayName);
                Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(EmailCandidateEntry.this.emailAddresses)));
                activity.startActivity(intent);
            };
        }

        @Override
        public Drawable getIcon(Context context) {
            return null;
        }

        @Override
        public boolean hasEvent() {
            return true;
        }

        @Override
        public boolean isSubItem() {
            return true;
        }

        @Override
        public boolean viewIsRecyclable() {
            return true;
        }
    }
}
