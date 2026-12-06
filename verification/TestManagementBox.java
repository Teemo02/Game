package com.example.myconvenience;
import java.util.*;
public class TestManagementBox {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args){
 int[] counts=new int[16];
 for(int roll=0;roll<16;roll++){
  int n=ManagementBox.outcome(roll);counts[n]++;
  GameData g=new GameData();g.money=1000000;g.rep=60;g.day=8;for(Product p:g.products)if(p.unlocked)p.stock=100;
  long stock=g.stock();String result=ManagementBox.draw(g,roll);
  check(result.startsWith(ManagementBox.NAMES[n]),"result");check(g.boxDay==8&&ManagementBox.remaining(g)==1,"cooldown");
  switch(n){case 6:check(g.rep==65,"rep");break;case 7:check(g.money==1350000&&g.eventIncome==500000,"cash");break;case 8:check(g.effects.isEmpty()&&g.money==850000,"none");break;case 13:check(g.rep==57,"rep loss");break;case 14:check(g.stock()==stock*9/10,"stock");break;case 15:check(g.money==650000&&g.eventExpense==350000,"repair");break;default:check(g.effects.size()==1&&g.effects.get(0).days==5&&g.effects.get(0).factor==ManagementBox.FACTORS[n],"effect");}
 }
 check(Arrays.stream(counts).allMatch(n->n==1)&&ManagementBox.PROBABILITY==6.25,"distribution");
 GameData g=new GameData();g.money=g.cost()+1000000;ManagementBox.draw(g,15);check(g.money>=0,"nonnegative");
 GameData week=new GameData();week.money=10000000;week.day=8;
 ManagementBox.draw(week,8);check(week.money==8500000&&ManagementBox.remaining(week)==1,"first");
 week.day=10;ManagementBox.draw(week,8);check(week.money==7225000&&ManagementBox.remaining(week)==0&&!ManagementBox.available(week),"second");
 week.day=14;check(ManagementBox.remaining(week)==0,"rolling restriction");
 week.day=15;check(ManagementBox.remaining(week)==1,"first expires");
 week.day=17;check(ManagementBox.remaining(week)==2,"second expires");
 System.out.println("PASS: 16 rolls, 16 outcomes, exact rates, cooldown, costs, inventory, reputation");
 }
}
