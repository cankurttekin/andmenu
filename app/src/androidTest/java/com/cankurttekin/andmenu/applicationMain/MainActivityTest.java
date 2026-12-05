package com.cankurttekin.andmenu.applicationMain;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.clearText;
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
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.cankurttekin.andmenu.R;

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

    @Test
    public void testConfigAndHelpCommands() throws InterruptedException {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(2000);

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("config"));
            Thread.sleep(4000);
            onView(withId(R.id.candidateListView)).check(matches(hasChildCount(1)));

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("help"));
            Thread.sleep(1000);
            onView(withId(R.id.candidateListView)).check(matches(hasChildCount(1)));
        }
    }

    @Test
    public void testDateAndPingCommands() throws InterruptedException {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(2000);

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("date"));
            Thread.sleep(1000);
            onView(withId(R.id.candidateListView)).check(matches(hasChildCount(1)));
            String expectedDateStr = new SimpleDateFormat("EEE, MM/dd/yyyy", new Locale("en", "US")).format(new Date());
            onView(withText(expectedDateStr)).check(matches(isDisplayed()));

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("ping cankurttekin.com"));
            Thread.sleep(1000);
            if (com.cankurttekin.andmenu.commands.netutils.Ping6Activity.commandAvailable()) {
                onView(withText("ping6 cankurttekin.com")).check(matches(isDisplayed()));
            } else if (com.cankurttekin.andmenu.commands.netutils.PingActivity.commandAvailable()) {
                onView(withText("ping cankurttekin.com")).check(matches(isDisplayed()));
            }
        }
    }

    @Test
    public void testCalculationsAndColors() throws InterruptedException {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(2000);

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("1+7*4"));
            Thread.sleep(1000);
            onView(withText("\u200e= 29")).check(matches(isDisplayed()));
            onView(withText("Calculation Precision: No Error")).check(matches(isDisplayed()));

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("factor 1000"));
            Thread.sleep(1000);
            onView(withText("1000: 2³ × 5³")).check(matches(isDisplayed()));

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("#4d68ff"));
            Thread.sleep(1000);
            onView(withText("#4D68FF")).check(matches(isDisplayed()));
            onView(withText("RGB (Red:77, Green:104, Blue:255)")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testAppSearch() throws InterruptedException {
        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(2000);

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("Settings"));
            Thread.sleep(1000);
            onView(withText("com.android.settings")).check(matches(isDisplayed()));

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("andmenu"));
            Thread.sleep(1000);
            onView(withText("com.cankurttekin.andmenu")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testBasicJapanese() throws InterruptedException {
        Assume.assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager.class).setApplicationLocales(new LocaleList(new Locale("ja", "JP")));
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(new Locale("ja", "JP")));
        }
        Locale.setDefault(new Locale("ja", "JP"));

        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(3000);

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("config"));
            Thread.sleep(4000);
            onView(withId(R.id.candidateListView)).check(matches(hasChildCount(1)));

            onView(withId(R.id.mainInputText)).perform(clearText());
            onView(withId(R.id.mainInputText)).perform(replaceText("andmenu"));
            Thread.sleep(1000);
            onView(withText("com.cankurttekin.andmenu")).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testStartUpHelp() throws InterruptedException {
        SharedPreferences.Editor prefEdit = PreferenceManager.getDefaultSharedPreferences(context).edit();
        prefEdit.putBoolean(StartUpHelpActivity.PREF_KEY_SHOW_STARTUP_HELP, true);
        prefEdit.putBoolean("pref_apps_show_package_name", false);
        prefEdit.apply();

        try (ActivityScenario<MainActivity> activity = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(800);
            onView(withId(R.id.startUpCheckBoxNotToContinue)).check(matches(isDisplayed()));
            onView(withId(R.id.startUpOKButton)).check(matches(isDisplayed()));

            onView(withId(R.id.startUpOKButton)).perform(click());
            Thread.sleep(800);

            onView(withId(R.id.mainInputText)).check(matches(isDisplayed()));
        }

        try (ActivityScenario<MainActivity> activity2 = ActivityScenario.launch(MainActivity.class)) {
            Thread.sleep(800);
            onView(withId(R.id.startUpCheckBoxNotToContinue)).check(matches(isDisplayed()));
            onView(withId(R.id.startUpOKButton)).check(matches(isDisplayed()));

            onView(withId(R.id.startUpCheckBoxNotToContinue)).perform(click());
            Thread.sleep(300);
            onView(withId(R.id.startUpOKButton)).perform(click());
            Thread.sleep(800);

            onView(withId(R.id.mainInputText)).check(matches(isDisplayed()));

            assertFalse(PreferenceManager.getDefaultSharedPreferences(context).getBoolean(StartUpHelpActivity.PREF_KEY_SHOW_STARTUP_HELP, true));
        }
    }
}
