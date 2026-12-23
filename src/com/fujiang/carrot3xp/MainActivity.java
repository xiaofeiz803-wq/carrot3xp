package com.fujiang.carrot3xp;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences(Cfg.PREF, MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        final TextView goldTv = new TextView(this);
        goldTv.setText("金币：" + Cfg.gold(sp));
        SeekBar gold = new SeekBar(this);
        gold.setMax(20);
        gold.setProgress(Cfg.gold(sp) / 50000);
        gold.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean u) {
                int val = v * 50000;
                goldTv.setText("金币：" + (val == 0 ? "关闭" : String.valueOf(val)));
                sp.edit().putInt(Cfg.KEY_GOLD, val).commit();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        final TextView ratioTv = new TextView(this);
        ratioTv.setText("伤害倍率：" + Cfg.ratio(sp) + "x");
        SeekBar ratio = new SeekBar(this);
        ratio.setMax(99);
        ratio.setProgress(Cfg.ratio(sp) - 1);
        ratio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean u) {
                int val = v + 1;
                ratioTv.setText("伤害倍率：" + val + "x");
                sp.edit().putInt(Cfg.KEY_RATIO, val).commit();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        root.addView(goldTv);
        root.addView(gold);
        root.addView(ratioTv);
        root.addView(ratio);
        setContentView(root);
    }
}