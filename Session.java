package cn.quietspace.tone;
import android.app.*;
import android.content.Intent;
import android.media.*;
import android.os.*;

public class Session extends Service {
 static volatile boolean running;
 static volatile String state="",details="",name="";
 final Handler ui=new Handler(Looper.getMainLooper());
 AudioManager am;volatile Thread worker;
 int id=-1,retries=0;
 boolean fallback,single;
 final Object routeLock=new Object();
 public IBinder onBind(Intent i){return null;}
 final AudioDeviceCallback changes=new AudioDeviceCallback(){
  public void onAudioDevicesAdded(AudioDeviceInfo[] ds){sync();}
  public void onAudioDevicesRemoved(AudioDeviceInfo[] ds){sync();}
 };
 public void onCreate(){
  super.onCreate();am=getSystemService(AudioManager.class);
  getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("listen","连接监听",NotificationManager.IMPORTANCE_LOW));
 }
 void notice(String t){
  int flags=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
  PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,Session.class).setAction("stop"),flags);
  Notification n=new Notification.Builder(this,"listen").setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
    .setContentTitle("静界 · 低频实验").setContentText(t).setOngoing(true).setOnlyAlertOnce(true)
    .setContentIntent(PendingIntent.getActivity(this,1,new Intent(this,Auto.class),flags))
    .addAction(new Notification.Action.Builder(null,"停止监听",stop).build()).build();
  startForeground(71,n);
 }
 public int onStartCommand(Intent i,int flags,int start){
  if(i==null||"stop".equals(i.getAction())){worker=null;stopSelf();return START_NOT_STICKY;}
  if(!running){
   try{notice("等待耳机");running=true;am.registerAudioDeviceCallback(changes,ui);sync();}
   catch(RuntimeException e){state="系统未允许麦克风服务";stopSelf();}
  }
  return START_NOT_STICKY;
 }
 void sync(){
  if(!running)return;
  AudioDeviceInfo d=null;int best=0;
  for(AudioDeviceInfo a:am.getDevices(2)){
   int rank=Route.rank(a.getType());
   if(rank>best){best=rank;d=a;}
  }
  if(d!=null&&id==d.getId()&&worker!=null)return;
  worker=null;id=-1;
  if(d==null){fallback=single=false;retries=0;name="连接监听中";state="等待耳机";details="麦克风已关闭，连接后自动启动";notice(state);return;}
  id=d.getId();name=d.getProductName().toString();state="正在连接";details="等待音频路径稳定";
  final AudioDeviceInfo route=d;
  notice(name+" · 将使用麦克风，断开后停止采音");
  final Thread next=new Thread(()->{synchronized(routeLock){if(worker==Thread.currentThread())startAuto(route);}});
  worker=next;ui.postDelayed(()->{if(worker==next&&running)next.start();},600);
 }
 public void onDestroy(){
  running=false;worker=null;am.unregisterAudioDeviceCallback(changes);ui.removeCallbacksAndMessages(null);
  stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();
 }
 void startAuto(AudioDeviceInfo d){
  final Thread me=Thread.currentThread();
  AudioRecord mic=null,second=null;AudioTrack out=null;
  Headset headset=new Headset(am);
  boolean voice=false,testing=false,dual=false;
  int quiet=0;
  String error="音频设备不可用，请重新连接";
  try{
   android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_AUDIO);
   if(am.getMode()!=0){error="其他通话占用音频";return;}
   if(!fallback&&Route.rank(d.getType())==2){
    testing=true;
    AudioDeviceInfo route=headset.start(d);
    if(worker!=me)return;
    if(route!=null){mic=headset.open();if(mic!=null){voice=true;d=route;}}
    if(!voice){headset.close();testing=false;}
   }
   if(mic==null)mic=Main.openMic(am);
   out=new AudioTrack(voice?0:3,16000,4,2,Math.max(6400,AudioTrack.getMinBufferSize(16000,4,2)),1);
   if(!out.setPreferredDevice(d)){error="无法选择耳机输出";return;}
   short[] in=new short[800],pcm=new short[800];
   AudioTimestamp rec=new AudioTimestamp(),playback=new AudioTimestamp();
   long read=0,written=0;
   if(worker!=me)return;
   out.play();
   for(int k=0;k<2;k++){if(out.write(pcm,0,800)!=800)return;written+=800;}
   mic.startRecording();
   if(voice&&!single){
    try{second=Main.openMic(am);second.startRecording();}
    catch(RuntimeException e){if(second!=null)second.release();second=null;}
   }
   short[] ref=new short[800],discard=new short[800];int used=0,valid=0;
   Metro aux=new Metro();
   int drops=out.getUnderrunCount();
   ClockFit fit=new ClockFit();
   Metro engine=new Metro();
   Report report=new Report();String info="正在采样";
   String blocked="尚无记录";
   int scanned=0,locked=0,ticks=0,ready=0,emitted=0;
   double hz=250;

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
    if(voice&&!Headset.voice(src.getType())){error="耳机输入未生效";return;}
    if(voice){
     long energy=0;for(short v:in)energy+=(long)v*v;
     quiet=energy==0?quiet+1:0;
     if(quiet>=40){error="通话输入持续为空";return;}
    }
    if(second!=null){
     AudioDeviceInfo extra=second.getRoutedDevice();
     if(extra==null||extra.getType()!=15||extra.getId()==inputId){
      second.release();second=null;engine.reference=null;dual=false;
     }else{
      int got=second.read(ref,used,800-used,AudioRecord.READ_NON_BLOCKING);
      if(got>0)used+=got;
      if(used==800){
       long e=0;for(short v:ref)e+=(long)v*v;
       valid=e>0?valid+1:0;used=0;aux.fill(ref,discard,.1);
      }else valid=0;
      if(valid>=22){dual=true;engine.reference=aux;}
      if((frame>=60&&!dual)||(dual&&valid==0)){
       second.release();second=null;dual=false;engine.reference=null;
      }
     }
    }
    long now=System.nanoTime();
    boolean capture=mic.getTimestamp(rec,AudioTimestamp.TIMEBASE_MONOTONIC)==0;
    boolean output=out.getTimestamp(playback);
    String clock=!capture&&!output?"录放时间戳均缺失":!capture?"录音时间戳缺失":!output?"播放时间戳缺失":Math.abs(now-rec.nanoTime)>=500000000L?"录音时间戳过期":Math.abs(now-playback.nanoTime)>=500000000L?"播放时间戳过期":"";
    boolean timed=clock.isEmpty();
    double dt=timed?Predictor.seconds(rec.nanoTime,rec.framePosition,read,playback.nanoTime,playback.framePosition,written):0;
    read+=800;
    boolean rawReset=false;
    int changed=out.getUnderrunCount();
    if(changed!=drops){
     fit.clear();engine.reset();drops=changed;
     if(written-read<2400){
      java.util.Arrays.fill(pcm,(short)0);
      if(worker!=me||out.write(pcm,0,800)!=800)return;
      written+=800;
     }
     rawReset=true;
    }
    double raw=dt;if(rawReset)timed=false;
    dt=fit.update(timed?(raw==0?-1:raw):0,hz);
    boolean on=engine.fill(in,pcm,dt);
    info=(voice?"耳机麦克风":src.getType()==15?"手机麦克风":"输入 "+src.getProductName())+(dual?" + 手机参考":"")+" → "+dst.getProductName()+(voice?"（通话）":"（媒体）")+"\n"+engine.info;
    scanned++;if(engine.active>0)locked++;
    int sent=0;
    while(sent<800&&worker==me){
     int count=out.write(pcm,sent,800-sent);
     if(count<=0){error="播放中断，请重试";return;}
     sent+=count;
    }
    if(worker!=me)return;
    written+=800;
    String cause=dt==0?(!timed?clock:fit.state):engine.why;
    if(!on&&!cause.startsWith("等待连续")&&!cause.startsWith("累积"))blocked=cause;
    if(frame>=19){report.add(cause);ticks++;if(dt>0)ready++;if(on)emitted++;}
    if(frame%5==4){
     String title=on?"正在输出反相声":"静默 · "+cause;
     String detail=info+"\n"+(dt>0?String.format("%s · %.2f ms",fit.state,dt*1000):timed?fit.state:clock)+"\n"+(report.n==0?"等待首轮采样":report.summary())+"\n最近静默原因 · "+blocked+"\n累计跟踪 "+locked+"/"+scanned+" 帧 · 时序就绪 "+ready+"/"+ticks+" 帧\n反相输出 "+emitted+" 帧 · 输出音量 "+am.getStreamVolume(voice?0:3)+"/"+am.getStreamMaxVolume(voice?0:3);
     ui.post(()->{if(worker==me){state=title;details=detail;}});
    }
   }
  }catch(RuntimeException ignored){}
  finally{
   if(out!=null){try{out.pause();out.flush();}catch(RuntimeException ignored){}out.release();}
   if(second!=null)second.release();
   if(mic!=null)mic.release();
   try{headset.close();}catch(RuntimeException ignored){}
   boolean trySingle=testing&&!single&&voice,tryMedia=testing&&!trySingle;
   String message=error;
   ui.post(()->{if(worker==me){worker=null;id=-1;if(trySingle)single=true;if(tryMedia)fallback=true;state=message;details="已停止输出，请检查连接";notice(state);if(retries++<2)ui.postDelayed(this::sync,1500);}});
  }
 }

}

final class Route {
 static int rank(int t){return t==26||t==8?2:t==3||t==4||t==22?1:0;}
}


