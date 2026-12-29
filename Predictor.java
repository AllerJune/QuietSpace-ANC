package cn.quietspace.tone;

// Times are in the monotonic clock domain. One mono PCM frame = 62500 ns.
final class Predictor {
 static final int N=800;
 static double seconds(long captureNs,long capturePos,long first,long playNs,long playPos,long written){
  return ((playNs-captureNs)+62500.0*((written-playPos)-(first-capturePos)))*1e-9;
 }
 final short[] history=new short[N*8];
 int blocks;
 boolean buried;
 final Tone t=new Tone();
 double prev,delay,last,gain,initial;
 int consecutive;
 boolean emitting;
 String why="";
 boolean reject(String msg){reset();why=msg;return false;}
 void reset(){blocks=0;consecutive=0;gain=0;emitting=false;}
 boolean fill(short[] input,short[] output,double hz,double dt){
  java.util.Arrays.fill(output,(short)0);
  emitting=false;
  if(!(hz>=30&&hz<=250))return reject("频率不在范围内");
  if(!(dt>=.045&&dt<=.6))return reject("预测跨度超出 45–600 ms");
  double fraction=t.measure(input,hz),amp=t.rms*Math.sqrt(2*fraction);
  boolean weak=t.rms<20;
  if(t.rms>7000)return reject("输入电平过高");
  if(weak||buried){
   if(t.rms<.5||amp<.08)return reject("低频信号消失");
   System.arraycopy(history,N,history,0,7*N);
   System.arraycopy(input,0,history,7*N,N);
   if(++blocks<8){why="累积弱信号";return false;}
   fraction=t.measure(history,hz);amp=t.rms*Math.sqrt(2*fraction);
   t.angle=t.wrap(t.angle+Tone.tau*hz*7*N/16000);
  }else blocks=0;
  if(fraction<(buried?.0009:weak?.0015:.015))return reject("目标频率占比不足");
  if(amp<(weak?.22:2))return reject("目标信号太弱");
  if(t.rms>7000)return reject("输入电平过高");
  double step=Tone.tau*hz/16000;
  if(consecutive>0){
   if(Math.abs(t.wrap(t.angle-prev-step*N))>.30)return reject("相位漂移");
   if(Math.abs(dt-delay)*hz>.06)return reject("录放时序抖动");
   if(amp>2.5*initial||amp<initial*.35)return reject("目标幅度波动");
  }
  if(consecutive==0)initial=amp;
  prev=t.angle;delay=dt;
  double start=t.angle+Tone.tau*hz*dt+Math.PI;
  if(++consecutive<5){last=start+step*N;why="等待连续 5 帧稳定";return false;}
  double error=t.wrap(start-last);
  if(Math.abs(error)>.55)return reject("预测相位跳变");
  // Digital amplitude only. Do not chase acoustic feedback.
  double target=Math.min(48,weak?Math.max(2,Math.min(amp,initial)):Math.min(amp,initial)*.18);
  for(int i=0;i<N;i++){
   gain+=(target-gain)*.001;
   output[i]=(short)Math.round(gain*Math.cos(last+step*i+error*i/N));
   if(output[i]!=0)emitting=true;
  }
  last=start+step*N;
  why=emitting?"已写入反相声":"输出幅度低于量化精度";
  return emitting;
 }
}

class Report {
 final String[] ring=new String[200];
 int n,pos;
 void add(String value){ring[pos]=value;pos=(pos+1)%200;n=Math.min(200,n+1);}
 String summary(){
  java.util.Map<String,Integer> counts=new java.util.LinkedHashMap<>();
  int on=0,max=0;String top="";
  for(int i=0;i<n;i++){
   String s=ring[i];
   if(s.equals("已写入反相声")){on++;continue;}
   if(s.equals("等待连续 5 帧稳定"))continue;
   int k=counts.getOrDefault(s,0)+1;counts.put(s,k);
   if(k>max){top=s;max=k;}
  }
  return String.format("近 %.1f 秒 · 非静音帧 %.1f%%",n*.05,on*100.0/n)+(max==0?"":"\n主要阻因 · "+top);
 }
}



