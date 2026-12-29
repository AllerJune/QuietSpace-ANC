package cn.quietspace.tone;
import java.nio.*;
import java.nio.file.*;
class MetroTest {
 static void run(short[] a,int lag){
  Metro m=new Metro();short[] b=new short[800],o=b.clone();int count=0;double raw=0,res=0;int frames=0;
  for(int i=0;i+lag+800<=a.length;i+=800){
   System.arraycopy(a,i,b,0,800);
   if(m.fill(b,o,lag/16000.0))count++;
   frames++;
   for(int j=0;j<800;j++){double v=a[i+lag+j];raw+=v*v;res+=(v+o[j])*(v+o[j]);}
  }
  System.out.printf("lag %d frames %d/%d change %+.8f dB%n",lag,count,frames,10*Math.log10(res/raw));
  if(m.fill(new short[800],o,lag/16000.))throw new AssertionError();
 }
 public static void main(String[] args)throws Exception{
  byte[] d=Files.readAllBytes(Paths.get(args[0]));short[] a=new short[d.length/2];
  ByteBuffer.wrap(d).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(a);
  for(int lag:new int[]{8881,4000,1600})run(a,lag);
  for(int i=0;i<a.length;i++)a[i]=(short)Math.round(100*Math.cos(2*Math.PI*50*i/16000)+80*Math.cos(2*Math.PI*120*i/16000));
  run(a,8881);
 }
}
