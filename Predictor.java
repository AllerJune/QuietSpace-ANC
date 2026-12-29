package cn.quietspace.tone;

// Times are in the monotonic clock domain. One mono PCM frame = 62500 ns.
final class Predictor {
 static final int N=800;
 static double seconds(long captureNs,long capturePos,long first,long playNs,long playPos,long written){
  return ((playNs-captureNs)+62500.0*((written-playPos)-(first-capturePos)))*1e-9;
 }
 final Tone t=new Tone();
 double prev,delay,last,gain,initial;
 int consecutive;
 boolean emitting;
 void reset(){consecutive=0;gain=0;emitting=false;}
 boolean fill(short[] input,short[] output,double hz,double dt){
  java.util.Arrays.fill(output,(short)0);
  emitting=false;
  if(!(hz>=30&&hz<=250&&dt>=.045&&dt<=.6)){reset();return false;}
  double fraction=t.measure(input,hz),amp=t.rms*Math.sqrt(2*fraction);
  if(fraction<.015||amp<2||t.rms>7000){reset();return false;}
  double step=Tone.tau*hz/16000;
  if(consecutive>0&&(Math.abs(t.wrap(t.angle-prev-step*N))>.30||
    Math.abs(dt-delay)*hz>.06||amp>2.5*initial||amp<initial*.35)){reset();return false;}
  if(consecutive==0)initial=amp;
  prev=t.angle;delay=dt;
  double start=t.angle+Tone.tau*hz*dt+Math.PI;
  if(++consecutive<5){last=start+step*N;return false;}
  double error=t.wrap(start-last);
  if(Math.abs(error)>.55){reset();return false;}
  // Digital amplitude only. Do not chase acoustic feedback.
  double target=Math.min(48,Math.min(amp,initial)*.18);
  for(int i=0;i<N;i++){
   gain+=(target-gain)*.001;
   output[i]=(short)Math.round(gain*Math.cos(last+step*i+error*i/N));
   if(output[i]!=0)emitting=true;
  }
  last=start+step*N;
  return emitting;
 }
}
