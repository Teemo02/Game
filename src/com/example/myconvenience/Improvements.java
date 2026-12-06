package com.example.myconvenience;
import java.util.*;
final class Improvements {
    static final String GUIDE=
            "상품 매입: 손님은 자동으로 구매합니다.\n가격 설정: 가격이 높으면 구매율이 감소하고 평판 하락으로 고정 방문객도 " +
                    "줄어듭니다.\n평판: 높을수록 고정 방문객과 해금 기회가 증가합니다.\n하루 50초(1배속), 영업 종료 시 운영비 " +
                    "차감.\n특별 사건: 효과와 비용을 확인하고 선택하세요.\n창업 대출 5,000만 원: 첫 21일 이자 면제, " +
                    "28일차부터 7일마다 원금에 기본 6.5% 이자 합산. 60일 이후 연체 시 최대 16.5%. 직접 상환하세요. 재해 및 " +
                    "세금은 무작위 비율로 자금 손실, 사건 비용 비율은 10억 원까지 점진적으로 증가. 은퇴하려면 대출을 모두 갚아야 " +
                    "합니다.\n저장은 직접 해야 합니다. 운영비 부족 시 파산할 수 있습니다.";
    static String num(long n) {
        return String.format(Locale.KOREA, "%,d", n);
    }

    static String effect(String t, double f, int d) {
        String n=EventData.effectName(t), v;
        switch(t) {
            case "closed":v="영업 중단";
            break;
            case "blocked":v="매입 제한";
            break;
            case "taxPayment":v="일일 추가 세금 "+num(Math.round(f))+"원";
            break;
            case "tax":v="자금의 "+pct(f)+"%를 5일 분할 납부";
            break;
            case "lottery":v="복권 "+(long)f+"장 (실제 당첨 확률의 15배)";
            break;
            case "donate":case "foodDonate":v=n+" "+num((long)f)+"원 상당";
            break;
            case "expand":v="매장 "+(int)f+"차 확장";break;
            case "targetBulk":v="지정 상품 "+(long)f+"개 납품";break;
            case "bulk":case "stockadd":case "sample":v=n+" "+(long)f+"개";
            break;
            case "recall":case "refund":v=n+" "+pct(f)+"%";
            break;
            default:v=n+" "+pct(Math.abs(f-1))+"% "+(f>=1?"증가":"감소");
        }
        return v+(d<0?" · 영구 적용":d>0?" · 지속시간: "+d+"일":" · 즉시");
    }

    static String pct(double f) {
        return String.format(Locale.KOREA, "%.1f", f*100).replaceAll("\\.0$", "");
    }

    static boolean good(GameData.Effect e) {
        return e.type.equals("taxPayment")?false:e.type.equals("closed")||e.type.equals("blocked")?false:
                e.type.startsWith("buy")||e.type.equals("cost")||(e.type.equals("security")||e.type.equals("counterfeit"))?e.factor<1:
                e.factor>1;
    }

    static String totals(GameData g) {
        LinkedHashMap<String, Double> totals=new LinkedHashMap<>();
        for(GameData.Effect e:g.effects) {
            String key=e.type+(e.targetId>0?" / "+g.products[e.targetId-1].name:"");
            double old=totals.containsKey(key)?totals.get(key):e.type.equals("taxPayment")?0:1;
            totals.put(key,e.type.equals("taxPayment")?old+e.factor:old*e.factor);
        }
        ArrayList<String> rows=new ArrayList<>();
        for(Map.Entry<String,Double> x:totals.entrySet()) {
            String key=x.getKey(); String t=key.split(" / ",2)[0];
            double f=x.getValue();
            if(!key.contains(" / ")&&!t.equals("taxPayment"))f=g.factor(t);
            String name=EventData.effectName(t)+(key.contains(" / ")?" ("+key.split(" / ",2)[1]+")":"");
            if(t.equals("closed")||t.equals("blocked"))rows.add(name+" 제한");
            else if(t.equals("taxPayment"))rows.add("일일 추가 세금 "+num(Math.round(f))+"원");
            else rows.add(name+" "+String.format(Locale.KOREA,"%+.2f%%",(f-1)*100));
        }
        return rows.isEmpty()?"적용 중인 효과 없음":String.join(" · ",rows);
    }
    static String active(GameData g) {
        LinkedHashMap<Integer,ArrayList<String>> groups=new LinkedHashMap<>();
        for(GameData.Effect e:g.effects) {
            String line=effect(e.type,e.factor,e.days).replace("지속시간: ","남은 기간: ");
            if(e.targetId>0&&e.targetId<=35)line+=" · "+g.products[e.targetId-1].name;
            if(!groups.containsKey(e.eventId))groups.put(e.eventId,new ArrayList<>());
            groups.get(e.eventId).add(line);
        }
        StringBuilder b=new StringBuilder("전체 효과 총합\n"+totals(g));
        for(Map.Entry<Integer,ArrayList<String>> x:groups.entrySet()) {
            int id=x.getKey();
            b.append("\n\n").append(id>0&&id<EventData.N.length?EventData.N[id]:"특별 사건");
            for(String line:x.getValue())b.append("\n  ").append(line);
        }
        return b.toString();
    }
    static String effectSource(GameData.Effect e){
        return e.drawIndex>0&&e.drawIndex<=ManagementBox.NAMES.length?"뽑기 · "+ManagementBox.NAMES[e.drawIndex-1]:e.eventId>0&&e.eventId<EventData.N.length?EventData.N[e.eventId]:"특별 사건";
    }
    static String summary(GameData g) {
        ArrayList<String> draws=new ArrayList<>();
        for(GameData.Effect e:g.effects)if(e.drawIndex>0)draws.add((good(e)?"[버프] ":"[디버프] ")+effectSource(e)+" · "+effect(e.type,e.factor,e.days).replace("지속시간: ","남은 기간: "));
        return draws.isEmpty()?totals(g):String.join("\n",draws)+"\n"+totals(g);
    }

    static String rank(Product p) {
        return p.event==0?"":p.rep>=130?"최상위":p.rep>=75?"희귀":"해금";
    }

    static String product(Product p) {
        return "["+rank(p)+"] "+p.name+" · 필요 평판 "+p.rep+" · 계약 최대 보유 자금의 "+
                pct(EventBalance.contractRate(p))+"% · 매입 "+num(p.buy)+"원 · 기준 판매 "+num(p.base)+
                "원 · 개당 차익 "+num(p.base-p.buy)+"원 · 계약 시 영구 해금";
    }

    static String growth(GameData g) {
        if(!g.unlimited)return "목표 금액: "+num(g.goalMoney())+"원";
        long[] m= {
            1000000, 5000000, 10000000, 50000000, 100000000, 500000000, 1000000000
        };
        for(long x:m)if(g.money<x)return "다음 성장 목표: "+num(x)+"원";
        return "최종 성장 목표 달성";
    }

    static boolean certified(GameData g) { return g.chose(58,4); }
    static int maxPrice(GameData g) { return certified(g)?200:150; }
    static double expected(GameData g, Product p) {
        int weight=0; for(Product x:g.products)if(x.unlocked)weight+=x.weight;
        return weight==0?0:g.fixed()*g.factor("visitors")*GameSystem.priceVisitorFactor(g)*1.5*p.weight/weight*
            GameSystem.purchaseRate((double)salePrice(g,p,p.price)/p.base,g.factor("demand")*g.productFactor("demand",p),certified(g));
    }
    static boolean excess(GameData g) {
        double demand=0; for(Product p:g.products)if(p.unlocked)demand+=expected(g,p);
        return g.stock()>=Math.max(100,4.5*demand);
    }
    // Forecast each remaining day separately, without mutating live effects.
    static double forecast(GameData g, Product p, boolean effects) {
        int weight=0; for(Product x:g.products)if(x.unlocked)weight+=x.weight;
        if(!p.unlocked||weight==0)return 0;
        double result=0;
        for(int day=0;day<3;day++) {
            double visitors=1, demand=1, price=1, fixed=1, closed=1;
            if(effects) for(GameData.Effect e:g.effects) {
                if(e.days>=0&&e.days<=day)continue;
                int id=Arrays.asList(g.products).indexOf(p)+1;
                boolean applies=e.targetId==0||e.targetId==id;
                if(!applies)continue;
                if(e.type.equals("visitors")&&e.targetId==0)visitors*=e.factor;
                if(e.type.equals("fixed")&&e.targetId==0)fixed*=e.factor;
                if(e.type.equals("closed")&&e.targetId==0)closed*=e.factor;
                if(e.type.equals("demand")||categoryEffect(e.type,"demand",id))demand*=e.factor;
                if(e.type.equals("price")||categoryEffect(e.type,"price",id))price*=e.factor;
            }
            double actual=p.name.equals("담배")||p.name.equals("복권")?p.base:Math.min(p.base*maxPrice(g)/100,Math.max(1,Math.round(p.price*price)));
            double fraction=day==0?Math.max(0,1-g.tick/(double)GameConfig.DAY_TICKS):1;
            double pressure=0; int totalWeight=0;
            for(Product x:g.products)if(x.unlocked&&!x.name.equals("담배")&&!x.name.equals("복권")){
                double ratio=(double)(effects&&day==0?salePrice(g,x,x.price):x.price)/x.base;
                pressure+=x.weight*Math.max(0,ratio-(certified(g)?1.7:1.3))*.4;totalWeight+=x.weight;
            }
            fraction*=totalWeight==0?1:1-pressure/totalWeight;
            result+=fraction*g.baseFixed()*Math.min(10,fixed)*Math.min(10,visitors)*(closed==0?0:1)*1.5*p.weight/weight*
                GameSystem.purchaseRate(actual/p.base,demand,certified(g));
        }
        return result;
    }
    static boolean categoryEffect(String type,String base,int id) {
        return type.equals(base+":drink")&&Arrays.asList(3,5,6,16,18,21).contains(id)||
            type.equals(base+":warm")&&(id==2||id==21)||
            type.equals(base+":snack")&&Arrays.asList(4,11,14,22).contains(id)||
            type.equals(base+":food")&&Arrays.asList(1,2,4,6,7,11,13,14,22,25,27,28).contains(id);
    }
    static long[] recommend(GameData g) { return recommend(g,true); }
    static long[] recommend(GameData g,boolean effects) {
        long[] q=new long[35], need=new long[35], costs=new long[35];
        double[] forecast=new double[35];
        if(g.factor("blocked")==0)return q;
        long budget=Math.max(0,g.money-g.cost());
        for(int i=0;i<35;i++){Product p=g.products[i]; forecast[i]=forecast(g,p,effects); costs[i]=unit(g,p); if(p.unlocked&&g.productFactor("blocked",p)!=0)
            need[i]=Math.min(1000000,Math.max(0,(long)Math.ceil(forecast[i])-p.stock));}
        while(budget>0){int best=-1; double coverage=Double.POSITIVE_INFINITY;
            for(int i=0;i<35;i++)if(q[i]<need[i]&&costs[i]<=budget){
                double c=(g.products[i].stock+q[i])/Math.max(1,forecast[i]);
                if(c<coverage){coverage=c;best=i;}}
            if(best<0)break; q[best]++;budget-=costs[best];
        } return q;
    }
    static String delta(long n,String suffix) { return n==0?"":" ("+(n>0?"+":"")+num(n)+suffix+")"; }
    static String priceChange(long base,long actual) {
        if(base==actual)return num(actual)+"원";
        return num(base)+"원 → "+num(actual)+"원 "+(actual<base?"SALE ":"")+String.format(Locale.KOREA,"%+.1f%%",100.0*(actual-base)/base);
    }
    static long saving(GameData g,long[] qty) { long n=0;for(int i=0;i<35;i++)n+=qty[i]*(g.products[i].buy-unit(g,g.products[i]));return n; }

    static final int[] REP_LEVELS={10,25,50,100,200,350,500};
    static final String[] REP_NAMES={"신규 편의점","동네 편의점","인기 편의점","지역 유명 편의점","우수 편의점","프리미엄 편의점","최고급 편의점"};
    static int repTier(GameData g){int i=0;while(i+1<REP_LEVELS.length&&g.rep>=REP_LEVELS[i+1])i++;return i;}
    static double repDiscount(GameData g){return g.rep>=500?.07:g.rep>=350?.05:g.rep>=200?.03:0;}
    static int positiveBonus(GameData g){return g.rep>=500?5:g.rep>=100?3:g.rep>=25?1:0;}
    static String repStatus(GameData g){int i=repTier(g);return REP_NAMES[i]+" · "+(i==REP_LEVELS.length-1?"최고 등급":"다음 "+REP_LEVELS[i+1]+" ("+(REP_LEVELS[i+1]-g.rep)+" 남음)")+" · 매입 할인 "+pct(repDiscount(g))+"%";}
    static long unit(GameData g, Product p) {
        return Math.max(1, Math.round(p.buy*g.factor("buy")*g.productFactor("buy", p)*(1-repDiscount(g))));
    }

    static long salePrice(GameData g, Product p, long configured) {
        if(p.name.equals("담배")||p.name.equals("복권"))return p.base;
        return Math.min(p.base*maxPrice(g)/100, Math.max(1, Math.round(configured*g.factor("price")*g.productFactor("price",p))));
    }
    static String priceInfo(GameData g, Product p, long configured) {
        long actual=salePrice(g,p,configured);
        return priceChange(configured,actual)+" · "+Math.round(100.0*actual/p.base)+"%";
    }
    static String comparison(GameData g) {
        return "방문객: "+num(g.baseFixed())+" → "+num(g.effectiveFixed())+"명\n운영비: "+num(g.baseCost())+" → "+num(g.cost())+"원";
    }
    static long priceIndex(GameData g) {
        long s=0, w=0;
        for(Product p:g.products)if(p.unlocked) {
            s+=Math.round(100.0*salePrice(g,p,p.price)/p.base)*p.weight;
            w+=p.weight;
        }
        return w==0?100:s/w;
    }

    static String daily(GameData.Daily d) {
        long[] v=d.values;
        return v[0]+"일차 · 마감 자금 "+num(v[8])+"원"+(v.length>12&&v[11]>=0?" · 대출 "+num(v[11])+
                "원 · 순자산(현금 기준) "+num(v[12])+"원":"")+" · 매출 "+num(v[3])+"원"+(v.length>10&&v[9]>=0?
                " · 평판 "+v[9]+" · 가격 "+v[10]+"%":"");
    }
}
