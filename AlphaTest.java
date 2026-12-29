package cn.quietspace.tone;
class AlphaTest {
 public static void main(String[] args){
  Tracker t=new Tracker();
  for(int j=0;j<100;j++)t.add(100+(j%2==0?.05:-.05),.5);
  if(Math.abs(t.value-100)>.02||t.add(120,1)!=120)throw new AssertionError();
  for(int f:new int[]{100,180}){
   Metro a=new Metro(),b=new Metro();a.reference=b;int count=0;
   short[] pcm=new short[800];
   for(int j=0;j<160;j++){
    b.fill(Test.wave(j*800,800,f),pcm,.1);
    if(a.fill(Test.wave(j*800,800,100),pcm,.555))count++;
   }
   System.out.println("reference "+f+" Hz: "+count+" frames");
   if((f==100)!=(count>0))throw new AssertionError();
  }
 }
}
