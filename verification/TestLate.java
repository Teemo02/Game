package com.example.myconvenience;
public class TestLate {
    public static void main(String[] a) {
        GameData g=new GameData();
        g.money=1000000000;
        for(int d=1; d<=60; d++) {
            g.day=d;
            Debt.closeDay(g);
            if(Debt.rate(g)!=10)throw new AssertionError();
        }
        if(g.debt!=80525500)throw new AssertionError(g.debt);
        g.day=63;
        Debt.closeDay(g);
        if(Debt.rate(g)!=12||g.debt!=90188560)throw new AssertionError(g.debt);
        for(int d=70; d<=98; d+=7) {
            g.day=d;
            Debt.closeDay(g);
        }
        if(Debt.rate(g)!=20)throw new AssertionError();
        long unpaid=g.unpaidInterest;
        Debt.pay(g, unpaid-1);
        if(Debt.rate(g)!=20)throw new AssertionError();
        Debt.pay(g, 1);
        if(Debt.rate(g)!=10||g.unpaidInterest!=0)throw new AssertionError();
        if(Math.abs(GameSystem.purchaseRate(1.5, 1)-.35)>1e-8)throw new AssertionError();
        System.out.println("PASS");
    }
}
