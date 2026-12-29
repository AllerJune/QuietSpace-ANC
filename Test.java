package cn.quietspace.tone;
class Test {
 static short[] wave(int from,int n,double f){
  short[] a=new short[n];for(int i=0;i<n;i++)a[i]=(short)Math.round(400*Math.cos(.2+Tone.tau*f*(from+i)/16000));return a;
 }
 public static void main(String[] args){
  for(double f:new double[]{50,83.35,120,200}){
   Tone t=new Tone();
   if(!t.find(wave(0,16000,f))||Math.abs(t.f-f)>.03)throw new AssertionError();
   for(int j=0;j<5;j++){
    short[] b=wave(j*3200,3200,f),next=wave((j+1)*3200,3200,f);
    if(!t.render(b,0,100))throw new AssertionError();
    if(j>0)for(int i=0;i<b.length;i++)if(Math.abs(b[i]+next[i])>3)throw new AssertionError();
   }
   if(t.render(new short[3200],0,100))throw new AssertionError();
   System.out.println(f+" Hz OK");
  }
 }
}
