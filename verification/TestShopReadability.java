package com.example.myconvenience;
import javax.swing.*;
import java.awt.*;
public class TestShopReadability {
 public static void main(String[] args) {
  int n=0;
  for(int id=1;id<=EventData.MAX_ID;id++)if(id!=101){if(GuideCatalog.displayNumber(id)!=++n)throw new AssertionError(id);}
  if(n!=115||n!=EventData.NORMAL_COUNT)throw new AssertionError(n);
  JLabel units=new JLabel("1,000");units.setFont(Desktop.dot(21,true));Dimension size=Desktop.stepNumberSize(units);
  if(size.width<units.getPreferredSize().width)throw new AssertionError();
  JComboBox<String> combo=new Desktop.SoftCombo<>(new String[]{"재고 부족 우선","경고 상품 전체"});combo.setFont(Desktop.dot(16,false));if(Desktop.comboFullSize(combo).width<combo.getFontMetrics(combo.getFont()).stringWidth("경고 상품 전체")+54)throw new AssertionError();
  GameData game=new GameData();
  for(int i=0;i<game.products.length;i++){
   JPanel pane=Desktop.unlockToastPanel(game,i);
   if(pane.getPreferredSize().width>800||pane.getPreferredSize().height>480||PixelShop.image("p"+i)==null)throw new AssertionError(i+" "+pane.getPreferredSize());
   Product p=game.products[i];JLabel price=new JLabel(Desktop.priceRatioHtml(p,p.base*2,p.base));price.setFont(Desktop.dot(15,false));
   if(price.getPreferredSize().height>88)throw new AssertionError(price.getPreferredSize());
  }
  System.out.println("PASS: 115 sequential catalog numbers, step 1,000, filter width, 35 product icons/toasts, price line heights.");
 }
}
