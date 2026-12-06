package com.example.myconvenience;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

final class EffectAutoScroll {
    private final JScrollPane pane;
    private final Timer timer;
    private int delay=40;
    private boolean atEnd=false,hover=false;
    EffectAutoScroll(JScrollPane pane){
        this.pane=pane;
        timer=new Timer(50,e->advance());
        MouseAdapter mouse=new MouseAdapter(){
            public void mouseEntered(MouseEvent e){hover=true;}
            public void mouseExited(MouseEvent e){
                Point p=SwingUtilities.convertPoint(e.getComponent(),e.getPoint(),pane);
                hover=pane.contains(p);
            }
        };
        pane.addMouseListener(mouse);pane.getViewport().addMouseListener(mouse);
        pane.getViewport().getView().addMouseListener(mouse);pane.getVerticalScrollBar().addMouseListener(mouse);
        pane.addHierarchyListener(e->{if((e.getChangeFlags()&HierarchyEvent.SHOWING_CHANGED)!=0){
            if(pane.isShowing()){hover=false;reset();timer.start();}else timer.stop();
        }});
        if(pane.isShowing())timer.start();
    }
    void reset(){pane.getViewport().setViewPosition(new Point(0,0));delay=40;atEnd=false;}
    void advance(){
        if(hover||pane.getVerticalScrollBar().getValueIsAdjusting())return;
        JScrollBar b=pane.getVerticalScrollBar();
        int end=Math.max(0,b.getMaximum()-b.getVisibleAmount());
        if(end==0){reset();return;}
        if(delay>0){delay--;return;}
        if(atEnd){reset();return;}
        int next=Math.min(end,b.getValue()+Math.max(1,Math.min(4,(end+199)/200)));
        b.setValue(next);
        if(next==end){atEnd=true;delay=40;}
    }
}
