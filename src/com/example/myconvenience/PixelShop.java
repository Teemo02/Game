package com.example.myconvenience;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.util.*;
import java.util.List;

/** Rendering only: no change to visitors, sales, products, effects or save data. */
final class PixelShop extends JComponent {
    private static final long serialVersionUID=1L;
    static final Map<String,BufferedImage> cache=new HashMap<>();
    static BufferedImage image(String n){
        if(!cache.containsKey(n)){
            try(var in=PixelShop.class.getResourceAsStream("/pixel/"+n+".png")){
                cache.put(n,in==null?null:ImageIO.read(in));
            }catch(Exception e){cache.put(n,null);}
        }
        return cache.get(n);
    }
    static Icon icon(String n,int size){
        BufferedImage im=image(n);
        return im==null?new ImageIcon(new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB)):new ImageIcon(im.getScaledInstance(size,size,Image.SCALE_REPLICATE));
    }
    static void rect(Graphics a,int c,int x,int y,int w,int h){if(w<=0||h<=0)return;a.setColor(new Color(c));a.fillRect(x,y,w,h);}
    static void line(Graphics a,int c,int x,int y,int x2,int y2){a.setColor(new Color(c));a.drawLine(x,y,x2,y2);}
    static void framed(Graphics a,int edge,int fill,int x,int y,int w,int h){rect(a,edge,x,y,w,h);rect(a,fill,x+1,y+1,w-2,h-2);}
    static void cover(Graphics2D a,BufferedImage im,int x,int y,int w,int h){
        if(im==null||w<=0||h<=0)return;
        double scale=Math.max(w/(double)im.getWidth(),h/(double)im.getHeight());
        int iw=(int)Math.ceil(im.getWidth()*scale),ih=(int)Math.ceil(im.getHeight()*scale);
        Shape old=a.getClip();a.clipRect(x,y,w,h);a.drawImage(im,x+(w-iw)/2,y+(h-ih)/2,iw,ih,null);a.setClip(old);
    }
    static void contain(Graphics2D a,BufferedImage im,int x,int y,int w,int h){
        if(im==null||w<=0||h<=0)return;
        double scale=Math.min(w/(double)im.getWidth(),h/(double)im.getHeight());
        int iw=(int)Math.round(im.getWidth()*scale),ih=(int)Math.round(im.getHeight()*scale);
        a.drawImage(im,x+(w-iw)/2,y+(h-ih)/2,iw,ih,null);
    }
    static final int H=160;
    private static final int OUTLINE=0x553e36, WOOD=0xa36b42, CREAM=0xffe6b7;
    final GameData g;
    private long lastVisitors;
    private final ArrayList<Walker> walkers=new ArrayList<>();
    private final ArrayList<StockBin> bins=new ArrayList<>();
    private int logicalWidth=600;
    private final BufferedImage surface=new BufferedImage(1520,H*2,BufferedImage.TYPE_INT_RGB);
    private static final int[] HAIR={0x47302a,0x2b3543,0x9b6540,0x67434f,0x6d4b36,0x363747};
    private static final int[] SHIRTS={0x5e9d99,0x6684b7,0xe5966b,0xa76e89,0x7a9c5b,0xc0a565};
    private record Walker(long seed,double arrival){}
    private record StockBin(int product,Rectangle bounds){}
    PixelShop(GameData g){this.g=g;lastVisitors=g.totalVisitors;setPreferredSize(new Dimension(360,160));setToolTipText("");}
    @Override public String getToolTipText(MouseEvent e){
        if(getWidth()<=0||getHeight()<=0)return null;
        int x=e.getX()*logicalWidth/getWidth(),y=e.getY()*H/getHeight();
        for(StockBin bin:bins)if(bin.bounds.contains(x,y)){Product p=g.products[bin.product];return p.name+" · 재고 "+p.stock+"개";}
        return x>roomWidth(logicalWidth)?"편의점 확장 예정지 · "+PixelData.expansion(g)+"/2단계":"편의점 확장 "+PixelData.expansion(g)+"/2단계";
    }
    private int roomWidth(int width){return (int)(width*(.72+.13*PixelData.expansion(g)))-4;}
    private static boolean cold(int i){return switch(i){case 2,4,5,6,7,8,12,15,17,24,25,26,27,32->true;default->false;};}
    private List<List<Integer>> groups(){
        ArrayList<Integer> cool=new ArrayList<>(),dry=new ArrayList<>();
        for(int i=0;i<g.products.length;i++)if(g.products[i].unlocked)(cold(i)?cool:dry).add(i);
        ArrayList<List<Integer>> groups=new ArrayList<>();
        for(List<Integer> list:List.of(cool,dry))for(int j=0;j<list.size();j+=5)groups.add(new ArrayList<>(list.subList(j,Math.min(j+5,list.size()))));
        return groups;
    }
    private void floor(Graphics2D a,int room){
        rect(a,0x516f65,0,0,logicalWidth,H);
        // Outside the store: tiled sidewalk, planted border and unexpanded storage.
        rect(a,0x889e86,0,7,logicalWidth,H-7);
        for(int x=0;x<logicalWidth;x+=18)for(int y=0;y<H;y+=18){rect(a,(x/18+y/18)%2==0?0x9aada0:0x8c9f96,x+1,y+1,16,16);}
        rect(a,0x665448,4,3,room+3,H-6);rect(a,0xc5a17b,7,6,room-3,H-12);
        // Plaster, timber kickboards and a repeating checker tile with highlights and seams.
        rect(a,0xf1d8b0,9,7,room-7,36);
        for(int x=10;x<room;x+=28)line(a,0xe1c298,x,10,x,39);
        rect(a,0x947253,9,40,room-7,5);rect(a,0x65493c,9,44,room-7,2);
        rect(a,0xc29671,9,46,room-7,H-54);
        for(int y=47;y<H-8;y+=10)for(int x=9-((y/10)%2)*15;x<room;x+=30){
            int l=Math.max(9,x),r=Math.min(room,x+29),hh=Math.min(9,H-8-y);
            int[] tones={0xd7ad79,0xe6c08e,0xe1b888,0xcfa06f,0xe8c493};
            int fill=tones[Math.floorMod(x*7+y*3,tones.length)];
            rect(a,fill,l,y,r-l,hh);rect(a,0xf1d3a4,l,y,r-l,1);
            rect(a,0xb98b61,l,y+hh-1,r-l,1);
            if(r-l>10){rect(a,0xcda274,l+4,y+4,5,1);rect(a,0xf0cc9a,l+9,y+6,7,1);}
        }
        // 32-bit-inspired native pixel accents: rim shadows and patterned entrance lanes.
        rect(a,0xb18a63,9,46,room-7,3);rect(a,0xc5a176,9,H-13,room-7,5);
        for(int x=108;x<room-40;x+=26){rect(a,0xc09b70,x,136,20,1);rect(a,0xecc99a,x,137,20,1);}
        // Ceiling beam and a green, ivory and orange convenience-store fascia.
        rect(a,0x76503b,7,4,room-4,8);rect(a,0x355f51,9,7,room-8,7);
        rect(a,0xaad7a5,9,9,room-8,2);rect(a,0xffce7a,9,14,room-8,2);
        // Window bays with a real outdoor scene, glass sheen, frames and mullions.
        for(int x=91;x+65<room-30;x+=92){
            framed(a,OUTLINE,0x86c1ce,x,19,65,22);rect(a,0xbce0df,x+2,21,61,7);
            rect(a,0x688e67,x+3,32,59,7);rect(a,0x7da35c,x+3,29,19,5);rect(a,0x8fb569,x+42,27,19,8);
            line(a,0xe7f5e9,x+6,24,x+16,21);line(a,0xe7f5e9,x+23,29,x+36,22);
            rect(a,0x496d58,x+6,31,3,7);rect(a,0x537f58,x+9,28,9,5);rect(a,0x5b8e62,x+12,26,5,3);rect(a,0x75554a,x+32,20,2,20);rect(a,0xe7c298,x-1,40,67,2);
        }
        framed(a,0x65483d,0x568f7d,14,18,65,19);rect(a,0x78b096,16,20,61,3);
        // Pixel store mark; numbers are drawn as small raster glyphs, not stretched text.
        digits(a,"24",30,23,2,0xfff0bf);digits(a,""+PixelData.expansion(g),64,23,2,0xfff0bf);rect(a,0xeaa25f,18,33,58,2);rect(a,0xffe9bc,18,21,2,10);rect(a,0x355f51,73,20,3,12);
        for(int x=111;x<room-30;x+=105){rect(a,0x81533d,x,15,2,5);framed(a,0xa2663d,0xffe5a1,x-9,20,20,5);rect(a,0xfff4ca,x-6,21,14,2);}
        // Window and sliding entrance, threshold and welcome mat.
        int dx=room-33;framed(a,OUTLINE,0x739fa9,dx,46,30,63);framed(a,0x3b5960,0x99c9d2,dx+2,48,12,57);framed(a,0x3b5960,0x9ed0d7,dx+16,48,12,57);
        line(a,0xdef2ed,dx+4,56,dx+12,48);line(a,0xdef2ed,dx+17,72,dx+26,61);rect(a,0x44646d,dx+3,75,10,16);rect(a,0x44646d,dx+17,75,10,16);
        rect(a,0xe5cc9c,dx+11,74,2,7);rect(a,0xe5cc9c,dx+17,74,2,7);rect(a,0x706258,dx,107,30,3);
        // Sliding doors open for arrivals and departures; keep the frame pixel-aligned.
        double now=sim();boolean opening=walkers.stream().anyMatch(w->{double age=now-w.arrival;return age<1.5||age>20.5;});
        if(opening){rect(a,0x435c62,dx+9,49,12,57);rect(a,0x657e7e,dx+10,50,10,55);rect(a,0xd8e9e0,dx+3,52,3,50);rect(a,0xd8e9e0,dx+24,52,3,50);}
        framed(a,0x674d49,0xb96e68,dx-7,116,33,12);rect(a,0xdf9890,dx-5,118,29,2);line(a,0x9b5c55,dx-4,125,dx+23,125);
        // Additional space visibly opens when the expansion state changes.
        if(room<logicalWidth-14){
            int x=room+5, ew=logicalWidth-x-3;
            rect(a,0x759267,x,8,ew,H-16);
            for(int y=10;y<H-10;y+=9)for(int xx=x+2;xx<logicalWidth-4;xx+=11){
                rect(a,0x8daa73,xx,y,3,2);rect(a,0x5b8056,xx+5,y+4,2,3);
            }
            // Construction plot, gravel, striped boundary posts and materials.
            int pad=x+5, pw=ew-10;
            if(pw>12){
                rect(a,0x927b5e,pad,20,pw,H-42);
                for(int y=23;y<H-24;y+=8)for(int xx=pad+2;xx<pad+pw-3;xx+=9){
                    rect(a,0xb9a181,xx,y,3,2);rect(a,0x776d58,xx+4,y+3,2,1);
                }
                for(int xx=pad;xx<pad+pw-3;xx+=15){
                    rect(a,0x5a4a38,xx,17,3,7);rect(a,0xe6b45e,xx,17,3,3);
                    rect(a,0x5a4a38,xx,H-25,3,7);rect(a,0xe6b45e,xx,H-25,3,3);
                }
                rect(a,0xe8c071,pad,19,pw,2);rect(a,0xe8c071,pad,H-23,pw,2);
                crate(a,pad+3,30,Math.min(18,pw-5),13);
                if(pw>40){crate(a,pad+23,35,17,12);rect(a,0xd8b17a,pad+3,51,24,3);rect(a,0x98653e,pad+3,55,24,3);}
                // Construction marker: an amber diamond with a black exclamation mark.
                int cx=pad+pw/2,cy=82;
                for(int j=-9;j<=9;j++)rect(a,0x634932,cx-(9-Math.abs(j)),cy+j,2*(9-Math.abs(j))+1,1);
                for(int j=-7;j<=7;j++)rect(a,0xf5cb68,cx-(7-Math.abs(j)),cy+j,2*(7-Math.abs(j))+1,1);
                rect(a,0x59432e,cx-1,cy-4,3,6);rect(a,0x59432e,cx-1,cy+3,3,2);
            }
            line(a,0x536b5c,room+2,7,room+2,H-7);
        }
        plant(a,13,45);plant(a,room-47,15);
        a.scale(.5,.5);
        for(int yy=96;yy<300;yy+=20)for(int xx=22;xx<room*2-20;xx+=31){
            int shift=Math.floorMod(xx*13+yy*7,13);
            rect(a,0xeac79a,xx+shift,yy+5,5,1);
            rect(a,0xb88d65,xx+shift+3,yy+11,3,1);
            rect(a,0xf2d4ac,xx+2,yy+14,9,1);
        }
        for(int xx=182;xx+130<(room-30)*2;xx+=184){
            for(int j=0;j<12;j++){int tx=xx+8+j*9,ty=65-Math.floorMod(j*17,9);
                rect(a,0x527f56,tx,ty,3,5);rect(a,0x90b579,tx+1,ty-2,5,3);
            }
            rect(a,0xf1f7dc,xx+7,43,24,1);rect(a,0xb9e0d9,xx+14,46,13,1);
        }
        a.scale(2,2);
        // Wall notices, framed calendar and hanging warm lamps.
        for(int x=82;x<room-45;x+=92){framed(a,0x72513d,0xf8e7b5,x,22,8,12);rect(a,0xbb654b,x+2,24,4,2);for(int y=28;y<32;y+=2)rect(a,0xc4a272,x+2,y,4,1);}
        for(int x=111;x<room-30;x+=105){rect(a,0xf7d58c,x-4,25,10,1);rect(a,0xffe6ae,x-1,26,4,1);}
        
    }
    private static void digits(Graphics a,String text,int x,int y,int scale,int color){
        String[] d={"111101101101111","010110010010111","111001111100111","111001111001111","101101111001001","111100111001111","111100111101111","111001010010010","111101111101111","111101111001111"};
        for(char c:text.toCharArray()){if(c<'0'||c>'9'){x+=4*scale;continue;}String s=d[c-'0'];for(int j=0;j<15;j++)if(s.charAt(j)=='1')rect(a,color,x+(j%3)*scale,y+(j/3)*scale,scale,scale);x+=4*scale;}
    }
    private static void plant(Graphics a,int x,int y){
        rect(a,0x543f37,x+3,y+13,11,10);rect(a,0xc88059,x+4,y+14,9,8);rect(a,0xe6ab74,x+3,y+13,12,3);
        line(a,0x38694c,x+8,y+14,x+8,y+2);rect(a,0x2e6849,x+4,y+3,9,8);rect(a,0x4d8a54,x,y+5,7,6);rect(a,0x61995e,x+9,y,7,7);rect(a,0x8fb86a,x+5,y+1,6,4);rect(a,0x397a4e,x+10,y+8,7,4);
    }
    private static void crate(Graphics a,int x,int y,int w,int h){framed(a,0x65442f,0xb88956,x,y,w,h);rect(a,0xd0a06a,x+2,y+2,w-4,3);line(a,0x9b6a41,x+2,y+h-4,x+w-3,y+h-4);line(a,0x7d573a,x+3,y+3,x+w-4,y+h-3);}
    static int displayStock(long stock){
        return stock<=0?0:stock<10?1:stock<25?2:stock<50?3:4;
    }
    private void shelf(Graphics2D a,int x,int y,int w,List<Integer> ids,boolean fridge){
        // Cabinets have a top, depth, two visible shelves, side panels, lighting and price rails.
        int h=30,side=fridge?0x304956:0x624538,fill=fridge?0x8caeba:0xd3aa73,inner=fridge?0x365966:0x73523b;
        rect(a,0x829589,x+5,y+h,w,5);rect(a,0x795d4b,x+3,y+h,w-2,3);rect(a,0x5d493d,x+4,y+h+2,w-4,1);framed(a,side,fill,x,y,w,h);rect(a,fridge?0xdaedf0:0xeacb8a,x+2,y+2,w-4,5);
        rect(a,inner,x+3,y+8,w-6,19);rect(a,fridge?0xb4d4dc:0xd7a46b,x+3,y+17,w-6,2);rect(a,fridge?0xd8e9eb:0xe7c489,x+2,y+27,w-4,2);
        // individual lit cabinet bays, ventilation slots and shelf edging
        rect(a,fridge?0xf2fbf5:0xffe5aa,x+3,y+3,w-6,2);
        for(int xx=x+4;xx<x+w-4;xx+=4)rect(a,fridge?0x466574:0xa27652,xx,y+6,2,1);
        rect(a,fridge?0x263f4b:0x513a32,x+2,y+29,w-4,1);
        int count=Math.max(5,ids.size());
        for(int k=0;k<count;k++){
            int left=x+4+k*(w-8)/count,right=x+4+(k+1)*(w-8)/count,bw=Math.max(1,right-left);
            if(k>0)line(a,fridge?0x94b5bc:0x96653d,left,y+8,left,y+26);
            if(k>=ids.size())continue;
            int id=ids.get(k);Product p=g.products[id];int stock=displayStock(p.stock),size=Math.min(9,Math.max(5,bw/2));
            BufferedImage im=image("p"+id);
            for(int j=0;j<Math.min(4,stock);j++){
                int xx=left+1+(j%2)*Math.max(1,(bw-2)/2),yy=y+8+(j/2)*10;
                if(im!=null)a.drawImage(im,xx,yy,size,size,null);else framed(a,0x544b3f,0xe0b86b,xx,yy,size,size);
            }
            rect(a,0xffefc3,left+1,y+28,Math.min(6,bw-1),1);
            // A tiny product label remains even when the shelf is empty.
            if(im!=null)a.drawImage(im,left+1,y+27,Math.min(3,bw-2),2,null);
            if(stock==0){rect(a,0xc35b50,left+1,y+26,Math.min(bw-1,5),2);}else{rect(a,0xffd274,left+1,y+26,Math.min(bw-1,4),1);}
            bins.add(new StockBin(id,new Rectangle(left,y+7,bw,23)));
        }
        a.scale(.5,.5);
        for(int xx=x*2+5;xx<(x+w)*2-5;xx+=7){
            rect(a,fridge?0xe5f3ef:0xf5d39e,xx,y*2+5,4,1);
            rect(a,fridge?0x6a8c94:0x9a6d46,xx,y*2+56,3,1);
        }
        rect(a,fridge?0xd9e8e8:0xf3c789,x*2+3,y*2+16,1,39);
        rect(a,fridge?0x263f4b:0x67452f,(x+w)*2-3,y*2+15,1,44);
        a.scale(2,2);
        if(fridge){line(a,0xe0f2ed,x+5,y+8,x+5,y+25);line(a,0xb8dce2,x+7,y+8,x+10,y+11);rect(a,0xe6e4d3,x+w-5,y+14,1,7);}
    }
    private void counter(Graphics2D a,int room){
        // Register, scanner, receipt printer, and the clerk behind the counter.
        person(a,43,91,0,1,0,false);
        rect(a,0xae8567,19,119,72,6);framed(a,OUTLINE,WOOD,12,103,82,22);rect(a,0xecc58c,14,105,78,8);
        rect(a,0xa26742,14,115,78,8);for(int x=17;x<90;x+=13){rect(a,0x925d3e,x,117,1,5);rect(a,0xd6a16b,x+2,118,7,1);}line(a,0xcf9c66,15,116,90,116);line(a,0x6c4c3d,14,124,92,124);
        framed(a,0x342f37,0x627e90,62,94,19,14);rect(a,0xaad1da,64,96,15,7);rect(a,0x443e46,69,108,5,3);rect(a,0x493a39,64,111,14,2);
        framed(a,0x58463f,0xc8d0c2,18,101,13,10);rect(a,0xfff5d9,21,99,8,4);rect(a,0x423d3e,47,108,10,3);rect(a,0xe58c6e,48,109,8,1);
        int lamp=(int)(sim()*2)%3;rect(a,0x533d36,72,102,5,2);rect(a,lamp==0?0xffde8a:0x7ab68a,73,102,3,1);
        rect(a,0x4f453d,24,107,5,1);rect(a,0xf6e5bf,22,105,6,2);
        rect(a,0x7b5342,90,107,2,15);plant(a,9,130);
        a.scale(.5,.5);
        for(int i=0;i<9;i++){rect(a,0xc9a16d,30+i*16,214,8,1);rect(a,0x895a3e,34+i*16,237,11,1);}
        for(int i=0;i<3;i++){rect(a,0x547a86,130,196+i*4,20-i*3,1);}
        rect(a,0xeae0c5,41,204,12,1);rect(a,0x7c8f86,42,207,9,1);
        a.scale(2,2);
    }
    private static void person(Graphics2D a,int x,int y,int direction,int look,int step,boolean bag){
        // 16x25 handcrafted sprite; x,y = feet, four facing directions and two walk frames.
        int hair=HAIR[Math.floorMod(look,HAIR.length)],shirt=SHIRTS[Math.floorMod(look,SHIRTS.length)],skin=0xf3c6a0,shade=0xcb997f;
        int X=x-8,Y=y-25;
        rect(a,0x957b65,X+1,Y+23,15,3);rect(a,0x9b826c,X+3,Y+24,11,2);
        // feet and alternating stride, then trousers.
        int swing=new int[]{0,1,2,1,0,-1,-2,-1}[Math.floorMod(step,8)];
        // Pixel-art stride: alternate shoes and arm positions without interpolation.
        rect(a,0x39363c,X+4,Y+18,4,5+swing);rect(a,0x39363c,X+9,Y+18,4,6-swing);
        rect(a,0x27383e,X+3,Y+22+swing,5,2);rect(a,0x27383e,X+9,Y+23-swing,5,2);rect(a,0x849395,X+3,Y+22+swing,3,1);rect(a,0x849395,X+9,Y+23-swing,3,1);
        rect(a,OUTLINE,X+3,Y+10,11,9);rect(a,shirt,X+4,Y+11,9,8);rect(a,0xffe2bd,X+6,Y+11,5,1);rect(a,0x4a4141,X+4,Y+15,1,2);rect(a,0xffffff&((shirt>>1)&0x7f7f7f),X+4,Y+17,9,1);
        if(direction==2||direction==3){int side=direction==2?0:1;rect(a,OUTLINE,X+(side==0?1:13),Y+11,3,7);rect(a,skin,X+(side==0?2:13),Y+15,2,3);}
        else{rect(a,OUTLINE,X+1,Y+11,3,7);rect(a,OUTLINE,X+13,Y+11,3,7);rect(a,skin,X+2,Y+15,2,3);rect(a,skin,X+13,Y+15,2,3);}
        rect(a,OUTLINE,X+2,Y+1,13,11);rect(a,hair,X+3,Y+2,11,9);rect(a,hair,X+5,Y,7,2);rect(a,0xffffff&((hair>>1)&0x7f7f7f),X+3,Y+2,2,5);
        if(direction!=1){rect(a,skin,X+4,Y+5,9,6);rect(a,shade,X+4,Y+10,9,1);rect(a,hair,X+3,Y+3,11,3);rect(a,hair,X+3,Y+5,2,4);rect(a,hair,X+11,Y+5,3,2);
            if(direction==0){rect(a,0x3a3132,X+6,Y+7,1,2);rect(a,0x3a3132,X+10,Y+7,1,2);rect(a,0xd58f80,X+5,Y+9,2,1);rect(a,0xd58f80,X+11,Y+9,2,1);}else rect(a,0x3a3132,X+(direction==2?5:11),Y+7,1,2);
        }else{rect(a,hair,X+3,Y+4,11,7);line(a,0x88674f,X+5,Y+2,X+10,Y+2);}
        if(direction==0){rect(a,0xffe8bf,X+7,Y+11,3,2);rect(a,0xf0f2d6,X+8,Y+13,1,4);}
        if(bag){framed(a,0x785741,0xead2a1,X+13,Y+15,6,7);rect(a,0xb58a5c,X+15,Y+13,2,3);}
        // Crisp one-pixel highlights on the native raster.
        int hi=((hair&0xfefefe)>>1)+0x38302a;
        for(int i=0;i<4;i++)rect(a,hi,X+4+i*2,Y+2+i%2,1,1);
        if(direction!=1){rect(a,0xffe4c5,X+5,Y+6,2,1);rect(a,0xb77a69,X+8,Y+9,1,1);}
        if(look%3==1){rect(a,0x3b3540,X+3,Y+6,11,1);}
        if(look%6==4){rect(a,shirt,X+2,Y,13,3);rect(a,OUTLINE,X+1,Y+3,15,1);}
        a.scale(.5,.5);
        int u=X*2,v=Y*2;
        for(int j=0;j<6;j++)rect(a,hi,u+8+j*3,v+4+j%3,2,1);
        if(direction!=1){rect(a,0xffe2bb,u+10,v+11,6,1);rect(a,0xb77a69,u+16,v+19,3,1);rect(a,0xffecc9,u+12,v+14,1,1);rect(a,0xffecc9,u+20,v+14,1,1);}
        int shadeShirt=(shirt&0xfefefe)>>1;
        rect(a,shadeShirt,u+9,v+26,1,9);rect(a,0xc5bba9,u+20,v+28,2,1);
        rect(a,0xadb8b4,u+8,v+46+swing*2,3,1);rect(a,0xadb8b4,u+20,v+47-swing*2,3,1);
        if(bag){rect(a,0xffe9ba,u+28,v+33,5,1);rect(a,0xa97a53,u+30,v+37,3,2);}
        a.scale(2,2);

    }
    private double sim(){return (g.day-1.0)*GameConfig.DAY_TICKS+g.tick+Math.min(499,Math.max(0,g.carry))/500.0;}
    private static double duration(long seed){return 19+Math.floorMod(seed*17,13);}
    static int[] walkPose(long seed,double age,int room){
        java.util.Random r=new java.util.Random(seed*7919+13);
        int door=room-20, first=118+r.nextInt(Math.max(1,room-200)),second=118+r.nextInt(Math.max(1,room-200)),lane=130+r.nextInt(14),browse=80+r.nextInt(10);
        int route=r.nextInt(8);double speed=.82+r.nextDouble()*.48, wait=2+r.nextDouble()*4;
        int[][] pts=route==0?new int[][]{{door,110},{door,lane},{first,lane},{first,browse},{first,browse},{104,125},{104,125},{door,lane},{door,110}}:
            route==1?new int[][]{{door,110},{door,lane},{second,lane},{second,browse},{first,browse},{first,browse},{104,125},{104,125},{door,140},{door,110}}:
            route==2?new int[][]{{door,110},{door,lane},{first,lane},{first,browse},{first,browse},{second,browse},{second,lane},{104,125},{104,125},{door,lane},{door,110}}:
            route==3?new int[][]{{door,110},{door,lane},{first,lane},{first,browse},{first,browse},{first,lane},{door,lane},{door,110}}:
            route==4?new int[][]{{door,110},{door,lane},{104,lane},{104,125},{104,125},{104,lane},{door,lane},{door,110}}:
            route==5?new int[][]{{door,110},{door,lane},{second,lane},{second,lane},{first,lane},{first,browse},{first,browse},{first,lane},{104,lane},{104,125},{104,125},{door,lane},{door,110}}:
            route==6?new int[][]{{door,110},{door,lane},{second,lane},{second,browse},{second,browse},{second,lane},{first,lane},{first,lane},{door,lane},{door,110}}:
            new int[][]{{door,110},{door,lane},{first,lane},{first,browse},{first,browse},{first,lane},{second,lane},{second,browse},{second,browse},{second,lane},{104,lane},{104,125},{104,125},{door,lane},{door,110}};
        double[] times=new double[pts.length-1];double total=0;
        for(int i=0;i<times.length;i++){int dx=pts[i+1][0]-pts[i][0],dy=pts[i+1][1]-pts[i][1];times[i]=dx==0&&dy==0?wait*(.6+r.nextDouble()*.9):Math.max(.8,Math.hypot(dx,dy)/(45*speed));total+=times[i];}
        double t=Math.max(0,Math.min(total-0.001,age/duration(seed)*total));int k=0;while(k<times.length-1&&t>=times[k])t-=times[k++];
        int dx=pts[k+1][0]-pts[k][0],dy=pts[k+1][1]-pts[k][1];double f=t/times[k];int dir=Math.abs(dx)>Math.abs(dy)?dx<0?2:3:dy<0?1:0;
        boolean stop=dx==0&&dy==0,bag=route!=3&&route!=6&&k>=pts.length-3;int phase=stop?0:(int)(age*8*speed)&7;
        return new int[]{(int)(pts[k][0]+dx*f),(int)(pts[k][1]+dy*f),dir,Math.floorMod(seed,6),phase,bag?1:0};
    }
    // Sixteen distinct shopping routines, following the actual unlocked shelf layout.
    static final int[][] CUSTOMER_PATTERNS={
        {0},{1},{0,1},{1,0},{0,1,2},{2,1,0},{0,2,0},{1,2,1},
        {0,1,2,3},{3,1,0},{0,2,1,3},{2,0,3,1},
        {0},{0,1},{1,0,2},{2,1,0,3}
    };
    static int customerPattern(long seed){return new Random(seed*7919+13).nextInt(CUSTOMER_PATTERNS.length);}
    private int[] placedPose(long seed,double age,int room){
        Random r=new Random(seed*7919+13);
        int pattern=r.nextInt(CUSTOMER_PATTERNS.length);
        int door=room-20, corridor=room-43, lower=136, upper=82;
        ArrayList<int[]> route=new ArrayList<>();
        route.add(new int[]{door,110});route.add(new int[]{door,lower});route.add(new int[]{corridor,lower});
        ArrayList<StockBin> targets=new ArrayList<>(bins);
        Collections.shuffle(targets,r);
        int[] routine=CUSTOMER_PATTERNS[pattern];
        for(int index:routine){
            if(targets.isEmpty())break;
            Rectangle b=targets.get(index%targets.size()).bounds;
            int lane=b.y<80?upper:lower;
            int x=b.x+b.width/2;
            route.add(new int[]{corridor,lane});route.add(new int[]{x,lane});
            route.add(new int[]{x,lane});route.add(new int[]{corridor,lane});
        }
        route.add(new int[]{corridor,lower});
        boolean buys=pattern<12;
        if(buys){route.add(new int[]{104,lower});route.add(new int[]{104,128});route.add(new int[]{104,128});route.add(new int[]{104,lower});}
        route.add(new int[]{door,lower});route.add(new int[]{door,110});
        double[] times=new double[route.size()-1];double total=0,speed=.8+r.nextDouble()*.6;
        for(int i=0;i<times.length;i++){
            int[] p=route.get(i),q=route.get(i+1);double dist=Math.hypot(p[0]-q[0],p[1]-q[1]);
            times[i]=dist==0?2+r.nextDouble()*3:Math.max(.3,dist/(45*speed));total+=times[i];
        }
        double t=Math.max(0,Math.min(total-.001,age/duration(seed)*total));int k=0;
        while(k<times.length-1&&t>=times[k])t-=times[k++];
        int[] p=route.get(k),q=route.get(k+1);int dx=q[0]-p[0],dy=q[1]-p[1];double f=t/times[k];
        int dir=dx==0&&dy==0?1:Math.abs(dx)>Math.abs(dy)?(dx<0?2:3):(dy<0?1:0);
        return new int[]{(int)(p[0]+dx*f),(int)(p[1]+dy*f),dir,Math.floorMod(seed,6),dx==0&&dy==0?0:(int)(age*8*speed)&7,buys&&k>=route.size()-4?1:0};
    }
    private void customers(Graphics2D a,int room){
        double now=sim();walkers.removeIf(w->now-w.arrival>duration(w.seed)||now<w.arrival-2);
        long diff=Math.max(0,g.totalVisitors-lastVisitors);int n=(int)Math.min(diff,8-walkers.size());
        for(int j=0;j<n;j++)walkers.add(new Walker(g.totalVisitors+j,now-j*.37));lastVisitors=g.totalVisitors;
        ArrayList<int[]> poses=new ArrayList<>();for(Walker w:walkers)poses.add(placedPose(w.seed,Math.max(0,now-w.arrival),room));
        poses.sort(Comparator.comparingInt(p->p[1]));for(int[] p:poses)person(a,p[0],p[1],p[2],p[3],p[4],p[5]!=0);
    }
    @Override protected void paintComponent(Graphics gr){
        super.paintComponent(gr);if(getWidth()<=0||getHeight()<=0)return;
        logicalWidth=Math.max(480,Math.min(760,(int)Math.round(getWidth()*H/(double)getHeight())));
        Graphics2D a=surface.createGraphics();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        a.scale(2,2);int room=roomWidth(logicalWidth);floor(a,room);
        // Pixel floor aisle markers and animated entrance indicator.
        for(int x=104;x<room-40;x+=16){rect(a,0xc59c73,x,127,5,1);rect(a,0xf1d1a1,x,128,5,1);}
        int light=(int)(sim()/3)%2==0?0x9be29b:0x568b65;rect(a,0x46584a,room-31,43,8,3);rect(a,light,room-30,44,6,1);bins.clear();List<List<Integer>> shelves=groups();int cols=4+PixelData.expansion(g);int available=room-145;int sw=Math.max(25,(available-(cols-1)*7)/cols),start=94;
        for(int k=0;k<Math.max(2+PixelData.expansion(g)*2,shelves.size());k++){
            int col=k%cols,row=k/cols;if(row>1)break;List<Integer> ids=k<shelves.size()?shelves.get(k):List.of();
            boolean fridge=!ids.isEmpty()&&cold(ids.get(0));shelf(a,start+col*(sw+7),row==0?45:88,sw,ids,fridge);
        }
        counter(a,room);detail(a,room);customers(a,room);a.dispose();Graphics2D out=(Graphics2D)gr.create();out.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);out.drawImage(surface,0,0,getWidth(),getHeight(),0,0,logicalWidth*2,H*2,null);out.dispose();
    }
    private void detail(Graphics2D a,int room){
        int phase=(int)(sim()*5)%8;
        for(int i=0;i<3;i++)rect(a,i==phase%3?0xffe6a0:0x5b9a84,66+i*3,101,1,1);
        rect(a,0xc8e8e1,room-30,52,1,17);
    }
    static JComponent banner(int id){
        JComponent c=new JComponent(){@Override protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);int w=getWidth(),h=getHeight();rect(a,0x65412e,0,0,w,h);rect(a,0xf1ca86,3,3,w-6,h-6);BufferedImage im=image(EventArtwork.asset(id));if(im==null)im=image("event_"+EventArtwork.mood(id));cover(a,im,7,7,Math.max(1,w-14),Math.max(1,h-14));rect(a,0x412c27,5,5,w-10,2);rect(a,0xffe0a1,7,h-7,w-14,2);a.dispose();}};
        c.setPreferredSize(new Dimension(600,180));c.setMinimumSize(new Dimension(120,180));c.setMaximumSize(new Dimension(Integer.MAX_VALUE,180));return c;
    }
    static JPanel eventBackground(){return new JPanel(new BorderLayout(16,0)){
        @Override protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);cover(a,image("event_backdrop"),0,0,getWidth(),getHeight());a.setColor(new Color(43,29,25,72));a.fillRect(0,0,getWidth(),getHeight());a.dispose();}
    };}
    static JPanel portrait(int id){
        int role=PixelData.role(id);JPanel p=new JPanel(new BorderLayout(0,3));p.setOpaque(false);p.setPreferredSize(new Dimension(435,550));
        JTextArea text=new JTextArea(PixelData.LINES[role][0]);text.setEditable(false);text.setFocusable(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setFont(Desktop.dot(18,true));text.setForeground(new Color(0x493122));text.setOpaque(false);text.setBorder(BorderFactory.createEmptyBorder(8,14,8,14));
        JPanel bubble=new JPanel(new BorderLayout());bubble.setBackground(new Color(0xffefd2));bubble.setBorder(BorderFactory.createLineBorder(new Color(0x795238),3));bubble.add(text);bubble.setPreferredSize(new Dimension(435,66));p.add(bubble,BorderLayout.NORTH);
        JComponent art=new JComponent(){@Override protected void paintComponent(Graphics g){BufferedImage im=image("portrait"+role);if(im==null)return;Graphics2D a=(Graphics2D)g.create();double f=Math.min(getWidth()/(double)im.getWidth(),getHeight()/(double)im.getHeight());a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,f<1?RenderingHints.VALUE_INTERPOLATION_BICUBIC:RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);int w=(int)(im.getWidth()*f),h=(int)(im.getHeight()*f);a.drawImage(im,(getWidth()-w)/2,getHeight()-h,w,h,null);a.dispose();}};
        JLabel speaker=new JLabel(PixelData.NAMES[role],SwingConstants.CENTER);speaker.setFont(Desktop.dot(22,true));speaker.setForeground(new Color(0x493122));speaker.setBackground(new Color(0xffefd2));speaker.setOpaque(true);speaker.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x795238),3),BorderFactory.createEmptyBorder(5,8,5,8)));p.add(speaker,BorderLayout.SOUTH);
        art.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));p.add(art,BorderLayout.CENTER);art.addMouseListener(new MouseAdapter(){int n=0;@Override public void mouseClicked(MouseEvent e){text.setText(PixelData.LINES[role][n++%5]);}});return p;
    }
    static void menuArt(Graphics2D a,int w,int h){
        a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        cover(a,image("menu_scene"),0,0,w,h);a.setColor(new Color(39,31,28,38));a.fillRect(0,0,w,h);
        long t=System.currentTimeMillis()/80;
        for(int i=0;i<28;i++){int x=(int)Math.floorMod(i*113L+t*(1+i%3),Math.max(1,w)),y=(int)Math.floorMod(i*71L+t/3,Math.max(1,h));int alpha=55+(int)Math.floorMod(i*31+t*5,120);a.setColor(new Color(255,227,152,alpha));int s=2+(i%3)*2;a.fillRect(x,y,s,s);if(i%5==0){a.fillRect(x-s,y+1,s*3,2);a.fillRect(x+1,y-s,2,s*3);}}
        int margin=Math.max(12,w/70);rect(a,0x62412e,0,0,w,margin/2);rect(a,0xd2a66a,0,margin/2,w,2);rect(a,0x62412e,0,h-margin/2,w,margin/2);
    }
}
