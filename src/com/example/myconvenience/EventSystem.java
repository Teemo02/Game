package com.example.myconvenience;
import java.util.*;
public class EventSystem {
    static boolean hasContract(GameData g) {
        for(Product p:g.products)if(p.event!=0&&p.unlocked)return true;
        return false;
    }

    static boolean once(int id) {
        for(Product p:Product.create())if(p.event==id)return false;
        return Arrays.asList(38, 49, 84, 86, 94, 1, 7, 16, 18, 39, 55, 59, 65, 88, 91, 92, 93, 97, 99, 100).contains(id);
    }

    // Adverse incidents with fixed cash response costs; optional investments are excluded.
    static boolean affordableIncident(GameData g, int id) {
        if(g.money>=10000000L || EventBalance.forced(id))return true;
        switch(id) {
            case 3:case 4:case 11:case 21:case 22:case 24:case 27:case 29:
            case 30:case 31:case 32:case 33:case 34:case 35:case 36:case 41:
            case 66:case 71:case 72:case 74:case 75:case 79:case 96:break;
            default:return true;
        }
        long fixed=0;
        for(Event e:EventData.options(g,id,new Random(0))) {
            if(e.product<0)fixed=Math.max(fixed,EventData.cost(e));
        }
        return fixed==0 || (g.money/4>=fixed && g.money-fixed>=g.cost());
    }

    static int expansionOffer(GameData g){
        if(g.expansionStage>=2)return 0;
        for(int id:new int[]{87,102}){
            int level=EventData.expansionLevel(id);
            if(EventData.expansionReady(g,level)&&(g.last[id]==0||g.day-g.last[id]>=7))return id;
        }
        return 0;
    }
    static Set<Integer> recentEvents(GameData g){
        ArrayList<Integer> seen=new ArrayList<>();
        for(int id=1;id<=EventData.MAX_ID;id++)if(g.last[id]>0&&id!=101)seen.add(id);
        seen.sort(Comparator.<Integer>comparingInt(id->g.last[id]).reversed().thenComparingInt(id->id));
        return new HashSet<>(seen.subList(0,Math.min(5,seen.size())));
    }
    static boolean contractEvent(int id){for(Product p:Product.create())if(p.event==id)return true;return false;}
    static int pick(GameData g, Random r) {
        if(Debt.collectionDue(g))return 101;
        if(g.day>=25&&g.rep>=15&&!Improvements.certified(g)&&g.last[58]==0)return 58;
        int expansion=expansionOffer(g);
        if(expansion!=0)return expansion;
        ArrayList<Integer> a=new ArrayList<>();
        Set<Integer> recent=recentEvents(g);
        for(int id=1; id<=EventData.MAX_ID; id++) {
            if(id==87||id==101||id==102)continue;
            if(id==113&&!g.products[20].unlocked)continue;
            if(!affordableIncident(g,id))continue;
            if(g.last[id]>0&&(once(id)||g.day-g.last[id]<15))continue;
            if(recent.contains(id))continue;
            if(Debt.major(id)) {
                boolean majorRecent=false;
                for(int x:new int[] {
                    54, 67, 80, 98
                })if(g.last[x]>0&&g.day-g.last[x]<10)majorRecent=true;
                if(majorRecent)continue;
            }
            if(id==23&&!Improvements.excess(g))continue;
            if(id==22&&Arrays.stream(g.products).noneMatch(p->p.unlocked&&p.stock==0)||id==56&&
                    g.stock()<EventData.orderQuantity(g,100)||((id==39||id==59)&&g.day<10)||id==7&&g.day<10||id==57&&g.day<5||id==
                    55&&g.rep<80||id==99&&g.rep<150||id==100&&g.day<70||id==91&&!g.chose(61, 1)||id==92&&
                    !g.chose(2, 1)&&!g.chose(2, 2)||id==95&&!g.chose(9, 2)||id==97&&(!g.chose(37, 1)&&
                    !g.chose(37, 2))||id==96&&!hasContract(g)||id==77&&!hasContract(g))continue;
            boolean contract=false, eligible=false;
            for(Product p:g.products)if(p.event==id) {
                contract=true;
                if(!Debt.contractRestricted(g)&&!p.unlocked&&g.rep>=p.rep&&g.money>=EventBalance.contractCost(g,
                        p)&&(!p.name.equals("명절 선물 세트")||g.products[16].unlocked))eligible=true;
            }
            if(contract&&!eligible)continue;
            int w=Arrays.asList(38,49,84,86,94).contains(id)&&g.day<=60&&g.money<3000000L?(g.day<=30?25:20):id==71?Math.max(1, (int)(10*g.factor("counterfeit"))):(id==28||id==64)?Math.max(1,
                    (int)(10*g.factor("security"))):id==23&&g.stock()<6*Arrays.stream(g.products).filter(p->p.unlocked).mapToDouble(p->Improvements.expected(g,p)).sum()?4:eligible?4:Arrays.asList(7, 57).contains(id)?1:Arrays.asList(91,92,95,97).contains(id)?4:
                    Arrays.asList(54, 67, 80, 98).contains(id)?2:10;
            if(EventArtwork.mood(id).equals("positive"))w+=Improvements.positiveBonus(g);
            if(eligible&&g.rep>=100)w+=2;
            if(g.last[id]==0)w*=2;
            for(int j=0; j<w; j++)a.add(id);
        }
        return a.isEmpty()?0:a.get(r.nextInt(a.size()));
    }

    static void apply(GameSystem s, Event o, int index) {
        GameData g=s.g;
        if(!Debt.allowed(g, o))return;
        int id=g.pending;
        long before=g.money;
        int oldRep=g.rep;
        int effectStart=g.effects.size();
        if(o.borrow)Debt.charge(g, -o.cash);
        else g.money+=o.cash;
        if(o.rep<0) {
            g.reputationLost=true;
            g.safeDays=0;
        }
        if(o.newDebt>0) {
            g.debt=Debt.add(g.debt, o.newDebt);
            g.log("사건 신규 대출 +"+Improvements.num(o.newDebt)+"원");
        }
        if(o.rep<0)g.reduceRep(-o.rep, "특별 사건");
        else g.rep+=o.rep;
        if(o.product>=0){g.products[o.product].unlocked=true;g.products[o.product].newUnlock=true;}
        switch(o.type) {
            case "mysteryBox":
                int reward=s.random.nextInt(3);
                GameData.Effect surprise=new GameData.Effect(reward==0?"demand":reward==1?"buy":"cost",reward==0?1.2:reward==1?.9:1.1,5);
                g.effects.add(surprise);g.log("랜덤 경영 상자 · "+Improvements.effect(surprise.type,surprise.factor,surprise.days));break;
            case "kindness":
                int outcome=s.random.nextInt(3);
                if(outcome==0){g.money+=300000;g.log("나눔의 보답 · 300,000원");}
                else if(outcome==1){g.rep+=3;g.log("나눔의 보답 · 평판 +3");}
                else g.log("대가 없이 도움을 주었습니다.");
                break;
            case "expand":
                g.expansionStage=(int)o.factor;
                g.log("편의점 "+g.expansionStage+"차 확장 완료 · 매장 공간 및 진열대 확대");
                break;
            case "targetBulk":
                Product ordered=g.products[o.targetId-1];
                long amount=(long)o.factor, value=amount*EventData.orderUnit(o,ordered);
                ordered.request(g.day,amount);ordered.recordSale(g.day,amount,value);ordered.stock-=amount;ordered.sold+=amount;ordered.salesRevenue+=value;g.sales+=amount;g.totalSold+=amount;
                g.revenue+=value;g.totalRevenue+=value;g.money+=Math.round(value*g.factor("share"));
                break;
            case "collectionPay":Debt.collectionPay(g,-o.cash);break;
            case "recall":case "refund":Product selected=null;
            for(Product p:g.products)if(p.stock>0&&(selected==null||p.stock>selected.stock))selected=p;
            for(Product p:g.products) {
                if(p!=selected)continue;
                long n=(long)Math.ceil(p.stock*o.factor);
                p.stock-=n;
                if(o.type.equals("refund"))g.money+=n*p.buy;
            }
            break;
            case "donate":case "foodDonate":long budget=(long)o.factor;
            for(Product p:g.products) {
                if(o.type.equals("foodDonate")&&!p.name.matches(".*(김밥|라면|도시락|샌드위치|과자|우유|베이커리).*"))continue;
                long n=Math.min(p.stock, budget/p.base);
                p.stock-=n;
                budget-=n*p.base;
            }
            if(o.rep>0)g.rep=Math.max(10, oldRep+(int)Math.floor(o.rep*(o.factor-budget)/o.factor));
            break;
            case "sample":ArrayList<Product> unlocked=new ArrayList<>();
            for(Product p:g.products)if(p.unlocked&&p.event!=0)unlocked.add(p);
            if(!unlocked.isEmpty())unlocked.get(s.random.nextInt(unlocked.size())).acquire(30,0);
            break;
            case "cash":g.money=Math.round(g.money*o.factor);
            break;
            case "stock":for(Product p:g.products)p.stock=(long)(p.stock*o.factor);
            break;
            case "stockadd":for(Product p:g.products)if(p.unlocked&&p.stock==0) {
                p.acquire((long)o.factor,0);
                break;
            }
            break;
            case "bulk":long left=(long)o.factor;
            for(Product p:g.products) {
                if(!p.unlocked)continue;
                long n=Math.min(left, p.stock);
                p.stock-=n;
                p.sold+=n;
                g.sales+=n;
                g.totalSold+=n;
                long unit=EventData.orderUnit(o,p);
                p.request(g.day,n);p.recordSale(g.day,n,n*unit);p.salesRevenue+=n*unit;
                g.money+=Math.round(n*unit*g.factor("share"));
                g.revenue+=n*unit;
                g.totalRevenue+=n*unit;
                left-=n;
            }
            break;
            case "lottery":g.money-=EventData.cost(o);
            for(int i=0; i<(int)o.factor; i++)if(s.lotteryReward()||s.random.nextInt(543004)==0) {
                g.money+=2000000000L;
                long settlement=Math.min(g.money, g.debt);
                g.money-=settlement;
                g.debt-=settlement;
                Debt.settleInterest(g, settlement);
                g.debtPaid=Debt.add(g.debtPaid, settlement);
                g.log("복권 당첨금으로 대출금 "+Improvements.num(settlement)+"원 상환");
                g.lottery=true;
                s.end(true, "뜻밖의 행운");
                break;
            }
            break;
            case "tax":g.effects.add(new GameData.Effect("taxPayment", Math.round(g.money*o.factor/5), 5));
            break;
            default:if(o.days!=0)g.effects.add(new GameData.Effect(o.type, o.factor, o.days));
        }
        for(GameData.Effect ef:o.extra) {
            if(ef.days!=0)g.effects.add(new GameData.Effect(ef.type, ef.factor, ef.days));
            else if(ef.type.equals("cash"))g.money=Math.round(g.money*ef.factor);
            else if(ef.type.equals("stock"))for(Product p:g.products)p.stock=(long)(p.stock*ef.factor);
        }
        g.choice[id]=o.product>=0?100+o.product:index+1;
        if(id==2&&o.label.equals("외상 허용"))g.choice[id]=1;
        else if(id==2&&o.label.equals("할인"))g.choice[id]=2;
        else if(id==2&&o.label.equals("거절"))g.choice[id]=3;
        for(int j=effectStart; j<g.effects.size(); j++) {
            g.effects.get(j).eventId=id;
            g.effects.get(j).targetId=o.targetId;
        }
        long delta=g.money-before;
        if(!o.type.equals("bulk")&&!o.type.equals("targetBulk")) {
            if(delta>=0)g.eventIncome+=delta;
            else g.eventExpense-=delta;
        }
        g.history.add(new GameData.History(id, g.day, g.choice[id], delta, g.rep-oldRep));
        g.log(EventData.N[id]+" : "+(o.forced?(o.rate>0?"피해 "+Improvements.pct(o.rate)+"% · ":"피해 · ")+
                Improvements.num(-o.cash)+"원 손실":o.label));
        if(g.rep<oldRep) {
            g.reputationLost=true;
            g.safeDays=0;
        }
        for(int j=effectStart;j<g.effects.size();j++){ GameData.Effect e=g.effects.get(j); g.log("효과 시작 · "+Improvements.effect(e.type,e.factor,e.days)); }
        g.pending=0;
        s.check();
    }
}
