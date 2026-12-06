package com.example.myconvenience;
public class TestFeedbackUI{
 public static void main(String[] args){
  GameData g=new GameData();g.money=10000000;ManagementBox.draw(g,0);ManagementBox.draw(g,11);
  String s=Improvements.summary(g);
  if(!s.contains("[버프] 뽑기 · 대박 홍보권")||!s.contains("[디버프] 뽑기 · 장비 고장"))throw new AssertionError(s);
  if(GuideCatalog.LISTS.length!=9||GuideCatalog.PAGES.length!=5)throw new AssertionError();
  for(int i=0;i<2;i++)if(ReputationGuide.panel(i).getComponentCount()!=4)throw new AssertionError();
  System.out.println("PASS draw labels, tutorial page lists");
 }
}
