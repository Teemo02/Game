package com.example.myconvenience;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
public class TestExpansion {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static void apply(GameData g,int id,int choice){g.pending=id;g.last[id]=g.day;Event e=EventData.options(g,id,new Random(1)).get(choice);check(Debt.allowed(g,e),"allowed "+id);EventSystem.apply(new GameSystem(g),e,choice);}
 public static void main(String[] args)throws Exception{
  GameData g=new GameData();g.day=20;g.rep=25;g.money=15000000L;g.debt=0;
  check(EventData.NORMAL_COUNT==115,"event count");
  check(EventSystem.expansionOffer(g)==87,"first");
  GameSystem s=new GameSystem(g);s.chance=0;s.startDay();check(g.eventTick>0,"offer scheduled");
  apply(g,87,1);check(g.expansionStage==0&&EventSystem.expansionOffer(g)==0,"decline delay");
  g.day+=7;check(EventSystem.expansionOffer(g)==87,"retry");
  long cash=g.money;apply(g,87,0);check(g.expansionStage==1&&g.money==cash-2000000&&Math.abs(g.factor("fixed")-1.12)<1e-8,"first upgrade");
  check(!Debt.allowed(g,EventData.options(g,87).get(0)),"repeat upgrade blocked");
  g.day=45;g.rep=60;check(EventSystem.expansionOffer(g)==102,"second offer");
  cash=g.money;apply(g,102,0);check(g.expansionStage==2&&g.money==cash-6000000&&Math.abs(g.factor("fixed")-1.12*1.18)<1e-8,"second upgrade");
  check(EventSystem.expansionOffer(g)==0,"max 2");
  ByteArrayOutputStream b=new ByteArrayOutputStream();new ObjectOutputStream(b).writeObject(g);GameData restored=(GameData)new ObjectInputStream(new ByteArrayInputStream(b.toByteArray())).readObject();restored.normalizeSave();check(restored.expansionStage==2&&restored.last.length==117,"save");
  restored.expansionVersion=0;restored.choice[87]=2;restored.last=new int[102];restored.choice=Arrays.copyOf(restored.choice,102);restored.normalizeSave();check(restored.expansionStage==1&&restored.last.length==117,"old save migration");
  for(int id=1;id<=EventData.MAX_ID;id++){check(!EventData.options(g,id).isEmpty(),"options "+id);check(PixelShop.image(EventArtwork.asset(id))!=null,"art "+id);}
  g.products[6].stock=59;check(!Debt.allowed(g,EventData.options(g,104).get(0)),"order shortage");g.products[6].stock=60;
  long sold=g.totalSold, revenue=g.totalRevenue;apply(g,104,0);check(g.products[6].stock==0&&g.totalSold==sold+60&&g.totalRevenue==revenue+60L*g.products[6].base,"order sale");
  apply(g,108,0);check(g.productFactor("demand",g.products[7])>1&&g.productFactor("demand",g.products[0])==1,"targeted demand");
  for(int i=0;i<3;i++){g.expansionStage=i;PixelShop shop=new PixelShop(g);shop.setSize(960,320);BufferedImage im=new BufferedImage(960,320,BufferedImage.TYPE_INT_RGB);var gfx=im.createGraphics();shop.paint(gfx);gfx.dispose();ImageIO.write(im,"png",new File("shop_stage"+i+".png"));}
  System.out.println("PASS: expansion schedule, costs, max, save migration, 115 events, inventory orders and rendering");
 }
}
