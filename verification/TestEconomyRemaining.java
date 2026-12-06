package com.example.myconvenience;
public class TestEconomyRemaining {
 public static void main(String[] a){
 for(int rep:new int[]{25,60,100,200,350,500}){
 GameData g=new GameData();g.rep=rep;g.day=61;long base=g.fixed(),cost=g.cost();
 double averageMargin=0,weight=0;
 for(Product p:g.products)if(p.unlocked){averageMargin+=(p.base*1.25-Improvements.unit(g,p))*p.weight;weight+=p.weight;}
 averageMargin/=weight;double projected=base*1.5*.86*averageMargin-cost;
 System.out.printf("rep=%d visitors=%d cost=%d discount=%.0f%% expected daily operating margin=%.0f%n",rep,base,cost,100*Improvements.repDiscount(g),projected);
 for(int stage=1;stage<=2;stage++){if(stage==2&&rep<60)break;
 long old=g.fixed(),oldCost=g.cost();g.effects.add(new GameData.Effect("fixed",stage==1?1.12:1.18,-1));long increment=g.fixed()-old;double gain=increment*1.5*.86*averageMargin-(g.cost()-oldCost);
 if(gain<=0)throw new AssertionError("expansion not positive");System.out.printf("  expansion %d incremental margin=%.0f payback days=%.1f%n",stage,gain,EventData.expansionCost(stage)/gain);
 }
 }
 }
}
