package com.example.myconvenience;
public class TestEventReadability {
 public static void main(String[] args)throws Exception{
  GameData g=new GameData();g.money=8000000;g.rep=22;
  int total=0;
  for(Event o:EventData.options(g,2,new java.util.Random(1))){
   var b=new Desktop.EventChoiceButton(o.label,EventData.details(g,o),Desktop.dot(19,false));
   b.fitFont(19); int h=b.fit(680);total+=h+3;
   String t=b.content.getText();if(t.contains("\n비용\n")||t.endsWith("\n비용"))throw new AssertionError(t);
   System.out.println(h+" "+t.replace("\n"," / "));
  }
  System.out.println("Choice height: "+total);
  if(total>510)throw new AssertionError("too tall");
 }
}
