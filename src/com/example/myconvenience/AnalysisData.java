package com.example.myconvenience;
final class AnalysisData {
    static final int[] KEYS= {
        8, 3, 9
    };
    static final String[] TABS= {
        "자산 변화", "매출 변화", "평판 변화"
    };
    static final String[] TITLES= {
        "일차별 보유 자금", "일차별 매출", "일차별 평판"
    };
    static boolean valid(long[] v, int k) {
        return v.length>k&&v[k]>=0;
    }

    static String value(long n, int k) {
        return Improvements.num(n)+(k==9?"":"원");
    }

    static String axis(long n, int k) {
        return k==9?Improvements.num(n):n>=100000000?String.format(java.util.Locale.KOREA, "%.1f억",
                n/100000000.0):n>=10000?String.format(java.util.Locale.KOREA, "%.0f만",
                n/10000.0):Improvements.num(n);
    }

    static long max(GameData g, int k) {
        long n=1;
        for(GameData.Daily d:g.daily)if(valid(d.values, k))n=Math.max(n, d.values[k]);
        return n;
    }

    static String latest(GameData g, int k) {
        if(g.daily.isEmpty())return "기록 없음";
        long[] v=g.daily.get(g.daily.size()-1).values;
        return valid(v, k)?value(v[k], k):"기록 없음";
    }

    static String detail(long[] v) {
        return "방문객 "+v[1]+"명 · 판매 "+v[2]+"개\n매입비 "+value(v[4], 8)+" · 운영비 "+value(v[5], 8)+"\n사건 수입 "+
                value(v[6], 8)+" · 사건 지출 "+value(v[7], 8)+(valid(v, 10)?"\n평균 가격 비율 "+v[10]+"%":"");
    }
}
