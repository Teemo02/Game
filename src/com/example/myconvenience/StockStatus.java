package com.example.myconvenience;
final class StockStatus {
    static int shortage(GameData g) {
        int n=0, z=0;
        for(Product p:g.products)if(p.unlocked) {
            n++;
            if(p.stock<=0)z++;
        }
        return n==0?100:z*100/n;
    }

    static int visitorLoss(GameData g) {
        int p=shortage(g);
        return p==0?0:p<20?10:p<40?30:p<60?60:p<80?80:p<100?95:100;
    }

    static double visitorFactor(GameData g) {
        return (100-visitorLoss(g))/100.0;
    }

    static int repLoss(GameData g) {
        int p=shortage(g);
        return p==0?0:p<20?1:p<40?2:p<60?4:p<80?6:p<100?8:15;
    }

    static String penalty(GameData g) {
        return shortage(g)==0?"":" · 품절 "+shortage(g)+"% / 방문객 -"+visitorLoss(g)+"%";
    }

    static int level(GameData g, Product p) {
        if(!p.unlocked)return 0;
        if(p.stock==0)return 3;
        if(p.stock<=10)return 2;
        long weight=0;
        for(Product x:g.products)if(x.unlocked)weight+=x.weight;
        double expected=weight==0?0:g.fixed()*1.5*p.weight/weight;
        return p.stock<Math.ceil(expected)?1:0;
    }

    static String text(GameData g, Product p) {
        int l=level(g, p);
        return l==3?"품절":p.stock+"개"+(l==2?" · 부족":l==1?" · 소진 임박":"");
    }
}
