package com.example.myconvenience;
import java.util.*;
public class TestFinalEvents {
    static void check(boolean b, String s) {
        if(!b)throw new AssertionError(s);
    }

    public static void main(String[] args) {
        int count=0;
        for(long cash:new long[] {
            0, 3000000, 10000000, 100000000, 500000000, 1000000000
        })for(int id=1; id<=100; id++) {
            GameData g=new GameData();
            g.money=cash;
            g.rep=200;
            g.pending=id;
            ArrayList<Event> a=EventData.options(g, id, new Random(42));
            boolean neg=false, free=false;
            for(Event e:a) {
                neg|=e.rep<0;
                free|=EventData.cost(e)==0;
                check(Debt.allowed(g, e)||e.type.equals("lottery"), "afford "+id);
                if(e.rate>0)check(-e.cash==Math.round(cash*e.rate), "rate "+id);
                check(!EventData.details(g, e).isEmpty(), "details");
                count++;
            }
            if(EventBalance.forced(id)) {
                check(a.size()==1, "forced");
                for(int k=0; k<3; k++) {
                    g=new GameData();
                    g.money=cash;
                    g.pending=id;
                    Event e=EventBalance.disaster(g, id, k).get(0);
                    long loss=Math.round(cash*EventBalance.scaledRate(g, EventBalance.risks(id)[k]/100.0));
                    EventSystem.apply(new GameSystem(g), e, 0);
                    check(g.money==cash-loss&&g.pending==0&&g.eventExpense==loss, "apply "+id);
                }
            } else check(neg&&free, "alternative "+id);
        }
        GameData g=new GameData();
        g.money=100000000;
        g.pending=39;
        Event e=EventData.options(g, 39).get(0);
        check(EventData.details(g, e).contains("영구 적용"), "permanent");
        EventSystem.apply(new GameSystem(g), e, 0);
        check(g.money==98500000&&g.factor("fixed")==1.15, "39");
        System.out.println(count+" choices checked, 198 forced loss applications, permanent effect passed");
    }
}
