package cn.quietspace.tone;
class LoopTest {
 static Loop simulate(int lag,double gain,int fault){
  Loop c=new Loop();short[] stream=new short[401*800],in=new short[800],out=new short[800];
  java.util.Random r=new java.util.Random(14);
  for(int j=0;j<400&&!c.done;j++){
   c.render(out);
   for(int i=0;i<800;i++){
    int n=j*800+i;stream[n]=out[i];
    int d=lag+(fault==2&&j>=160?67:0);
    double noise=(fault==1&&j>100?35:60)*Math.cos(2*Math.PI*120*n/16000+.8);
    in[i]=(short)Math.round(noise+16*r.nextGaussian()+(n>=d?gain*stream[n-d]:0));
   }
   c.accept(in);
  }
  System.out.println(lag+" "+gain+" "+c.result);
  return c;
 }
 public static void main(String[] args){
  for(int d:new int[]{987,4000,8881,9039})if(!simulate(d,1,0).pass)throw new AssertionError();
  if(simulate(8881,0,0).pass||simulate(8881,1,1).pass||simulate(8881,1,2).pass||simulate(8881,.3,0).pass)throw new AssertionError();
  Loop c=new Loop();for(int j=0;j<40;j++)c.accept(new short[800]);if(!c.done||c.pass)throw new AssertionError();
 }
}
