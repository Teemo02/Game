package com.example.myconvenience;
public final class GameConfig {
    public static final long[] CHALLENGE_TARGETS={100000000L,500000000L,1000000000L};
    static boolean validTarget(long n){for(long t:CHALLENGE_TARGETS)if(n==t)return true;return false;}
    static String targetName(long n){return (n/100000000L)+"억 원";}
    static long visitorCost(int day) { return day<=30?300:day<=60?500:700; }
    private GameConfig() {
    }

    public static final long START_MONEY=3000000L, TARGET_MONEY=1000000000L, DAILY_COST=50000L,
            EXTRA_COST_PER_VISITOR=700L;
    public static final int BASE_VISITORS=75, START_REPUTATION=10, DAY_SECONDS=50,
            DAY_TICKS=DAY_SECONDS*2, EVENT_CHANCE=20, EVENT_INCREMENT=10, MAX_SLOTS=5;
}
