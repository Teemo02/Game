package com.example.myconvenience;
public class TestGoalScaling {
    public static void main(String[] args) {
        GameData g=new GameData();
        for(long n:new long[] {
            0, 3000000, 100000000, 900000000, 1000000000, 2000000000
        }) {
            g.money=n;
            double expected=.15*Math.min(1, n/1e9);
            if(Math.abs(EventBalance.scaledRate(g, .15)-expected)>1e-12)throw new AssertionError();
            Event e=EventData.options(g, 39).get(0);
            if(-e.cash!=Math.round(n*expected))throw new AssertionError("cost");
            System.out.println(n+" -> "+e.rate+" / "+(-e.cash));
        }
        if(!GuideCatalog.GUIDE[1][1].contains("고정 방문객"))throw new AssertionError();
    }
}
