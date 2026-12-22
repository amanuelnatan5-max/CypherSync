package com.cyphersync;
import android.accessibilityservice.AccessibilityService;import android.os.Handler;import android.os.Looper;import android.view.accessibility.*;import org.json.JSONObject;import java.util.*;
public class CameraMonitorService extends AccessibilityService {
 private static CameraMonitorService active;private final Handler main=new Handler(Looper.getMainLooper());private String last="unknown";private static volatile String pending="";
 @Override protected void onServiceConnected(){active=this;}
 public static void request(String c){pending=c;CameraMonitorService a=active;if(a!=null)a.main.post(a::executePending);}
 public static void requestStatus(){CameraMonitorService a=active;if(a!=null)a.main.post(()->{a.last="unknown";a.reportState();});}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){if(e==null||!"com.sec.android.app.camera".contentEquals(e.getPackageName()))return;executePending();reportState();}
 private void reportState(){AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null||!"com.sec.android.app.camera".contentEquals(root.getPackageName()))return;StringBuilder b=new StringBuilder();collect(root,b,0);String s=b.toString().toLowerCase(Locale.ROOT);String state="unknown";
  if(s.contains("stop recording")||s.contains("stop video")||s.matches("(?s).*\\b[0-9]{1,2}:[0-9]{2}\\b.*"))state="recording";
  else if(s.contains("record video")||s.contains("start recording"))state="idle";
  if(!state.equals("unknown")&&!state.equals(last)){last=state;JSONObject j=new JSONObject();try{j.put("type","camera_state");j.put("state",state);j.put("observed_text",b.toString().substring(0,Math.min(400,b.length())));}catch(Exception ignored){}if(BridgeService.instance!=null)BridgeService.instance.send(j);}
 }
 private void collect(AccessibilityNodeInfo n,StringBuilder b,int d){if(n==null||d>12)return;CharSequence t=n.getText(),x=n.getContentDescription();if(t!=null)b.append(t).append(' ');if(x!=null)b.append(x).append(' ');for(int i=0;i<n.getChildCount();i++)collect(n.getChild(i),b,d+1);}
 private void executePending(){String c=pending;if(c.isEmpty())return;AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null||!"com.sec.android.app.camera".contentEquals(root.getPackageName())){if(c.equals("camera_start")){android.content.Intent i=getPackageManager().getLaunchIntentForPackage("com.sec.android.app.camera");if(i!=null){i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}}return;}String target=c.equals("camera_start")?"record video":"stop recording";AccessibilityNodeInfo n=find(root,target);if(n!=null){boolean ok=n.isClickable()?n.performAction(AccessibilityNodeInfo.ACTION_CLICK):clickParent(n);if(ok)pending="";}}
 private AccessibilityNodeInfo find(AccessibilityNodeInfo n,String term){if(n==null)return null;CharSequence t=n.getText(),d=n.getContentDescription();if((t!=null&&t.toString().toLowerCase(Locale.ROOT).contains(term))||(d!=null&&d.toString().toLowerCase(Locale.ROOT).contains(term)))return n;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo x=find(n.getChild(i),term);if(x!=null)return x;}return null;}
 private boolean clickParent(AccessibilityNodeInfo n){AccessibilityNodeInfo p=n;for(int i=0;i<5&&p!=null;i++,p=p.getParent())if(p.isClickable())return p.performAction(AccessibilityNodeInfo.ACTION_CLICK);return false;}
 @Override public void onInterrupt(){}@Override public void onDestroy(){active=null;super.onDestroy();}
}