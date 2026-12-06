package com.example.myconvenience;
public class TestProtection {
    public static void main(String[] a) {
        GameData g=new GameData();
        g.rep=49;
        g.reduceRep(20, "test");
        assert g.rep==49&&g.reputationLost;
        g.rep=50;
        g.reduceRep(100, "test");
        assert g.rep==10;
        for(int i=0; i<10; i++)g.products[i].stock=i<5?0:1;
        assert StockStatus.repLoss(g)==4;
        assert Math.abs(GameSystem.purchaseRate(1.1, 1)-.9)<1e-8;
        assert Math.abs(GameSystem.purchaseRate(1.5, 1)-.05)<1e-8;
        g.products[0].price=g.products[0].base*13/10;
        assert GameSystem.pricePressure(g)<1e-8;
        g.products[0].price=g.products[0].base*3/2;
        assert GameSystem.pricePressure(g)>.19;
        System.out.println("PASS");
    }
}
