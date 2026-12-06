package com.example.myconvenience;
import javax.swing.*;import java.awt.*;
public class TestWarningLayout {
 public static void main(String[] args)throws Exception {
  Desktop[] a=new Desktop[1];SwingUtilities.invokeAndWait(()->{Desktop d=new Desktop();a[0]=d;d.g=new GameData();d.sys=new GameSystem(d.g);d.paused=true;d.game();d.setVisible(true);for(Product p:d.g.products)if(p.unlocked)p.stock=0;d.refresh();});
  for(int[] wh:new int[][]{{960,540},{1256,706},{1280,720},{1920,1080}}){SwingUtilities.invokeAndWait(()->a[0].setSize(wh[0],wh[1]));Thread.sleep(500);SwingUtilities.invokeAndWait(()->{Desktop d=a[0];if(!d.warning.isVisible())throw new AssertionError("warning hidden");JViewport v=(JViewport)d.stats.getParent();for(JLabel l:d.values){Rectangle r=SwingUtilities.convertRectangle(l.getParent(),l.getBounds(),v);if(r.y+r.height>v.getHeight())throw new AssertionError("metric below viewport "+wh[0]+" "+r+" / "+v.getHeight());}System.out.println(wh[0]+"x"+wh[1]+" warning + 8 metrics visible");});}
  SwingUtilities.invokeAndWait(()->{a[0].timer.stop();a[0].dispose();});System.exit(0);
 }
}
