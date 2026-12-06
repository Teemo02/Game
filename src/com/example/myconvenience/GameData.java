package com.example.myconvenience;
import java.io.Serializable;
import java.util.*;
public class GameData implements Serializable {
    private static final long serialVersionUID=3419621295035463688L;
    int penaltyVersion=1;
    int expansionVersion=1, expansionStage;
    int boxDay, boxPreviousDay;
    long targetMoney=GameConfig.TARGET_MONEY;
    long goalMoney(){return GameConfig.validTarget(targetMoney)?targetMoney:GameConfig.TARGET_MONEY;}
    String modeName(){return unlimited?"무한 모드":"도전 모드 · "+GameConfig.targetName(goalMoney());}
    long debt=Debt.INITIAL, debtPaid, debtInterest, unpaidInterest;
    int overdueCount;
    long eventIncome, eventExpense, fulfilled, carry;
    long shortagePenalty;
    double pricePenalty;
    int safeDays;
    boolean reputationLost;
    boolean eventOccurred;
    ArrayList<History> history=new ArrayList<>();
    ArrayList<Daily> daily=new ArrayList<>();
    ArrayList<String> messages=new ArrayList<>();
    static class History implements Serializable {
        private static final long serialVersionUID=-5493634843743486016L;
        int id, day, choice, rep;
        long cash;
        History(int i, int d, int c, long m, int r) {
            id=i;
            day=d;
            choice=c;
            cash=m;
            rep=r;
        }
    }

    static class Daily implements Serializable {
        private static final long serialVersionUID=-8350818723422736196L;
        long[] values;
        Daily(long... v) {
            values=v;
        }
    }

    int actualRepLoss(int amount) {
        return rep<50?0:Math.min(Math.max(0, rep-10), Math.max(0, amount));
    }

    void reduceRep(int amount, String reason) {
        if(amount<=0)return;
        reputationLost=true;
        safeDays=0;
        int loss=actualRepLoss(amount);
        rep-=loss;
        if(loss>0)log(reason+" · 평판 "+loss+" 감소");
        else log(reason+" · 평판 보호 적용");
    }

    void normalizeSave() {
        if(penaltyVersion==0) {
            shortagePenalty=0;
            pricePenalty=0;
            penaltyVersion=1;
        }
        rep=Math.max(10, rep);
        if(history==null)history=new ArrayList<>();
        if(daily==null)daily=new ArrayList<>();
        if(messages==null)messages=new ArrayList<>();
        if(records==null)records=new ArrayList<>();
        if(effects==null)effects=new ArrayList<>();
        effects.removeIf(e->e.factor<1&&e.type.equals("visitors")&&Arrays.asList(5,62,63,68,69,71,72).contains(e.eventId)&&!(e.eventId==69&&choice!=null&&choice[69]==3));
        // Rebuild only contract bonuses; leave other permanent and temporary effects intact.
        effects.removeIf(e->e.days<0&&(e.type.equals("visitors")||e.type.equals("demand"))
                && Arrays.stream(products).anyMatch(p->p.event!=0&&p.event==e.eventId));
        for(Product p:products)if(p.unlocked&&EventBalance.rewardType(p)!=null) {
            Effect e=new Effect(EventBalance.rewardType(p),EventBalance.rewardFactor(p),-1);
            e.eventId=p.event;
            effects.add(e);
        }
        effects.removeIf(e->e.type.equals("visitors")&&e.factor<1&&e.days>0&&
                ((e.eventId==29&&choice!=null&&choice[29]==1)||(e.eventId==30&&choice!=null&&choice[30]==2)
                ||(e.eventId==32&&choice!=null&&choice[32]==2)||(e.eventId==74&&choice!=null&&choice[74]==2)));
        if(expansionVersion==0){
            expansionStage=choice!=null&&choice.length>87&&choice[87]==1?2:choice!=null&&choice.length>87&&choice[87]==2?1:0;
            expansionVersion=1;
        }
        expansionStage=Math.max(0,Math.min(2,expansionStage));
        targetMoney=goalMoney();
        if(last==null)last=new int[EventData.N.length];
        else last=Arrays.copyOf(last, EventData.N.length);
        if(choice==null)choice=new int[EventData.N.length];
        else choice=Arrays.copyOf(choice, EventData.N.length);
    }

    void log(String s) {
        message=s;
        messages.add(day+"일차 · "+s);
    }

    boolean chose(int id, int c) {
        for(History h:history)if(h.id==id&&h.choice==c)return true;
        return choice[id]==c;
    }

    long money=GameConfig.START_MONEY, revenue, totalRevenue, totalVisitors, totalSold, purchases,
            totalPurchases, totalCost, playTime, visitors, demand, sales;
    int day=1, rep=GameConfig.START_REPUTATION, speed=1, tick=0, target, eventTick=-1, pending=0, eventCount;
    boolean unlimited, ended, win, lottery;
    String reason="", message="편의점 영업을 시작했습니다.";
    Product[] products=Product.create();
    int[] last=new int[EventData.N.length], choice=new int[EventData.N.length];
    ArrayList<String> records=new ArrayList<>();
    ArrayList<Effect> effects=new ArrayList<>();
    static class Effect implements Serializable {
        private static final long serialVersionUID=-7852601291123611287L;
        String type;
        double factor;
        int days, eventId, targetId, drawIndex;
        Effect(String t, double f, int d) {
            type=t;
            factor=f;
            days=d;
        }
    }
    double factor(String t) {
        double v=1;
        for(Effect e:effects)if(e.type.equals(t)&&e.targetId==0)v*=e.factor;
        return Math.max(0, Math.min(t.equals("cost")?1.30:10, v));
    }
    double productFactor(String t, Product p) {
        double n=1;
        int id=java.util.Arrays.asList(products).indexOf(p)+1;
        for(Effect e:effects)if(e.type.equals(t)&&e.targetId==id)n*=e.factor;
        if(java.util.Arrays.asList(3, 5, 6, 16, 18, 21).contains(id))n*=factor(t+":drink");
        if(id==2||id==21)n*=factor(t+":warm");
        if(java.util.Arrays.asList(4, 11, 14, 22).contains(id))n*=factor(t+":snack");
        if(java.util.Arrays.asList(1, 2, 4, 6, 7, 11, 13, 14, 22, 25, 27, 28).contains(id))n*=factor(t+
                ":food");
        return n;
    }

    long baseFixed() { return Math.round(75*Math.pow(rep/10.0, 1.25)); }

    long baseCost() { return GameConfig.DAILY_COST+baseFixed()*GameConfig.visitorCost(day); }

    long effectiveFixed() {
        return Math.round(fixed()*factor("visitors")*StockStatus.visitorFactor(this)*GameSystem.priceVisitorFactor(this)*(factor("closed")==0?0:1));
    }

    long fixed() {
        return Math.round(75*Math.pow(rep/10.0, 1.25)*factor("fixed"));
    }

    long stock() {
        long n=0;
        for(Product p:products)n+=p.stock;
        return n;
    }

    long average() {
        return day==1?0:(totalVisitors-visitors)/(day-1);
    }

    long cost() {
        long n=Math.round((GameConfig.DAILY_COST+Math.max(0L,
                fixed())*GameConfig.visitorCost(day))*factor("cost"));
        for(Effect e:effects)if(e.type.equals("taxPayment"))n+=Math.round(e.factor);
        return n;
    }
}
