package cn.quietspace.tone;
class AutoTest {
 public static void main(String[] args){
  for(int t:new int[]{3,4,8,11,12,22,26})if(!Monitor.supports(t))throw new AssertionError();
  if(Monitor.supports(2)||Monitor.supports(1))throw new AssertionError();
  Monitor m=new Monitor();
  if(m.update(true,50,10).startsWith("持续")||!m.update(true,50.2,10).startsWith("持续")||m.update(true,70,10).startsWith("持续")||m.update(false,0,0).startsWith("持续")||m.update(true,70,10).startsWith("持续"))throw new AssertionError();
  System.out.println("Monitor OK");
 }
}
