package com.example.myconvenience;
import java.awt.*;
import java.util.*;
import javax.swing.*;
final class ProductAnalytics {
 static Product[] ranked(GameData g,int days,int kind){
  return Arrays.stream(g.products).filter(p->p.unlocked).sorted(Comparator.comparingLong((Product p)->p.metric(g.day,days,kind)).reversed()).toArray(Product[]::new);
 }
 static String popular(GameData g){
  StringBuilder b=new StringBuilder("이번 주 인기 상품 ");
  int n=0;for(Product p:ranked(g,7,0)){long v=p.metric(g.day,7,0);if(v<=0||n>=3)break;if(n>0)b.append("  /  ");b.append(++n).append("위 ").append(p.name).append(" (").append(Improvements.num(v)).append("회)");}
  return n==0?b+"· 아직 집계된 수요 없음":b.toString();
 }
 static JPanel salesPanel(GameData g){
  JPanel panel=new JPanel(new BorderLayout(5,5));panel.setOpaque(false);panel.setPreferredSize(new Dimension(700,300));panel.setBorder(BorderFactory.createEmptyBorder(4,4,4,4));
  JComboBox<String> period=new Desktop.SoftCombo<>(new String[]{"최근 7일","최근 30일","누적"});
  JComboBox<String> metric=new Desktop.SoftCombo<>(new String[]{"매출","판매량","수요","추정 매출총이익"});
  period.setFont(Desktop.dot(15,false));metric.setFont(Desktop.dot(15,false));
  JPanel tools=new JPanel(new FlowLayout(FlowLayout.LEFT,7,0));tools.setOpaque(false);tools.add(Desktop.centerText("상품별 매출 순위",19));tools.add(period);tools.add(metric);panel.add(tools,BorderLayout.NORTH);
  SalesBars bars=new SalesBars(g);JScrollPane sc=new JScrollPane(bars);sc.setBorder(BorderFactory.createLineBorder(new Color(0x795238)));sc.getViewport().setBackground(Desktop.CARD);sc.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);sc.getVerticalScrollBar().setUI(new Desktop.DotScroll());sc.getVerticalScrollBar().setUnitIncrement(30);panel.add(sc);JLabel summary=Desktop.centerText("",16);panel.add(summary,BorderLayout.SOUTH);
  Runnable update=()->{bars.days=new int[]{7,30,0}[period.getSelectedIndex()];bars.kind=new int[]{2,1,0,3}[metric.getSelectedIndex()];long demand=0,sold=0,revenue=0,profit=0;for(Product p:g.products)if(p.unlocked){demand+=p.metric(g.day,bars.days,0);sold+=p.metric(g.day,bars.days,1);revenue+=p.metric(g.day,bars.days,2);profit+=p.metric(g.day,bars.days,3);}summary.setText("<html><center>수요 "+Improvements.num(demand)+"개 · 판매 "+Improvements.num(sold)+"개<br>매출 "+Improvements.num(revenue)+"원 · 추정 이익 "+Improvements.num(profit)+"원</center></html>");bars.revalidate();bars.repaint();sc.getVerticalScrollBar().setValue(0);};
  period.addActionListener(e->update.run());metric.addActionListener(e->update.run());update.run();return panel;
 }
 static final class SalesBars extends JComponent implements Scrollable{
  final GameData g;int days=7,kind=2;
  SalesBars(GameData g){this.g=g;}
  public Dimension getPreferredSize(){return new Dimension(680,Math.max(215,ranked(g,days,kind).length*32+26));}
  public Dimension getPreferredScrollableViewportSize(){return new Dimension(680,230);}
  public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 32;}
  public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(32,r.height-32);}
  public boolean getScrollableTracksViewportWidth(){return true;}
  public boolean getScrollableTracksViewportHeight(){return false;}
  protected void paintComponent(Graphics gr){
   Graphics2D a=(Graphics2D)gr.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);int w=getWidth(),h=getHeight();
   a.setColor(Desktop.CARD);a.fillRect(0,0,w,h);Product[] sorted=ranked(g,days,kind);long max=1;for(Product p:sorted)max=Math.max(max,Math.abs(p.metric(g.day,days,kind)));
   int left=Math.min(240,Math.max(135,w/4)),right=Math.max(left+1,w-125),width=right-left;boolean neg=kind==3&&Arrays.stream(sorted).anyMatch(p->p.metric(g.day,days,kind)<0);int zero=neg?left+width/2:left;
   a.setFont(Desktop.dot(15,false));for(int i=0;i<sorted.length;i++){Product p=sorted[i];int y=8+i*32;long v=p.metric(g.day,days,kind);
    if(i%2==1){a.setColor(new Color(0xF4E3B9));a.fillRect(0,y-2,w,32);}
    PixelShop.icon("p"+Arrays.asList(g.products).indexOf(p),22).paintIcon(this,a,8,y+2);
    a.setColor(Desktop.INK);a.drawString((i+1)+"위 "+p.name,36,y+19);
    a.setColor(new Color(0xD5C29A));a.fillRect(left,y+3,width,20);
    int avail=v<0?zero-left:right-zero;int bw=(int)Math.min(avail,Math.round(avail*Math.abs(v)/(double)max));if(bw>0){int x=v<0?zero-bw:zero;Color col=v<0?new Color(0xB56850):new Color(0x76A06A);a.setColor(col);a.fillRect(x,y+3,bw,20);a.setColor(col.brighter());a.fillRect(x,y+3,bw,3);a.setColor(col.darker());a.fillRect(x,y+20,bw,3);}
    a.setColor(new Color(0x795238));a.drawRect(left,y+3,width,20);if(neg)a.drawLine(zero,y+3,zero,y+23);a.setColor(v<0?new Color(0xA34236):Desktop.INK);String value=Improvements.num(v)+(kind<2?"개":"원");a.drawString(value,w-8-a.getFontMetrics().stringWidth(value),y+19);
   }a.dispose();
  }
 }
 static final class Spark extends JComponent {
  final GameData g;final Product p;final int days,kind;
  Spark(GameData g,Product p,int days,int kind){this.g=g;this.p=p;this.days=days;this.kind=kind;setPreferredSize(new Dimension(200,36));setMaximumSize(new Dimension(Integer.MAX_VALUE,36));setToolTipText("일별 추이 · 왼쪽 과거 / 오른쪽 오늘");}
  protected void paintComponent(Graphics gr){super.paintComponent(gr);int w=getWidth(),h=getHeight();if(w<1||h<2)return;long[] v=new long[days];long max=1;for(int i=0;i<days;i++){int day=g.day-days+1+i;if(day<1)continue;v[i]=p.metric(day,1,kind);max=Math.max(max,Math.abs(v[i]));}int mid=h/2;gr.setColor(new Color(0xb6a38a));gr.drawLine(0,mid,w,mid);for(int i=0;i<days;i++){int x=i*w/days,ww=Math.max(1,(i+1)*w/days-x-2),hh=(int)((mid-2)*Math.abs(v[i])/(double)max);gr.setColor(new Color(v[i]<0?0xa34d42:0x668d52));gr.fillRect(x,v[i]<0?mid:mid-hh,ww,hh);}}
 }
}
