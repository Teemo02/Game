package com.example.myconvenience;
public class TestPriceDisplayV7 {
 public static void main(String[] args){
 GameData g=new GameData(); Product p=g.products[0];
 if(Improvements.maxPrice(g)!=150 || Improvements.salePrice(g,p,3600)!=2700)throw new AssertionError();
 if(!Desktop.priceRatioHtml(p,2700,2700).contains("150%"))throw new AssertionError();
 g.choice[58]=4;
 if(Improvements.maxPrice(g)!=200 || Improvements.salePrice(g,p,3600)!=3600)throw new AssertionError();
 if(!Desktop.priceRatioHtml(p,3600,3600).contains("200%"))throw new AssertionError();
 String sale=Desktop.priceRatioHtml(p,3600,2880);
 if(!sale.contains("200%")||!sale.contains("160%")||!sale.contains("SALE"))throw new AssertionError(sale);
 if(Improvements.salePrice(g,g.products[9],9000)!=g.products[9].base)throw new AssertionError();
 System.out.println("PASS price display, certification cap, discount, fixed price");
 }
}
