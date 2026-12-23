package com.fujiang.carrot3xp;

import android.content.SharedPreferences;

public class Cfg {
    public static final String PREF = "carrot3xp";
    public static final String KEY_GOLD = "gold";
    public static final String KEY_RATIO = "ratio";

    public static int gold(SharedPreferences sp) {
        return sp.getInt(KEY_GOLD, 100000);
    }

    public static int ratio(SharedPreferences sp) {
        int r = sp.getInt(KEY_RATIO, 5);
        return Math.max(1, Math.min(100, r));
    }
}