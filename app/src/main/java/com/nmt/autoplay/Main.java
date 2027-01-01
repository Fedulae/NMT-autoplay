package com.nmt.autoplay;
import android.app.*; import android.os.*; import android.content.*; import android.provider.Settings; import android.widget.*;
public class Main extends Activity {
public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(30,30,30,30); TextView t=new TextView(this); t.setText("NMT AutoPlay experimental prototype. Enable the service, open Roblox in landscape, and use the floating toggle. Screenshot polling is slow; timing and holds are experimental."); l.addView(t); Button a=new Button(this); a.setText("Accessibility settings"); a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); l.addView(a); setContentView(l);}
}