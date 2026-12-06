package com.example.myconvenience;
import java.awt.*;
import javax.swing.border.AbstractBorder;

/** Original timber-and-parchment pixel skin. */
final class PixelTheme {
    private static final Color SHADOW=new Color(0x58392E), DARK=new Color(0x875335), WOOD=new Color(0xB77949), LIGHT=new Color(0xE6B477), GOLD=new Color(0xF6D9A0);
    static Color mix(Color a,Color b,int p){return new Color((a.getRed()*(100-p)+b.getRed()*p)/100,(a.getGreen()*(100-p)+b.getGreen()*p)/100,(a.getBlue()*(100-p)+b.getBlue()*p)/100);}
    static void rect(Graphics g,Color c,int x,int y,int w,int h){if(w>0&&h>0){g.setColor(c);g.fillRect(x,y,w,h);}}
    static void frame(Graphics g,int x,int y,int w,int h,Color fill,Color edge){
        if(w<4||h<4)return;
        // Single continuous pixel contour; no decorative dashes or inner lines.
        rect(g,fill,x,y,w,h);
        outline(g,x,y,w,h,edge);
    }
    static void outline(Graphics g,int x,int y,int w,int h,Color edge){
        if(w<4||h<4)return;
        rect(g,edge,x+1,y,w-2,1);
        rect(g,edge,x+1,y+h-1,w-2,1);
        rect(g,edge,x,y+1,1,h-2);
        rect(g,edge,x+w-1,y+1,1,h-2);
    }
    static void button(Graphics g,int w,int h,Color face,boolean pressed){
        if(w<6||h<6)return;
        int off=pressed?1:0;
        frame(g,1,1+off,w-2,h-2-off,face,DARK);
    }
    static final class TimberBorder extends AbstractBorder {
        private final int size;TimberBorder(int size){this.size=size;}
        @Override public Insets getBorderInsets(Component c){return new Insets(size,size,size,size);}
        @Override public Insets getBorderInsets(Component c,Insets i){i.set(size,size,size,size);return i;}
        @Override public void paintBorder(Component c,Graphics g,int x,int y,int w,int h){
            Graphics2D a=(Graphics2D)g.create();AreaClip.clip(a,x,y,w,h,size);frame(a,x,y,w,h,c.getBackground(),DARK);a.dispose();
        }
    }
    private static class AreaClip{
        static void clip(Graphics2D g,int x,int y,int w,int h,int size){
            java.awt.geom.Area a=new java.awt.geom.Area(new Rectangle(x,y,w,h));a.subtract(new java.awt.geom.Area(new Rectangle(x+size,y+size,Math.max(0,w-2*size),Math.max(0,h-2*size))));g.clip(a);
        }
    }
}
