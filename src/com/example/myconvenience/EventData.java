package com.example.myconvenience;
import java.util.*;
public class EventData {
    static final String[] N=("|잊고 있던 예금 발견|단골손님의 부탁|자동차 고장|상품 환불 요청|손님의 지갑 분실|미성년자의 주류 구매|예상치 " +
            "못한 상속|해외 과자 수입업체 방문|경쟁점 등장|경쟁점 할인 행사|계단에서 넘어짐|지역 행사|학생들 사이의 " +
            "유행|직장인들의 아침 식사|SNS에서 유행하는 디저트|임대인의 배려|유통기한 임박|우수 거래처 선정|매입 단가 " +
            "상승|공급업체 할인 제안|과로로 인한 몸살|인기 상품 품절|재고 과잉|상품 리콜 발생|지역화폐 사용처 선정|전기요금 " +
            "인상|정전 발생|상품 도난|카드 단말기 고장|위생 점검|임대료 인상|휴대전화 파손|악천후|폭염 발생|한파 " +
            "발생|편의점 유리창 파손|지역 봉사 활동|지역 소상공인 지원금 선정|인근 아파트 입주 시작|편의점 인수 제안|폭설|장마|태풍 " +
            "접근|생활용품 업체의 제안|야간 고객의 요청|지역 농가의 방문|크리스마스|건강식품 업체의 방문|주민 추천 우수 점포 선정|여행객의 " +
            "증가|복권 판매점 모집|에어컨 고장|유명 유튜버 방문|매장 화재|투자자의 제안|기업의 대량 주문|인생 역전의 " +
            "기회|우수 편의점 선정|버스 정류장 이전|고급 커피 업체의 제안|배고픈 학생|길을 잃은 아이|노인의 도움 " +
            "요청|편의점 강도 사건|세금 환급|고객의 매장 내 부상|차량의 편의점 돌진|손님 간의 다툼|취객의 소란|길고양이의 " +
            "방문|위조지폐 발견|계산 실수|매장 누수|출입문 파손|인근 도로 공사|공급업체 부도|공급업체의 무료 샘플|세금 추가 " +
            "납부 통지|해충 발견|매장 침수|유명 제과점과의 협업|배달 서비스 제안|경기 침체|상인회 우수 점포 포상|유명 브랜드와의 " +
            "협업|단골 고객의 감사와 후원|편의점 1차 확장 제안|무인 계산대 도입 제안|친환경 업체의 방문|고급 식품 공급 계약|돌아온 " +
            "학생|단골손님의 보답|친구의 빚 상환|지역 행사 물품 납품|광고의 성공|장기 계약의 위기|지역사회의 감사|지진 " +
            "발생|성공한 사업가의 방문|초심을 돌아보다|대출 상환 독촉|편의점 2차 확장 제안|돼지고기 소비 위축|직장인 도시락 단체 주문|지역 체육대회 생수 주문|학교 간식 단체 주문|우유 공급 과잉|폭염 아이스크림 특수|야간 컵라면 유행|탄산음료 원가 상승|지역 축제 삼각김밥 주문|친환경 캠페인|인근 사무실 커피 수요|랜덤 경영 상자|수상한 거래 제안|이웃을 위한 나눔").split("\\|", -1);
    static final int MAX_ID=N.length-1, NORMAL_COUNT=MAX_ID-1;
    static int expansionLevel(int id){return id==87?1:id==102?2:0;}
    static int expansionRep(int level){return level==1?25:60;}
    static int expansionDay(int level){return level==1?20:45;}
    static long expansionCost(int level){return level==1?2000000L:6000000L;}
    static boolean expansionReady(GameData g,int level){
        return g.expansionStage==level-1&&g.rep>=expansionRep(level)&&g.day>=expansionDay(level)
            &&g.money>=expansionCost(level)&&!Debt.contractRestricted(g);
    }
    static Event targeted(String label,int product,String type,double factor,int days){
        Event e=e(label,0,0,type,factor,days);e.targetId=product+1;return e;
    }
    static int orderTier(long money){
        long[] limits={5000000L,10000000L,30000000L,50000000L,100000000L,500000000L};
        int tier=0;while(tier<limits.length&&money>=limits[tier])tier++;return tier;
    }
    static long orderQuantity(GameData g,int base){
        return Math.round(base*new double[]{1,1.5,2,3,4,5,10}[orderTier(g.money)]);
    }
    static Event bulkOrder(GameData g,int product,int base){
        long quantity=orderQuantity(g,base);
        int tier=orderTier(g.money);
        Event x=new Event((product<0?"상품":g.products[product].name)+" "+quantity+"개 납품",0,
                new int[]{3,4,5,6,7,8,10}[tier],product<0?"bulk":"targetBulk",quantity,0);
        x.targetId=product+1;x.orderMultiplier=4+tier;
        return x;
    }
    static long orderUnit(Event o,Product p){return p.base*(long)o.orderMultiplier;}
    static long orderRevenue(GameData g,Event o,boolean net){
        long left=(long)o.factor,total=0;
        for(Product p:g.products){
            if(o.targetId>0&&p!=g.products[o.targetId-1])continue;
            if(!p.unlocked)continue;
            long n=Math.min(left,p.stock);
            long value=n*orderUnit(o,p);total+=net?Math.round(value*g.factor("share")):value;left-=n;
            if(left==0)break;
        }
        return total;
    }
    static void order(ArrayList<Event> a,GameData g,int product,int quantity){
        a.add(bulkOrder(g,product,quantity));
        a.add(o("이번 주문 거절",0,0));
    }
    static Event o(String l, long c, int r) {
        return new Event(l, c*10000, r, "", 1, 0);
    }

    static Event e(String l, long c, int r, String t, double f, int d) {
        return new Event(l, c*10000, r, t, f, d);
    }

    static Event plus(Event o, String t, double f, int d) {
        o.extra.add(new GameData.Effect(t, f, d));
        return o;
    }

    static String describe(Event o) {
        StringBuilder b=new StringBuilder();
        if(o.product>=0)b.append(Improvements.product(Product.create()[o.product])).append(" · ");
        if(o.rep!=0)b.append("평판 ").append(o.rep>0?"+":"").append(o.rep).append(" · ");
        if(!o.type.isEmpty()&&!o.type.equals("collectionPay"))b.append(Improvements.effect(o.type, o.factor, o.days));
        for(GameData.Effect e:o.extra)b.append(" · ").append(Improvements.effect(e.type, e.factor, e.days));
        return b.toString();
    }

    static String details(GameData g, Event o) {
        ArrayList<String> lines=new ArrayList<>();
        if(o.product>=0){Product p=g.products[o.product];lines.add("[계약 조건]");lines.add("필요 평판 "+p.rep+" · 현재 "+g.rep+" · "+(g.rep>=p.rep?"충족":"미충족"));lines.add("계약 자금 · "+(g.money>=cost(o)?"충족":"미충족"));lines.add("계약 한도: 보유 자금의 "+Improvements.pct(EventBalance.contractRate(p))+"%");lines.add("[계약 효과]");lines.add("매입 "+Improvements.num(p.buy)+"원 · 기준 판매 "+Improvements.num(p.base)+"원");lines.add("개당 차익 "+Improvements.num(p.base-p.buy)+"원");lines.add("상품 영구 해금");}
        if(o.type.equals("expand")){
            int level=(int)o.factor;
            lines.add("[확장 조건]");
            lines.add("현재 "+g.expansionStage+"단계 · 필요 "+(level-1)+"단계");
            lines.add("평판 "+expansionRep(level)+" 이상 · "+expansionDay(level)+"일차 이후");
            lines.add("필요 자금 "+Improvements.num(expansionCost(level))+"원");
            lines.add("[확장 효과] 매장 "+level+"/2단계 · 진열대 및 공간 확대");
        }
        if(o.type.equals("mysteryBox"))lines.add("각 1/3 확률: 5일간 수요 +20% / 매입가 -10% / 운영비 +10%");
        if(o.type.equals("kindness"))lines.add("각 1/3 확률: 감사 보상 30만원 / 평판 +3 / 보답 없음");
        if(o.type.equals("targetBulk")){
            Product p=g.products[o.targetId-1];
            lines.add("[납품 조건] "+p.name+" 재고 "+(long)o.factor+"개 이상 · 현재 "+p.stock+"개");
            lines.add("납품 매출 "+Improvements.num((long)o.factor*orderUnit(o,p))+"원 (기준가 "+o.orderMultiplier+"배)");
            if(g.factor("share")!=1)lines.add("실수령 "+Improvements.num(Math.round((long)o.factor*orderUnit(o,p)*g.factor("share")))+"원");
        }
        if(o.type.equals("bulk")){
            lines.add("[납품 조건] 전체 재고 "+(long)o.factor+"개 이상 · 현재 "+g.stock()+"개");
            lines.add("기준 판매가 "+o.orderMultiplier+"배 지급");
            if(g.stock()>=o.factor)lines.add("예상 매출 "+Improvements.num(orderRevenue(g,o,false))+"원");
            if(g.stock()>=o.factor&&g.factor("share")!=1)lines.add("실수령 "+Improvements.num(orderRevenue(g,o,true))+"원");
        }
        long cost=cost(o);
        if(o.cash>0)lines.add("자금 "+Improvements.num(o.cash)+"원 획득");
        if(o.forced) {
            lines.add("피해 규모: "+new String[] {
                "경미", "보통", "심각"
            }
            [o.severity]);
            if(o.rate>0)lines.add("보유 자금 손실: "+String.format(java.util.Locale.KOREA, "%.2f",
                    o.rate*100).replaceAll("0+$", "").replaceAll("\\.$", "")+"%");
            lines.add("비용: "+Improvements.num(cost)+"원");
            if(o.newDebt>0) {
                lines.add("신규 대출: +"+Improvements.num(o.newDebt)+"원");
                lines.add("처리 후 대출금: "+Improvements.num(Debt.add(g.debt, o.newDebt))+"원");
            }
            lines.add("피해 처리 후 자금: "+Improvements.num(g.money-cost)+"원");
        } else if(o.rate>0) {
            lines.add("보유 자금의 "+String.format(java.util.Locale.KOREA, "%.2f",
                    o.rate*100).replaceAll("0+$", "").replaceAll("\\.$", "")+"% · 비용: "+
                    Improvements.num(cost)+"원");
        } else if(cost>0) {
            lines.add("비용: "+Improvements.num(cost)+"원");
            if(o.borrow&&cost>g.money)lines.add("예상 추가 대출: "+Improvements.num(cost-Math.max(0, g.money))+"원");
        }
        if(o.rep<0&&g.actualRepLoss(-o.rep)==0)lines.add("평판 감소 면제 (50 미만 보호)");
        else if(o.rep!=0)lines.add("평판 "+(o.rep<0?g.actualRepLoss(-o.rep):o.rep)+(o.rep>0?" 증가":" 감소")+
                ((o.type.equals("donate")||o.type.equals("foodDonate"))?" (실제 기부량에 비례)":""));
        if(o.type.equals("collectionPay"))lines.add("상환 후 미납 이자: "+Improvements.num(Math.max(0,g.unpaidInterest+o.cash))+"원 · 남은 대출: "+Improvements.num(g.debt+o.cash)+"원");
        else if(!o.type.isEmpty()&&!o.type.equals("mysteryBox")&&!o.type.equals("kindness"))lines.add(Improvements.effect(o.type, o.factor, o.days)+(o.targetId>0?
                " · 대상: "+g.products[o.targetId-1].name:""));
        for(GameData.Effect e:o.extra)lines.add(Improvements.effect(e.type, e.factor, e.days));
        if(lines.isEmpty())lines.add("변동 없음");
        if(!Debt.allowed(g, o))lines.add("선택 불가: "+Debt.reason(g, o));
        return String.join("\n", lines);
    }

    static ArrayList<Event> options(GameData g, int id) {
        return options(g, id, new Random());
    }

    static ArrayList<Event> options(GameData g, int id, Random random) {
        if(id==101) {
            ArrayList<Event> a=new ArrayList<>();
            long payment=Debt.collectionPayment(g);
            if(payment>0) {
                Event pay=new Event("미납 이자 일부 상환",-payment,0,"collectionPay",1,0);
                a.add(pay);
            }
            a.add(e("상환 유예 (7일간 운영비 10% 증가)",0,0,"cost",1.1,7));
            return a;
        }
        if(EventBalance.forced(id))return EventBalance.disaster(g, id, random.nextInt(3));
        ArrayList<Event> a=new ArrayList<>();
        for(int i=0; i<35; i++) {
            Product p=g.products[i];
            if(p.event==id && !Debt.contractRestricted(g)) {
                Event x=o(p.name+" 공급 계약", 0, 0);
                x.cash=-p.fee;
                x.product=i;
                if(EventBalance.rewardType(p)!=null)plus(x, EventBalance.rewardType(p), EventBalance.rewardFactor(p), -1);
                a.add(x);
            }
        }
        switch(id) {
            case 1: a.add(o("확인", 300, 0));
            break;
            case 2: a.add(o("외상 허용", -3, 3));
            a.add(o("할인", -1, 1));
            a.add(o("거절", 0, 0));
            break;
            case 3: a.add(o("정식 수리", -30, 0));
            a.add(e("저렴한 수리", -15, 0, "visitors", .9, 2));
            a.add(e("대중교통", -3, 0, "visitors", .8, 3));
            break;
            case 4: a.add(o("환불", -2, 2));
            a.add(o("교환", -1, 1));
            a.add(o("거절", 0, -3));
            break;
            case 5: a.add(o("직접 찾아주기", 0, 3));
            a.add(o("경찰 전달", 0, 2));
            break;
            case 6: a.add(o("신분증 확인 후 판매 거절", 0, 0));
            break;
            case 7: a.add(o("상속", 3000, 0));
            a.add(o("기부", 2400, 10));
            break;
            case 9: a.add(plus(e("할인", 0, 0, "price", .9, 3), "demand", 1.2, 3));
            a.add(e("광고", -20, 0, "visitors", 1.3, 3));
            a.add(e("유지", 0, 0, "visitors", .8, 3));
            break;
            case 10: a.add(plus(e("맞대응", 0, 0, "price", .9, 2), "demand", 1.2, 2));
            a.add(plus(e("묶음", 0, 0, "demand", 1.15, 2), "price", 0.95, 2));
            a.add(e("유지", 0, 0, "visitors", .85, 2));
            break;
            case 11: a.add(o("치료", -20, 0));
            a.add(e("통원", -8, 0, "visitors", .9, 2));
            a.add(e("휴업", 0, 0, "closed", 0, 1));
            break;
            case 12: a.add(e("홍보", -10, 0, "visitors", 1.4, 3));
            a.add(plus(e("할인", 0, 0, "demand", 1.3, 2), "price", 0.9, 2));
            a.add(o("정상", 0, 0));
            break;
            case 16: a.add(e("확인", 0, 0, "cost", .5, 5));
            break;
            case 17: a.add(e("할인", 0, 0, "price:food", .9, 2));
            a.add(e("기부", 0, 5, "foodDonate", 100000, 0));
            a.add(e("폐기", 0, 0, "stock", .95, 0));
            break;
            case 18: a.add(e("확인", 0, 0, "buy", .8, 5));
            break;
            case 19: a.add(plus(e("가격 인상", 0, 0, "price", 1.15, 3), "buy", 1.15, 3));
            a.add(e("유지", 0, 0, "buy", 1.15, 3));
            a.add(e("매입 축소", 0, 0, "blocked", 0, 3));
            break;
            case 20: a.add(e("할인 매입", 0, 0, "buy", .9, 3));
            break;
            case 21: a.add(e("휴업", 0, 0, "closed", 0, 1));
            a.add(e("단축 영업", 0, 0, "visitors", .7, 2));
            a.add(e("대체 인력", -15, 0, "cost", 1.4, 2));
            break;
            case 22: a.add(e("긴급 매입", -5, 0, "stockadd", 50, 0));
            a.add(e("대체 홍보", 0, 0, "substitute", 2, 1));
            a.add(o("대기", 0, 0));
            break;
            case 23: a.add(plus(e("할인", 0, 0, "price", .9, 2), "demand", 1.3, 2));
            a.add(plus(e("묶음", 0, 0, "demand", 1.15, 2), "price", 0.95, 2));
            a.add(o("유지", 0, 0));
            break;
            case 24: a.add(e("환불 및 회수", -10, 2, "recall", .02, 0));
            a.add(e("업체 환급 요청", 0, 0, "refund", .02, 0));
            a.add(e("즉시 폐기", 0, 0, "recall", .02, 0));
            break;
            case 25: a.add(e("확인", 0, 0, "visitors", 1.2, 5));
            break;
            case 26: a.add(plus(e("절전 운영", 0, 0, "cost", 1.2, 5), "visitors", .85, 5));
            a.add(plus(e("가격 인상", 0, 0, "price", 1.05, 5), "cost", 1.4, 5));
            a.add(e("기존 운영 유지", 0, 0, "cost", 1.4, 5));
            break;
            case 27: a.add(o("긴급 복구", -15, 0));
            a.add(e("복구 대기", 0, 0, "visitors", .5, 1));
            break;
            case 28: a.add(e("보안 설치", -50, 0, "security", .5, -1));
            a.add(o("순찰", -5, 0));
            a.add(e("손실", 0, -2, "stock", .95, 0));
            break;
            case 29: a.add(o("수리", -10, 0));
            a.add(o("교체", -25, 0));
            a.add(e("현금만", 0, 0, "visitors", .6, 2));
            break;
            case 30: a.add(o("전문 청소", -10, 3));
            a.add(o("직접 청소", 0, 1));
            a.add(o("무대응", 0, -5));
            break;
            case 31: a.add(e("계약 협상", -10, 0, "cost", 1.2, 5));
            a.add(e("인상 수용", 0, 0, "cost", 1.5, 5));
            a.add(plus(e("영업 축소", 0, 0, "cost", 1.3, 5), "visitors", .8, 5));
            break;
            case 32: a.add(o("새 제품", -60, 0));
            a.add(o("수리", -15, 0));
            a.add(e("임시 사용", -3, 0, "visitors", .8, 2));
            break;
            case 33: a.add(e("배달", -5, 0, "visitors", .95, 1));
            a.add(plus(e("할인", 0, 0, "price", .9, 1), "visitors", .9, 1));
            a.add(e("정상", 0, 0, "visitors", .75, 1));
            break;
            case 34: a.add(e("음료 홍보", -10, 0, "demand:drink", 1.5, 2));
            a.add(plus(e("냉방 강화", -5, 2, "cost", 1.3, 2), "visitors", 1.15, 2));
            a.add(plus(e("정상 운영", 0, 0, "demand:drink", 1.2, 2), "visitors", .85, 2));
            break;
            case 35: a.add(e("따뜻한 상품 홍보", -10, 0, "demand:warm", 1.5, 2));
            a.add(plus(e("난방 강화", -5, 2, "cost", 1.3, 2), "visitors", 1.15, 2));
            a.add(e("정상 운영", 0, 0, "visitors", .85, 2));
            break;
            case 36: a.add(e("강화유리", -500, 0, "security", .8, -1));
            a.add(o("일반 수리", -250, 0));
            a.add(e("임시 복구", -100, 0, "visitors", .85, 3));
            break;
            case 37: a.add(e("상품 기부", 0, 5, "donate", 100000, 0));
            a.add(o("후원", -20, 8));
            a.add(o("불참", 0, 0));
            break;
            case 38: a.add(o("보상 받기", 200, 4));
            break;
            case 39: a.add(e("홍보", -30, 0, "fixed", 1.15, -1));
            a.add(e("정상", 0, 0, "fixed", 1.05, -1));
            break;
            case 40: a.add(o("거절", 0, 0));
            a.add(e("경영 자문", -30, 0, "cost", .85, 10));
            break;
            case 41: a.add(e("제설", -10, 0, "visitors", .9, 2));
            a.add(e("배달", -5, 0, "visitors", .8, 2));
            a.add(e("정상", 0, 0, "visitors", .6, 2));
            break;
            case 42: a.add(e("배달", -5, 0, "visitors", .9, 3));
            a.add(e("정상", 0, 0, "visitors", .8, 3));
            break;
            case 43: a.add(o("보강", -30, 0));
            a.add(e("휴업", 0, 0, "closed", 0, 1));
            a.add(e("정상", -10, -5, "stock", .9, 0));
            break;
            case 47: a.add(plus(e("할인", 0, 0, "visitors", 1.4, 2), "price", 0.9, 2));
            a.add(plus(e("묶음", 0, 0, "demand", 1.3, 2), "price", .95, 2));
            a.add(e("정상", 0, 0, "visitors", 1.15, 2));
            break;
            case 49: a.add(o("보상 받기", 100, 3));
            break;
            case 52: a.add(e("교체", -800, 2, "", 1, 0));
            a.add(e("수리", -400, 0, "", 1, 0));
            a.add(e("임시 수리", -200, -2, "visitors", 0.85, 3));
            break;
            case 53: a.add(plus(e("촬영", 0, 0, "visitors", 1.3, 3), "cost", 1.2, 1));
            a.add(e("협찬", -20, 0, "visitors", 1.5, 5));
            a.add(o("거절", 0, 0));
            break;
            case 54: a.add(e("전체 복구", -3000, 0, "", 1, 0));
            a.add(e("부분 복구", -1500, -5, "visitors", 0.7, 5));
            a.add(e("최소 복구", -500, -10, "closed", 0, 3));
            break;
            case 55: a.add(plus(e("투자", 0, 0, "cash", 1.05, 0), "share", .90, 10));
            a.add(plus(e("소규모 투자", 0, 0, "cash", 1.02, 0), "share", .97, 10));
            a.add(o("거절", 0, 0));
            break;
            case 56: a.add(bulkOrder(g,-1,500));
            a.add(bulkOrder(g,-1,100));
            a.add(o("거절", 0, 0));
            break;
            case 57: a.add(e("복권 1장 구매 (5천원 · 실제 1등 확률 15배)", 0, 0, "lottery", 1, 0));
            a.add(e("복권 5장 구매 (2만5천원 · 장당 15배)", 0, 0, "lottery", 5, 0));
            a.add(o("구매하지 않기", 0, 0));
            break;
            case 58: a.add(e("홍보", -10, 0, "visitors", 1.3, 5));
            a.add(o("감사 행사", -5, 8));
            a.add(o("수상 확인", 0, 0));
            if(g.day>=25&&g.rep>=15&&!Improvements.certified(g))a.add(o("프리미엄 편의점 인증 (판매가 상한 200% 영구 해금)",0,0));
            break;
            case 59: a.add(e("홍보", -20, 0, "fixed", 1.1, -1));
            a.add(e("정상", 0, 0, "fixed", 1.05, -1));
            break;
            case 61: a.add(e("음식 제공", 0, 3, "foodDonate", 10000, 0));
            a.add(o("식사비 지원", -1, 1));
            a.add(o("거절", 0, 0));
            break;
            case 62: a.add(o("보호자 찾기", 0, 5));
            a.add(o("경찰 인계", 0, 3));
            break;
            case 63: a.add(o("직접 도움", 0, 3));
            a.add(o("다른 사람에게 도움 요청", 0, 1));
            break;
            case 64: a.add(e("보안 강화", -1000, 0, "security", 0.5, -1));
            a.add(e("피해 복구", -500, -2, "", 1, 0));
            a.add(e("최소 복구", -100, -3, "closed", 0, 1));
            break;
            case 65: a.add(o("확인", 300, 0));
            break;
            case 66: a.add(o("치료비", -30, 3));
            a.add(o("보험", -10, 0));
            a.add(o("중재", 0, 1));
            break;
            case 67: a.add(e("전체 복구", -8000, 0, "", 1, 0));
            a.add(e("부분 복구", -4000, -5, "visitors", 0.7, 5));
            a.add(e("최소 복구", -2000, -8, "closed", 0, 3));
            break;
            case 68: a.add(o("중재", 0, 2));
            a.add(o("경찰", 0, 0));
            a.add(o("방치", 0, -3));
            break;
            case 69: a.add(o("귀가 권유", 0, 1));
            a.add(o("경찰", 0, 0));
            a.add(e("방치", 0, -2, "visitors", .85, 1));
            break;
            case 70: a.add(o("먹이", -1, 0));
            a.add(o("내보내기", 0, 0));
            break;
            case 71: a.add(e("신고 및 감별기 설치", -100, 5, "counterfeit", .2, -1));
            a.add(o("신고 및 매출 조사", 0, 2));
            a.add(o("손실 처리 후 영업", -5, 0));
            break;
            case 72: a.add(o("즉시 반환", -2, 2));
            a.add(o("고객 연락 및 사과", -2, 3));
            a.add(o("반환하지 않기", 0, -5));
            break;
            case 73: a.add(e("전체 수리", -1500, 0, "", 1, 0));
            a.add(e("부분 수리", -700, -2, "visitors", 0.9, 3));
            a.add(e("임시 수리", -300, -4, "visitors", 0.8, 5));
            break;
            case 74: a.add(o("교체", -500, 0));
            a.add(o("수리", -250, 0));
            a.add(e("임시 수리", -100, 0, "visitors", .75, 3));
            break;
            case 75: a.add(e("배달", -10, 0, "visitors", .95, 3));
            a.add(plus(e("할인", 0, 0, "price", .9, 3), "visitors", .9, 3));
            a.add(e("정상", 0, 0, "visitors", .7, 3));
            break;
            case 76: a.add(e("신규 계약", -3000, 0, "", 1, 0));
            a.add(e("임시 공급", -1000, 0, "buy", 1.2, 5));
            a.add(e("재고 판매", -500, 0, "blocked", 0, 2));
            break;
            case 77: a.add(e("확인", 0, 0, "sample", 30, 0));
            break;
            case 78: a.add(e("즉시 납부", -5000, 0, "", 1, 0));
            a.add(e("조정 납부", -2500, -2, "", 1, 0));
            a.add(e("분쟁 대응", -500, -5, "cost", 1.3, 5));
            break;
            case 79: a.add(o("전문 방역", -20, 0));
            a.add(e("자체", -5, 0, "visitors", .9, 2));
            a.add(e("휴업", 0, 0, "closed", 0, 1));
            break;
            case 80: a.add(e("전체 복구", -5000, 0, "", 1, 0));
            a.add(e("부분 복구", -2500, -5, "visitors", 0.7, 5));
            a.add(e("최소 복구", -1000, -8, "closed", 0, 3));
            break;
            case 82: a.add(plus(e("시험 운영", 0, 0, "visitors", 1.15, 3), "cost", 1.2, 3));
            a.add(o("거절", 0, 0));
            break;
            case 83: a.add(plus(e("할인", 0, 0, "price", .9, 5), "visitors", .95, 5));
            a.add(plus(e("절감", 0, 0, "cost", .8, 5), "visitors", .8, 5));
            a.add(e("유지", 0, 0, "visitors", .85, 5));
            break;
            case 84: a.add(o("보상 받기", 150, 4));
            break;
            case 86: a.add(o("보상 받기", 50, 2));
            break;
            case 87: case 102:
                int level=expansionLevel(id);
                Event expansion=new Event(level+"차 확장 진행",-expansionCost(level),0,"expand",level,0);
                plus(expansion,"fixed",level==1?1.12:1.18,-1);
                a.add(expansion);a.add(o("나중에 확장",0,0));return a;
            case 103:
                a.add(targeted("도시락 수요 감소 감수",6,"demand",.65,4));
                a.add(targeted("도시락 할인 판매",6,"price",.85,3));break;
            case 104:order(a,g,6,60);break;
            case 105:order(a,g,2,100);break;
            case 106:order(a,g,3,80);break;
            case 107:a.add(targeted("우유 할인 공급 수락",5,"buy",.75,4));a.add(o("현상 유지",0,0));break;
            case 108:a.add(targeted("아이스크림 특수 활용",7,"demand",1.65,4));break;
            case 109:a.add(targeted("컵라면 수요 증가",1,"demand",1.5,3));break;
            case 110:a.add(targeted("탄산음료 인상 감수",4,"buy",1.25,4));break;
            case 111:order(a,g,0,100);break;
            case 112:a.add(targeted("생수 수요 감소",2,"demand",.8,3));a.add(plus(targeted("재사용 캠페인 참여",2,"demand",.9,3),"visitors",1.05,3));break;
            case 113:a.add(targeted("프리미엄 커피 수요 증가",20,"demand",1.65,5));break;
            case 114:a.add(new Event("경영 상자 열기",-100000,0,"mysteryBox",1,0));a.add(o("열지 않기",0,0));break;
            case 115:a.add(new Event("선입금 제안 수락",-150000,0,"",1,0));a.add(o("정보 확인 후 거절",0,1));break;
            case 116:a.add(new Event("이웃에게 10만원 지원",-100000,0,"kindness",1,0));a.add(o("이번에는 거절",0,0));break;
            case 88: a.add(e("구매", -200, 0, "cost", .85, -1));
            a.add(plus(e("임대", 0, 0, "visitors", 1.1, 10), "cost", 1.2, 10));
            a.add(o("거절", 0, 0));
            break;
            case 91: a.add(e("선물 받기", 5, 0, "visitors", 1.10, -1));
            a.add(plus(e("음식 제공", 0, 5, "foodDonate", 10000, 0), "visitors", 1.10, -1));
            break;
            case 92: a.add(e("보답 받기", 50, 0, "demand", 1.10, -1));
            a.add(e("감사 할인", -2, 3, "demand", 1.10, -1));
            break;
            case 93: a.add(o("확인", 500, 0));
            break;
            case 94: a.add(o("보상 받기", 150, 2));
            break;
            case 95: a.add(plus(e("추가 광고", -20, 0, "visitors", 1.4, 5), "visitors", 1.10, -1));
            a.add(plus(plus(e("홍보", 0, 0, "visitors", 1.2, 3), "cost", 1.2, 3), "visitors", 1.10, -1));
            a.add(o("유지", 0, 0));
            break;
            case 96: a.add(o("유지", -30, 0));
            for(int i=0; i<g.products.length; i++) {
                Product p=g.products[i];
                if(p.event!=0&&p.unlocked) {
                    Event x=e(p.name+" 재협상", 0, 0, "buy", 1.1, 3);
                    x.targetId=i+1;
                    a.add(x);
                    Event y=e(p.name+" 매입 중단", 0, 0, "blocked", 0, 3);
                    y.targetId=i+1;
                    a.add(y);
                }
            }
            break;
            case 97: a.add(e("감사 행사", -10, 8, "visitors", 1.10, -1));
            a.add(e("기부", -20, 12, "visitors", 1.10, -1));
            a.add(o("인사", 0, 0));
            break;
            case 98: a.add(e("전체 복구", -10000, 0, "", 1, 0));
            a.add(e("부분 복구", -5000, -5, "visitors", 0.7, 5));
            a.add(e("최소 복구", -2000, -8, "closed", 0, 3));
            break;
            case 99: a.add(e("경영 조언", 0, 0, "cost", .9, 5));
            a.add(plus(e("협력", 0, 0, "cash", 1.03, 0), "share", .95, 10));
            break;
            case 100: a.add(o("감사 행사", -50, 15));
            a.add(o("기부", -100, 20));
            a.add(o("경영 집중", 0, 0));
            break;
            default:a.add(o("계약 거절", 0, 0));
        }
        if(id>=103)return a;
        if(id==95 && (g.chose(95,1)||g.chose(95,2)))
            for(Event x:a)x.extra.removeIf(e->e.days<0);
        EventBalance.adjust(g, id, a);
        return a;
    }

    static String effectName(String t) {
        String[] keys= {
            "counterfeit", "price", "demand", "visitors", "fixed", "buy", "cost", "closed", "blocked",
                    "cash", "stock", "security", "share", "tax", "refund", "donate", "foodDonate",
                    "sample", "stockadd", "bulk", "lottery", "substitute"
        };
        String[] names= {
            "위조지폐 사건 발생 위험", "판매가", "수요", "방문객", "고정 방문객", "매입가", "운영비", "영업", "매입", "자금", "재고", "도난 위험",
                    "매출 수령 비율", "분할 세금", "리콜 환급", "상품 기부", "식품 기부", "샘플", "긴급 매입", "대량 주문", "복권", "대체 구매"
        };
        String[] parts=t.split(":");
        for(int i=0; i<keys.length; i++)if(keys[i].equals(parts[0]))return names[i]+(parts.length>1?" ("+
                (parts[1].equals("drink")?"음료":parts[1].equals("warm")?"따뜻한 상품":parts[1].equals("food")?
                "식품":"간식")+")":"");
        return t;
    }

    static long cost(Event o) {
        return o.type.equals("lottery")?(long)o.factor*5000:Math.max(0, -o.cash);
    }
}
