package com.example.myconvenience;
import java.util.*;
public class TestPermanentRewards {
 public static void main(String[] args) {
  GameData g=new GameData(); g.money=1000000000L; g.rep=200;
  int rewards=0;
  for(int id=1;id<=100;id++) {
   ArrayList<Event> options=EventData.options(g,id,new Random(1));
   if(options.isEmpty())throw new AssertionError(id);
   for(Event e:options)if(e.product>=0)for(GameData.Effect f:e.extra)if(f.days<0){if(f.factor!=1.05&&f.factor!=1.10)throw new AssertionError(id);rewards++;}
  }
  if(rewards!=8)throw new AssertionError(rewards);
  for(Product p:g.products)p.unlocked=true;
  g.effects.add(new GameData.Effect("cost",1.2,3));
  g.normalizeSave();g.normalizeSave();
  if(g.effects.size()!=9)throw new AssertionError(g.effects.size());
  System.out.println("100 event option lists; 8 contract rewards; migration idempotent");
 }
}
