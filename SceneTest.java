package cn.quietspace.tone;
class SceneTest {
 static short[] scene(int j,int seed,boolean tones){
  short[] b=new short[16000];java.util.Random r=new java.util.Random(seed*100+j);
  for(int i=0;i<b.length;i++){
   double s=j+i/16000.;
   b[i]=(short)Math.round(430*r.nextGaussian()+(tones?32*Math.cos(215.8*Tone.tau*s)+17*Math.cos(220.9*Tone.tau*s):0));
  }return b;
 }
 public static void main(String[] args){
  for(boolean signal:new boolean[]{true,false}){
   int locks=0,frames=0;
   for(int k=0;k<20;k++){
    Tone t=new Tone();t.findAuto(scene(0,k,signal));
    if(!t.findAuto(scene(1,k,signal)))continue;
    locks++;
    Predictor p=new Predictor();p.buried=t.buried;
    short[] a=scene(2,k,signal);
    for(int i=0;i<20;i++)if(p.fill(java.util.Arrays.copyOfRange(a,i*800,i*800+800),new short[800],t.f,.56495))frames++;
   }
   System.out.println("tones="+signal+" locks="+locks+" output="+frames);
   if(!signal&&frames>0)throw new AssertionError();
  }
 }
}

