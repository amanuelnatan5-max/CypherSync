package com.cyphersync;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b) { super.onCreate(b);
  LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(32,48,32,32);
  TextView t=new TextView(this); t.setText("CypherSync\n\n1. Enable Cypher Sync Camera Monitor in Accessibility settings.\n2. Start the bridge.\n3. Connect the Windows controller to this phone's hotspot IP on port 8765.\n\nCamera controls depend on Samsung's accessibility labels and must be verified on this phone."); l.addView(t);
  Button a=new Button(this); a.setText("Open Accessibility Settings"); a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); l.addView(a);
  Button s=new Button(this); s.setText("Start Phone Bridge"); s.setOnClickListener(v->{Intent i=new Intent(this,BridgeService.class); if(android.os.Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i);}); l.addView(s);
  setContentView(l);
 }
}
