package cn.quietspace.tone;

// Difference of recording and playback timeline origins, in seconds.
// Accept only short gaps after a tight cluster of real timestamps.
final class ClockFit {
 private final double[] samples=new double[8];
 private int size,index,missing;
 private double estimate;
 String state="同步中";
 void clear(){size=index=missing=0;estimate=0;}
 double update(double raw,double hz){
  double band=Math.min(.0018,.095/Math.max(30,hz));
  if(!(raw>=.045&&raw<=.6)){
   if(raw==0&&size==8&&++missing<=2){state="短时沿用已同步时钟";return estimate;}
   clear();state=raw==0?"等待录放时间戳":"预测跨度异常";return 0;
  }
  missing=0;
  if(size>0&&Math.abs(raw-estimate)>band){
   clear();state="时序突变，重新同步";
  }
  samples[index]=raw;index=(index+1)%8;size=Math.min(size+1,8);
  double mean=0;
  for(int i=0;i<size;i++)mean+=samples[i];
  estimate=mean/size;
  if(size<8){state="同步中 "+size+"/8";return 0;}
  for(double v:samples)if(Math.abs(v-estimate)>band){clear();state="时序波动过大";return 0;}
  state="已同步";return estimate;
 }
}

