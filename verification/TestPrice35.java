package com.example.myconvenience;
public class TestPrice35 {
    public static void main(String[] args) {
        double[] expected= {
            .9, .9, .9, .89, .87, .84, .80, .70, .59, .47, .35
        };
        for(int i=0; i<expected.length; i++) {
            double actual=GameSystem.purchaseRate(1+i*.05, 1);
            if(Math.abs(actual-expected[i])>1e-9)throw new AssertionError(actual);
        }
        if(Math.abs(GameSystem.purchaseRate(1.5, 10)-.35)>1e-9)throw new AssertionError();
        System.out.println("PASS price curve");
    }
}
