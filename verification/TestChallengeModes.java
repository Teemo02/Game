package com.example.myconvenience;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class TestChallengeModes {
 static void require(boolean ok,String text){if(!ok)throw new AssertionError(text);}
 public static void main(String[] args)throws Exception {
  for(long target:GameConfig.CHALLENGE_TARGETS){
   GameData g=new GameData();g.targetMoney=target;g.money=target-1;g.debt=0;GameSystem s=new GameSystem(g);s.check();require(!g.ended,"early");
   g.money=target;g.debt=1;s.check();require(!g.ended,"debt");g.debt=0;s.check();require(g.win&&g.ended,"goal "+target);
   require(Improvements.growth(g).contains(Improvements.num(target)),"label");
   Path save=Files.createTempFile("challenge",".sav");try{try(ObjectOutputStream o=new ObjectOutputStream(Files.newOutputStream(save))){o.writeObject(g);}GameData restored=SaveSecurity.read(save);restored.normalizeSave();require(restored.goalMoney()==target,"save");}finally{Files.delete(save);}
  }
  GameData g=new GameData();g.targetMoney=0;g.normalizeSave();require(g.goalMoney()==1000000000L,"legacy");
  g.unlimited=true;g.money=2000000000L;g.debt=0;new GameSystem(g).check();require(!g.ended,"unlimited");
  g.rep=200;require(Improvements.unit(g,g.products[0])==Math.round(g.products[0].buy*.97),"discount");
  g.expansionStage=2;g.day=100;g.rep=500;g.money=50000000L;for(int i=0;i<500;i++){int id=EventSystem.pick(g,new Random(i));require(id!=87&&id!=102,"expanded event");}
  for(int id=114;id<=116;id++){g.pending=id;long before=g.money;Event e=EventData.options(g,id).get(0);EventSystem.apply(new GameSystem(g),e,0);require(g.pending==0,"event");if(id==114)require(g.money==before-100000,"box");}
  require(EventData.NORMAL_COUNT==115,"count");
  System.out.println("PASS: challenge targets, debt, unlimited, save, expansion maximum, reputation and new events");
 }
}
