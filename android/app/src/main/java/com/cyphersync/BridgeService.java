package com.cyphersync;
import android.app.*; import android.content.*; import android.os.*; import java.io.*; import java.net.*; import java.util.concurrent.*; import org.json.JSONObject;
public class BridgeService extends Service {
 public static volatile BridgeService instance; private ServerSocket server; private volatile PrintWriter out; private ExecutorService pool;
 @Override public void onCreate(){super.onCreate();instance=this;String id="cyphersync_bridge";NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel(id,"CypherSync bridge",NotificationManager.IMPORTANCE_LOW));Notification n=new Notification.Builder(this,id).setContentTitle("CypherSync bridge active").setContentText("Listening on port 8765").setSmallIcon(android.R.drawable.presence_online).build();startForeground(8765,n);pool=Executors.newSingleThreadExecutor();pool.execute(this::serve);}
 private void serve(){try(ServerSocket ss=new ServerSocket(8765)){server=ss;while(!isDestroyed()){try(Socket s=ss.accept()){out=new PrintWriter(new OutputStreamWriter(s.getOutputStream(),"UTF-8"),true);BufferedReader in=new BufferedReader(new InputStreamReader(s.getInputStream(),"UTF-8"));send(obj("type","hello","device","android","protocol",1));String line;while((line=in.readLine())!=null){try{JSONObject j=new JSONObject(line);String c=j.optString("command","");if(c.equals("camera_start")||c.equals("camera_stop")){CameraMonitorService.request(c);send(obj("type","command_received","command",c));}}catch(Exception ignored){}}out=null;}catch(Exception ignored){out=null;}}}catch(Exception e){send(obj("type","bridge_error","message",e.toString()));}}
 private JSONObject obj(Object... kv){JSONObject j=new JSONObject();try{for(int i=0;i<kv.length;i+=2)j.put(String.valueOf(kv[i]),kv[i+1]);}catch(Exception ignored){}return j;}
 public void send(JSONObject j){PrintWriter w=out;if(w!=null){w.println(j.toString());w.flush();}}
 @Override public int onStartCommand(Intent i,int f,int id){return START_STICKY;}
 @Override public void onDestroy(){instance=null;try{if(server!=null)server.close();}catch(Exception ignored){}if(pool!=null)pool.shutdownNow();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
