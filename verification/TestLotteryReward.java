package com.example.myconvenience;
import java.nio.file.*;import java.util.*;
public class TestLotteryReward {
 public static void main(String[] args)throws Exception {
 Path dir=Files.createTempDirectory("lottery-reward");
 EndingGallery gallery=new EndingGallery(dir);
 for(int i=0;i<12;i++){gallery.unlock(i);if(gallery.lotteryReward())throw new AssertionError("early");}
 gallery.unlock(13);if(!gallery.lotteryReward())throw new AssertionError("missing reward");
 EndingGallery saved=new EndingGallery(dir);GameData g=new GameData();GameSystem s=new GameSystem(g);s.galleryReward=saved::lotteryReward;g.money=100000;g.eventTick=-1;s.tick();if(g.pending!=57)throw new AssertionError("not forced");
 EventSystem.apply(s,EventData.options(g,57,s.random).get(2),2);if(g.lottery||!saved.lotteryReward())throw new AssertionError("decline");
 g.eventOccurred=false;g.eventTick=-1;s.tick();if(g.pending!=57)throw new AssertionError("not repeated");EventSystem.apply(s,EventData.options(g,57,s.random).get(0),0);if(!g.lottery||!g.ended)throw new AssertionError("not won");
 saved.unlock(12);if(new EndingGallery(dir).lotteryReward())throw new AssertionError("reward repeated");
 System.out.println("PASS: 13 endings required, forced event, refusal retains reward, guaranteed win, persistent deactivation");
 }
}
