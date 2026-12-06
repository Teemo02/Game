package com.example.myconvenience;
public class TestStockGrace {
    static void ok(boolean v) {
        if(!v)throw new AssertionError();
    }

    public static void main(String[] args) {
        GameData g=new GameData();
        ok(g.money==3000000);
        for(int d=1; d<=27; d++) {
            g.day=d;
            Debt.closeDay(g);
            ok(g.debt==50000000);
        }
        g.day=28;
        Debt.closeDay(g);
        ok(g.debt==55000000);
        g.day=35;
        Debt.closeDay(g);
        ok(g.debt==60500000);
        g.rep=200;
        for(Product p:g.products) {
            p.unlocked=true;
            p.stock=0;
        }
        Product expensive=g.products[34];
        expensive.stock=100000;
        ok(StockStatus.visitorLoss(g)==95);
        ok(StockStatus.repLoss(g)==50);
        ok(g.effectiveFixed()==Math.round(g.fixed()*.05));
        ok(!GameSystem.similar(g.products[0], expensive));
        long cost=g.cost();
        for(Product p:g.products)p.stock=100000;
        ok(g.cost()==cost&&StockStatus.visitorLoss(g)==0);
        for(Product p:g.products)p.stock=0;
        expensive.stock=100000;
        g.money=100000000;
        g.day=40;
        g.target=10000;
        g.eventTick=-1;
        GameSystem s=new GameSystem(g);
        for(int i=0; i<100; i++)s.tick();
        ok(g.rep<=100);
        ok(g.totalVisitors<700);
        ok(expensive.sold<100);
        g.pending=39;
        for(Event e:EventData.options(g, 39)) {
            String text=EventData.details(g, e);
            ok(!text.contains("-1일"));
            if(e.days<0)ok(text.contains("영구 적용"));
            System.out.println(e.label+": "+text);
        }
        System.out.println("PASS: initial cash, grace, stock penalties, substitution, event 39");
    }
}
