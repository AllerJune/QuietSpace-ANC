package cn.quietspace.tone;
// Scalar Kalman update for the instantaneous frequency of each FFT peak.
final class Tracker {
 double value,variance;
 boolean valid;
 void clear(){valid=false;}
 double add(double f,double confidence){
  if(!valid||Math.abs(value-f)>.35){value=f;variance=.01;valid=true;return f;}
  variance+=.0004;
  double noise=.0004+.0036*(1-Math.min(1,Math.max(0,confidence)));
  double k=variance/(variance+noise);
  value+=k*(f-value);variance*=1-k;return value;
 }
}
