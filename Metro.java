package cn.quietspace.tone;
import java.util.Arrays;
final class Metro {
 static final double W=2*Math.PI;
 static final int N=2048;
 final double[] x=new double[N],y=new double[N],ring=new double[N],win=new double[N],power=new double[N];
 final double[][] history=new double[20][N],freq=new double[20][N];
 final double[] gain=new double[N],last=new double[N];
 final int[] age=new int[N];
 final double[] mix=new double[800];
 final Tracker[] trackers=new Tracker[257];
 Metro reference;
 boolean agrees(int k){
  if(frames<21)return false;
  for(int i=Math.max(31,k-1);i<=Math.min(256,k+1);i++)
   if(power[i]>power[i-1]&&power[i]>=power[i+1]&&power[i]>N*N*.01)return true;
  return false;
 }
 int frames,active,candidates;
 String why="正在分析",info="";
 Metro(){for(int k=31;k<=256;k++)trackers[k]=new Tracker();for(int i=0;i<N;i++)win[i]=.5-.5*Math.cos(W*i/N);}
 void reset(){for(int k=31;k<=256;k++)trackers[k].clear();frames=0;Arrays.fill(age,0);Arrays.fill(gain,0);}
 double wrap(double v){return Math.IEEEremainder(v,W);}
 void fft(){
  for(int i=0,j=0;i<N;i++){
   if(i<j){double a=x[i];x[i]=x[j];x[j]=a;}
   int b=N/2;while(b>0&&(j&b)!=0){j^=b;b>>=1;}j|=b;
  }
  for(int m=2;m<=N;m*=2){
   double c=Math.cos(W/m),s=-Math.sin(W/m);
   for(int i=0;i<N;i+=m){
    double u=1,v=0;
    for(int j=i;j<i+m/2;j++){
     int k=j+m/2;double a=x[k]*u-y[k]*v,b=x[k]*v+y[k]*u;
     x[k]=x[j]-a;y[k]=y[j]-b;x[j]+=a;y[j]+=b;
     double h=u*c-v*s;v=v*c+u*s;u=h;
    }
   }
  }
 }
 // Compare an earlier estimate to a fresh 200 ms observation centered
 // 100 ms before the current input end. No future samples are used.
 boolean verifies(int k,int old,int hops,double amp){
  double f=freq[old][k],w=W*f/2000;
  double re=0,im=0,total=0;
  for(int j=-200;j<200;j++){
   double a=ring[N-200+j],v=a*(1+Math.cos(Math.PI*j/200));
   re+=v*Math.cos(w*j);im-=v*Math.sin(w*j);total+=a*a;
  }
  double measured=Math.hypot(re,im)/200;
  if(measured<amp*.55||measured>amp*1.7||measured*measured*400<total*.06)return false;
  return Math.abs(wrap(Math.atan2(im,re)-history[old][k]-W*f*(.412+.05*hops)))<.42;
 }
 boolean fill(short[] in,short[] out,double dt){
  Arrays.fill(out,(short)0);Arrays.fill(mix,0);active=candidates=0;
  double energy=0;
  System.arraycopy(ring,100,ring,0,N-100);
  for(int i=0;i<800;i+=8){
   double sum=0;
   for(int j=i;j<i+8;j++){sum+=in[j];energy+=(double)in[j]*in[j];}
   ring[N-100+i/8]=sum/8;
  }
  double rms=Math.sqrt(energy/800);
  if(rms<.5||rms>7000||dt<.045||dt>.6){reset();why="等待有效输入与时序";info=why;return false;}
  if(++frames<21){why="采集频谱";info=why;return false;}
  for(int i=0;i<N;i++){x[i]=ring[i]*win[i];y[i]=0;}
  fft();
  for(int i=0;i<270;i++)power[i]=x[i]*x[i]+y[i]*y[i];
  int row=frames%20,hops=(int)Math.round(dt/.05),prev=(frames+19)%20,old=(frames+20-hops)%20;
  double strongest=0,peak=0;
  for(int k=31;k<=256;k++){
   double bin=k*2000.0/N,ph=Math.atan2(y[k],x[k])+Math.PI*k;
   history[row][k]=ph;
   double f=bin+wrap(ph-history[prev][k]-W*bin*.05)/(W*.05);
   freq[row][k]=f;
   if(power[k]>strongest){strongest=power[k];peak=bin;}
   double amp=4*Math.sqrt(power[k])/N;
   if(power[k]<=power[k-1]||power[k]<power[k+1]||amp<Math.max(.4,rms*.015)||f<30||f>250||Math.abs(f-bin)>.75){
    age[k]=0;gain[k]=0;trackers[k].clear();continue;
   }
   candidates++;
   if(reference!=null&&!reference.agrees(k)){age[k]=0;gain[k]=0;trackers[k].clear();continue;}
   f=trackers[k].add(f,amp/rms);
   freq[row][k]=f;
   // Compare a forecast made one horizon ago with the current measured phase.
   if(frames<22+hops||Math.abs(wrap(ph-history[old][k]-W*freq[old][k]*hops*.05))>.45||
      Math.abs(f-freq[old][k])>.12||Math.abs(f-freq[prev][k])>.07){
    age[k]=0;gain[k]=0;trackers[k].clear();continue;
   }
   if(!verifies(k,old,hops,amp)){age[k]=0;gain[k]=0;continue;}
   double angle=ph+W*f*(.512+dt-.05-3.5/16000)+Math.PI;
   double diff=wrap(angle-last[k]);last[k]=angle+W*f*.05;
   if(age[k]>0&&Math.abs(diff)>.55)age[k]=0;
   if(++age[k]<8||active>=4){gain[k]=0;continue;}
   active++;
   double target=Math.min(24,amp*.46);
   for(int i=0;i<800;i++){
    gain[k]+=.001*(target-gain[k]);
    mix[i]+=gain[k]*Math.cos(angle-diff+(W*f/16000+diff/800)*i);
   }
  }
  double peakMix=0;
  for(double v:mix)peakMix=Math.max(peakMix,Math.abs(v));
  double scale=48/Math.max(48,peakMix);
  boolean on=false;
  for(int i=0;i<800;i++){out[i]=(short)Math.round(mix[i]*scale);if(out[i]!=0)on=true;}
  why=on?"已写入反相声":active>0?"低于输出精度":"未通过低频预测验证";
  if(frames%5==0)info=String.format("最强频带 %.1f Hz · 候选 %d · 跟踪 %d",peak,candidates,active);
  return on;
 }
}



