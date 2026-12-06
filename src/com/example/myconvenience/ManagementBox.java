package com.example.myconvenience;
final class ManagementBox {
 static long cost(GameData g){long money=Math.max(0,g.money);return Math.max(1,(money/100)*15+(money%100)*15/100);}
 static int remaining(GameData g){return 2-(g.boxDay>0&&g.day-g.boxDay<7?1:0)-(g.boxPreviousDay>0&&g.day-g.boxPreviousDay<7?1:0);}
 static final String[] NAMES={"대박 홍보권","홍보 지원권","특별 공급 계약","매입 할인권","절전 장치","소비 활성화","품질 인증","우수 점포 지원금","꽝","홍보 실패","공급가 인상","장비 고장","소비 침체","고객 불만","배송 사고","수리비 발생"};
 static final String[] TYPES={"visitors","visitors","buy","buy","cost","demand","rep","cash","none","visitors","buy","cost","demand","rep","stock","cash"};
 static final double[] FACTORS={1.30,1.15,.80,.90,.90,1.20,5,500000,0,.85,1.15,1.10,.80,-3,.90,-200000};
 static final double PROBABILITY=100.0/NAMES.length;
 static boolean available(GameData g){return !g.ended&&g.pending==0&&g.money>=cost(g)&&g.money-cost(g)>=g.cost()&&remaining(g)>0;}
 static int outcome(int roll){if(roll<0||roll>=NAMES.length)throw new IllegalArgumentException();return roll;}
 static String description(int n){
  return switch(TYPES[n]){
   case "rep" -> "평판 "+(FACTORS[n]>0?"+":"")+(int)FACTORS[n]+(FACTORS[n]<0?" (기존 평판 보호 적용)":"");
   case "cash" -> FACTORS[n]>0?"지원금 500,000원":"수리비 최대 200,000원 (보유 자금 한도)";
   case "stock" -> "보유 재고 10% 손실 (상품별 내림)";
   case "none" -> "효과 없음";
   case "demand" -> "구매 확률 "+(FACTORS[n]>1?"+20%":"-20%")+" (5일, 상대 비율)";
   default -> Improvements.effect(TYPES[n],FACTORS[n],5);
  };
 }
 static java.util.List<String> history(GameData g){
  java.util.ArrayList<String> rows=new java.util.ArrayList<>();
  for(int i=g.messages.size()-1;i>=0;i--){String line=g.messages.get(i);if(line.contains("일차 · 뽑기 · "))rows.add(line);}
  return rows;
 }
 static String draw(GameSystem s){return draw(s.g,s.random.nextInt(NAMES.length));}
 static String draw(GameData g,int roll){
  if(!available(g))return "자금 또는 재사용 조건 미충족";
  int n=outcome(roll);long fee=cost(g);g.money-=fee;g.eventExpense+=fee;g.boxPreviousDay=g.boxDay;g.boxDay=g.day;
  String detail=description(n);
  switch(TYPES[n]){
   case "rep": int before=g.rep;if(FACTORS[n]>0)g.rep+=(int)FACTORS[n];else g.reduceRep((int)-FACTORS[n],"뽑기");detail="평판 "+String.format("%+d",g.rep-before);break;
   case "cash": long amount=(long)FACTORS[n];if(amount>=0){g.money+=amount;g.eventIncome+=amount;}else{amount=Math.min(g.money,-amount);g.money-=amount;g.eventExpense+=amount;detail="수리비 "+Improvements.num(amount)+"원 지출";}break;
   case "stock": long lost=0;for(Product p:g.products)if(p.unlocked){long loss=p.stock/10;p.stock-=loss;lost+=loss;}detail="재고 "+Improvements.num(lost)+"개 손실";break;
   case "none":break;
   default:GameData.Effect effect=new GameData.Effect(TYPES[n],FACTORS[n],5);effect.drawIndex=n+1;g.effects.add(effect);break;
  }
  String result=NAMES[n]+" · "+detail;g.log("뽑기 · "+result);return result;
 }
}
