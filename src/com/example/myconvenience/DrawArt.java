package com.example.myconvenience;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
final class DrawArt extends JComponent {
    int frame;
    final Timer timer;
    final Runnable finished;
    DrawArt(Runnable finished) {
        this.finished=finished;
        setPreferredSize(new Dimension(420,220));
        timer=new Timer(40,e->{frame++;if(frame==15)GameAudio.play("open");repaint();if(frame>=38){timerStop();finished.run();}});
    }
    void timerStop(){timer.stop();}
    @Override public void addNotify(){super.addNotify();timer.start();}
    @Override public void removeNotify(){timer.stop();super.removeNotify();}
    static void r(Graphics a,int c,int x,int y,int w,int h){PixelShop.rect(a,c,x,y,w,h);}
    static void star(Graphics a,int x,int y,int s){r(a,0xffc866,x-s,y,s*2+1,1);r(a,0xffc866,x,y-s,1,s*2+1);r(a,0xfff2c4,x-1,y-1,3,3);}
    static BufferedImage render(int f){
        BufferedImage im=new BufferedImage(384,224,BufferedImage.TYPE_INT_RGB);
        Graphics2D a=im.createGraphics();a.scale(2,2);
        r(a,0x211b2d,0,0,192,112);
        for(int y=0;y<112;y+=4)for(int x=0;x<192;x+=4){int d=Math.abs(x-96)+Math.abs(y-58);r(a,d<40?0x4e3440:d<76?0x39283a:0x292235,x,y,4,4);}
        r(a,0x100f1c,48,95,96,5);r(a,0x181422,42,97,108,2);
        int shake=f<14?(f%4<2?-1:1)*(f/5):0, lift=Math.min(34,Math.max(0,(f-14)*3));
        a.translate(shake,0);
        if(lift>0){for(int i=0;i<18;i++){double angle=i*2.399;int rad=12+Math.min(35,(f-14)*2)+(i%4)*6;star(a,96+(int)(Math.cos(angle)*rad),53+(int)(Math.sin(angle)*rad*.65),1+i%3);}}
        r(a,0x241720,54,59,84,36);r(a,0x8c3c32,56,61,80,32);r(a,0xd46846,59,63,74,26);r(a,0xb34d36,59,83,74,6);
        for(int y=67;y<85;y+=5){r(a,0xb85439,60,y,72,1);r(a,0xe47d50,62,y+1,68,1);}
        for(int x:new int[]{60,124}){r(a,0x794b2a,x,60,8,33);r(a,0xd99b45,x+1,61,6,30);r(a,0xffdb85,x+2,62,2,26);r(a,0x9a602f,x+5,65,1,24);for(int y=66;y<=86;y+=10){r(a,0x72422a,x+2,y,3,3);r(a,0xffe8a0,x+2,y,1,1);}}
        r(a,0x513021,87,62,18,19);r(a,0xe0a14b,89,64,14,15);r(a,0xffdf8c,90,65,12,3);r(a,0x65402d,95,69,3,7);
        if(lift>0){r(a,0x4c2429,57,56,78,7);r(a,0xffb952,61,57,70,4);r(a,0xfff0b7,67,58,58,2);}
        int y=39-lift;
        r(a,0x251720,53,y+5,86,18);r(a,0x251720,59,y,74,6);r(a,0x8a3c36,55,y+6,82,15);r(a,0xd86b46,59,y+3,74,12);r(a,0xf39458,63,y+3,66,2);r(a,0x9d4835,56,y+16,80,5);
        for(int x:new int[]{60,124}){r(a,0xd9a04b,x,y+3,8,18);r(a,0xffdf8c,x+1,y+4,2,15);r(a,0x94602f,x+6,y+5,1,15);}
        r(a,0xf2c06b,85,y+2,22,3);r(a,0x986035,85,y+5,22,1);
        if(f>=30){r(a,0x482a29,83,28,26,23);r(a,0xf7ca70,85,30,22,19);r(a,0xffecc0,87,32,18,15);r(a,0xc58b45,90,37,12,2);r(a,0xc58b45,90,41,9,2);}
        a.scale(.5,.5);
        // Fine grain and metal highlights on twice the native raster.
        for(int j=0;j<8;j++){int xx=140+j*12,yy=134+(j%3)*10;r(a,0xe88b5a,xx,yy,7,1);r(a,0x9c4936,xx+3,yy+4,5,1);}
        for(int xx:new int[]{123,251})for(int yy=134;yy<181;yy+=9){r(a,0xffe5a0,xx,yy,2,1);r(a,0x98602f,xx+7,yy+3,2,1);}
        int ly=(39-lift)*2;
        for(int xx=140;xx<250;xx+=11){r(a,0xf1945b,xx,ly+13,5,1);r(a,0xa54d35,xx+3,ly+23,4,1);}
        a.dispose();return im;
    }
    @Override protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);BufferedImage im=render(frame);double s=Math.min(getWidth()/192.0,getHeight()/112.0);int w=(int)(192*s),h=(int)(112*s);a.drawImage(im,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);a.dispose();}
}
