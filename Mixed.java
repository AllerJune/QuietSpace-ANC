package cn.quietspace.tone;
class Mixed {
 static short[] signal(int offset,int n,int amp){
  java.util.Random r=new java.util.Random(13+offset);short[] a=new short[n];
  for(int i=0;i<n;i++)a[i]=(short)(amp*Math.cos(2*Math.PI*97.35*(i+offset)/16000)+750*r.nextGaussian());
  return a;
 }
 public static void main(String[] args){
  Tone t=new Tone();
  System.out.println("mixed detected="+t.find(signal(0,16000,220))+" Hz="+t.f);
  if(!t.find(signal(0,16000,220))||Math.abs(t.f-97.35)>.1)throw new AssertionError();
  for(int j=0;j<25;j++)if(!t.render(signal(16000+j*3200,3200,220),0,0))throw new AssertionError("tracking "+j);
  for(int k=0;k<30;k++)if(new Tone().find(signal(k,16000,0)))throw new AssertionError("noise");
  if(new Tone().find(new short[16000]))throw new AssertionError("silence");
  System.out.println("tracking, noise and silence OK");
 }
}

