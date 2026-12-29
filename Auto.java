package cn.quietspace.tone;
import android.app.*;
import android.os.*;
import android.media.*;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.*;
import java.util.Random;

public class Auto extends Activity {
 AudioManager am;
 LinearLayout page;
 TextView status,level,amount,play;
 TextView[] options=new TextView[3];
 boolean active,paused,asked; int current=-1;
 volatile Thread worker;
 int mint=0xff90ead4, muted=0xffa2bbc2, dark=0xff0c1923;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void fill(View v,int c){
  GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(22));v.setBackground(g);
 }
 TextView label(String s,int size,int color,int gap){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(gap);
  page.addView(t,p);return t;
 }


 public void onCreate(Bundle b){
  super.onCreate(b);am=getSystemService(AudioManager.class);
  ScrollView sc=new ScrollView(this);sc.setBackgroundColor(dark);
  page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(24),dp(54),dp(24),dp(65));
  sc.addView(page);setContentView(sc);

  label("静界    /    2.1 Alpha 1",15,mint,6);
  label("地铁低频实验",28,-1,16);
  amount=label("",16,muted,22);status=label("",21,mint,12);level=label("",14,-1,14);
  level.setPadding(dp(15),dp(15),dp(15),dp(15));fill(level,0xff182e3b);
  play=label("",17,dark,20);play.setGravity(17);play.setMinHeight(dp(56));fill(play,mint);
  play.setOnClickListener(v->{
   if(worker!=null){halt();return;}
   if(Session.running){stopListening();return;}
   new AlertDialog.Builder(this).setTitle("开启连接监听？").setMessage("优先尝试蓝牙通话模式，可能降低音质。会尝试同时使用耳机和手机麦克风并尝试播放反相声，锁屏后继续。蓝牙音箱也可能匹配。请调低通话和媒体音量，先取下耳机测试。可能变响，未验证耳内降噪。").setPositiveButton("开启",(x,y)->enable()).setNegativeButton("取消",null).show();
  });
  label("连接后自动跟踪稳定低频。地铁降噪效果未达标。没有可预测成分时静默。不保存录音。可在通知或此页停止。",14,muted,16);
  TextView check=link("耳机输出自检");check.setOnClickListener(v->{stopListening();probe();});
  link("120 Hz 固定测点实验").setOnClickListener(v->{halt();stopListening();startActivity(new android.content.Intent(this,Bench.class));});
  link("单频实验").setOnClickListener(v->{halt();stopListening();startActivity(new android.content.Intent(this,Main.class));});
 }
 TextView link(String s){TextView t=label(s+"   ›",16,mint,10);t.setMinHeight(dp(45));return t;}
 final Handler ui=new Handler(Looper.getMainLooper());
 boolean seen;
 final Runnable update=new Runnable(){public void run(){
  if(Session.running&&worker==null){
   seen=true;amount.setText(Session.name);status.setText(Session.state);level.setText(Session.details);play.setText("停止监听");
  }else if(seen&&worker==null){idle();}
  ui.postDelayed(this,350);
 }};
 void idle(){seen=false;amount.setText("蓝牙优先 · 无需调相");status.setText("监听未开启");level.setText("首次开启需要麦克风权限。系统终止服务或重启后需重新开启。");play.setText("开启连接监听");}
 void stopListening(){stopService(new android.content.Intent(this,Session.class));idle();}
 void enable(){
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0||(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!asked)){
   asked=true;
   requestPermissions(Build.VERSION.SDK_INT>=33?new String[]{"android.permission.RECORD_AUDIO","android.permission.POST_NOTIFICATIONS"}:new String[]{"android.permission.RECORD_AUDIO"},1);return;
  }
  try{startForegroundService(new android.content.Intent(this,Session.class));}
  catch(RuntimeException e){status.setText("系统未允许后台服务");}
 }
 boolean pending;
 public void onRequestPermissionsResult(int c,String[] p,int[] r){
  if(checkSelfPermission("android.permission.RECORD_AUDIO")==0){if(active)enable();else pending=true;}
  else status.setText("需要麦克风权限");
 }
 protected void onResume(){super.onResume();active=true;idle();ui.post(update);if(pending){pending=false;enable();}}
 protected void onPause(){active=false;ui.removeCallbacks(update);halt();super.onPause();}
 void halt(){worker=null;idle();}
 void sync(){idle();}
 void probe(){
  AudioDeviceInfo selected=null;
  for(AudioDeviceInfo a:am.getDevices(2))if(Monitor.supports(a.getType())){selected=a;break;}
  if(selected==null){status.setText("请先连接耳机");return;}
  if(am.getStreamVolume(3)==0){status.setText("媒体音量为零");return;}
  final AudioDeviceInfo d=selected;
  paused=true;sync();
  new AlertDialog.Builder(this).setTitle("播放两声短音？").setMessage("输出设备："+d.getProductName()+"。先调低媒体音量。自检不使用麦克风，结束后保持暂停。").setNegativeButton("取消",null).setPositiveButton("播放",(x,y)->{
   if(!active)return;
   status.setText("正在自检");play.setText("立即停止");
   worker=new Thread(()->testRoute(d));worker.start();
  }).show();
 }
 void testRoute(AudioDeviceInfo d){
  Thread me=Thread.currentThread();AudioTrack a=null;String result="自检失败：无法播放";
  try{
   a=new AudioTrack(3,16000,4,2,Math.max(6400,AudioTrack.getMinBufferSize(16000,4,2)),1);
   if(!a.setPreferredDevice(d))return;
   a.play();short[] buf=new short[800];
   for(int j=0;j<80&&worker==me;j++){
    AudioDeviceInfo r=a.getRoutedDevice();
    if(j>=8&&(r==null||r.getId()!=d.getId())){result="输出路径不匹配，已中止";return;}
    Probe.block(j,buf);
    if(worker!=me||a.write(buf,0,800)!=800)return;
    if(j>=26&&a.getPlaybackHeadPosition()>=16000){result="系统播放进度已越过两声短音";return;}
   }
   result="未确认播放进度";
  }catch(RuntimeException ignored){}
  finally{
   if(a!=null){try{a.pause();a.flush();}catch(RuntimeException ignored){}a.release();}
   String s=result;runOnUiThread(()->{if(worker==me){halt();status.setText(s);level.setText("请记录是否听到两声。点开启连接监听继续。");play.setText("开启连接监听");}});
  }
 }

}
class Monitor {
 double previous=-1;
 static boolean supports(int t){return t==3||t==4||t==8||t==11||t==12||t==22||t==26;}
 String update(boolean hit,double f,double rms){
  boolean stable=hit&&Math.abs(previous-f)<1.5;
  previous=hit?f:-1;
  if(!hit)return rms<2?"输入过弱":"正在检测 · 暂无稳定嗡鸣";
  return stable?String.format("持续嗡鸣  %.1f Hz",f):"检测到低频 · 正在确认";
 }
}





class Probe {
 static void block(int frame,short[] samples){
  int start=frame<14?8:15;
  for(int i=0;i<samples.length;i++){
   int n=(frame-start)*800+i;
   double envelope=Math.min(1,Math.min(n,3199-n)/240.0);
   samples[i]=n<0||n>=3200?0:(short)Math.round(512*envelope*Math.sin(2*Math.PI*(start==8?440:660)*n/16000));
  }
 }
}







