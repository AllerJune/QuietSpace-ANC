package cn.quietspace.tone;
class BluetoothTest {
 public static void main(String[] args){
  for(double hz:new double[]{50,100,200}){
   ClockFit fit=new ClockFit();Predictor old=new Predictor(),next=new Predictor();
   int before=0,after=0;short[] pcm=new short[800];
   for(int i=0;i<200;i++){
    short[] x=Test.wave(i*800,800,hz);
    double raw=i%17==16?0:.25+(i%2==0?1:-1)*.04/hz;
    if(old.fill(x,pcm,hz,raw))before++;
    if(next.fill(x,pcm,hz,fit.update(raw,hz))){
     after++;short[] future=Test.wave(i*800+4000,800,hz);
     double dot=0,p=0,q=0;
     for(int k=0;k<800;k++){dot+=future[k]*pcm[k];p+=pcm[k]*pcm[k];q+=future[k]*future[k];}
     // The first emitted block ramps from zero.
     if(dot/Math.sqrt(p*q)>(after==1?-.88:-.98))throw new AssertionError();
    }
   }
   System.out.println(hz+"Hz raw="+before+" fitted="+after+"/200");
   if(before!=0||after<180||fit.update(.31,hz)!=0)throw new AssertionError();
   for(int j=0;j<10;j++)fit.update(.31,hz);
   fit.update(0,hz);fit.update(0,hz);
   if(fit.update(0,hz)!=0)throw new AssertionError();
   for(int i=0;i<100;i++)if(fit.update(0,hz)!=0)throw new AssertionError();
  }
 }
}


