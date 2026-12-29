package cn.quietspace.tone;
import android.app.*;
import android.os.*;
import android.media.*;
import android.widget.*;
import android.view.*;
import android.graphics.drawable.*;
import java.util.Random;

public class Main extends Activity {
 AudioManager am;
 LinearLayout page;
 TextView status,level,amount,play;
 TextView[] options=new TextView[3];
 volatile int phase,strength;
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

 void slider(boolean angle){
  TextView t=label(angle?"相位补偿   0°":"输出   0 / 100",16,-1,19);
  SeekBar s=new SeekBar(this);s.setMax(angle?360:100);s.setMinHeight(dp(52));page.addView(s);
  s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar b,int p,boolean u){
    if(angle){phase=p;t.setText("相位补偿   "+p+"°");}
    else{strength=p;t.setText("输出   "+p+" / 100");}
   }
   public void onStartTrackingTouch(SeekBar b){}
   public void onStopTrackingTouch(SeekBar b){}
  });
  if(!angle)volume=s;
 }
 SeekBar volume;
 public void onCreate(Bundle b){
  super.onCreate(b);am=getSystemService(AudioManager.class);
  ScrollView sc=new ScrollView(this);sc.setBackgroundColor(dark);
  page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(24),dp(46),dp(24),dp(65));
  sc.addView(page);setContentView(sc);
  label("静界    /    ANC LAB     03",15,mint,8);
  label("单频抵消实验",30,-1,16);
  label("20 – 320 Hz    ·    每轮 15 秒",15,muted,6);
  status=label("先检测嗡鸣，无需耳机",18,mint,24);
  level=label("等待检测稳定嗡鸣",14,muted,5);
  TextView diag=label("静默检测嗡鸣  ·  8 秒",16,mint,12);
  fill(diag,0xff214c4d);diag.setGravity(17);diag.setMinHeight(dp(52));
  diag.setOnClickListener(x->{
   if(worker!=null){stop("已停止");return;}
   if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);return;}
   play.setText("停止");status.setText("静默检测中");level.setText("不会播放声音");
   worker=new Thread(this::inspect);worker.start();
  });
  slider(true);slider(false);
  play=label("检测并开始实验",17,dark,12);fill(play,mint);play.setGravity(17);play.setMinHeight(dp(56));
  play.setOnClickListener(x->{if(worker!=null)stop("已停止");else begin();});
  label("建议先在测试台验证。确认媒体输出为耳机并调低系统音量。锁定后从零缓慢增加输出，微调相位，随时归零对比。\n\n相位错误会让声音变响，请立即停止。手机无法测得耳内降噪量。蓝牙延迟变化可能导致失锁。",14,muted,20);
  am.registerAudioDeviceCallback(cb,null);
 }
 boolean ok(int t){return t==3||t==4||t==8||t==22||t==26||t==11||t==12;}
 AudioDeviceInfo device(){
  for(AudioDeviceInfo a:am.getDevices(2))if(ok(a.getType()))return a;
  return null;
 }
 AudioDeviceCallback cb=new AudioDeviceCallback(){
  public void onAudioDevicesAdded(AudioDeviceInfo[] a){if(worker==null&&device()!=null)status.setText("检测到 "+device().getProductName());}
  public void onAudioDevicesRemoved(AudioDeviceInfo[] a){for(AudioDeviceInfo d:a)if(ok(d.getType()))stop("设备已断开");}
 };
 public void onDestroy(){am.unregisterAudioDeviceCallback(cb);super.onDestroy();}
 public void onPause(){stop("已暂停");super.onPause();}
 public void onRequestPermissionsResult(int c,String[] p,int[] r){
  status.setText(r.length>0&&r[0]==0?"授权成功，请再次点击检测":"需要麦克风权限");
 }
 void stop(String s){
  worker=null;play.setText("检测并开始实验");status.setText(s);level.setText("麦克风已停用");volume.setProgress(0);
 }
 void begin(){
  AudioDeviceInfo d=device();
  if(d==null){status.setText("请连接耳机");return;}
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);return;}
  volume.setProgress(0);play.setText("停止");status.setText("正在检测…");level.setText("输出设备  "+d.getProductName());
  worker=new Thread(()->process(d));worker.start();
 }
 static AudioRecord openMic(AudioManager am){
  int[] sources="true".equals(am.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED))?new int[]{9,6,1}:new int[]{6,1};
  for(int src:sources){
   try{
    AudioRecord m=new AudioRecord(src,16000,16,2,Math.max(64000,AudioRecord.getMinBufferSize(16000,16,2)));
    if(m.getState()!=1){m.release();continue;}
    for(AudioDeviceInfo a:am.getDevices(1))if(a.getType()==15){m.setPreferredDevice(a);break;}
    return m;
   }catch(IllegalArgumentException ignored){}
  }
  throw new IllegalStateException();
 }
 void inspect(){
  Thread me=Thread.currentThread();AudioRecord m=null;
  String result="录音失败，请检查权限和麦克风占用";
  try{
   m=openMic(am);m.startRecording();short[] a=new short[16000];
   int hits=0;String report="",last="";
   for(int j=1;j<=8;j++){
    if(worker!=me||m.read(a,0,a.length)!=a.length)return;
    Tone t=new Tone();boolean ok=t.find(a);
    AudioDeviceInfo input=m.getRoutedDevice();
    String name=input==null?"未知输入":input.getType()==15?"内置麦克风":input.getProductName().toString();
    if(ok){hits++;last=String.format("最近锁定 %.2f Hz",t.f);}
    report=name+"  ·  "+t.info+"\n"+t.reason;
    String line=report;
    String caption="静默检测 "+j+"/8  ·  锁定 "+hits+" 次";
    runOnUiThread(()->{if(worker==me){status.setText(caption);level.setText(line);}});
   }
   result="8 次检测中锁定 "+hits+" 次  "+last+"\n末次结果\n"+report;
  }catch(RuntimeException ignored){}
  finally{
   if(m!=null)m.release();
   String s=result;runOnUiThread(()->{if(worker==me)stop(s);});
  }
 }
 void process(AudioDeviceInfo d){
  Thread me=Thread.currentThread();
  AudioRecord mic=null;AudioTrack out=null;
  String msg="音频设备不可用";
  try{
   mic=openMic(am);
   out=new AudioTrack(3,16000,4,2,Math.max(9600,AudioTrack.getMinBufferSize(16000,4,2)),1);
   if(!out.setPreferredDevice(d)){msg="无法选择此输出";return;}
   short[] scan=new short[16000],buf=new short[3200];
   mic.startRecording();
   Tone t=new Tone();
   if(mic.read(buf,0,buf.length)!=buf.length)return;
   for(int attempt=1;attempt<=3;attempt++){
    if(worker!=me||mic.read(scan,0,scan.length)!=scan.length||worker!=me)return;
    boolean locked=t.find(scan);
    String info=t.info;
    String title="检测 "+attempt+"/3  ·  "+t.reason;
    runOnUiThread(()->{if(worker==me){level.setText(info);status.setText(title);}});
    if(locked)break;
    if(attempt==3){msg=t.reason+"\n"+info;return;}
   }
   if(worker!=me)return;
   out.write(buf,0,buf.length);out.play();out.write(buf,0,buf.length);
   int drops=out.getUnderrunCount();
   for(int j=0;j<75&&worker==me;j++){
    if(mic.read(buf,0,buf.length)!=buf.length)return;
    AudioDeviceInfo route=out.getRoutedDevice();
    if(route==null||route.getId()!=d.getId()){msg="输出路径不匹配，已停止";return;}
    if(out.getUnderrunCount()!=drops){msg="播放中断，请重新检测";return;}
    if(!t.render(buf,phase,strength)){msg="信号不稳定，已停止";return;}
    if(worker!=me||out.write(buf,0,buf.length)!=buf.length)return;
    String line=(strength==0?"输出为零 · ":"")+String.format("跟踪 %.1f Hz   ·   剩余 %d 秒",t.f,15-j/5);
    runOnUiThread(()->{if(worker==me)status.setText(line);});
   }
   msg="本轮结束";
  }catch(RuntimeException e){msg="无法使用此音频路径";}
  finally{
   if(out!=null)out.release();if(mic!=null)mic.release();
   String s=msg;runOnUiThread(()->{if(worker==me)stop(s);});
  }
 }
}

class Tone {
 double f,angle,expected,last,gain;
 boolean first=true;
 static final double tau=2*Math.PI;
 double wrap(double x){return Math.atan2(Math.sin(x),Math.cos(x));}
 double measure(short[] a,double hz){
  double w=tau*hz/16000,c=Math.cos(w),s=Math.sin(w),x=1,y=0,re=0,im=0,p=0,xx=0,yy=0,xy=0;
  for(double v:a){
   xx+=x*x;yy+=y*y;xy+=x*y;re+=x*v;im-=y*v;p+=v*v;
   double z=c*x-s*y;y=s*x+c*y;x=z;
  }
  angle=Math.atan2(im*xx+re*xy,re*yy+im*xy);
  rms=Math.sqrt(p/a.length);return p==0?0:2*(re*re+im*im)/(a.length*p);
 }
 double rms;
 String info="",reason="";
 boolean automatic;
 short[] prior;
 boolean buried;
 boolean findAuto(short[] a){
  automatic=true;buried=false;
  boolean found=find(a);
  short[] old=prior;prior=a.clone();
  if(found||old==null||rms<20)return found;
  short[] pair=new short[32000];
  System.arraycopy(old,0,pair,0,16000);
  System.arraycopy(a,0,pair,16000,16000);
  double best=.00155,choice=0;
  for(double candidate:candidates){
   if(candidate==0)continue;
   for(int j=-6;j<=6;j++){
    double hz=candidate+j*.05;
    if(hz<30||hz>250)continue;
    double q=measure(pair,hz);
    if(q<=best)continue;
    double first=measure(old,hz),phase=angle;
    double second=measure(a,hz);
    if(Math.min(first,second)<.0008||Math.abs(wrap(angle-phase-tau*hz))>.37)continue;
    best=q;choice=hz;
   }
  }
  if(choice==0)return false;
  f=choice;buried=true;reason="双窗锁定";
  info+=String.format("\n两秒锁定 %.2f Hz · %.2f%%",f,best*100);
  return true;
 }
 final double[] candidates=new double[5];
 boolean find(short[] a){
  java.util.Arrays.fill(candidates,0);reason="";f=0;
  double[] power=new double[321];
  double sum=0;
  for(double x:a)sum+=x*x;
  rms=Math.sqrt(sum/a.length);
  info=String.format("输入 %.1f dBFS",20*Math.log10(Math.max(.0001,rms)/32768));
  if(rms<(automatic?.5:2)){reason="输入过弱或没有录到声音";return false;}
  boolean weak=automatic&&rms<20;
  for(int i=automatic?30:20;i<=(automatic?250:320);i++){
   double c=2*Math.cos(tau*i/16000),u=0,v=0;
   for(double x:a){double z=x+c*u-v;v=u;u=z;}
   power[i]=2*(u*u+v*v-c*u*v)/(a.length*sum);
  }
  reason="没有足够清晰的单频";
  String peaks="";
  for(int k=0;k<5;k++){
   int base=20;
   for(int i=21;i<=320;i++)if(power[i]>power[base])base=i;
   if(power[base]<.0006)break;
   for(int i=Math.max(20,base-4);i<=Math.min(320,base+4);i++)power[i]=0;
   double best=0;
   for(int i=-10;i<=10;i++){
    double h=base+i*.05;if(h<20||h>320||(automatic&&(h<30||h>250)))continue;
    double q=measure(a,h);if(q>best){best=q;f=h;}
   }
   candidates[k]=f;
   if(k<3)peaks+=String.format("  %.1f",f);
   if(best<(weak?.0025:.004)||Math.sqrt(best)*rms<(weak?.18:1.3))continue;
   double prev=0;boolean good=true;
   for(int j=0;j<5;j++){
    short[] frame=java.util.Arrays.copyOfRange(a,j*3200,(j+1)*3200);
    double q=measure(frame,f);
    if(q<(weak?.0008:.002)||rms*Math.sqrt(q)<(weak?.11:1)||(j>0&&Math.abs(wrap(angle-prev-tau*f*.2))>.60)){good=false;break;}
    prev=angle;
   }
   if(good){
    info+=String.format("\n锁定 %.2f Hz  ·  占比 %.2f%%",f,100*best);
    reason="已锁定";return true;
   }
   reason="有频峰，但强度或相位不稳定";
  }
  info+=peaks.isEmpty()?"\n无明显频峰":"\n候选 Hz"+peaks;
  return false;
 }
 boolean render(short[] a,int phase,int strength){
  double q=measure(a,f);if(q<.002||rms*Math.sqrt(q)<1)return false;
  double step=tau*f/16000;
  if(!first&&Math.abs(wrap(angle-expected))>.65)return false;
  expected=angle+step*a.length;
  double start=expected+Math.PI+Math.toRadians(phase);
  if(first)last=start;
  first=false;
  double err=wrap(start-last);
  for(int i=0;i<a.length;i++){
   gain=strength==0?0:gain+(strength*4-gain)*.002;
   a[i]=(short)Math.round(gain*Math.cos(last+step*i+err*i/a.length));
  }
  last=start+step*a.length;
  return true;
 }
}







