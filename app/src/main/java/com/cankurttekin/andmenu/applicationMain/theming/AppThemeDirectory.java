package com.cankurttekin.andmenu.applicationMain.theming;

import android.content.Context;
import android.preference.PreferenceManager;

import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AndmenuDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AndmenuDefaultTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AndmenuLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AmoledTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AmberDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AmberLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.AmberTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DmenuDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DmenuLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DmenuPastelDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DmenuPastelLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DmenuPastelTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DmenuTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DynamicDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DynamicLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.DynamicTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.GruvboxTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.MarineTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.OldComputerTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.PastelDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.PastelLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.PastelPinkDarkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.PastelPinkLightTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.PastelPinkTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.PastelTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.RosePineTheme;
import com.cankurttekin.andmenu.applicationMain.theming.eachTheme.TransparentTheme;

import java.util.HashMap;
import java.util.Map;


public class AppThemeDirectory {
    public static final String PREF_NAME_THEME = "pref_appearance_theme";

    private static final AppTheme[] THEMES = {
            new DmenuTheme(),
            new DmenuLightTheme(),
            new DmenuDarkTheme(),
            new DmenuPastelTheme(),
            new DmenuPastelLightTheme(),
            new DmenuPastelDarkTheme(),
            new PastelTheme(),
            new PastelLightTheme(),
            new PastelDarkTheme(),
            new PastelPinkTheme(),
            new PastelPinkLightTheme(),
            new PastelPinkDarkTheme(),
            new AmberTheme(),
            new AmberLightTheme(),
            new AmberDarkTheme(),
            new DynamicTheme(),
            new DynamicLightTheme(),
            new DynamicDarkTheme(),
            new AndmenuDefaultTheme(),
            new AndmenuLightTheme(),
            new AndmenuDarkTheme(),
            new MarineTheme(),
            new OldComputerTheme(),
            new GruvboxTheme(),
            new RosePineTheme(),
            new AmoledTheme(),
            new TransparentTheme(),
    };

    private static Map<String, AppTheme> themeMap;


    public static CharSequence[] getThemePreferenceKeys() {
        CharSequence[] ret = new CharSequence[THEMES.length];
        for (int i = 0; i < THEMES.length; ++i) {
            ret[i] = THEMES[i].getThemeID();
        }
        return ret;
    }

    public static CharSequence[] getThemePreferenceTitles(Context context) {
        CharSequence[] ret = new CharSequence[THEMES.length];
        for (int i = 0; i < THEMES.length; ++i) {
            ret[i] = THEMES[i].getThemeTitle(context);
        }
        return ret;
    }

    public static AppTheme loadAppTheme(Context context) {
        String themeName = PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_NAME_THEME, "");
        return loadAppTheme(themeName);
    }

    public static AppTheme loadAppTheme(String themeName) {
        if (themeMap == null) {
            themeMap = new HashMap<>();
            for (AppTheme theme: THEMES) {
                themeMap.put(theme.getThemeID(), theme);
            }
        }

        if (themeName == null || themeName.isEmpty() || themeName.equals("default")) {
            return THEMES[0];
        }

        if (themeName.equals("material_you") || themeName.equals("materialyou")) {
            themeName = "dynamic";
        }

        AppTheme ret = themeMap.get(themeName);
        if (ret != null) {
            return ret;
        }
        return THEMES[0];
    }
}
