package cn.quietspace.tone;
class ReportTest {
 public static void main(String[] args){
  Report r=new Report();
  for(int i=0;i<200;i++)r.add("录音时间戳缺失");
  for(int i=0;i<200;i++)r.add(i%2==0?"已写入反相声":"相位漂移");
  if(!r.summary().contains("相位漂移")||r.summary().contains("缺失")||r.n!=200)throw new AssertionError();
  Predictor p=new Predictor();short[] b=new short[800];
  p.fill(Test.wave(0,800,100),b,100,.1);
  p.fill(Test.wave(800,800,100),b,100,.103);
  if(!p.why.equals("录放时序抖动"))throw new AssertionError();
  System.out.println("Report OK");
 }
}
