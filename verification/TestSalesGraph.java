package com.example.myconvenience;
import java.awt.*;import java.awt.image.BufferedImage;import javax.swing.*;import java.util.*;
public class TestSalesGraph {
 static void layout(Container c){c.doLayout();for(Component x:c.getComponents())if(x instanceof Container k)layout(k);}
 public static void main(String[] args)throws Exception{
  GameData g=new GameData();g.products=Product.create();g.day=8;
  g.products[0].request(8,20);g.products[0].recordSale(8,10,18000);
  g.products[1].request(8,35);g.products[1].recordSale(8,20,38000);
  if(ProductAnalytics.ranked(g,7,2)[0]!=g.products[1])throw new AssertionError("ranking");
  SwingUtilities.invokeAndWait(()->{JPanel p=ProductAnalytics.salesPanel(g);for(int w:new int[]{680,960,1200}){p.setSize(w,300);layout(p);BufferedImage im=new BufferedImage(w,300,BufferedImage.TYPE_INT_RGB);Graphics2D a=im.createGraphics();p.printAll(a);a.dispose();} });
  System.out.println("PASS inline sales graph, ranking, layout render");
 }
}
