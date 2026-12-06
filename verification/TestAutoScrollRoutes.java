package com.example.myconvenience;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.util.*;
public class TestAutoScrollRoutes {
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(()->{
   JTextPane t=new JTextPane();t.setText("버프\n".repeat(12));JScrollPane p=new JScrollPane(t);p.setSize(300,46);p.doLayout();p.getViewport().doLayout();
   EffectAutoScroll a=new EffectAutoScroll(p);a.reset();int end=p.getVerticalScrollBar().getMaximum()-p.getVerticalScrollBar().getVisibleAmount();
   if(end<=0)throw new AssertionError("no overflow");
   for(int i=0;i<40;i++)a.advance();if(p.getVerticalScrollBar().getValue()!=0)throw new AssertionError();
   for(int i=0;i<end&&p.getVerticalScrollBar().getValue()<end;i++)a.advance();if(p.getVerticalScrollBar().getValue()!=end)throw new AssertionError();
   for(int i=0;i<41;i++)a.advance();if(p.getVerticalScrollBar().getValue()!=0)throw new AssertionError();
   t.setText("효과 없음");p.doLayout();p.getViewport().doLayout();a.reset();for(int i=0;i<100;i++)a.advance();if(p.getVerticalScrollBar().getValue()!=0)throw new AssertionError();
  });
  Set<Integer> patterns=new HashSet<>();for(int i=0;i<500;i++)patterns.add(PixelShop.customerPattern(i));if(patterns.size()!=16)throw new AssertionError(patterns);
  GameData g=new GameData();PixelShop shop=new PixelShop(g);
  Method pose=PixelShop.class.getDeclaredMethod("placedPose",long.class,double.class,int.class);pose.setAccessible(true);
  Method rw=PixelShop.class.getDeclaredMethod("roomWidth",int.class);rw.setAccessible(true);
  Field lw=PixelShop.class.getDeclaredField("logicalWidth");lw.setAccessible(true);Field bf=PixelShop.class.getDeclaredField("bins");bf.setAccessible(true);
  int checked=0;
  for(int stage=0;stage<=2;stage++){g.expansionStage=stage;for(int i=0;i<35;i++)g.products[i].unlocked=i<10+stage*15;
   for(int width:new int[]{480,960,1520}){shop.setSize(width,320);var im=new BufferedImage(width,320,1);var gfx=im.createGraphics();shop.paint(gfx);gfx.dispose();int room=(int)rw.invoke(shop,lw.getInt(shop));
    for(long seed=0;seed<64;seed++)for(double age=0;age<32;age+=.2){int[] p=(int[])pose.invoke(shop,seed,age,room);
     for(Object b:(java.util.List<?>)bf.get(shop)){Method m=b.getClass().getDeclaredMethod("bounds");m.setAccessible(true);if(((Rectangle)m.invoke(b)).contains(p[0],p[1]))throw new AssertionError("shelf collision");}
     if(new Rectangle(12,103,82,22).contains(p[0],p[1]))throw new AssertionError("counter collision");checked++;
    }
   }
  }
  System.out.println("PASS auto-scroll cycle, 16 patterns, "+checked+" collision checks");
 }
}
