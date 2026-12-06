package com.example.myconvenience;
import java.awt.*;
import javax.swing.*;
import java.util.*;
final class ReputationGuide {
 static final Color GOOD=new Color(0x45613D), BAD=new Color(0x913D2B);
 static JPanel panel(int page){
  JPanel p=new JPanel(new GridLayout(2,2,10,10));p.setOpaque(false);
  if(page==0){
   JPanel visitors=card("1. 평판과 방문객");
   for(int rep:new int[]{10,25,50,100}){
    long n=Math.round(75*Math.pow(rep/10.0,1.25));
    JPanel r=entry("평판 "+rep,String.format("%,d명",n),GOOD);
    JProgressBar bar=new JProgressBar(0,1334);bar.setValue((int)n);bar.setForeground(GOOD);bar.setBackground(Desktop.SOFT);bar.setBorderPainted(false);bar.setPreferredSize(new Dimension(100,7));r.add(bar,BorderLayout.SOUTH);visitors.add(r);
   }p.add(visitors);
   p.add(card("2. 일일 운영비", "기본 운영비|50,000원", "1~30일|+300원 / 방문객", "31~60일|+500원 / 방문객", "61일 이후|+700원 / 방문객"));
   p.add(card("3. 평판 보호","평판 50 미만|평판 감소 보호","평판 50 이상|보호 종료"));
   p.add(card("4. 특별 사건 조건","평판 15|25일차 이후 우수 편의점","인증 선택|판매가 상한 200%","평판 80|투자자의 제안","평판 150|성공한 사업가"));
  }else{
   p.add(card("1. 평판 등급 혜택","평판 25|긍정 사건 가중치 +1","평판 50|보호 종료 및 공급 계약 확대","평판 100|긍정 +3 / 상품 계약 +2"));
   p.add(card("2. 매입 할인 혜택","평판 200|3% 할인","평판 350|5% 할인","평판 500|7% 할인 / 긍정 사건 +5"));
   p.add(card("3. 1차 편의점 확장","일차|20일차 이후","평판|25 이상","보유 자금|200만원 이상","효과|고정 방문객 및 진열대 증가"));
   p.add(card("4. 2차 편의점 확장","일차|45일차 이후 / 1차 완료","평판|60 이상","보유 자금|600만원 이상","거절 시|7일 후 재제안 가능"));
  }return p;
 }
 static JLabel left(String s,int size,Color c){JLabel l=Desktop.centerText(s,size);l.setHorizontalAlignment(SwingConstants.LEFT);l.setForeground(c);return l;}
 static JPanel entry(String key,String value,Color c){
  JPanel r=new JPanel(new BorderLayout(10,2));r.setBackground(Desktop.CARD);r.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));
  JLabel k=left(key,18,Desktop.INK);k.setPreferredSize(new Dimension(135,25));r.add(k,BorderLayout.WEST);r.add(left(value,19,c),BorderLayout.CENTER);return r;
 }
 static JPanel card(String title,String... lines){
  JPanel p=new JPanel(new GridLayout(0,1,0,5));p.setBackground(Desktop.SOFT);p.setBorder(BorderFactory.createCompoundBorder(new PixelTheme.TimberBorder(1),BorderFactory.createEmptyBorder(9,12,9,12)));
  p.add(left(title,23,Desktop.INK));
  for(String line:lines){String[] x=line.split("\\|",2);p.add(entry(x[0],x.length>1?x[1]:"",line.contains("종료")||line.contains("운영비")?BAD:GOOD));}return p;
 }
}
