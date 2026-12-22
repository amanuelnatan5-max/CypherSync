package com.cyphersync;
import android.app.Activity;import android.content.Intent;import android.os.Bundle;import android.provider.Settings;import android.widget.*;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b);Intent bridge=new Intent(this,BridgeService.class);if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(bridge);else startService(bridge);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,48,32,32);
  TextView t=new TextView(this);t.setText("CypherSync\n\nPhone bridge starts automatically when this app opens. Keep this notification active.\n\nOne-time setup: enable Cypher Sync Camera Monitor in Android Accessibility settings.\n\nThe Windows controller will connect over your phone hotspot on port 8765.");l.addView(t);
  Button a=new Button(this);a.setText("Open Accessibility Settings");a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));l.addView(a);
  Button s=new Button(this);s.setText("Restart Phone Bridge");s.setOnClickListener(v->{Intent i=new Intent(this,BridgeService.class);if(android.os.Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);});l.addView(s);setContentView(l);
 }
}