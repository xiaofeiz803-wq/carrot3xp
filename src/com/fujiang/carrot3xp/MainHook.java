package com.fujiang.carrot3xp;

import android.content.Context;
import android.content.SharedPreferences;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    private static final String TAG = "Carrot3XP";
    private static volatile boolean started = false;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) throws Throwable {
        if (!lp.packageName.contains("carrot.royalguard3")) return;
        XposedBridge.log(TAG + " into " + lp.packageName);

        XposedHelpers.findAndHookMethod(
            "android.app.Instrumentation", lp.classLoader,
            "callApplicationOnCreate", android.app.Application.class,
            new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam p) {
                    Context ctx = (Context) p.args[0];
                    try { System.loadLibrary("mono"); } catch (Throwable t) { }
                    start(ctx, lp.classLoader);
                }
            });
    }

    private void start(Context ctx, ClassLoader cl) {
        if (started) return;
        started = true;

        SharedPreferences sp = ctx.getSharedPreferences(Cfg.PREF, Context.MODE_WORLD_READABLE);
        final Mono m = new Mono();
        if (!m.ready()) {
            XposedBridge.log(TAG + " mono not ready, retry");
            started = false;
            new Thread(new Runnable() {
                public void run() {
                    try { Thread.sleep(3000); } catch (InterruptedException e) { }
                }
            }).start();
            return;
        }

        new Thread(new Runnable() {
            public void run() {
                while (true) {
                    try {
                        int gold = Cfg.gold(sp);
                        if (gold > 0) m.writeGold(gold);
                        Thread.sleep(200);
                    } catch (Throwable t) { }
                }
            }
        }, "gold-guard").start();

        m.hookDamage(sp);
    }
}