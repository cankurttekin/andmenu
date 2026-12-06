package com.cankurttekin.andmenu.applicationMain;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasChildCount;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.app.LocaleManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.LocaleList;
import android.preference.PreferenceManager;
import android.test.AndroidTestCase;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.ViewAssertion;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.cankurttekin.andmenu.R;
import com.cankurttekin.andmenu.commandSearchers.CommandSearchAggregator;

import org.hamcrest.Matcher;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

@RunWith(AndroidJUnit4.class)
public class MainActivityTest extends AndroidTestCase {
    private Context context = null;

    @Before
    public void setUp() {
        this.context = InstrumentationRegistry.getInstrumentation().getTargetContext();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager.class).setApplicationLocales(new LocaleList(new Locale("en", "US")));
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(new Locale("en", "US")));
        }
        Locale.setDefault(new Locale("en", "US"));

        SharedPreferences.Editor prefEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        prefEdit.putBoolean(StartUpHelpActivity.PREF_KEY_SHOW_STARTUP_HELP, false);
        prefEdit.putBoolean("pref_apps_show_package_name", true);
        prefEdit.apply();

        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
    }

    private void waitForDatabasePrepared(ActivityScenario<MainActivity> scenario) {
        long timeout = 40000;
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeout) {
            final boolean[] prepared = {false};
            scenario.onActivity(activity -> {
                CommandSearchAggregator aggregator = activity.getCommandSearchAggregator();
                if (aggregator != null && aggregator.isPrepared()) {
                    prepared[0] = true;
                }
            });
            if (prepared[0]) {
                return;
            }
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {}
        }
    }

    private void waitForViewAssertion(Matcher<android.view.View> viewMatcher, ViewAssertion assertion) {
        long timeout = 40000;
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeout) {
            try {
                onView(viewMatcher).check(assertion);
                return;
            } catch (Throwable t) {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException ignored) {}
            }
        }
        onView(viewMatcher).check(assertion);
    }

    private void waitForText(String text) {
        waitForViewAssertion(withText(text), matches(withText(text)));
    }

    @Test
    public void testConfigAndHelpCommands() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            waitForDatabasePrepared(activity);

            onView(withId(R.id.mainInputText)).perform(replaceText("config"));
            waitForViewAssertion(withId(R.id.candidateListView), matches(hasChildCount(1)));

            onView(withId(R.id.mainInputText)).perform(replaceText("help"));
            waitForViewAssertion(withId(R.id.candidateListView), matches(hasChildCount(1)));
        }
    }

    @Test
    public void testDateAndPingCommands() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            waitForDatabasePrepared(activity);

            onView(withId(R.id.mainInputText)).perform(replaceText("date"));
            waitForViewAssertion(withId(R.id.candidateListView), matches(hasChildCount(1)));
            String expectedDateStr = new SimpleDateFormat("EEE, MM/dd/yyyy", new Locale("en", "US")).format(new Date());
            waitForText(expectedDateStr);

            onView(withId(R.id.mainInputText)).perform(replaceText("ping cankurttekin.com"));
            if (com.cankurttekin.andmenu.commands.netutils.Ping6Activity.commandAvailable()) {
                waitForText("ping6 cankurttekin.com");
            } else if (com.cankurttekin.andmenu.commands.netutils.PingActivity.commandAvailable()) {
                waitForText("ping cankurttekin.com");
            }
        }
    }

    @Test
    public void testCalculationsAndColors() {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            waitForDatabasePrepared(activity);

            onView(withId(R.id.mainInputText)).perform(replaceText("1+7*4"));
            waitForText("\u200e= 29");
            waitForText("Calculation Precision: No Error");

            onView(withId(R.id.mainInputText)).perform(replaceText("factor 1000"));
            waitForText("1000: 2³ × 5³");

            onView(withId(R.id.mainInputText)).perform(replaceText("#4d68ff"));
            waitForText("#4D68FF");
            waitForText("RGB (Red:77, Green:104, Blue:255)");
        }
    }

    @Test
    public void testAppSearch() {
        SharedPreferences.Editor prefEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        prefEdit.putBoolean("pref_apps_show_package_name", true);
        prefEdit.apply();

        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            waitForDatabasePrepared(activity);

            onView(withId(R.id.mainInputText)).perform(replaceText("andmenu"));
            waitForText("andmenu");
        }
    }

    @Test
    public void testBasicJapanese() {
        Assume.assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager.class).setApplicationLocales(new LocaleList(new Locale("ja", "JP")));
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(new Locale("ja", "JP")));
        }
        Locale.setDefault(new Locale("ja", "JP"));

        SharedPreferences.Editor prefEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        prefEdit.putBoolean("pref_apps_show_package_name", true);
        prefEdit.apply();

        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            waitForDatabasePrepared(activity);

            onView(withId(R.id.mainInputText)).perform(replaceText("config"));
            waitForViewAssertion(withId(R.id.candidateListView), matches(hasChildCount(1)));

            onView(withId(R.id.mainInputText)).perform(replaceText("andmenu"));
            waitForText("andmenu");
        }
    }

    @Test
    public void testStartUpHelp() {
        SharedPreferences.Editor prefEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        prefEdit.putBoolean(StartUpHelpActivity.PREF_KEY_SHOW_STARTUP_HELP, true);
        prefEdit.putBoolean("pref_apps_show_package_name", false);
        prefEdit.apply();

        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            waitForViewAssertion(withId(R.id.startUpCheckBoxNotToContinue), matches(isDisplayed()));
            waitForViewAssertion(withId(R.id.startUpOKButton), matches(isDisplayed()));

            onView(withId(R.id.startUpOKButton)).perform(click());
            waitForDatabasePrepared(activity);

            waitForViewAssertion(withId(R.id.mainInputText), matches(isDisplayed()));
        }

        try (ActivityScenario<MainActivity> activity2 = ActivityScenario.launch(MainActivity.class)) {
            waitForViewAssertion(withId(R.id.startUpCheckBoxNotToContinue), matches(isDisplayed()));
            waitForViewAssertion(withId(R.id.startUpOKButton), matches(isDisplayed()));

            onView(withId(R.id.startUpCheckBoxNotToContinue)).perform(click());
            onView(withId(R.id.startUpOKButton)).perform(click());
            waitForDatabasePrepared(activity2);

            waitForViewAssertion(withId(R.id.mainInputText), matches(isDisplayed()));

            assertFalse(PreferenceManager.getDefaultSharedPreferences(context).getBoolean(StartUpHelpActivity.PREF_KEY_SHOW_STARTUP_HELP, true));
        }
    }
}
