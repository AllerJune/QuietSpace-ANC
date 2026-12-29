package cn.quietspace.tone;
class RouteTest {
 public static void main(String[] args){
  for(int x:new int[]{1,2,11,12,15,27})if(Route.rank(x)!=0)throw new AssertionError();
  for(int x:new int[]{8,26})for(int y:new int[]{3,4,22})if(Route.rank(x)<=Route.rank(y)||Route.rank(y)==0)throw new AssertionError();
  System.out.println("Route priority OK");
 }
}
