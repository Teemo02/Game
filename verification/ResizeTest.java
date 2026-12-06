package com.example.myconvenience;
import javax.swing.*;import java.awt.*;import java.util.*;
public class ResizeTest {
 static Desktop d; static String snapshot(){return d.stats.getBounds()+"/"+d.warningScroll.getPreferredSize()+"/"+Arrays.toString(Arrays.stream(d.values).map(x->x.getBounds()).toArray());}
 public static void main(String[] args)throws Exception{SwingUtilities.invokeAndWait(()->{d=new Desktop();d.g=new GameData();d.sys=new GameSystem(d.g);d.paused=true;d.game();d.setVisible(true);});for(int[] size:new int[][]{{1280,720},{960,540},{1600,900},{1920,1080},{1280,720}}){SwingUtilities.invokeAndWait(()->d.setSize(size[0],size[1]));Thread.sleep(500);String[] first={null};SwingUtilities.invokeAndWait(()->first[0]=snapshot());for(int i=0;i<12;i++){Thread.sleep(80);SwingUtilities.invokeAndWait(()->{if(!first[0].equals(snapshot()))throw new AssertionError(first[0]+" != "+snapshot());});}System.out.println(Arrays.toString(size)+" stable "+first[0]);}SwingUtilities.invokeAndWait(()->{d.timer.stop();d.dispose();});System.exit(0);}
}
