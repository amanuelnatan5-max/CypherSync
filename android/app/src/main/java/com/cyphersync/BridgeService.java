package com.cyphersync;

import android.app.*; import android.content.*; import android.os.*; import java.io.*; import java.net.*; import java.util.concurrent.*; import org.json.JSONObject;

public class BridgeService extends Service {
 public static volatile BridgeService instance; private ServerSocket server; private volatile Socket client; private volatile PrintWriter out; private ExecutorService pool;
 @Override public void onCreate(){super.onCreate(); instance=this; createNotification(); pool=Executors.newCachedThreadPool(); pool.execute(this::serve);}
 private void createNotification(){String id="cyphersync_bridge"; NotificationManager nm=getSystemService(NotificationManager.class); nm.createNotificationChannel(new NotificationChannel(id,"CypherSync bridge",NotificationManager.IMPORTANCE_LOW)); Notification n=new Notification.Builder(this,id).setContentTitle("CypherSync bridge active").setContentText("Listening for the Windows controller on port 8765").setSmallIcon(android.R.drawable.presence_online).build(); startForeground(8765,n);}
 private void serve(){try{server=new ServerSocket(8765); while(!isDestroyed()){Socket s=server.accept(); client=s; out=new PrintWriter(new OutputStreamWriter(s.getOutputStream(),"UTF-8"),true); BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),"UTF-8")); send(new JSONObject().put("type","hello").put("device","android").put("protocol",1)); String line; while((line=in.readLine())!=null){try{JSONObject j=new JSONObject(line); String c=j.optString("command",""); if(c.equals("camera_start")||c.equals("camera_stop")){CameraMonitorService.request(c); send(new JSONObject().put("type","command_received").put("command",c));} }catch(Exception ignored){}} s.close(); client=null; out=null; }}catch(Exception e){sendError(e.toString());}}
 public void send(JSONObject j){PrintWriter w=out;if(w!=null){w.println(j.toString());w.flush();}}
 private void sendError(String e){send(new JSONObject().put("type","bridge_error").put("message",e));}
 @Override public int onStartCommand(Intent i,int f,int id){return START_STICKY;}
 @Override public void onDestroy(){instance=null;try{if(server!=null)server.close();}catch(Exception ignored){} if(pool!=null)pool.shutdownNow();super.onDestroy();}
 @Override public android.os.IBinder onBind(Intent i){return null;}
}
