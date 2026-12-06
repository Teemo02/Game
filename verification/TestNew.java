package com.example.myconvenience;
public class TestNew {
    public static void main(String[] args) {
        GameData g=new GameData();
        g.unlimited=true;
        g.money=1000000000;
        GameSystem s=new GameSystem(g);
        int rep=g.rep;
        for(int i=0; i<6; i++)s.endDay();
        if(g.rep!=rep||g.safeDays!=6)throw new AssertionError();
        s.endDay();
        if(g.rep!=rep+1||g.safeDays!=0)throw new AssertionError();
        g.safeDays=6;
        g.pending=5;
        EventSystem.apply(s, EventData.o("test", 0, -1), 0);
        s.endDay();
        if(g.safeDays!=0||g.rep!=rep)throw new AssertionError();
        for(Product p:g.products)if(p.unlocked)p.price=p.base/2;
        g.products[0].price=g.products[0].base*3/2;
        if(Math.abs(GameSystem.purchaseRate(1.5, 10)-.05)>1e-8||
                GameSystem.priceVisitorFactor(g)>.201)throw new AssertionError();
        g.debt=0;
        g.money=1000000000;
        g.pending=54;
        Event e=EventBalance.disaster(g, 54, 2).get(0);
        EventSystem.apply(s, e, 0);
        if(g.debt!=200000000||g.money!=700000000)throw new AssertionError(g.debt+" "+g.money);
        System.out.println("PASS");
    }
}
