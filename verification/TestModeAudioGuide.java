package com.example.myconvenience;
import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.io.*;
public class TestModeAudioGuide {
 static void layout(Container c){c.doLayout();for(Component x:c.getComponents())if(x instanceof Container k)layout(k);}
 static void check(Container c){for(Component x:c.getComponents()){if(x instanceof JLabel l && l.getText()!=null && !l.getText().isEmpty() && (l.getWidth()<l.getPreferredSize().width||l.getHeight()<l.getPreferredSize().height))throw new AssertionError("clip "+l.getText()+" "+l.getSize()+" "+l.getPreferredSize());if(x instanceof Container k)check(k);}}
 public static void main(String[] args)throws Exception{
  for(String k:"game retire bankrupt lottery click buy sale warning stock event unlock expand debt paid shake open good bad ending save goal".split(" ")){
   try(var in=AudioSystem.getAudioInputStream(new BufferedInputStream(GameAudio.class.getResourceAsStream("/audio/"+k+".wav")))){if(in.getFrameLength()<=0)throw new AssertionError(k);}
  }
  SwingUtilities.invokeAndWait(()->{for(double f:new double[]{.75,1,1.25,1.5}){
    for(boolean b:new boolean[]{false,true}){JPanel p=Desktop.modePanel(b,()->{},()->{},()->{},t->{});ResponsiveUI.apply(p,Math.min(f,1));p.setSize((int)(1220*Math.min(f,1)),(int)(630*Math.min(f,1)));layout(p);check(p);}
    for(int i=0;i<5;i++){JPanel p=ReputationGuide.panel(i);ResponsiveUI.apply(p,Math.min(f,1));p.setSize((int)(980*Math.min(f,1)),(int)(500*Math.min(f,1)));layout(p);check(p);}
  }});
  System.out.println("PASS 21 WAV resources and mode/guide layouts");
 }
}
