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
  label("静界     /     QUIET SPACE      11",15,mint,0);
  label("自动低频抵消",31,-1,24);
  amount=label("等待连接",15,muted,8);
  status=label("请连接耳机",24,mint,36);
  level=label("连接后自动开始",16,-1,16);
  level.setMinHeight(dp(98));level.setPadding(dp(16),dp(14),dp(16),dp(14));fill(level,0xff182e3b);
  play=label("立即停止",17,dark,24);fill(play,mint);play.setGravity(17);play.setMinHeight(dp(56));
  TextView check=label("耳机输出自检 · 两声短音",16,mint,10);check.setGravity(17);check.setMinHeight(dp(50));fill(check,0xff214c4d);check.setOnClickListener(v->probe());
  play.setOnClickListener(v->{paused=worker!=null;asked=false;sync();});
  label("实验模式 · 30–250 Hz 单频反相输出。无法测量耳内效果，声音变响请立即停止。麦克风仅在本页开启，离开页面或断开设备即停止。声音仅在本机分析，不保存录音。",14,muted,18);
  TextView clear=label("关闭自动启用",14,muted,14);clear.setMinHeight(dp(44));clear.setOnClickListener(v->{approved=false;getSharedPreferences("auto",0).edit().clear().apply();paused=true;sync();});
  TextView lab=label("单频抵消实验  ›",16,mint,28);lab.setMinHeight(dp(48));
  lab.setOnClickListener(v->startActivity(new android.content.Intent(this,Main.class)));
  label("仅用于台架测试。相位不匹配可能使噪声变响。",13,muted,0);
  am.registerAudioDeviceCallback(cb,null);
 }
 AudioDeviceCallback cb=new AudioDeviceCallback(){
  public void onAudioDevicesAdded(AudioDeviceInfo[] a){sync();}
  public void onAudioDevicesRemoved(AudioDeviceInfo[] a){sync();}
 };
 protected void onResume(){super.onResume();active=true;sync();}
 protected void onPause(){active=false;halt();super.onPause();}
 protected void onDestroy(){am.unregisterAudioDeviceCallback(cb);super.onDestroy();}
 public void onRequestPermissionsResult(int c,String[] p,int[] r){asked=true;sync();}
 void halt(){worker=null;current=-1;}
 void sync(){
  if(!active)return;
  AudioDeviceInfo d=null;
  for(AudioDeviceInfo a:am.getDevices(2))if(Monitor.supports(a.getType())){d=a;break;}
  boolean granted=checkSelfPermission("android.permission.RECORD_AUDIO")==0;
  if(d!=null&&current==d.getId()&&worker!=null&&!paused&&granted)return;
  halt();play.setEnabled(d!=null);play.setAlpha(d==null?.45f:1f);
  amount.setText(d==null?"支持有线、USB 和蓝牙音频":"已连接  ·  "+d.getProductName());
  if(d==null){status.setText("请连接耳机");level.setText("连接设备后自动检测\n麦克风已关闭");play.setText("等待连接");return;}
  if(paused){status.setText("已暂停");level.setText("麦克风已关闭");play.setText("恢复自动模式");return;}
  if(!granted){
   status.setText("需要麦克风权限");level.setText("请允许录音。若未弹出授权框，请在系统设置中开启麦克风权限。");play.setText("允许麦克风");
   if(!asked){asked=true;requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);}return;
  }
  if(!approved&&!getSharedPreferences("auto",0).getBoolean("optIn5",false)){
   paused=true;
   new AlertDialog.Builder(this).setTitle("开启自动反相输出？").setMessage("请先调低媒体音量，取下耳机做台架测试。手机无法测量耳内相位，声音可能变响。启用后，在本页连接外接音频设备会自动输出，包括部分蓝牙音箱。").setCancelable(false).setNegativeButton("暂不开启",(x,y)->sync()).setPositiveButton("开启自动模式",(x,y)->{approved=true;getSharedPreferences("auto",0).edit().putBoolean("optIn5",true).apply();paused=false;sync();}).show();
   return;
  }
  current=d.getId();status.setText("正在听取环境声…");level.setText("正在连接麦克风");play.setText("立即停止");
  final AudioDeviceInfo route=d;worker=new Thread(()->startAuto(route));worker.start();
 }
 boolean approved;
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
   String s=result;runOnUiThread(()->{if(worker==me){halt();status.setText(s);level.setText("请记录是否听到两声。点恢复自动模式继续检测。");play.setText("恢复自动模式");}});
  }
 }
 void startAuto(AudioDeviceInfo d){
  final Thread me=Thread.currentThread();
  AudioRecord mic=null;AudioTrack out=null;
  String error="音频设备不可用，请重新连接";
  try{
   android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
   mic=Main.openMic(am);
   out=new AudioTrack(3,16000,4,2,Math.max(6400,AudioTrack.getMinBufferSize(16000,4,2)),1);
   if(!out.setPreferredDevice(d)){error="无法选择耳机输出";return;}
   short[] in=new short[800],pcm=new short[800],window=new short[16000];
   AudioTimestamp rec=new AudioTimestamp(),playback=new AudioTimestamp();
   long read=0,written=0;
   out.play();
   for(int k=0;k<3;k++){if(out.write(pcm,0,800)!=800)return;written+=800;}
   mic.startRecording();
   int drops=out.getUnderrunCount();
   ClockFit fit=new ClockFit();
   Predictor engine=new Predictor();
   Report report=new Report();String info="正在采样";
   Tone t=new Tone();String blocked="尚无记录";
   int scanned=0,locked=0,ticks=0,ready=0,emitted=0;
   double hz=0;
   String reason="正在寻找稳定低频";
   int inputId=-1;
   for(int frame=0;worker==me;frame++){
    int pos=0;
    while(pos<800&&worker==me){
     int count=mic.read(in,pos,800-pos);
     if(count<=0){error="麦克风读取中断，请重试";return;}
     pos+=count;
    }
    if(worker!=me)return;
    AudioDeviceInfo dst=out.getRoutedDevice(),src=mic.getRoutedDevice();
    if(dst==null||dst.getId()!=d.getId()||src==null||(inputId!=-1&&src.getId()!=inputId)){
     error="音频路径改变，已停止";return;
    }
    inputId=src.getId();
    System.arraycopy(in,0,window,(frame%20)*800,800);
    if(frame%20==19){

     boolean found=t.findAuto(window);
     double next=found&&t.f>=30&&t.f<=250?t.f:0;
     if(Math.abs(next-hz)>.2||engine.buried!=t.buried)engine.reset();
     engine.buried=t.buried;
     hz=next;scanned++;if(hz>0)locked++;
     info=t.info;reason=found?"超出 30–250 Hz":t.reason;
    }
    long now=System.nanoTime();
    boolean capture=mic.getTimestamp(rec,AudioTimestamp.TIMEBASE_MONOTONIC)==0;
    boolean output=out.getTimestamp(playback);
    String clock=!capture&&!output?"录放时间戳均缺失":!capture?"录音时间戳缺失":!output?"播放时间戳缺失":Math.abs(now-rec.nanoTime)>=500000000L?"录音时间戳过期":Math.abs(now-playback.nanoTime)>=500000000L?"播放时间戳过期":"";
    boolean timed=clock.isEmpty();
    double dt=timed?Predictor.seconds(rec.nanoTime,rec.framePosition,read,playback.nanoTime,playback.framePosition,written):0;
    read+=800;
    int changed=out.getUnderrunCount();
    if(changed!=drops){fit.clear();engine.reset();drops=changed;}
    double raw=dt;
    dt=fit.update(timed?(raw==0?-1:raw):0,hz);
    boolean on=engine.fill(in,pcm,hz,dt);
    int sent=0;
    while(sent<800&&worker==me){
     int count=out.write(pcm,sent,800-sent);
     if(count<=0){error="播放中断，请重试";return;}
     sent+=count;
    }
    if(worker!=me)return;
    written+=800;
    String cause=hz==0?reason:dt==0?(!timed?clock:fit.state):engine.why;
    if(hz>0&&!on&&!cause.startsWith("等待连续")&&!cause.startsWith("累积"))blocked=cause;
    if(frame>=19){report.add(cause);ticks++;if(dt>0)ready++;if(on)emitted++;}
    if(frame%5==4){
     String title=on?"正在输出反相声":"静默 · "+cause;
     String detail=info+"\n"+(dt>0?String.format("%s · %.2f ms",fit.state,dt*1000):timed?fit.state:clock)+"\n"+(report.n==0?"等待首轮采样":report.summary())+"\n最近锁频后阻因 · "+blocked+"\n累计锁频 "+locked+"/"+scanned+" 次 · 时序就绪 "+ready+"/"+ticks+" 帧\n反相输出 "+emitted+" 帧 · 媒体音量 "+am.getStreamVolume(3)+"/"+am.getStreamMaxVolume(3);
     runOnUiThread(()->{if(worker==me){status.setText(title);level.setText(detail);}});
    }
   }
  }catch(RuntimeException ignored){}
  finally{
   if(out!=null){try{out.pause();out.flush();}catch(RuntimeException ignored){}out.release();}
   if(mic!=null)mic.release();
   String message=error;
   runOnUiThread(()->{if(worker==me){halt();status.setText(message);level.setText("已停止输出");play.setText("重试");}});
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


