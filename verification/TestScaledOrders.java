package com.example.myconvenience;
public class TestScaledOrders{
 public static void main(String[] args){
 long[] money={4999999,5000000,10000000,30000000,50000000,100000000,500000000};
 int[] ids={104,105,106,111,56},base={60,100,80,100,500};
 double[] scales={1,1.5,2,3,4,5,10};
 int[] rep={3,4,5,6,7,8,10};int count=0;
 for(int t=0;t<7;t++)for(int k=0;k<ids.length;k++){
 GameData g=new GameData();g.money=money[t];g.pending=ids[k];g.unlimited=true;
 for(Product p:g.products)p.stock=0;
 Event o=EventData.options(g,ids[k]).get(0);long n=Math.round(base[k]*scales[t]);
 if(o.factor!=n||o.orderMultiplier!=4+t||o.rep!=rep[t])throw new AssertionError("tier");
 Product p=g.products[o.targetId>0?o.targetId-1:0];p.stock=n-1;
 if(Debt.allowed(g,o))throw new AssertionError("stock guard");
 p.stock=n;
 long expected=n*p.base*(4+t);
 if(!EventData.details(g,o).contains(Improvements.num(expected)))throw new AssertionError("display");
 long before=g.money;int old=g.rep;
 EventSystem.apply(new GameSystem(g),o,0);
 if(g.money-before!=expected||p.stock!=0||g.rep-old!=rep[t]||g.totalRevenue!=expected)throw new AssertionError("payout");
 count++;
 }System.out.println("PASS "+count+" tier/event combinations");
 }
}
