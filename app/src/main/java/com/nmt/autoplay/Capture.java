package com.nmt.autoplay;
import android.app.*;import android.content.*;import android.os.*;import android.graphics.*;import android.hardware.display.*;import android.media.*;import android.media.projection.*;import android.view.*;
public class Capture extends Service {
 MediaProjection projection; VirtualDisplay display; ImageReader reader; HandlerThread thread; Handler worker; volatile boolean running;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
 if(i==null){stopSelf();return START_NOT_STICKY;}
 if(projection!=null)return START_NOT_STICKY;
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("capture","Live screen scanning",NotificationManager.IMPORTANCE_LOW));
 startForeground(1,new Notification.Builder(this,"capture").setContentTitle("NMT live scanning").setSmallIcon(android.R.drawable.ic_menu_view).build());
 try{
 projection=getSystemService(MediaProjectionManager.class).getMediaProjection(i.getIntExtra("result",0),i.getParcelableExtra("data",Intent.class));
 if(projection==null){stopSelf();return START_NOT_STICKY;}
 projection.registerCallback(new MediaProjection.Callback(){public void onStop(){stopSelf();}},new Handler(Looper.getMainLooper()));
 android.util.DisplayMetrics m=new android.util.DisplayMetrics();getSystemService(WindowManager.class).getDefaultDisplay().getRealMetrics(m);
 int w=Math.max(m.widthPixels,m.heightPixels),h=Math.min(m.widthPixels,m.heightPixels);
 thread=new HandlerThread("frames");thread.start();worker=new Handler(thread.getLooper());
 reader=ImageReader.newInstance(w,h,PixelFormat.RGBA_8888,3);running=true;
 reader.setOnImageAvailableListener(r->{try(Image frame=r.acquireLatestImage()){if(frame==null||!running||Bot.instance==null||!Bot.instance.active)return;Image.Plane p=frame.getPlanes()[0];int stride=p.getRowStride()/4;Bitmap padded=Bitmap.createBitmap(stride,h,Bitmap.Config.ARGB_8888);padded.copyPixelsFromBuffer(p.getBuffer());Bitmap b=Bitmap.createBitmap(padded,0,0,w,h);Bot bot=Bot.instance;bot.h.post(()->{try{if(bot.active)bot.scan(b);}finally{b.recycle();}});if(b!=padded)padded.recycle();}catch(Exception e){android.util.Log.e("NMT","Frame",e);}},worker);
 display=projection.createVirtualDisplay("NMT",w,h,m.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,null);
 }catch(Exception e){android.util.Log.e("NMT","Capture",e);stopSelf();}
 return START_NOT_STICKY;}
 public void onDestroy(){running=false;if(display!=null)display.release();if(reader!=null)reader.close();if(projection!=null)projection.stop();if(thread!=null)thread.quitSafely();super.onDestroy();}
}