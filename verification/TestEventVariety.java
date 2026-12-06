package com.example.myconvenience;
import java.util.*;
public class TestEventVariety {
 static void require(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 public static void main(String[] args){
  GameData g=new GameData();g.day=25;g.rep=22;g.money=5000000;g.debt=0;g.expansionStage=2;
  Random r=new Random(42);Map<Integer,Integer> counts=new HashMap<>();
  for(int i=0;i<40;i++){g.day=25+i*2;int id=EventSystem.pick(g,r);require(id>0,"no event");require(!EventSystem.recentEvents(g).contains(id),"recent "+id);require(g.last[id]==0||g.day-g.last[id]>=15,"cooldown");g.last[id]=g.day;counts.merge(id,1,Integer::sum);}
  System.out.println("40 events: "+counts.size()+" unique, certification "+counts.getOrDefault(58,0));
  require(counts.size()>25,"diversity");require(counts.getOrDefault(58,0)<14,"certification");
  g.day=100;g.rep=100;g.money=20000000;g.last[8]=70;g.last[58]=80;g.last[10]=81;g.last[11]=82;g.last[12]=83;g.last[16]=84;g.last[20]=85;
  boolean found=false;for(int i=0;i<10000;i++)if(EventSystem.pick(g,r)==8){found=true;break;}require(found,"contract retry");
  g.products[10].unlocked=true;for(int i=0;i<2000;i++)require(EventSystem.pick(g,r)!=8,"completed contract");
  GameData h=new GameData();h.day=25;h.rep=22;h.money=5000000;h.debt=0;h.expansionStage=2;h.eventTick=1;h.target=1000;
  GameSystem sys=new GameSystem(h);sys.tick();require(h.pending==58&&h.tick==0,"event pause");EventSystem.apply(sys,EventData.options(h,58).get(2),2);sys.tick();require(h.tick==1&&h.pending==0&&h.visitors>0&&h.eventCount==1,"resumed sales");
  h.log("뽑기 · 테스트");require(ManagementBox.history(h).size()==1,"draw history");
  System.out.println("PASS contract retry, completed exclusion, interrupted interval, draw history.");
 }
}
