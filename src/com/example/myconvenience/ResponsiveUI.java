package com.example.myconvenience;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;

/** Scales Swing layout metrics from their original values, never from a previous scale. */
final class ResponsiveUI {
    private static final String KEY="responsive.baseline";
    static int px(int n,double s){return n==Integer.MAX_VALUE||n==Short.MAX_VALUE?n:Math.max(n>0?1:0,(int)Math.round(n*s));}
    static Dimension dim(Dimension d,double s){return d==null?null:new Dimension(px(d.width,s),px(d.height,s));}
    static Insets in(Insets i,double s){return new Insets(px(i.top,s),px(i.left,s),px(i.bottom,s),px(i.right,s));}
    static Border border(Border b,double s){
        if(b instanceof EmptyBorder e){Insets i=in(e.getBorderInsets(),s);return new EmptyBorder(i);}
        if(b instanceof CompoundBorder c)return new CompoundBorder(border(c.getOutsideBorder(),s),border(c.getInsideBorder(),s));
        if(b instanceof LineBorder l)return new LineBorder(l.getLineColor(),px(l.getThickness(),s),l.getRoundedCorners());
        return b;
    }
    static final class Base {
        Font font; Dimension pref,min,max; Border border; Insets margin; Icon icon; int row,divider,hgap,vgap; LayoutManager layout; double last=-1;
        Base(JComponent c){font=c.getFont();pref=c.isPreferredSizeSet()?c.getPreferredSize():null;min=c.isMinimumSizeSet()?c.getMinimumSize():null;max=c.isMaximumSizeSet()?c.getMaximumSize():null;border=c.getBorder();layout=c.getLayout();
            if(c instanceof AbstractButton b){margin=b.getMargin();icon=b.getIcon();}
            if(c instanceof JTable t)row=t.getRowHeight();
            if(c instanceof JSplitPane p)divider=p.getDividerSize();
            if(layout instanceof BorderLayout l){hgap=l.getHgap();vgap=l.getVgap();}
            if(layout instanceof FlowLayout l){hgap=l.getHgap();vgap=l.getVgap();}
            if(layout instanceof GridLayout l){hgap=l.getHgap();vgap=l.getVgap();}
        }
    }
    static void apply(Component c,double s){
        if(c instanceof JComponent j){
            Base b=(Base)j.getClientProperty(KEY);if(b==null){b=new Base(j);j.putClientProperty(KEY,b);}
            if(b.last!=s){b.last=s;
                if(b.font!=null)j.setFont(b.font.deriveFont(Math.max(9f,(float)(b.font.getSize2D()*s))));
                if(b.pref!=null)j.setPreferredSize(dim(b.pref,s));if(b.min!=null)j.setMinimumSize(dim(b.min,s));if(b.max!=null)j.setMaximumSize(dim(b.max,s));
                j.setBorder(border(b.border,s));
                if(j instanceof AbstractButton a){if(b.margin!=null)a.setMargin(in(b.margin,s));if(b.icon!=null){Icon original=b.icon;a.setIcon(new Icon(){public int getIconWidth(){return px(original.getIconWidth(),s);}public int getIconHeight(){return px(original.getIconHeight(),s);}public void paintIcon(Component c,Graphics g,int x,int y){Graphics2D gg=(Graphics2D)g.create();gg.translate(x,y);gg.scale(s,s);original.paintIcon(c,gg,0,0);gg.dispose();}});}}
                if(j instanceof JTable t)t.setRowHeight(px(b.row,s));
                if(j instanceof JSplitPane p)p.setDividerSize(px(b.divider,s));
                if(b.layout instanceof BorderLayout l){l.setHgap(px(b.hgap,s));l.setVgap(px(b.vgap,s));}
                if(b.layout instanceof FlowLayout l){l.setHgap(px(b.hgap,s));l.setVgap(px(b.vgap,s));}
                if(b.layout instanceof GridLayout l){l.setHgap(px(b.hgap,s));l.setVgap(px(b.vgap,s));}
            }
        }
        if(c instanceof Container p)for(Component child:p.getComponents())apply(child,s);
    }
}
