package cn.quietspace.tone;
class SensitivityTest {
 static short[] signal(int seed,double noise,double peak){
  java.util.Random r=new java.util.Random(seed);
  short[] a=new short[16000];
  for(int i=0;i<a.length;i++)a[i]=(short)Math.round(noise*r.nextGaussian()+peak*Math.cos(Tone.tau*38.1*i/16000));
  return a;
 }
 public static void main(String[] args){
  for(double noise:new double[]{.8,5.6}){
   int locks=0,out=0,falseHits=0;
   for(int seed=0;seed<20;seed++){
    short[] a=signal(seed,noise,noise<1?.42:.58);
    Tone t=new Tone();
    if(t.findAuto(a)&&Math.abs(t.f-38.1)<.11){
     locks++;Predictor p=new Predictor();short[] b=new short[800];
     for(int i=0;i<20;i++)if(p.fill(java.util.Arrays.copyOfRange(a,i*800,i*800+800),b,t.f,.5275))out++;
     if(p.fill(new short[800],b,t.f,.5275))throw new AssertionError();
    }
    if(new Tone().findAuto(signal(seed,noise,0)))falseHits++;
   }
   System.out.println(noise+" locks="+locks+" frames="+out+" false="+falseHits);
   if(falseHits!=0)throw new AssertionError();
  }
 }
}
