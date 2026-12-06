package com.example.myconvenience;
import javax.swing.*;
import java.awt.*;
public class TestShopDrawBanner {
 public static void main(String[] args)throws Exception{
  SwingUtilities.invokeAndWait(()->{
   Desktop.theme();
   for(int[] wh:new int[][]{{960,540},{1280,720},{1600,900},{1920,1080},{2560,1440},{3440,1440}})for(int scale:new int[]{75,100,125,150}){
    double f=Math.min(wh[0]/1280.0,wh[1]/720.0)*scale/100;
    int[] clicked={0};JPanel banner=Desktop.shopDrawBanner(new GameData(),()->clicked[0]++);
    ResponsiveUI.apply(banner,f);int w=Math.min(wh[0],ResponsiveUI.px(1200,f))-ResponsiveUI.px(60,f);
    banner.setSize(w,banner.getPreferredSize().height);banner.doLayout();
    for(Component c:banner.getComponents())if(c.getWidth()<c.getPreferredSize().width||c.getHeight()<c.getPreferredSize().height)throw new AssertionError("clip "+wh[0]+" "+scale+" "+c);
    ((JButton)banner.getComponent(1)).doClick(0);if(clicked[0]!=1)throw new AssertionError("action");
   }
   System.out.println("PASS: shop draw banner, 24 size/scale combinations and click");
  });
 }
}
