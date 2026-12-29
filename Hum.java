package cn.quietspace.tone;
class Hum {
 public static void main(String[] args){
  for(double f:new double[]{20,32.4,49.6,245,320}){
   short[] a=Test.wave(0,16000,f);
   for(int i=0;i<8000;i++)a[i]+=1400*Math.cos(Tone.tau*133*i/16000);
   Tone t=new Tone();
   if(!t.find(a)||Math.abs(t.f-f)>.1)throw new AssertionError(t.info);
   System.out.println(t.info);
  }
 }
}
