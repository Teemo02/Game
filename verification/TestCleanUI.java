package com.example.myconvenience;
import java.awt.*;import java.awt.image.*;import javax.swing.*;import javax.imageio.ImageIO;import java.io.*;
public class TestCleanUI {
 public static void main(String[] args)throws Exception{
 Desktop.theme();
 BufferedImage im=new BufferedImage(850,290,BufferedImage.TYPE_INT_RGB);Graphics2D g=im.createGraphics();g.setColor(Desktop.PAPER);g.fillRect(0,0,850,290);
 PixelTheme.frame(g,20,20,810,100,Desktop.SOFT,new Color(0x875335));
 for(int y=21;y<119;y++)for(int x=21;x<829;x++)if(im.getRGB(x,y)!=Desktop.SOFT.getRGB())throw new AssertionError("Interior decoration");
 g.setColor(Desktop.INK);g.setFont(Desktop.dot(24,true));g.drawString("경영 현황   4,346,267원",36,55);
 g.setFont(Desktop.dot(18,false));g.drawString("평판 22   /   고정 방문객 201명",36,88);
 String[] t={"추천 매입","매입 확정","수량 초기화","뽑기","돌아가기","상품 해금 조건"};
 for(int i=0;i<t.length;i++){Desktop.SoftButton b=new Desktop.SoftButton(t[i]);b.setFont(Desktop.dot(19,true));if(i==1)b.putClientProperty("actionColor",new Color(0xC9DBAD));b.setSize(250,48);Graphics2D a=(Graphics2D)g.create(20+(i%3)*275,132+(i/3)*57,250,48);b.paint(a);a.dispose();}
 Desktop.Gauge gauge=new Desktop.Gauge(100);gauge.setValue(40);gauge.setSize(810,12);Graphics a=g.create(20,260,810,12);gauge.paint(a);a.dispose();g.dispose();
 ImageIO.write(im,"png",new File("/mnt/data/PC_Clean_UI_Preview.png"));System.out.println("PASS: no internal border decoration");
 }
}
