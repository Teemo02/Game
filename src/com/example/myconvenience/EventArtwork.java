package com.example.myconvenience;

/** Presentation-only mapping: event IDs, choices, weights and effects are unchanged. */
final class EventArtwork {
    private static final int[] POSITIVE={1,7,8,12,13,14,15,16,18,20,25,38,39,44,46,47,48,49,50,51,53,55,56,58,59,60,65,77,81,82,84,85,86,87,88,89,90,91,92,93,94,95,97,99};
    private static final int[] NEGATIVE={3,4,9,10,11,17,19,21,22,23,24,26,27,28,29,31,32,36,52,64,66,68,69,71,72,73,74,75,76,78,79,83,96,101};
    static String type(int id){
        switch(id){
            case 102:case 104:case 105:case 106:case 107:case 108:case 109:case 111:case 113:return "positive";
            case 103:case 110:case 112:case 115:return "negative";
            case 54:return "fire";
            case 43:return "typhoon";
            case 98:return "earthquake";
            case 80:return "flood";
            case 67:return "collision";
            case 33:case 42:return "rain";
            case 34:return "heat";
            case 35:return "cold";
            case 41:return "snow";
            case 27:return "blackout";
            case 64:return "robbery";
            case 57:return "lottery";
            default:break;
        }
        for(int n:POSITIVE)if(n==id)return "positive";
        for(int n:NEGATIVE)if(n==id)return "negative";
        return "neutral";
    }
    static String asset(int id){return "event_"+type(id);}
    static String mood(int id){return switch(type(id)){case "positive","lottery"->"positive";case "neutral"->"neutral";default->"negative";};}
    static String opening(int id){
        String specific=switch(id){
            case 1 -> "잊고 있던 예금 계좌에서 자금을 발견했습니다.";
            case 2 -> "단골손님이 외상이나 할인을 부탁하고 있습니다.";
            case 3 -> "차량이 고장 나 수리가 필요합니다.";
            case 4 -> "손님이 구입한 상품의 환불을 요청했습니다.";
            case 5 -> "손님이 매장에 지갑을 놓고 갔습니다.";
            case 6 -> "미성년자로 보이는 손님이 주류를 구매하려 합니다.";
            case 7 -> "예상하지 못했던 상속 소식이 도착했습니다.";
            case 8 -> "수입 과자 공급업체가 신규 거래를 제안합니다.";
            case 9 -> "인근에 새로운 경쟁 편의점이 문을 열었습니다.";
            case 10 -> "경쟁 편의점의 할인 행사로 고객 유출이 예상됩니다.";
            case 16 -> "임대인이 매장 운영 부담을 덜어주겠다고 합니다.";
            case 18 -> "거래처에서 우수 점포로 선정했다는 소식을 전했습니다.";
            case 22 -> "인기 상품이 품절되어 고객 대응이 필요합니다.";
            case 23 -> "판매량에 비해 재고가 많이 남아 있습니다.";
            case 38 -> "지역 소상공인 지원 사업에 선정되었습니다.";
            case 49 -> "주민 추천으로 우수 점포에 선정되었습니다.";
            case 56 -> "기업에서 매장 상품의 대량 납품을 요청했습니다.";
            case 58 -> "우수 편의점 선정 소식입니다. 가능한 혜택을 확인하세요.";
            case 84 -> "상인회에서 우수 점포 포상금을 지급합니다.";
            case 86 -> "단골 고객이 감사의 마음을 담아 후원합니다.";
            case 87 -> "옆 공간이 비었습니다. 첫 번째 매장 확장을 제안드립니다.";
            case 102 -> "첫 확장이 성공했네요. 남은 공간까지 확장할 기회입니다.";
            case 103 -> "돼지고기 소비가 줄어 도시락 판매에도 영향이 예상됩니다.";
            case 104 -> "인근 회사에서 도시락을 대량으로 단체 주문했습니다.";
            case 105 -> "지역 체육대회에서 생수를 대량으로 요청했습니다.";
            case 106 -> "학교 행사에 필요한 과자를 대량으로 주문했습니다.";
            case 107 -> "우유 공급이 늘어 매입 단가가 내려갔습니다.";
            case 108 -> "폭염으로 아이스크림 수요가 크게 증가했습니다.";
            case 109 -> "야간 손님 사이에서 컵라면이 인기를 끌고 있습니다.";
            case 110 -> "원재료 가격 상승으로 탄산음료 매입가가 올랐습니다.";
            case 111 -> "지역 축제에서 삼각김밥을 대량으로 단체 주문했습니다.";
            case 112 -> "재사용 물병 캠페인으로 생수 수요가 줄고 있습니다.";
            case 114 -> "경영에 도움이 될 수도, 부담이 될 수도 있는 상자입니다.";
            case 115 -> "수상한 사람이 선입금을 요구합니다. 거래를 확인하세요.";
            case 116 -> "도움이 필요한 이웃이 찾아왔습니다. 보답은 약속할 수 없습니다.";
            case 113 -> "인근 사무실 직원들이 프리미엄 커피를 찾고 있습니다.";
            default -> null;
        };
        if(specific!=null)return specific;
        return switch(type(id)){
        case "fire" -> "불이 났어요! 먼저 안전을 확보해야 해요.";
        case "typhoon" -> "태풍이 접근하고 있어요. 피해에 대비해야 해요.";
        case "earthquake" -> "지진이에요! 안전한 곳으로 대피하세요.";
        case "flood" -> "물이 매장까지 들어왔어요. 안전이 먼저예요.";
        case "collision" -> "차량이 매장으로 돌진했어요. 다친 사람이 없는지 확인해요.";
        case "rain" -> "비가 많이 내려요. 매장과 재고를 점검해요.";
        case "snow","cold" -> "날씨가 많이 추워졌어요. 영업에 영향이 있을 것 같아요.";
        case "heat" -> "더위가 심해요. 냉방과 상품 상태를 확인해요.";
        case "blackout" -> "전기가 끊겼어요. 냉장 상품을 먼저 확인해요.";
        case "robbery" -> "위험한 상황이에요. 먼저 안전을 확인해야 해요.";
        case "lottery" -> "뜻밖의 기회네요. 어떤 선택을 할까요?";
        default -> switch(mood(id)){case "positive" -> EventData.N[id]+" 소식이 도착했습니다. 선택지의 보상과 조건을 확인하세요.";case "negative" -> EventData.N[id]+" 상황입니다. 대응에 필요한 비용과 영향을 확인하세요.";default -> EventData.N[id]+" 관련 요청입니다. 선택에 따른 효과를 확인하세요.";};
    };}
}
