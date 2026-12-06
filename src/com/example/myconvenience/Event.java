package com.example.myconvenience;
import java.util.*;
public class Event {
    ArrayList<GameData.Effect> extra=new ArrayList<>();
    boolean borrow, forced;
    int severity;
    int orderMultiplier=1;
    double rate;
    String label, type;
    long cash, newDebt;
    int rep, days, product=-1, targetId;
    double factor;
    Event(String l, long c, int r, String t, double f, int d) {
        label=l;
        cash=c;
        rep=r;
        type=t;
        factor=f;
        days=d;
    }
}
