package com.example.myconvenience;
import java.util.*;
class TestV7 { public static void main(String[] args) { GameData g=new GameData(); int[] ids={38,49,84,86,94}, cash={200,100,150,50,150}, rep={4,3,4,2,2}; for(int i=0;i<ids.length;i++){ Event e=EventData.options(g,ids[i],new Random(0)).get(0); if(e.cash!=cash[i]*10000L||e.rep!=rep[i]||!EventSystem.once(ids[i]))throw new AssertionError(ids[i]+":"+e.cash+":"+e.rep); } System.out.println("5 rewards verified"); }}
