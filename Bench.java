package cn.quietspace.tone;
import android.app.*;
import android.os.*;
import android.media.*;
import android.widget.*;
public class Bench extends Activity {
 volatile Thread task;TextView text;Button button;AudioManager am;
 protected void onCreate(Bundle state){
  super.onCreate(state);am=getSystemService(AudioManager.class);
  ScrollView view=new ScrollView(this);view.setBackgroundColor(0xff0c1923);
  LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(48,100,48,64);view.addView(box);setContentView(view);
  TextView title=new TextView(this);title.setText("静界   /   固定测点实验");title.setTextColor(0xff90ead4);title.setTextSize(23);box.addView(title);
  TextView note=new TextView(this);note.setTextSize(16);note.setTextColor(0xffc1d8de);note.setText("\n仅限台架，切勿佩戴。关闭耳机 ANC 和通透，调低媒体音量。只连接一副耳机。\n\n另一部手机外放 120 Hz 测试音。将一只耳罩固定在本机内置麦克风处，保持位置与音量不变。\n\n约 20 秒自动完成校准和三轮开关对比。结果只代表这个麦克风测点，不能代表耳内效果。\n");box.addView(note);
  text=new TextView(this);text.setTextColor(0xff90ead4);text.setTextSize(17);text.setText("等待测试");box.addView(text);
  button=new Button(this);button.setText("已取下耳机 · 开始");box.addView(button);
  button.setOnClickListener(v->{if(task!=null){end("已停止");return;}
   if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);return;}
   AudioDeviceInfo device=null;
   for(AudioDeviceInfo d:am.getDevices(2))if(Monitor.supports(d.getType())){if(device!=null){text.setText("请只连接一个外接输出");return;}device=d;}
   if(device==null||am.getStreamVolume(3)==0){text.setText("请连接耳机并确认媒体音量不为零");return;}
   AudioDeviceInfo out=device;button.setText("立即停止");getWindow().addFlags(128);
   task=new Thread(()->run(out));task.start();
  });
 }
 void end(String msg){task=null;text.setText(msg);button.setText("已取下耳机 · 开始");getWindow().clearFlags(128);}
 protected void onPause(){super.onPause();end("已停止");}
 void run(AudioDeviceInfo device){
  Thread me=Thread.currentThread();Loop c=new Loop();AudioRecord mic=null;AudioTrack a=null;String error="录放失败，未得到结果";
  try{
   mic=Main.openMic(am);
   a=new AudioTrack(3,16000,4,2,Math.max(6400,AudioTrack.getMinBufferSize(16000,4,2)),1);
   if(!a.setPreferredDevice(device))return;
   int vol=am.getStreamVolume(3);short[] in=new short[800],out=new short[800];
   if(a.write(out,0,800)!=800)return;a.play();if(a.write(out,0,800)!=800)return;
   mic.startRecording();int drops=a.getUnderrunCount(),id=-1;
   while(task==me&&!c.done){
    if(mic.read(in,0,800)!=800||task!=me)return;
    AudioDeviceInfo r=a.getRoutedDevice(),s=mic.getRoutedDevice();
    if(r==null||r.getId()!=device.getId()||s==null||s.getType()!=15||(id!=-1&&s.getId()!=id)||am.getStreamVolume(3)!=vol){
     error="需要固定耳机输出、内置麦克风和恒定音量";return;}
    id=s.getId();
    if(c.phase==0)drops=a.getUnderrunCount();
    if(drops!=a.getUnderrunCount()){error="播放中断，校准失效";return;}
    if(c.block==0){String msg=device.getProductName()+"\n"+c.progress();runOnUiThread(()->{if(task==me)text.setText(msg);});}
    c.render(out);c.accept(in);
    if(c.done)break;
    if(task!=me||a.write(out,0,800)!=800)return;
   }
   error=c.result;
  }catch(RuntimeException ignored){}
  finally{
   if(a!=null){try{a.pause();a.flush();}catch(RuntimeException ignored){}a.release();}
   if(mic!=null)mic.release();String msg=error;runOnUiThread(()->{if(task==me)end(msg);});
  }
 }
}
