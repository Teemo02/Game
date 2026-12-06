package com.example.myconvenience;
import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
public class TestDrawArt {
 public static void main(String[] args)throws Exception{
  new File("/mnt/data/drawframes").mkdirs();
  for(int i=0;i<=38;i++)ImageIO.write(DrawArt.render(i),"png",new File("/mnt/data/drawframes/"+i+".png"));
  if(DrawArt.render(0).getRGB(192,80)==DrawArt.render(38).getRGB(192,80))throw new AssertionError("frame");
  GameData g=new GameData();PixelShop shop=new PixelShop(g);shop.setSize(960,320);
  for(int i=0;i<8;i++){g.totalVisitors++;g.tick=i;BufferedImage im=new BufferedImage(960,320,BufferedImage.TYPE_INT_RGB);Graphics2D a=im.createGraphics();shop.paint(a);a.dispose();ImageIO.write(im,"png",new File("/mnt/data/drawframes/shop"+i+".png"));}
  System.out.println("PASS render 39 chest frames and 8 store frames");
 }
}
