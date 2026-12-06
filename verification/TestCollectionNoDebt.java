package com.example.myconvenience;
import java.util.Random;
public class TestCollectionNoDebt {
 public static void main(String[] args){
  GameData g=new GameData(); g.day=150; g.debt=0; g.unpaidInterest=100000; g.overdueCount=3;
  if(Debt.collectionDue(g))throw new AssertionError("zero debt");
  for(int i=0;i<1000;i++)if(EventSystem.pick(g,new Random(i))==101)throw new AssertionError("unexpected collection");
  g.debt=100000; if(!Debt.collectionDue(g)||EventSystem.pick(g,new Random(0))!=101)throw new AssertionError("existing collection");
  g.money=1000000; if(!Debt.pay(g,100000)||Debt.collectionDue(g))throw new AssertionError("paid debt");
  System.out.println("PASS");
 }
}
