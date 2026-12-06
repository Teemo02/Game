package com.example.myconvenience;
import java.awt.*;import java.awt.image.*;import java.io.*;import java.lang.reflect.*;import java.util.*;import javax.swing.*;import javax.imageio.ImageIO;
public class TestDetailUI{
 static void write(BufferedImage im,String n)throws Exception{ImageIO.write(im,"png",new File("/mnt/data/"+n+".png"));}
 static BufferedImage render(JComponent s,int w,int h){s.setSize(w,h);s.doLayout();BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics gg=im.getGraphics();gg.setColor(Desktop.PAPER);gg.fillRect(0,0,w,h);s.paint(gg);gg.dispose();return im;}
 public static void main(String[] args)throws Exception{
  Desktop.theme();GameData g=new GameData();PixelShop shop=new PixelShop(g);
  Method m=PixelShop.class.getDeclaredMethod("placedPose",long.class,double.class,int.class);m.setAccessible(true);
  Method rw=PixelShop.class.getDeclaredMethod("roomWidth",int.class);rw.setAccessible(true);
  Field lw=PixelShop.class.getDeclaredField("logicalWidth");lw.setAccessible(true);
  Field bf=PixelShop.class.getDeclaredField("bins");bf.setAccessible(true);
  int checked=0;
  for(int stage=0;stage<=2;stage++){
   g.expansionStage=stage;for(int i=0;i<g.products.length;i++){g.products[i].unlocked=stage==2||i<10+stage*15;g.products[i].stock=i%5*15;}
   for(int width:new int[]{480,960,1520}){
    render(shop,width,320);int room=(int)rw.invoke(shop,lw.getInt(shop));java.util.List<?> bins=(java.util.List<?>)bf.get(shop);
    for(long seed=1;seed<=32;seed++)for(double age=0;age<25;age+=.15){
     int[] p=(int[])m.invoke(shop,seed,age,room);
     for(Object b:bins){Method bm=b.getClass().getDeclaredMethod("bounds");bm.setAccessible(true);Rectangle r=(Rectangle)bm.invoke(b);
      if(r.contains(p[0],p[1]))throw new AssertionError("Shelf collision "+Arrays.toString(p)+" "+r);
     }
     if(new Rectangle(12,103,82,22).contains(p[0],p[1]))throw new AssertionError("Counter collision");
     checked++;
    }
   }
   for(int i=0;i<10;i++){g.totalVisitors++;g.tick+=2;render(shop,1200,320);}
   write(render(shop,1200,320),"detail_stage"+stage);
  }
  BufferedImage ui=new BufferedImage(850,290,BufferedImage.TYPE_INT_RGB);Graphics2D a=ui.createGraphics();a.setColor(Desktop.PAPER);a.fillRect(0,0,850,290);
  String[] t={"추천 매입","매입 확정","수량 초기화","뽑기","돌아가기","상품 해금 조건"};
  for(int i=0;i<t.length;i++){Desktop.SoftButton b=new Desktop.SoftButton(t[i]);b.setFont(Desktop.dot(19,true));if(i==1)b.putClientProperty("actionColor",new Color(0xC9DBAD));a.drawImage(render(b,250,48),20+(i%3)*275,20+(i/3)*62,null);}
  a.drawImage(render(new Desktop.ShopArt(false),200,100),45,155,null);
  a.drawImage(DrawArt.render(0),310,145,240,140,null);a.drawImage(DrawArt.render(30),580,145,240,140,null);a.dispose();write(ui,"detail_ui");
  System.out.println("PASS "+checked+" positions, three stages, three widths and UI");
 }
}
