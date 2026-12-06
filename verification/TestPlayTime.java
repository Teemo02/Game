package com.example.myconvenience;
import java.util.*;
public class TestPlayTime {
 public static void main(String[] args){
 for(long goal:GameConfig.CHALLENGE_TARGETS){
  GameData g=new GameData();g.targetMoney=goal;GameSystem s=new GameSystem(g);s.random.setSeed(2026);s.startDay();
  while(!g.ended&&g.day<=800){
   if(g.pending!=0){ArrayList<Event> choices=EventData.options(g,g.pending,s.random);int best=-1;double score=-Double.MAX_VALUE;
    for(int i=0;i<choices.size();i++){Event e=choices.get(i);if(!Debt.allowed(g,e))continue;double val=e.cash+e.rep*150000.0+(e.product>=0?1800000:0)+(e.type.equals("expand")?2000000:0)-Math.max(0,e.newDebt)*2;if(e.type.equals("lottery")||e.type.equals("mysteryBox"))val-=2000000;if(val>score){score=val;best=i;}}
    if(best<0)throw new AssertionError("no legal choice");EventSystem.apply(s,choices.get(best),best);continue;}
   if(g.tick==0){g.messages.clear();long amount=Math.min(g.debt,Math.max(0,g.money-Math.max(12000000,g.cost()*12)));if(amount>0)Debt.pay(g,amount);
    for(Product p:g.products)if(p.unlocked){p.price=p.base*125/100;long need=Math.max(0,(long)Math.ceil(Improvements.forecast(g,p,true))-p.stock);long unit=Improvements.unit(g,p),n=Math.min(need,Math.max(0,g.money-g.cost()*2)/unit);if(g.factor("blocked")!=0&&g.productFactor("blocked",p)!=0){p.acquire(n,unit);g.money-=n*unit;g.purchases+=n*unit;g.totalPurchases+=n*unit;}}}
   s.tick();
  }
  System.out.printf("goal=%d day=%d win=%s cash=%d debt=%d rep=%d stage=%d 16x active minutes=%.1f%n",goal,g.day,g.win,g.money,g.debt,g.rep,g.expansionStage,((g.day-1)*GameConfig.DAY_SECONDS+g.tick*.5)/960.0);
 }
 }
}
