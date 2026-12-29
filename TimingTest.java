package cn.quietspace.tone;
class TimingTest {
 static void check(boolean yes){if(!yes)throw new AssertionError();}
 public static void main(String[] args){
  int n=0;
  for(double hz:new double[]{30,49.7,83.35,150,250})for(int lag:new int[]{1600,2911,5265}){
   Predictor p=new Predictor();short[] b=new short[800];
   for(int j=0;j<20;j++){
    int first=j*800;
    double dt=Predictor.seconds(1000000000L+62500L*(first+800),first+800,first,1000000000L+62500L*(first+lag-1400),first+lag-1400,first+lag);
    boolean on=p.fill(Test.wave(first,800,hz),b,hz,dt);
    check(on==(j>=4));
    if(j>10){
     short[] future=Test.wave(first+lag,800,hz);
     double dot=0,a=0,c=0;
     for(int i=0;i<800;i++){dot+=b[i]*future[i];a+=b[i]*b[i];c+=future[i]*future[i];check(Math.abs(b[i])<=48);}
     check(dot/Math.sqrt(a*c)<-.995);n++;
    }
   }
   check(!p.fill(Test.wave(16000,800,hz),b,hz,lag/16000.0+.01));
   check(!p.fill(new short[800],b,hz,.15));
   check(!p.fill(Test.wave(0,800,hz),b,hz,0));
   for(short x:b)check(x==0);
  }
  System.out.println(n+" predicted frames OK");
 }
}

