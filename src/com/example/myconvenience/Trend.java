package com.example.myconvenience;
import javax.swing.*;
import java.awt.*;
final class Trend extends JComponent {
    final GameData g;
    int k;
    Trend(GameData g, int k) {
        this.g=g;
        this.k=k;
        setPreferredSize(new Dimension(700, 300));
    }

    protected void paintComponent(Graphics gr) {
        Graphics2D a=(Graphics2D)gr.create();
        a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int w=getWidth(), h=getHeight();
        a.setColor(Desktop.CARD);
        Desktop.pixelFrame(a,0,0,w,h,Desktop.CARD,new Color(0x795238));
        a.setColor(Desktop.INK);
        a.setFont(Desktop.dot(16,false));
        int t=k==8?0:k==3?1:2;
        a.drawString(AnalysisData.TITLES[t], 16, 23);
        a.setFont(Desktop.dot(23,true));
        a.drawString(AnalysisData.latest(g, k), 16, 51);
        int l=90, r=w-25, top=75, b=h-32;
        if(r<=l||b<=top) {
            a.dispose();
            return;
        }
        long max=AnalysisData.max(g, k);
        a.setFont(Desktop.dot(13,false));
        for(int j=0; j<=4; j++) {
            int y=b-(b-top)*j/4;
            a.setColor(new Color(0xDED8CA));
            a.drawLine(l, y, r, y);
            a.setColor(new Color(0x817969));
            String s=AnalysisData.axis(Math.round(max*j/4.0), k);
            a.drawString(s, l-8-a.getFontMetrics().stringWidth(s), y+4);
        }
        int n=g.daily.size(), px=-1, py=0;
        for(int i=0; i<n; i++) {
            long[] v=g.daily.get(i).values;
            int x=n==1?(l+r)/2:l+(int)((r-l)*i/(double)(n-1));
            if(i%Math.max(1, (n+7)/8)==0||i==n-1) {
                a.setColor(new Color(0x817969));
                a.drawString(v[0]+"일", x-10, b+18);
            }
            if(!AnalysisData.valid(v, k)) {
                px=-1;
                continue;
            }
            int y=b-(int)((b-top)*v[k]/(double)max);
            a.setColor(new Color(0x527653));
            a.setStroke(new BasicStroke(2));
            if(px>=0)a.drawLine(px, py, x, y);
            if(n<=100)a.fillRect(x-3, y-3, 6, 6);
            px=x;
            py=y;
        }
        a.dispose();
    }
}
