package com.example.myconvenience;
import java.awt.*;
import javax.swing.*;
final class PixelActionIcon implements Icon {
 final int type;PixelActionIcon(int t){type=t;}
 public int getIconWidth(){return 24;}public int getIconHeight(){return 24;}
 public void paintIcon(Component c,Graphics g,int x,int y){Graphics a=g.create(x,y,24,24);a.setColor(new Color(0x59402d));
  switch(type){
   case 0:for(int i=0;i<5;i++)a.fillRect(4+i*2,8+i,16-i*4,2);break;
   case 1:for(int i=0;i<12;i++){a.fillRect(6+i,6+i,2,2);a.fillRect(17-i,6+i,2,2);}break;
   case 2:a.fillRect(5,3,14,18);a.setColor(new Color(0xfce8b2));a.fillRect(7,5,10,14);a.setColor(new Color(0x795238));for(int i=7;i<17;i+=4)a.fillRect(9,i,6,2);break;
   case 3:case 4:a.fillRect(4,5,16,14);a.setColor(type==3?new Color(0x93b96c):new Color(0xd58d72));a.fillRect(6,7,12,10);a.setColor(new Color(0x493122));a.fillRect(8,11,8,2);if(type==3)a.fillRect(11,8,2,8);break;
   default:a.fillRect(2,6,20,15);a.setColor(new Color(0xb76b36));a.fillRect(4,8,16,11);a.setColor(new Color(0xf4c365));a.fillRect(5,8,3,11);a.fillRect(16,8,3,11);a.fillRect(10,12,4,5);a.setColor(new Color(0xffdf91));a.fillRect(4,8,16,2);
  }a.dispose();
 }
}
