package cn.quietspace.tone;
class WeakTest {
 public static void main(String[] args){
  java.util.Random r=new java.util.Random(17);
  for(int pass=0;pass<12;pass++){
   short[] a=new short[16000];
   for(int i=0;i<a.length;i++)a[i]=(short)Math.round(5.6*r.nextGaussian()+(pass==0?1.55*Math.cos(Tone.tau*38.1*i/16000):0));
   Tone t=new Tone();boolean hit=t.findAuto(a);
   if(pass>0){if(hit)throw new AssertionError("noise");continue;}
   System.out.println(t.info+" "+hit);
   if(!hit||Math.abs(t.f-38.1)>.1)throw new AssertionError();
   Predictor p=new Predictor();int n=0;
   for(int j=0;j<20;j++)if(p.fill(java.util.Arrays.copyOfRange(a,j*800,j*800+800),new short[800],t.f,.5275))n++;
   System.out.println("emitting="+n);
   if(n==0||p.fill(new short[800],new short[800],t.f,.5275))throw new AssertionError();
  }
 }
}
