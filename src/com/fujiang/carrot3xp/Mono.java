package com.fujiang.carrot3xp;

import android.content.SharedPreferences;

import de.robv.android.xposed.XposedBridge;

public class Mono {
    static { try { System.loadLibrary("carrot3hook"); } catch (Throwable t) { } }

    private static native long nsGetRootDomain();
    private static native long nsImage(String name);
    private static native long nsClassFromName(long image, String ns, String name);
    private static native long nsFieldFromName(long klass, String name);
    private static native void nsFieldSetStatic(long field, int val);
    private static native long nsMethodFromName(long klass, String name, int paramCount);
    private static native long nsCompile(long method);
    private static native boolean nsHook(long fnAddr);

    public boolean ready() {
        try { return nsGetRootDomain() != 0; } catch (Throwable t) { return false; }
    }

    private long klass(String cls) {
        long img = nsImage("Assembly-CSharp.dll");
        if (img == 0) img = nsImage("Assembly-CSharp");
        if (img == 0) return 0;
        return nsClassFromName(img, "", cls);
    }

    public void writeGold(int value) {
        long k = klass("GameManager");
        if (k == 0) k = klass("PlayerData");
        if (k == 0) k = klass("DataManager");
        if (k == 0) return;

        String[] names = {"gold", "Gold", "coin", "Coin", "money", "Money", "gem", "Gem"};
        for (String f : names) {
            long fld = nsFieldFromName(k, f);
            if (fld == 0) continue;
            nsFieldSetStatic(fld, value);
            break;
        }
    }

    public void hookDamage(SharedPreferences sp) {
        int ratio = Cfg.ratio(sp);
        NativeHook.setRatio(ratio);
        String[] clsList = {"Bullet", "Enemy", "Tower", "Attack", "Damage"};
        String[] metList = {"getDamage", "GetDamage", "getAttack", "GetAttack", "getPower", "GetPower"};
        for (String cn : clsList) {
            long k = klass(cn);
            if (k == 0) continue;
            for (String mn : metList) {
                long met = nsMethodFromName(k, mn, 0);
                if (met == 0) continue;
                long fn = nsCompile(met);
                if (fn == 0) continue;
                if (nsHook(fn)) XposedBridge.log("Carrot3XP hooked " + cn + "." + mn);
            }
        }
    }
}