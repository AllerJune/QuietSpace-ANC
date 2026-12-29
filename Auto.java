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
  label("静界     /     QUIET SPACE      04",15,mint,0);
  label("环境声音",31,-1,24);
  amount=label("等待连接",15,muted,8);
  status=label("请连接耳机",24,mint,36);
  level=label("连接后自动开始",16,-1,16);
  level.setMinHeight(dp(98));level.setPadding(dp(16),dp(14),dp(16),dp(14));fill(level,0xff182e3b);
  play=label("暂停检测",17,dark,24);fill(play,mint);play.setGravity(17);play.setMinHeight(dp(56));
  play.setOnClickListener(v->{paused=worker!=null;asked=false;sync();});
  label("只检测，不播放声音。麦克风仅在本页开启，离开页面或断开设备即停止。声音仅在本机分析，不保存录音。",14,muted,18);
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
  if(paused){status.setText("已暂停");level.setText("麦克风已关闭");play.setText("恢复检测");return;}
  if(!granted){
   status.setText("需要麦克风权限");level.setText("请允许录音。若未弹出授权框，请在系统设置中开启麦克风权限。");play.setText("允许麦克风");
   if(!asked){asked=true;requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);}return;
  }
  current=d.getId();status.setText("正在听取环境声…");level.setText("正在连接麦克风");play.setText("暂停检测");
  worker=new Thread(this::listen);worker.start();
 }
 void listen(){
  Thread me=Thread.currentThread();AudioRecord m=null;
  try{
   m=Main.openMic(am);m.startRecording();
   short[] a=new short[16000];Monitor model=new Monitor();
   while(worker==me){
    int off=0;
    while(off<a.length&&worker==me){
     int n=m.read(a,off,Math.min(1600,a.length-off));if(n<=0)return;off+=n;
    }
    if(worker!=me)return;
    Tone t=new Tone();boolean hit=t.find(a);
    String title=model.update(hit,t.f,t.rms);
    AudioDeviceInfo input=m.getRoutedDevice();
    String detail=(input==null?"麦克风":input.getType()==15?"手机麦克风":input.getProductName())+"  ·  "+t.info.replace("锁定","频率");
    runOnUiThread(()->{if(worker==me){status.setText(title);level.setText(detail);}});
   }
  }catch(RuntimeException ignored){}
  finally{
   if(m!=null)m.release();
   runOnUiThread(()->{if(worker==me){halt();status.setText("麦克风不可用");level.setText("请检查录音权限或其他应用占用");play.setText("重新连接");}});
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
