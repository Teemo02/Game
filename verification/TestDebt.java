package com.example.myconvenience;
public class TestDebt {
    static void eq(long a, long b) {
        if(a!=b)throw new AssertionError(a+" != "+b);
    }

    public static void main(String[] x) {
        GameData g=new GameData();
        eq(g.debt, 50000000);
        eq(g.money, 1000000);
        g.day=30;
        Debt.closeDay(g);
        eq(g.debt, 55000000);
        eq(g.debtInterest, 5000000);
        if(!Debt.pay(g, 500000))throw new AssertionError();
        eq(g.money, 500000);
        eq(g.debt, 54500000);
        g.day=60;
        Debt.closeDay(g);
        eq(g.debt, 59950000);
        g.pending=54;
        Event o=EventData.options(g, 54).get(0);
        if(!Debt.allowed(g, o))throw new AssertionError();
        EventSystem.apply(new GameSystem(g), o, 0);
        eq(g.money, 0);
        eq(g.debt, 89450000);
        eq(g.pending, 0);
        g.money=1000000000;
        GameSystem s=new GameSystem(g);
        s.check();
        if(g.ended)throw new AssertionError();
        g.debt=0;
        s.check();
        if(!g.win)throw new AssertionError();
        for(int id=1; id<=100; id++) {
            GameData t=new GameData();
            t.pending=id;
            for(Event e:EventData.options(t, id))if(e.borrow!=Debt.eligible(id))throw new AssertionError(id);
        }
        System.out.println("Debt tests passed");
    }
}
