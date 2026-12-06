package com.example.myconvenience;
final class Debt {
    static final long INITIAL=50000000L;
    static double rate(GameData g) {
        return 6.5+2*Math.min(5, Math.max(0, g.overdueCount));
    }

    static double nextRate(GameData g, long payment) {
        return g.day+days(g)-1>60&&g.unpaidInterest>payment?Math.min(16.5, rate(g)+2):6.5;
    }

    static long percent(long amount, double rate) {
        return (long)Math.floor(amount*(rate/100.0));
    }

    static long interest(GameData g) {
        return percent(Math.max(0,g.debt-g.unpaidInterest), nextRate(g, 0));
    }

    static int days(GameData g) {
        return g.day<=21?29-g.day:7-(g.day-1)%7;
    }

    static long add(long a, long b) {
        return a>Long.MAX_VALUE-b?Long.MAX_VALUE:a+b;
    }

    static void closeDay(GameData g) {
        if(g.day>21&&g.day%7==0&&g.debt>0) {
            if(g.day>60&&g.unpaidInterest>0) {
                g.overdueCount=Math.min(5, g.overdueCount+1);
                g.log("이자 연체 · 금리 "+rate(g)+"%");
            } else g.overdueCount=0;
            long n=Math.min(percent(Math.max(0,g.debt-g.unpaidInterest), rate(g)), Long.MAX_VALUE-g.debt);
            g.debt+=n;
            g.unpaidInterest=add(g.unpaidInterest, n);
            g.debtInterest=add(g.debtInterest, n);
            g.log("대출 이자 발생 +"+Improvements.num(n)+"원 ("+rate(g)+"%)");
        }
    }

    static boolean pay(GameData g, long n) {
        if(g.pending!=0||g.ended||n<=0||n>g.money||n>g.debt)return false;
        g.money-=n;
        g.debt-=n;
        settleInterest(g, n);
        g.debtPaid=add(g.debtPaid, n);
        g.log("대출금 "+Improvements.num(n)+"원 상환");
        return true;
    }

    static void settleInterest(GameData g, long n) {
        g.unpaidInterest=Math.max(0, g.unpaidInterest-n);
        if(g.unpaidInterest==0||g.debt==0) {
            g.unpaidInterest=0;
            if(g.overdueCount>0)g.log("미납 이자 상환 · 기본 금리 6.5% 복구");
            g.overdueCount=0;
        }
    }

    static boolean contractRestricted(GameData g) {
        return g.day>=91 && g.debt>0 && g.unpaidInterest>0 && g.overdueCount>0;
    }
    static boolean collectionDue(GameData g) {
        return g.debt>0 && g.day>=121 && contractRestricted(g) && (g.last[101]==0 || g.day-g.last[101]>=14);
    }
    static long collectionPayment(GameData g) {
        return Math.min(g.unpaidInterest, Math.max(0,g.money-g.cost())/5);
    }
    static void collectionPay(GameData g,long amount) {
        g.debt-=amount;
        settleInterest(g,amount);
        g.debtPaid=add(g.debtPaid,amount);
    }
    static boolean eligible(int id) {
        switch(id) {
            case 36:case 52:case 54:case 64:case 67:case 73:case 74:case 76:case 78:case 80:case 98:
                    return true;
            default:return false;
        }
    }

    static boolean major(int id) {
        return id==54||id==67||id==80||id==98;
    }

    static boolean allowed(GameData g, Event o) {
        return reason(g, o).isEmpty();
    }

    static String reason(GameData g, Event o) {
        if(o.forced)return "";
        if(o.product>=0) {
            if(contractRestricted(g))return "미납 이자 상환 후 계약 가능";
            Product p=g.products[o.product];
            if(p.unlocked)return "이미 해금된 상품";
            if(g.rep<p.rep)return "필요 평판 미달";
            if(o.product==34&&!g.products[16].unlocked)return "선행 상품 해금 필요";
        }
        if(o.type.equals("expand")&&!EventData.expansionReady(g,(int)o.factor))return "확장 조건 미충족";
        if(o.type.equals("targetBulk")&&(o.targetId<=0||!g.products[o.targetId-1].unlocked||g.products[o.targetId-1].stock<o.factor))return "해당 상품 재고 부족";
        if(!o.borrow&&g.money<EventData.cost(o))return "자금 부족";
        if(o.type.equals("bulk")&&g.stock()<o.factor)return "재고 부족";
        return "";
    }

    static void charge(GameData g, long cost) {
        long paid=Math.min(Math.max(0, g.money), cost);
        g.money-=paid;
        long n=cost-paid;
        if(n>0) {
            g.debt=add(g.debt, n);
            g.log("사건 추가 대출 +"+Improvements.num(n)+"원");
        }
    }

    static String detail(GameData g, Event o) {
        return o.borrow?"사건 비용 "+Improvements.num(-o.cash)+"원 · 예상 추가 대출 "+Improvements.num(Math.max(0,
                -o.cash-g.money))+"원":"";
    }

    static String summary(GameData g) {
        return g.debt==0?"상환 완료":(g.day<=21?"이자 면제 중 · ":"")+"금리 "+rate(g)+"% · 연체 "+g.overdueCount+
                "회 · 미납 이자 "+Improvements.num(g.unpaidInterest)+"원 · "+days(g)+"일 후 "+nextRate(g, 0)+
                "% / "+Improvements.num(interest(g))+"원"+(contractRestricted(g)?" · 신규 계약 제한":"");
    }

    static String preview(GameData g, long n) {
        return "상환 후 자금 "+Improvements.num(g.money-n)+"원\n남은 대출금 "+Improvements.num(g.debt-n)+
                "원\n다음 예상 이자 "+Improvements.num(percent(Math.max(0, g.debt-Math.max(0,n-g.unpaidInterest)-g.unpaidInterest), nextRate(g, n)))+"원";
    }
}
