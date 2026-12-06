package com.example.myconvenience;
import java.io.Serializable;
public class Product implements Serializable {
    private static final long serialVersionUID=-3425165095151675859L;
    public final String name;
    public final int buy, base, weight, rep, fee, event;
    public int price;
    public long stock, sold, salesRevenue;
    public boolean unlocked, newUnlock;
    long[] statsDay, statsDemand, statsSold, statsRevenue, statsCost;
    long trackedDemand, trackedSold, trackedRevenue, trackedCost;
    double averageBuy;
    void initStats(){
        if(statsDay==null){averageBuy=buy;statsDay=new long[30];statsDemand=new long[30];statsSold=new long[30];statsRevenue=new long[30];statsCost=new long[30];}
    }
    int statsIndex(int day){initStats();int i=Math.floorMod(day,30);if(statsDay[i]!=day){statsDay[i]=day;statsDemand[i]=statsSold[i]=statsRevenue[i]=statsCost[i]=0;}return i;}
    void request(int day,long n){int i=statsIndex(day);statsDemand[i]+=n;trackedDemand+=n;}
    void recordSale(int day,long n,long revenue){int i=statsIndex(day);long cost=Math.round(n*averageBuy);statsSold[i]+=n;statsRevenue[i]+=revenue;statsCost[i]+=cost;trackedSold+=n;trackedRevenue+=revenue;trackedCost+=cost;}
    void acquire(long n,long unit){initStats();if(n>0){averageBuy=(averageBuy*stock+unit*(double)n)/(stock+n);stock+=n;}}
    long metric(int day,int period,int kind){initStats();if(period==0)return switch(kind){case 0->trackedDemand;case 1->trackedSold;case 2->trackedRevenue;default->trackedRevenue-trackedCost;};long total=0;for(int i=0;i<30;i++)if(statsDay[i]>0&&statsDay[i]<=day&&statsDay[i]>day-period)total+=switch(kind){case 0->statsDemand[i];case 1->statsSold[i];case 2->statsRevenue[i];default->statsRevenue[i]-statsCost[i];};return total;}
    void copyStats(Product old){statsDay=old.statsDay;statsDemand=old.statsDemand;statsSold=old.statsSold;statsRevenue=old.statsRevenue;statsCost=old.statsCost;trackedDemand=old.trackedDemand;trackedSold=old.trackedSold;trackedRevenue=old.trackedRevenue;trackedCost=old.trackedCost;averageBuy=old.averageBuy;initStats();}

    Product(String n, int b, int s, int w, int q, int r, int f, int e) {
        name=n;
        buy=b;
        base=s;
        price=s;
        weight=w;
        stock=q;
        rep=r;
        fee=f;
        event=e;
        unlocked=e==0;
    }

    static Product[] create() {
        return new Product[] {
            new Product("삼각김밥", 750, 1800, 14, 30, 0, 0, 0),
            new Product("컵라면", 900, 1900, 13, 50, 0, 0,
                    0),
            new Product("생수", 450, 1200, 12, 50, 0, 0, 0),
            new Product("과자", 750, 1900, 13,
                    50, 0, 0, 0),
            new Product("탄산음료", 900, 2400, 14, 50, 0, 0, 0),
            new Product("우유", 900,
                    1900, 7, 30, 0, 0, 0),
            new Product("도시락", 2700, 6400, 8, 20, 0, 0, 0),
            new Product("아이스크림", 600, 1600, 7, 30, 0, 0, 0),
            new Product("맥주", 1350, 3000, 7, 40,
                    0, 0, 0),
            new Product("담배", 3500, 4500, 5, 30, 0, 0, 0),
            new Product("수입 과자", 1500,
                    4500, 8, 0, 10, 100000, 8),
            new Product("캐릭터 랜덤 굿즈", 2250, 6900, 6, 0, 20, 150000,
                    13),
            new Product("프리미엄 샌드위치", 1800, 5200, 9, 0, 25, 200000, 14),
            new Product("프리미엄 디저트", 2100, 6500, 8, 0, 30, 300000, 15),
            new Product("생활용품 세트",
                    2250, 6900, 4, 0, 45, 400000, 44),
            new Product("에너지 드링크", 1050, 3300, 12, 0, 15,
                    50000, 45),
            new Product("지역 특산품", 3000, 9000, 4, 0, 50, 500000, 46),
            new Product("단백질 음료", 1350, 4000, 8, 0, 25, 150000, 48),
            new Product("여행용품 세트", 3300,
                    10000, 3, 0, 65, 700000, 50),
            new Product("복권", 900, 1000, 5, 0, 50, 500000, 51),
            new Product("프리미엄 커피", 1350, 4100, 12, 0, 40, 300000, 60),
            new Product("수제 베이커리",
                    1800, 5700, 9, 0, 75, 800000, 81),
            new Product("한정판 굿즈", 9000, 29000, 2, 0, 150,
                    5000000, 85),
            new Product("친환경 생활용품", 3000, 9000, 4, 0, 85, 1000000, 89),
            new Product("프리미엄 도시락", 3000, 9400, 9, 0, 120, 2000000, 90),
            new Product("소주", 900,
                    2200, 10, 0, 15, 50000, 2),
            new Product("냉동식품", 2250, 6900, 7, 0, 35, 200000, 20),
            new Product("즉석 치킨", 1050, 3400, 10, 0, 60, 600000, 82),
            new Product("우산", 2550,
                    8000, 3, 0, 10, 50000, 42),
            new Product("보조배터리", 7500, 23000, 2, 0, 130, 3000000,
                    50),
            new Product("충전 케이블", 2250, 6900, 4, 0, 45, 400000, 44),
            new Product("반려동물 간식",
                    1200, 3500, 5, 0, 40, 200000, 70),
            new Product("와인", 6000, 17500, 3, 0, 140, 3000000,
                    90),
            new Product("건강기능식품", 3750, 11500, 3, 0, 120, 2500000, 48),
            new Product("명절 선물 세트", 13500, 42000, 1, 0, 160, 5000000, 46),
        };
    }
}
