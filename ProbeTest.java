package cn.quietspace.tone;
class ProbeTest {
 public static void main(String[] args){
  short[] b=new short[800];
  for(int i=0;i<80;i++){
   Probe.block(i,b);int peak=0;for(short x:b)peak=Math.max(peak,Math.abs(x));
   if(peak>512||(peak>0)!=(i>=8&&i<12||i>=15&&i<19))throw new AssertionError();
  }
  System.out.println("Two bursts OK");
 }
}
