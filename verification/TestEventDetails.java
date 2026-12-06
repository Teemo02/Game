package com.example.myconvenience;
public class TestEventDetails {
    static void require(boolean b, String m) {
        if(!b)throw new AssertionError(m);
    }

    public static void main(String[] args) {
        int count=0;
        for(long money:new long[] {
            0, 1000000, 1000000000
        })for(int id=1; id<=100; id++) {
            GameData g=new GameData();
            g.money=money;
            g.rep=200;
            g.pending=id;
            for(Event o:EventData.options(g, id)) {
                String d=EventData.details(g, o);
                require(!d.trim().isEmpty()&&!d.contains("비용: 0원"), id+":"+d);
                if(o.cash>0)require(d.contains("자금 +"+Improvements.num(o.cash)), d);
                if(EventData.cost(o)>0)require(d.contains("비용: "+Improvements.num(EventData.cost(o))), d);
                if(o.borrow&&EventData.cost(o)>money)require(d.contains("예상 추가 대출"), d);
                count++;
            }
        }
        GameData g=new GameData();
        g.pending=93;
        Event o=EventData.options(g, 93).get(0);
        long before=g.money;
        EventSystem.apply(new GameSystem(g), o, 0);
        require(g.money==before+500000, "93 cash");
        g=new GameData();
        g.pending=34;
        o=EventData.options(g, 34).get(1);
        before=g.money;
        EventSystem.apply(new GameSystem(g), o, 1);
        require(g.money==before-50000&&g.rep==12, "34 cash/rep");
        System.out.println("100 event IDs, "+count+" option descriptions checked; 93 and 34 apply passed");
    }
}
