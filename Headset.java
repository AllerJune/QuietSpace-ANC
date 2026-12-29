package cn.quietspace.tone;
import android.media.*;
import android.os.*;
final class Headset {
 final AudioManager am;
 boolean mode,requested;
 Headset(AudioManager m){am=m;}
 static boolean voice(int t){return t==7||t==26;}
 AudioDeviceInfo start(AudioDeviceInfo media){
  if(am.getMode()!=AudioManager.MODE_NORMAL)return null;
  AudioDeviceInfo target=null;
  AudioDeviceInfo[] list=Build.VERSION.SDK_INT>=31?am.getAvailableCommunicationDevices().toArray(new AudioDeviceInfo[0]):am.getDevices(2);
  for(AudioDeviceInfo a:list)if(voice(a.getType())){
   if(target!=null)return null;
   target=a;
  }
  if(target==null||!target.getProductName().toString().equals(media.getProductName().toString()))return null;
  am.setMode(AudioManager.MODE_IN_COMMUNICATION);mode=true;
  if(Build.VERSION.SDK_INT>=31)requested=am.setCommunicationDevice(target);
  else if(am.isBluetoothScoAvailableOffCall()){am.startBluetoothSco();requested=true;}
  if(!requested)return null;
  for(int i=0;i<30;i++){
   if(Build.VERSION.SDK_INT>=31){
    AudioDeviceInfo a=am.getCommunicationDevice();
    if(a!=null&&a.getId()==target.getId())return target;
   }else if(am.isBluetoothScoOn())return target;
   SystemClock.sleep(100);
  }
  return null;
 }
 void close(){
  try{if(requested){if(Build.VERSION.SDK_INT>=31)am.clearCommunicationDevice();else am.stopBluetoothSco();}}
  finally{if(mode)am.setMode(AudioManager.MODE_NORMAL);mode=requested=false;}
 }
 AudioRecord open(){
  for(AudioDeviceInfo input:am.getDevices(1))if(voice(input.getType())){
   AudioRecord a=new AudioRecord(7,16000,16,2,64000);
   if(a.getState()==1&&a.setPreferredDevice(input))return a;
   a.release();
  }
  return null;
 }
}
