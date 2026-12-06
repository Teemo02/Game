package com.example.myconvenience;
import java.nio.file.*;import java.util.*;import java.awt.image.BufferedImage;import javax.swing.*;
public class TestArtworkGallery {
 public static void main(String[] args)throws Exception{
  Set<String> kinds=new HashSet<>();for(int i=1;i<=101;i++){String asset=EventArtwork.asset(i);if(PixelShop.image(asset)==null)throw new AssertionError("missing "+i+" "+asset);kinds.add(asset);if(EventData.options(new GameData(),i,new Random(17)).isEmpty())throw new AssertionError("missing event options "+i);}
  for(int i=0;i<35;i++)if(PixelShop.image("p"+i)==null)throw new AssertionError("product "+i);
  for(int i=0;i<12;i++)if(PixelShop.image("c"+i)==null||PixelShop.image("portrait"+i)==null)throw new AssertionError("portrait "+i);
  for(int i=0;i<14;i++){BufferedImage im=PixelShop.image("ending"+i);if(im==null||im.getWidth()<300||im.getHeight()<200)throw new AssertionError("CG "+i);}
  Path dir=Files.createTempDirectory("gallery-check");try{EndingGallery gallery=new EndingGallery(dir);GameData g=new GameData();g.win=true;Random random=new Random(7);Set<Integer> chosen=new HashSet<>();for(int i=0;i<12;i++){int id=gallery.choose(g,random);if(id>=12||!chosen.add(id))throw new AssertionError("duplicate retirement");gallery.unlock(id);gallery=new EndingGallery(dir);if(gallery.count()!=i+1)throw new AssertionError("persistence");}if(gallery.choose(g,random)!=-1)throw new AssertionError("repeat before full collection");g.lottery=true;int id=gallery.choose(g,random);if(id!=12)throw new AssertionError("lottery");gallery.unlock(id);if(gallery.choose(g,random)!=-1)throw new AssertionError("repeat lottery");g.lottery=false;g.win=false;id=gallery.choose(g,random);if(id!=13)throw new AssertionError("bankruptcy");gallery.unlock(id);if(new EndingGallery(dir).count()!=14)throw new AssertionError("complete");}finally{Files.deleteIfExists(dir.resolve("ending-gallery.txt"));Files.deleteIfExists(dir);}
  if(!Desktop.goalRatio(50000,1000000000).equals("0.005%"))throw new AssertionError("goal precision");
  System.out.println("PASS: 101 event mappings / "+kinds.size()+" distinct art types; 35 products; 12 portraits; 14 CGs; retirement uniqueness; persistent gallery; exact progress");
 }
}
