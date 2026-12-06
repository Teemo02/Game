package com.example.myconvenience;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
import java.lang.reflect.*;
import java.util.*;
public class TestStockVisual {
 static BufferedImage frame(PixelShop s){BufferedImage im=new BufferedImage(960,320,BufferedImage.TYPE_INT_RGB);Graphics a=im.getGraphics();s.paint(a);a.dispose();return im;}
 static void save(PixelShop s,String n)throws Exception{ImageIO.write(frame(s),"png",new File("/mnt/data/"+n+".png"));}
 public static void main(String[] args)throws Exception{
  GameData g=new GameData();PixelShop s=new PixelShop(g);s.setSize(960,320);Field f=PixelShop.class.getDeclaredField("bins");f.setAccessible(true);
  for(int n=0;n<5;n++){long q=new long[]{0,1,10,25,50}[n];if(PixelShop.displayStock(q)!=n)throw new AssertionError();}
  for(Product p:g.products)if(p.unlocked)p.stock=50;
  save(s,"stock_full");if(((Collection<?>)f.get(s)).size()!=10)throw new AssertionError("base");
  for(Product p:g.products)if(p.unlocked)p.stock=0;
  save(s,"stock_empty");
  for(int i=10;i<20;i++){g.products[i].unlocked=true;g.products[i].stock=25;}
  for(int i=0;i<10;i++)g.products[i].stock=i*6;
  save(s,"stock_unlocked");if(((Collection<?>)f.get(s)).size()!=20)throw new AssertionError("unlock");
  for(Product p:g.products){p.unlocked=true;p.stock=50;}
  for(int e=0;e<3;e++){g.expansionStage=e;save(s,"stock_expansion_"+e);if(((Collection<?>)f.get(s)).size()!=35)throw new AssertionError("all "+e);}
  System.out.println("PASS: five stock levels, 10/20/35 product slots, all three expansion stages.");
 }
}
