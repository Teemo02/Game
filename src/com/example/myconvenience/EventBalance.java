package com.example.myconvenience;
import java.util.*;
final class EventBalance {
    // Only selected distinctive products grant permanent store-wide bonuses.
    static String rewardType(Product p) {
        switch(p.name) {
            case "캐릭터 랜덤 굿즈":case "지역 특산품":case "한정판 굿즈":case "명절 선물 세트":return "visitors";
            case "프리미엄 디저트":case "프리미엄 커피":case "수제 베이커리":case "프리미엄 도시락":return "demand";
            default:return null;
        }
    }
    static double rewardFactor(Product p) { return p.rep>=120?1.10:1.05; }

    static int[] risks(int id) {
        switch(id) {
            case 54:case 80:return new int[] {
                12, 25, 35
            };
            case 67:return new int[] {
                10, 20, 30
            };
            case 98:return new int[] {
                18, 30, 45
            };
            case 43:return new int[] {
                7, 15, 25
            };
            case 76:return new int[] {
                10, 18, 25
            };
            case 64:return new int[] {
                7, 12, 20
            };
            case 78:return new int[] {
                10, 15, 25
            };
            case 28:return new int[] {
                3, 7, 12
            };
            case 52:case 73:return new int[] {
                5, 8, 15
            };
            default:return null;
        }
    }

    static boolean forced(int id) {
        return risks(id)!=null;
    }

    static long amount(GameData g, double rate) {
        return Math.min(Math.max(0, g.money), Math.round(Math.max(0, g.money)*rate));
    }

    static double scaledRate(GameData g, double maximum) {
        double t=Math.max(0, Math.min(1, (g.money-10000000.0)/990000000.0));
        return .03+(Math.max(.03, maximum)-.03)*t;
    }

    static double contractRate(Product p) {
        return p.rep>=130?.18:p.rep>=75?.12:p.rep>=40?.10:.07;
    }

    static long contractCost(GameData g, Product p) {
        return g.money<10000000L?p.fee:Math.max(p.fee, amount(g, scaledRate(g, contractRate(p))));
    }

    static long disasterDebt(GameData g, int id, int severity) {
        int[] r;
        switch(id) {
            case 54:case 80:r=new int[] {
                8, 15, 25
            };
            break;
            case 67:r=new int[] {
                5, 10, 20
            };
            break;
            case 98:r=new int[] {
                12, 25, 35
            };
            break;
            case 43:r=new int[] {
                3, 10, 15
            };
            break;
            case 64:r=new int[] {
                3, 8, 15
            };
            break;
            case 76:r=new int[] {
                5, 12, 20
            };
            break;
            case 78:r=new int[] {
                5, 10, 15
            };
            break;
            case 28:r=new int[] {
                3, 3, 5
            };
            break;
            default:r=new int[] {
                3, 5, 7
            };
        }
        long floor=r[severity]*100000L;
        return Math.min(Math.max(0,g.money)/10, g.money<10000000L?floor:Math.max(floor, Math.round(g.money*scaledRate(g, r[severity]/100.0))));
    }

    static ArrayList<Event> disaster(GameData g, int id, int severity) {
        Event e=EventData.o("확인", 0, 0);
        e.forced=true;
        e.severity=severity;
        e.newDebt=disasterDebt(g, id, severity);
        e.rate=scaledRate(g, risks(id)[severity]/100.0);
        e.cash=-Math.min(amount(g,new double[]{.075,.125,.25}[severity]), g.money<10000000L?risks(id)[severity]*100000L:amount(g,
                e.rate));
        e.rate=g.money>0?-e.cash/(double)g.money:0;
        ArrayList<Event> a=new ArrayList<>();
        a.add(e);
        return a;
    }

    static double[] rates(int id) {
        switch(id) {
            case 2:return new double[] {
                5, 3, 0
            };
            case 3:return new double[] {
                10, 5, 3
            };
            case 4:return new double[] {
                7, 4, 0
            };
            case 6:return new double[] {
                0
            };
            case 9:return new double[] {
                0, 10, 0
            };
            case 11:return new double[] {
                7, 4, 0
            };
            case 12:return new double[] {
                10, 0, 0
            };
            case 21:return new double[] {
                0, 0, 7
            };
            case 22:return new double[] {
                10, 0, 0
            };
            case 24:return new double[] {
                10, 0, 0
            };
            case 27:return new double[] {
                10, 0, 0
            };
            case 29:return new double[] {
                5, 8, 0
            };
            case 30:return new double[] {
                7, 0, 0
            };
            case 31:return new double[] {
                8, 0, 0
            };
            case 32:return new double[] {
                7, 5, 3
            };
            case 33:return new double[] {
                5, 0, 0
            };
            case 34:return new double[] {
                12, 7, 0
            };
            case 35:return new double[] {
                12, 7, 0
            };
            case 36:return new double[] {
                12, 7, 3
            };
            case 37:return new double[] {
                0, 18, 0
            };
            case 38:return new double[] {
                7, 12, 0
            };
            case 39:return new double[] {
                18, 0
            };
            case 41:return new double[] {
                7, 4, 0
            };
            case 42:return new double[] {
                5, 0
            };
            case 49:return new double[] {
                5, 0, 0
            };
            case 53:return new double[] {
                0, 12, 0
            };
            case 58:return new double[] {
                10, 5, 0
            };
            case 59:return new double[] {
                15, 0
            };
            case 40:return new double[] {
                0, 12
            };
            case 61:return new double[] {
                0, 3, 0
            };
            case 66:return new double[] {
                15, 7, 3
            };
            case 70:return new double[] {
                3, 0
            };
            case 71:return new double[] {
                18, 7, 3
            };
            case 72:return new double[] {
                3, 3, 0
            };
            case 74:return new double[] {
                10, 5, 0
            };
            case 75:return new double[] {
                7, 0, 0
            };
            case 79:return new double[] {
                12, 5, 0
            };
            case 82:return new double[] {
                0
            };
            case 84:return new double[] {
                12, 5, 0
            };
            case 86:return new double[] {
                7, 0, 0
            };
            case 87:return new double[] {
                25, 12, 0
            };
            case 88:return new double[] {
                25, 0, 0
            };
            case 92:return new double[] {
                0, 3
            };
            case 94:return new double[] {
                12, 0, 0
            };
            case 95:return new double[] {
                12, 0, 0
            };
            case 96:return new double[] {
                15
            };
            case 97:return new double[] {
                10, 18, 0
            };
            case 100:return new double[] {
                12, 20, 0
            };
            default:return new double[0];
        }
    }

    static void adjust(GameData g, int id, ArrayList<Event> a) {
        int i=0;
        double[] rates=rates(id);
        for(Event e:a) {
            double rate=0;
            if(e.product>=0) {
                e.cash=-contractCost(g, g.products[e.product]);
            } else {
                rate=i<rates.length?rates[i]/100.0:0;
                i++;
                if(id==87)e.extra.removeIf(x->x.type.equals("cash"));
                if((e.cash<0||id==87&&e.label.contains("공사")) && !(id==61||id==72||id==2||id==4||id==70||id==92)) {
                    rate=Math.max(.03, rate);
                    long fixed=Math.max(50000L, Math.round(rate*10000000L));
                    e.cash=-(g.money<10000000L?fixed:Math.max(fixed, amount(g, scaledRate(g, rate))));
                }
            }
            if(e.cash<0&&g.money>=10000000L)e.rate=-e.cash/(double)g.money;
            if(e.type.equals("cost")&&e.factor>1)e.factor=1+(e.factor-1)*.4;
            for(GameData.Effect x:e.extra)if(x.type.equals("cost")&&x.factor>1)x.factor=1+(x.factor-1)*.4;
        }
        boolean allowed=false;
        for(Event e:a)if(Debt.allowed(g, e))allowed=true;
        if(!allowed)a.add(EventData.o("대응 보류", 0, 0));
    }
}
