package com.example.myconvenience;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class TestRemaining {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
 GameData g=new GameData();Product p=g.products[0];p.stock=0;p.acquire(10,200);p.request(1,4);p.recordSale(1,2,1000);p.request(8,6);g.day=8;
 check(p.metric(8,7,0)==6&&p.metric(8,30,0)==10&&p.metric(8,30,3)==600,"history and cost");
 g.products[34].request(8,999);check(!ProductAnalytics.popular(g).contains(g.products[34].name),"locked");check(ProductAnalytics.popular(g).contains(p.name),"ranking");
 p.request(31,2);check(p.metric(31,30,0)==8&&p.metric(31,0,0)==12,"ring");
 g.money=1000000;GameSystem sys=new GameSystem(g);sys.random.setSeed(1);long cash=g.money;check(ManagementBox.available(g),"box available");ManagementBox.draw(sys);check(g.boxDay==8&&ManagementBox.remaining(g)==1,"box draw");g.day+=7;check(ManagementBox.available(g),"cooldown");
 Path file=Files.createTempFile("stats",".sav");try{try(ObjectOutputStream o=new ObjectOutputStream(Files.newOutputStream(file))){o.writeObject(g);}GameData restored=SaveSecurity.read(file);restored.normalizeSave();check(restored.products[0].metric(31,0,0)==12&&restored.boxDay==8,"persist");}finally{Files.delete(file);}
 for(int stage=0;stage<=2;stage++){g.expansionStage=stage;for(int[] wh:new int[][]{{320,110},{960,320},{1920,540}}){PixelShop shop=new PixelShop(g);shop.setSize(wh[0],wh[1]);var im=new java.awt.image.BufferedImage(wh[0],wh[1],1);var a=im.createGraphics();shop.paint(a);a.dispose();}}
 System.out.println("PASS: 7/30-day history, demand rank exclusion, gross profit, save, box cooldown, 9 render sizes");
 }
}
