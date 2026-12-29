package cn.quietspace.tone;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
class RailTest {
 // Energy in 30..250 Hz using non-overlapping 0.5 s windows, Hann tapered.
 static double band(double[] a){
  double energy=0;double[] b=new double[8000];
  for(int start=0;start+b.length<=a.length;start+=b.length){
   for(int i=0;i<b.length;i++)b[i]=a[start+i]*(1-Math.cos(2*Math.PI*i/b.length));
   for(int f=30;f<=250;f+=2){
    double c=2*Math.cos(2*Math.PI*f/16000),x=0,y=0;
    for(double v:b){double z=c*x-y+v;y=x;x=z;}
    energy+=x*x+y*y-c*x*y;
   }
  }
  return energy;
 }
 static double run(String name,short[] a,int lag,int path){
  Metro m=new Metro();int size=(a.length-lag-Math.max(0,path))/800*800;
  double[] raw=new double[size],res=new double[size];
  double p=0,q=0;int count=0,peak=0;
  short[] in=new short[800],o=new short[800];
  for(int j=0;j<size;j+=800){
   System.arraycopy(a,j,in,0,800);
   if(m.fill(in,o,lag/16000.))count++;
   for(int i=0;i<800;i++){
    double x=a[j+i+lag+path],y=x+o[i];
    raw[j+i]=x;res[j+i]=y;p+=x*x;q+=y*y;
    peak=Math.max(peak,Math.abs((int)o[i]));
   }
  }
  if(peak>48)throw new AssertionError();
  double db=10*Math.log10(p/q);
  System.out.printf(Locale.US,"%s %.3fms offset=%d output=%d/%d peak=%d overall=%+.7f band=%+.7f%n",name,lag/16.,path,count,size/800,peak,db,10*Math.log10(band(raw)/band(res)));
  return db;
 }
 public static void main(String[] args)throws Exception{
  byte[] data=Files.readAllBytes(Paths.get(args[0]));short[] a=new short[data.length/2];
  ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(a);
  double total=0;double[] audio=new double[a.length];
  for(int n=0;n<a.length;n++){
   audio[n]=a[n];if(n<a.length/8000*8000){
    double w=1-Math.cos(2*Math.PI*(n%8000)/8000);total+=w*w*a[n]*a[n];
   }
  }
  double fraction=2*band(audio)/(8000*total);
  System.out.printf(Locale.US,"NYC 30..250 Hz %.4f%% ideal bin removal %.5f dB%n",100*fraction,-10*Math.log10(1-fraction));
  for(int d:new int[]{8881,4000,1600})run("NYC",a,d,0);
  for(int i=0;i<a.length;i++)a[i]=(short)Math.round(60*Math.cos(2*Math.PI*50*i/16000)+40*Math.cos(2*Math.PI*120*i/16000));
  run("periodic",a,8881,0);run("periodic",a,8881,80);
 }
}

