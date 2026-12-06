package com.example.myconvenience;
import java.util.*;
public class GameSystem {
    final GameData g;
    final Random random=new Random();
    java.util.function.BooleanSupplier galleryReward=()->false;
    boolean lotteryReward(){return galleryReward.getAsBoolean();}
    int chance=GameConfig.EVENT_CHANCE;
    GameSystem(GameData d) {
        g=d;
    }

    void startDay() {
        g.eventOccurred=false;
        g.target=(int)Math.min(1000000, Math.round(g.fixed()*(.8+random.nextDouble()*.4)));
        g.eventTick=(Debt.collectionDue(g)||EventSystem.expansionOffer(g)!=0||random.nextInt(100)<chance)?1+random.nextInt(GameConfig.DAY_TICKS-2):-1;
    }

    void tick() {
        if(g.ended||g.pending!=0)return;
        if(lotteryReward()&&!g.eventOccurred&&g.money>=5000&&(g.eventTick<=g.tick||g.eventTick<0))g.eventTick=g.tick+1;
        g.tick++;
        if(g.tick==g.eventTick&&!g.eventOccurred) {
            g.pending=lotteryReward()&&g.money>=5000?57:EventSystem.pick(g, random);
            if(g.pending!=0) {
                g.eventOccurred=true;
                g.eventCount++;
                g.last[g.pending]=g.day;
                g.log("특별 사건: "+EventData.N[g.pending]);
                g.tick--; // Resume the interrupted sales interval after choosing.
                return;
            }
        }
        long count=g.factor("closed")==0?0:Math.max(0,
                Math.round(g.target*g.factor("visitors")*g.tick/(double)GameConfig.DAY_TICKS)-Math.round(g.target*g.factor("visitors")*(g.tick-1)/(double)GameConfig.DAY_TICKS));
        double adjusted=count*StockStatus.visitorFactor(g)*priceVisitorFactor(g);
        count=(long)adjusted+(random.nextDouble()<adjusted-Math.floor(adjusted)?1:0);
        if(g.factor("closed")!=0) {
            g.shortagePenalty+=StockStatus.repLoss(g);
            g.pricePenalty+=pricePressure(g);
        }
        for(long i=0; i<count; i++) {
            g.visitors++;
            g.totalVisitors++;
            if(g.factor("closed")!=0) {
                int n=random.nextInt(10);
                for(int j=0; j<(n<6?1:n<9?2:3); j++) {
                    g.demand++;
                    sell();
                }
            }
        }
        dailyLife(count);
        check();
        if(g.ended)return;
        if(g.tick>=GameConfig.DAY_TICKS)endDay();
    }

    void sell() {
        int sum=0;
        for(Product p:g.products)if(p.unlocked)sum+=p.weight;
        int n=random.nextInt(sum);
        Product p=null;
        for(Product x:g.products)if(x.unlocked) {
            n-=x.weight;
            if(n<0) {
                p=x;
                break;
            }
        }
        if(p==null)return;
        Product requested=p;
        if(p.stock==0){
            long quoted=Improvements.salePrice(g,p,p.price);
            if(random.nextDouble()<=purchaseRate((double)quoted/p.base,g.factor("demand")*g.productFactor("demand",p),Improvements.certified(g)))p.request(g.day,1);
        }
        if(p.stock==0&&random.nextDouble()<Math.min(1, .3*g.factor("substitute"))) {
            for(int i=0; i<35; i++) {
                Product x=g.products[random.nextInt(35)];
                if(x.unlocked&&x.stock>0&&x.price<=x.base*1.1&&similar(p, x)) {
                    p=x;
                    break;
                }
            }
        }
        if(p.stock==0)return;
        long price=Improvements.salePrice(g, p, p.price);
        if(random.nextDouble()>purchaseRate((double)price/p.base,
                g.factor("demand")*g.productFactor("demand", p), Improvements.certified(g)))return;
        if(p==requested)p.request(g.day,1);
        g.fulfilled++;
        p.stock--;
        if(p.stock==10)g.log(p.name+" 재고 부족 (10개 남음)");
        if(p.stock==0)g.log(p.name+" 품절");
        p.sold++;
        p.salesRevenue+=price;
        p.recordSale(g.day,1,price);
        g.sales++;
        g.totalSold++;
        g.money+=Math.round(price*g.factor("share"));
        g.revenue+=price;
        g.totalRevenue+=price;
    }

    static double purchaseRate(double ratio, double demand) {
        return purchaseRate(ratio,demand,false);
    }
    static double purchaseRate(double ratio,double demand,boolean certified) {
        double[] rates=certified?new double[]{.90,.90,.90,.89,.88,.87,.86,.85,.84,.82,.80,.78,.75,.72,.68,.64,.59,.53,.47,.41,.35}:new double[]{.90,.90,.90,.89,.88,.86,.84,.81,.78,.74,.70};
        double rate;
        if(ratio<1)rate=Math.min(1, .9+(1-ratio)*.5);
        else {
            double x=Math.max(0, Math.min(rates.length-1, (ratio-1)*20));
            int i=Math.min(rates.length-2, (int)x);
            rate=rates[i]+(rates[i+1]-rates[i])*(x-i);
        }
        return Math.min(1, rate*Math.max(0, demand));
    }

    static double pricePressure(GameData g) {
        double max=0, weight=0;
        for(Product p:g.products)if(p.unlocked&&!p.name.equals("담배")&&!p.name.equals("복권")) {
            double ratio=(double)Improvements.salePrice(g,p,p.price)/p.base;
            max+=p.weight*Math.max(0,ratio-(Improvements.certified(g)?1.7:1.3))*.4; weight+=p.weight;
        }
        return weight==0?0:max/weight;
    }

    static double priceVisitorFactor(GameData g) {
        return 1-pricePressure(g);
    }

    static boolean similar(Product a, Product b) {
        return a!=b&&a.base<=2L*b.base&&b.base<=2L*a.base&&category(a).equals(category(b));
    }

    static String category(Product p) {
        String n=p.name;
        if(n.matches(".*(생수|음료|우유|커피|드링크).*"))return "drink";
        if(n.matches(".*(김밥|라면|도시락|샌드위치|치킨|냉동식품).*"))return "meal";
        if(n.matches(".*(과자|디저트|아이스크림|베이커리).*"))return "snack";
        if(n.matches(".*(맥주|소주|와인).*"))return "alcohol";
        return n;
    }

    void check() {
        if(g.money<=0&&(g.stock()==0||g.fixed()==0)) {
            end(false, "경영을 지속할 수 없습니다.");
        } else if(!g.unlimited&&g.money>=g.goalMoney()&&g.debt==0)end(true, "목표 자금을 달성했습니다.");
    }

    void end(boolean win, String reason) {
        g.ended=true;
        g.win=win;
        g.reason=reason;
    }

    void endDay() {
        long c=g.cost();
        if(g.money<c) {
            end(false, "운영 비용을 감당하지 못했습니다.");
            return;
        }
        g.money-=c;
        g.totalCost+=c;
        Debt.closeDay(g);
        int loss=(int)Math.floor(g.rep*g.shortagePenalty/(100.0*GameConfig.DAY_TICKS));
        if(loss>0)g.reduceRep(loss, "품절 누적 불이익");
        double pressure=g.pricePenalty/GameConfig.DAY_TICKS;
        int priceLoss=pressure>=(Improvements.certified(g)?.119:.079)?1:0;
        if(priceLoss>0&&g.rep>=50)g.reduceRep(priceLoss, "가격 인상 불이익");
        if(g.reputationLost||g.factor("closed")==0)g.safeDays=0;
        else if(++g.safeDays>=7) {
            g.rep++;
            g.safeDays=0;
            g.log("7일 연속 무사 영업 달성 · 평판 +1");
        }
        g.reputationLost=false;
        g.pricePenalty=0;
        g.shortagePenalty=0;
        g.records.add(g.day+"일차 | 방문 "+g.visitors+"명 | 매출 "+g.revenue+"원 | 매입 "+g.purchases+"원 | 운영비 "+c+"원");
        g.daily.add(new GameData.Daily(g.day, g.visitors, g.sales, g.revenue, g.purchases, c,
                g.eventIncome, g.eventExpense, g.money, g.rep, Improvements.priceIndex(g), g.debt,
                g.money-g.debt));
        g.log("하루 영업 종료 · 방문객 "+g.visitors+"명 · 매출 "+g.revenue+"원 · 평판 "+g.rep);
        g.log("방문객 기준 "+Improvements.num(g.baseFixed())+"명 → 효과 적용 "+Improvements.num(g.effectiveFixed())+"명 · 실제 "+Improvements.num(g.visitors)+"명");
        g.eventIncome=g.eventExpense=0;
        chance=g.eventOccurred?GameConfig.EVENT_CHANCE:Math.min(100, chance+GameConfig.EVENT_INCREMENT);
        for(GameData.Effect e:g.effects)if(e.days==1)g.log("효과 종료 · "+EventData.effectName(e.type));
        g.effects.removeIf(e->e.days>0&&--e.days==0);
        g.day++;
        g.tick=0;
        g.visitors=g.sales=g.demand=g.fulfilled=g.revenue=g.purchases=0;
        startDay();
        check();
    } // 일상 기록은 특별 사건 및 경제 계산과 독립적으로 처리한다.
    private final Random lifeRandom=new Random();
    private static final String[] QUIET= {
        "손님이 없어 청소를 했습니다.", "진열대를 정리했습니다.", "유리문에 묻은 얼룩을 닦았습니다.", "계산대 주변을 정돈했습니다.", "상품의 유통기한을 확인했습니다.",
                "냉장고의 온도를 확인했습니다.", "매장 바닥을 쓸었습니다.", "가격표가 잘 붙어 있는지 확인했습니다.", "창밖을 바라보며 잠시 쉬었습니다.",
                "편의점 앞을 지나가는 사람들을 바라보았습니다.", "길고양이 한 마리가 편의점 앞에 찾아왔습니다.", "작은 새가 편의점 앞에 앉았습니다.",
                "빈 상자를 정리했습니다.", "상품 진열 상태를 살펴보았습니다.", "매장 조명을 확인했습니다.", "출입문 주변을 정리했습니다.",
                "계산대의 영수증 용지를 확인했습니다.", "쓰레기통을 비웠습니다.", "매장 안을 환기했습니다.", "상품 포장 상태를 살펴보았습니다.",
                "창문을 닦았습니다.", "진열대의 먼지를 털었습니다.", "매장 안내문을 정리했습니다.", "바깥 풍경을 잠시 구경했습니다.",
                "조용한 시간에 매장을 둘러보았습니다."
    };
    private static final String[] CUSTOMERS= {
        "손님과 대화를 주고받았습니다.", "손님이 반갑게 인사를 건넸습니다.", "손님에게 상품 위치를 안내했습니다.", "손님이 상품을 고르며 한참을 고민했습니다.",
                "손님과 가벼운 안부 인사를 나누었습니다.", "손님이 추천할 만한 상품을 물었습니다.", "손님에게 주변 길을 안내했습니다.",
                "손님이 매장이 깔끔하다고 칭찬했습니다.", "손님이 감사 인사를 건넸습니다.", "손님과 날씨에 관한 이야기를 나누었습니다.",
                "손님이 새로운 상품에 관심을 보였습니다.", "손님이 진열대를 천천히 둘러보았습니다.", "손님이 상품에 대해 질문했습니다.",
                "손님과 동네 이야기를 나누었습니다.", "손님이 웃으며 인사하고 돌아갔습니다.", "손님이 편의점 위치를 잘 찾았다고 이야기했습니다.",
                "손님이 상품을 비교하며 고민했습니다.", "손님에게 필요한 물건을 찾도록 도와주었습니다.", "손님이 매장 분위기가 좋다고 이야기했습니다.",
                "손님과 짧은 농담을 주고받았습니다.", "손님이 다음에 또 오겠다고 인사했습니다.", "손님이 상품의 가격을 물었습니다.",
                "손님이 진열된 상품을 유심히 살펴보았습니다.", "손님과 하루 일과에 관한 이야기를 나누었습니다.", "손님이 친절하게 인사를 건넸습니다."
    };
    void dailyLife(long count) {
        if(g.factor("closed")==0 || (g.tick!=GameConfig.DAY_TICKS/3 && g.tick!=GameConfig.DAY_TICKS*2/3)
                || !lifeRandom.nextBoolean())return;
        ArrayList<String> pool=new ArrayList<>();
        if(count==0)Collections.addAll(pool, QUIET);
        else Collections.addAll(pool, CUSTOMERS);
        if(count>0 && g.day>1 && g.fixed()>0 && g.rep>GameConfig.START_REPUTATION)pool.add("단골이 생겼습니다.");
        // 최근 기록과 중복되는 문구 및 이미 기록한 첫 단골 문구는 제외한다.
        for(int i=Math.max(0, g.messages.size()-20); i<g.messages.size(); i++) {
            String line=g.messages.get(i);
            pool.removeIf(v->line.endsWith(" · "+v));
        }
        if(g.messages.stream().anyMatch(v->v.endsWith(" · 단골이 생겼습니다.")))pool.remove("단골이 생겼습니다.");
        if(!pool.isEmpty())g.log(pool.get(lifeRandom.nextInt(pool.size())));
    }
}
