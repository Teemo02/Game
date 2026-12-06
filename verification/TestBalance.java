package com.example.myconvenience;
public class TestBalance {
    public static void main(String[] args) {
        int count=0;
        for(long cash:new long[] {
            0, 1000000, 1000000000
        })for(int id=1; id<=100; id++) {
            GameData g=new GameData();
            g.money=cash;
            g.rep=200;
            g.pending=id;
            boolean neg=false, allowed=false;
            for(Event e:EventData.options(g, id)) {
                neg|=e.rep<0;
                allowed|=Debt.allowed(g, e);
                String d=EventData.details(g, e);
                if(d.isEmpty()||d.contains("비용: 0원"))throw new AssertionError(id+":"+d);
                count++;
            }
            if(!neg||!allowed)throw new AssertionError("options "+id);
        }
        GameData g=new GameData();
        if(g.cost()!=72500||g.products[0].buy!=750)throw new AssertionError("economy");
        g.day=7;
        Debt.closeDay(g);
        if(g.debt!=55000000)throw new AssertionError("interest");
        g.pending=93;
        EventSystem.apply(new GameSystem(g), EventData.options(g, 93).get(0), 0);
        if(g.money!=6000000)throw new AssertionError("93");
        System.out.println(count+" options checked; economy, interest, event 93 passed");
    }
}
