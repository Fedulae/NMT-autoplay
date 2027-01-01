package com.nmt.autoplay;
import android.accessibilityservice.*; import android.view.*; import android.view.accessibility.*; import android.graphics.*; import android.os.*; import android.widget.*; import java.util.concurrent.*;
public class Bot extends AccessibilityService {
static volatile Bot instance; long lastScan=0; int[] misses=new int[4]; boolean[] pending=new boolean[4]; boolean[] tails=new boolean[4]; int offset=20; Handler h=new Handler(Looper.getMainLooper()); volatile boolean active=false; boolean busy=false; Button toggle; WindowManager wm; String pkg=""; boolean[] seen=new boolean[4]; GestureDescription.StrokeDescription[] held=new GestureDescription.StrokeDescription[4];
public void onServiceConnected(){instance=this;wm=getSystemService(WindowManager.class); toggle=new Button(this); toggle.setText("NMT OFF"); WindowManager.LayoutParams p=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT); p.gravity=Gravity.TOP|Gravity.RIGHT; wm.addView(toggle,p); toggle.setOnClickListener(v->{active=!active;toggle.setText(active?"NMT ON":"NMT OFF"); if(!active) release();}); }
public void onAccessibilityEvent(AccessibilityEvent e){if(e.getPackageName()!=null&&!e.getPackageName().toString().equals(getPackageName()))pkg=e.getPackageName().toString();}
public void onInterrupt(){active=false;release();}
public void onDestroy(){instance=null;active=false;h.removeCallbacksAndMessages(null);release();if(toggle!=null)wm.removeView(toggle);super.onDestroy();}
boolean bright(int c,int lane){int r=Color.red(c),g=Color.green(c),b=Color.blue(c);return lane==0||lane==3?r>175&&g>165&&b>135:r>190&&g>100&&g<225&&b<145;}
boolean sample(Bitmap b,int x,int y,int lane){int n=0;for(int dx=-3;dx<=3;dx+=3)for(int dy=-3;dy<=3;dy+=3)if(bright(b.getPixel(x+dx,y+dy),lane))n++;return n>=7;}
void scan(Bitmap b){
if(!active||b.getWidth()<b.getHeight()||!pkg.equals("com.roblox.client"))return;
int w=b.getWidth(),ht=b.getHeight(),y=(int)(ht*.81);
for(int i=0;i<4;i++){int x=(int)(w*(.336+.109*i));boolean note=sample(b,x,y-offset,i);boolean tail=sample(b,x,y-40,i)&&sample(b,x,y-65,i);tails[i]=tail;
if(note&&!seen[i]&&held[i]==null)pending[i]=true;
seen[i]=note;misses[i]=(note||tail)?0:Math.min(3,misses[i]+1);}
if(busy)return;
GestureDescription.Builder g=new GestureDescription.Builder();int count=0;
for(int i=0;i<4;i++){int x=(int)(w*(.336+.109*i));Path p=new Path();p.moveTo(x,y);
if(held[i]!=null){boolean keep=misses[i]<2;GestureDescription.StrokeDescription st=held[i].continueStroke(p,0,18,keep);g.addStroke(st);held[i]=keep?st:null;pending[i]=false;count++;}
else if(pending[i]){boolean hold=tails[i];GestureDescription.StrokeDescription st=new GestureDescription.StrokeDescription(p,0,18,hold);g.addStroke(st);held[i]=hold?st:null;pending[i]=false;count++;}}
if(count>0){busy=true;boolean accepted=dispatchGesture(g.build(),new GestureResultCallback(){public void onCompleted(GestureDescription d){busy=false;}public void onCancelled(GestureDescription d){busy=false;java.util.Arrays.fill(held,null);}},h);if(!accepted){busy=false;java.util.Arrays.fill(held,null);}}
if(SystemClock.uptimeMillis()-lastScan>250){lastScan=SystemClock.uptimeMillis();toggle.setText("NMT ON | "+count);}
}
void release(){java.util.Arrays.fill(seen,false);java.util.Arrays.fill(pending,false);java.util.Arrays.fill(held,null);Path p=new Path();p.moveTo(1,1); /* outstanding gestures expire or are cancelled by the system */ }
}