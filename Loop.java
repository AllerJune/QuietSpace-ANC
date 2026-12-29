package cn.quietspace.tone;
import java.util.Locale;

// 120 Hz makes exactly six cycles in 800 frames. The same phase reference
// is used across every capture block and every playback block.
final class Loop {
 static final int N=800, BLOCKS=40, PILOT=24;
 static final double[] cos=new double[N],sin=new double[N];
 static {for(int i=0;i<N;i++){cos[i]=Math.cos(12*Math.PI*i/N);sin[i]=Math.sin(12*Math.PI*i/N);}}
 static class Z {
  final double x,y;
  Z(double x,double y){this.x=x;this.y=y;}
  double abs(){return Math.hypot(x,y);}
  Z sub(Z b){return new Z(x-b.x,y-b.y);}
  Z mul(double a){return new Z(a*x,a*y);}
  Z div(Z b){double d=b.x*b.x+b.y*b.y;return new Z((x*b.x+y*b.y)/d,(y*b.x-x*b.y)/d);}
 }
 static final Z ZERO=new Z(0,0);
 final Z[] m=new Z[10]; final double[] power=new double[10];
 int block,phase;double x,y,p,oldX,oldY; Z response,drive=ZERO;
 boolean done,pass;
 String result="";
 String progress(){return phase<4?"校准 "+(phase+1)+" / 4":"第 "+((phase-4)/2+1)+" 轮 · "+(phase%2==0?"开启":"关闭");}
 void stop(String s){done=true;result=s;drive=ZERO;}
 void render(short[] out){
  for(int i=0;i<N;i++){
   double a=Math.min(1,i/320.);
   out[i]=(short)Math.round((oldX+a*(drive.x-oldX))*cos[i]-(oldY+a*(drive.y-oldY))*sin[i]);
  }
  oldX=drive.x;oldY=drive.y;
 }
 static double db(double a,double b){return 10*Math.log10(a/Math.max(1e-9,b));}
 void accept(short[] in){
  if(done)return;
  double u=0,v=0,q=0;
  for(int i=0;i<N;i++){
   double a=in[i];u+=a*cos[i];v-=a*sin[i];q+=a*a;
   if(Math.abs(a)>31500){stop("输入削波，请降低声源音量");return;}
  }
  q/=N;u*=2./N;v*=2./N;
  if(phase>0&&q>power[0]*6){stop("测点电平突升，已停止");return;}
  if(block>=24){x+=u;y+=v;p+=q;}
  if(++block<BLOCKS)return;
  Z z=m[phase]=new Z(x/16,y/16);
  power[phase]=p/16;block=0;x=y=p=0;
  if(phase==0){
   if(z.abs()<6||z.abs()*z.abs()<power[0]){stop("未检测到稳定的 120 Hz 测试音");return;}
   drive=new Z(PILOT,0);
  }else if(phase==1)drive=new Z(-PILOT,0);
  else if(phase==2){
   response=m[1].sub(z).mul(.5/PILOT);
   if(response.abs()*PILOT<m[0].abs()*.08){stop("耳机响应不足，无法校准");return;}
   if(m[1].sub(z.mul(-1)).mul(.5).sub(m[0]).abs()>.15*m[0].abs()){stop("校准期间声源或增益变化");return;}
   drive=ZERO;
  }else if(phase%2==1){
   if(z.sub(m[0]).abs()>.18*m[0].abs()||Math.abs(db(power[0],power[phase]))>1){stop("关闭时基线漂移，结果无效");return;}
   if(phase==9){finish();return;}
   Z target=z.div(response).mul(-.65);
   drive=target.mul(Math.min(1,48/target.abs()));
  }else{
   drive=ZERO;
   if(power[phase]>1.26*power[phase-1]){stop("开启后测点变响，已停止");return;}
  }
  phase++;
 }
 void finish(){
  StringBuilder s=new StringBuilder();pass=true;
  for(int j=4;j<=8;j+=2){
   double off=Math.min(power[j-1],power[j+1]);
   double wide=db(off,power[j]);
   double tone=2*db(Math.min(m[j-1].abs(),m[j+1].abs()),m[j].abs());
   if(wide<3||tone<3)pass=false;
   s.append(String.format(Locale.US,"第 %d 轮   %+.2f / %+.2f dB%n",j/2-1,tone,wide));
  }
  stop((pass?"三轮测点均降低至少 3 dB":"未稳定达到 3 dB")+"\n120 Hz / 总电平（正数为降低）\n"+s);
 }
}
