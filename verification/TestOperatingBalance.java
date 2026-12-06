package com.example.myconvenience;
import java.util.*;
class TestOperatingBalance {
    public static void main(String[] z) {
        for(long cash:new long[] {
            0, 3000000, 10000000, 500000000, 1000000000
        }) {
            GameData g=new GameData();
            g.money=cash;
            for(int id=1; id<=100; id++) {
                ArrayList<Event> a=EventData.options(g, id, new Random(1));
                if(a.stream().noneMatch(e->Debt.allowed(g, e)))throw new AssertionError(id);
                for(Event e:a) {
                    if(e.type.equals("cost")&&e.factor>1&&e.factor<1.2)throw new AssertionError(id);
                    for(GameData.Effect x:e.extra)if(x.type.equals("cost")&&x.factor>1&&
                            x.factor<1.2)throw new AssertionError(id);
                    EventData.details(g, e);
                }
            }
        }
        GameData g=new GameData();
        if(g.cost()!=102500)throw new AssertionError(g.cost());
        g.money=1000000000;
        g.debt=0;
        Event e=EventBalance.disaster(g, 54, 2).get(0);
        if(e.cash!=-350000000||e.newDebt!=250000000)throw new AssertionError();
        g.pending=54;
        EventSystem.apply(new GameSystem(g), e, 0);
        if(g.debt!=250000000)throw new AssertionError();
        System.out.println("PASS 500 event option sets, operating cost, disaster debt");
    }
}
