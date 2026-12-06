package com.example.myconvenience;

import java.io.*;
import java.util.*;

/** Original procedural 16-pixel Hangul type design. A local font is assembled at runtime;
 * no third-party font or external download is needed. */
final class DotFontSource {
    private DotFontSource() {}
    static final String FAMILY="Convenience Dot";
    private static final int UNIT=64, EM=1024;
    private static final String[] INITIAL={"ㄱ","ㄲ","ㄴ","ㄷ","ㄸ","ㄹ","ㅁ","ㅂ","ㅃ","ㅅ","ㅆ","ㅇ","ㅈ","ㅉ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"};
    private static final String[] FINAL={"","ㄱ","ㄲ","ㄱㅅ","ㄴ","ㄴㅈ","ㄴㅎ","ㄷ","ㄹ","ㄹㄱ","ㄹㅁ","ㄹㅂ","ㄹㅅ","ㄹㅌ","ㄹㅍ","ㄹㅎ","ㅁ","ㅂ","ㅂㅅ","ㅅ","ㅆ","ㅇ","ㅈ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"};
    private static final class Grid {
        final boolean[][] p=new boolean[16][16]; int advance=16;
        void dot(int x,int y){if(x>=0&&x<16&&y>=0&&y<16)p[y][x]=true;}
        void line(int x,int y,int X,int Y){int dx=Math.abs(X-x),dy=-Math.abs(Y-y),sx=x<X?1:-1,sy=y<Y?1:-1,e=dx+dy;for(;;){dot(x,y);if(x==X&&y==Y)break;int t=2*e;if(t>=dy){e+=dy;x+=sx;}if(t<=dx){e+=dx;y+=sy;}}}
        void shape(int x,int y,int w,int h,int... path){for(int i=0;i+3<path.length;i+=2){if(path[i]<0||path[i+2]<0)continue;line(x+Math.round(path[i]*(w-1)/6f),y+Math.round(path[i+1]*(h-1)/6f),x+Math.round(path[i+2]*(w-1)/6f),y+Math.round(path[i+3]*(h-1)/6f));}}
    }
    private static void consonant(Grid g,String j,int x,int y,int w,int h){
        if(w<2||h<2||j.isEmpty())return;
        if(j.length()>1){int a=(w-1)/2;consonant(g,j.substring(0,1),x,y,a,h);consonant(g,j.substring(1),x+a+1,y,w-a-1,h);return;}
        char c=j.charAt(0);String d="ㄲㄸㅃㅆㅉ";int di=d.indexOf(c);if(di>=0){String s="ㄱㄷㅂㅅㅈ".substring(di,di+1);int a=(w-1)/2;consonant(g,s,x,y,a,h);consonant(g,s,x+a+1,y,w-a-1,h);return;}
        switch(c){
            case 'ㄱ':g.shape(x,y,w,h,0,0,6,0,6,6);break;
            case 'ㄴ':g.shape(x,y,w,h,0,0,0,6,6,6);break;
            case 'ㄷ':g.shape(x,y,w,h,6,0,0,0,0,6,6,6);break;
            case 'ㄹ':g.shape(x,y,w,h,0,0,6,0,6,3,0,3,0,6,6,6);break;
            case 'ㅁ':g.shape(x,y,w,h,0,0,6,0,6,6,0,6,0,0);break;
            case 'ㅂ':g.shape(x,y,w,h,0,0,0,6,6,6,6,0,-1,-1,0,3,6,3);break;
            case 'ㅅ':g.shape(x,y,w,h,0,6,3,0,6,6);break;
            case 'ㅇ':g.shape(x,y,w,h,2,0,4,0,6,2,6,4,4,6,2,6,0,4,0,2,2,0);break;
            case 'ㅈ':g.shape(x,y,w,h,0,0,6,0,-1,-1,0,6,3,1,6,6);break;
            case 'ㅊ':g.shape(x,y,w,h,2,0,4,0,-1,-1,0,2,6,2,-1,-1,0,6,3,2,6,6);break;
            case 'ㅋ':g.shape(x,y,w,h,0,0,6,0,6,6,-1,-1,0,3,6,3);break;
            case 'ㅌ':g.shape(x,y,w,h,6,0,0,0,0,6,6,6,-1,-1,0,3,5,3);break;
            case 'ㅍ':g.shape(x,y,w,h,0,0,6,0,-1,-1,0,6,6,6,-1,-1,2,0,2,6,-1,-1,4,0,4,6);break;
            case 'ㅎ':g.shape(x,y,w,h,2,0,4,0,-1,-1,0,2,6,2,-1,-1,2,3,4,3,6,4,6,5,4,6,2,6,0,5,0,4,2,3);break;
        }
    }
    // Vertical vowels have a stem and one/two crossbars. Horizontal vowels have a base and stems.
    private static void vertical(Grid g,int v,int x,int y,int w,int h){
        int right=x+w-1, bot=y+h-1, m=y+h/2, stem=x+w/3;
        if(v==20){g.line(x+w/2,y,x+w/2,bot);return;}
        boolean left=v>=4&&v<=7; boolean twice=v==2||v==3||v==6||v==7;
        boolean pair=v==1||v==3||v==5||v==7;
        if(left)stem=pair?x+w/2:right;else stem=pair?x:x+w/3;
        g.line(stem,y,stem,bot);
        int end=left?x:(pair?Math.max(stem+1,right-2):right);
        if(twice){g.line(stem,m-1,end,m-1);g.line(stem,Math.min(bot,m+2),end,Math.min(bot,m+2));}
        else g.line(stem,m,end,m);
        if(pair)g.line(right,y,right,bot);
    }
    private static void horizontal(Grid g,int v,int x,int y,int w,int h){
        int mid=x+w/2, right=x+w-1, bot=y+h-1;
        if(v==18){g.line(x,y+h/2,right,y+h/2);return;}
        boolean down=v==13||v==17;int line=down?y:bot, end=down?bot:y;
        g.line(x,line,right,line);
        if(v==12||v==17){g.line(x+w/3,line,x+w/3,end);g.line(x+2*w/3,line,x+2*w/3,end);}else g.line(mid,line,mid,end);
    }
    private static Grid hangul(int code){
        Grid g=new Grid();int s=code-0xac00,t=s%28,v=(s/28)%21,l=s/(28*21);int topH=t==0?12:8;
        if(v<=7||v==20){consonant(g,INITIAL[l],1,1,7,topH);vertical(g,v,9,1,6,topH);}
        else if(v==8||v==12||v==13||v==17||v==18){int ch=t==0?7:4;consonant(g,INITIAL[l],3,1,10,ch);horizontal(g,v,1,ch+2,14,Math.max(2,topH-ch-1));}
        else {int ch=t==0?7:4;consonant(g,INITIAL[l],1,1,7,ch);int hv=v<=11?8:v<=16?13:18;horizontal(g,hv,1,ch+2,7,Math.max(2,topH-ch-1));int vv=v==9?0:v==10?1:v==11?20:v==14?4:v==15?5:v==16?20:20;vertical(g,vv,9,1,6,topH);}
        if(t!=0)consonant(g,FINAL[t],2,10,12,5);
        return g;
    }
    private static final String[] DIGITS={"01110/10001/10011/10101/11001/10001/01110","00100/01100/00100/00100/00100/00100/01110","01110/10001/00001/00010/00100/01000/11111","11110/00001/00001/01110/00001/00001/11110","00010/00110/01010/10010/11111/00010/00010","11111/10000/10000/11110/00001/00001/11110","01110/10000/10000/11110/10001/10001/01110","11111/00001/00010/00100/01000/01000/01000","01110/10001/10001/01110/10001/10001/01110","01110/10001/10001/01111/00001/00001/01110"};
    private static final String[] UPPER={"01110/10001/10001/11111/10001/10001/10001","11110/10001/10001/11110/10001/10001/11110","01111/10000/10000/10000/10000/10000/01111","11110/10001/10001/10001/10001/10001/11110","11111/10000/10000/11110/10000/10000/11111","11111/10000/10000/11110/10000/10000/10000","01111/10000/10000/10111/10001/10001/01111","10001/10001/10001/11111/10001/10001/10001","111/010/010/010/010/010/111","00111/00010/00010/00010/00010/10010/01100","10001/10010/10100/11000/10100/10010/10001","10000/10000/10000/10000/10000/10000/11111","10001/11011/10101/10101/10001/10001/10001","10001/11001/10101/10011/10001/10001/10001","01110/10001/10001/10001/10001/10001/01110","11110/10001/10001/11110/10000/10000/10000","01110/10001/10001/10001/10101/10010/01101","11110/10001/10001/11110/10100/10010/10001","01111/10000/10000/01110/00001/00001/11110","11111/00100/00100/00100/00100/00100/00100","10001/10001/10001/10001/10001/10001/01110","10001/10001/10001/10001/10001/01010/00100","10001/10001/10001/10101/10101/11011/10001","10001/10001/01010/00100/01010/10001/10001","10001/10001/01010/00100/00100/00100/00100","11111/00001/00010/00100/01000/10000/11111"};
    private static final String[] LOWER={"00000/00000/01110/00001/01111/10001/01111","10000/10000/10110/11001/10001/10001/11110","00000/00000/01111/10000/10000/10000/01111","00001/00001/01101/10011/10001/10001/01111","00000/00000/01110/10001/11111/10000/01110","00110/01001/01000/11100/01000/01000/01000","00000/00000/01111/10001/01111/00001/01110","10000/10000/10110/11001/10001/10001/10001","010/000/110/010/010/010/111","001/000/011/001/001/101/010","10000/10000/10010/10100/11000/10100/10010","110/010/010/010/010/010/111","00000/00000/11010/10101/10101/10101/10101","00000/00000/10110/11001/10001/10001/10001","00000/00000/01110/10001/10001/10001/01110","00000/00000/11110/10001/11110/10000/10000","00000/00000/01111/10001/01111/00001/00001","00000/00000/10111/11000/10000/10000/10000","00000/00000/01111/10000/01110/00001/11110","01000/01000/11110/01000/01000/01001/00110","00000/00000/10001/10001/10001/10011/01101","00000/00000/10001/10001/10001/01010/00100","00000/00000/10001/10001/10101/10101/01010","00000/00000/10001/01010/00100/01010/10001","00000/00000/10001/10001/01111/00001/01110","00000/00000/11111/00010/00100/01000/11111"};
    private static Grid ascii(int c){
        Grid g=new Grid();String p=null;
        if(c>='0'&&c<='9')p=DIGITS[c-'0'];else if(c>='A'&&c<='Z')p=UPPER[c-'A'];else if(c>='a'&&c<='z')p=LOWER[c-'a'];
        else switch(c){
            case ' ':g.advance=6;return g;
            case '!':p="1/1/1/1/1/0/1";break;case '"':p="101/101/101/000/000/000/000";break;
            case '#':p="01010/01010/11111/01010/11111/01010/01010";break;
            case '$':p="00100/01111/10100/01110/00101/11110/00100";break;
            case '%':p="11001/11010/00010/00100/01000/01011/10011";break;
            case '&':p="01100/10010/10100/01000/10101/10010/01101";break;
            case '\'':p="1/1/1/0/0/0/0";break;
            case '(':p="001/010/100/100/100/010/001";break;case ')':p="100/010/001/001/001/010/100";break;
            case '*':p="00000/10101/01110/11111/01110/10101/00000";break;
            case '+':case 0xff0b:p="00000/00100/00100/11111/00100/00100/00000";break;
            case ',':p="00/00/00/00/00/01/10";break;case '-':case 0x2212:p="00000/00000/00000/11111/00000/00000/00000";break;
            case '.':p="00/00/00/00/00/00/11";break;case '/':p="00001/00001/00010/00100/01000/10000/10000";break;
            case ':':p="0/0/1/0/0/1/0";break;case ';':p="00/00/01/00/00/01/10";break;
            case '<':p="0001/0010/0100/1000/0100/0010/0001";break;
            case '=':p="00000/00000/11111/00000/11111/00000/00000";break;
            case '>':case 0x203a:p="1000/0100/0010/0001/0010/0100/1000";break;
            case '?':p="01110/10001/00001/00010/00100/00000/00100";break;
            case '@':p="01110/10001/10111/10101/10111/10000/01111";break;
            case '[':p="111/100/100/100/100/100/111";break;case ']':p="111/001/001/001/001/001/111";break;
            case '\\':p="10000/10000/01000/00100/00010/00001/00001";break;
            case '^':p="00100/01010/10001/00000/00000/00000/00000";break;
            case '_':p="00000/00000/00000/00000/00000/00000/11111";break;
            case '`':p="10/01/00/00/00/00/00";break;
            case '{':p="011/010/010/100/010/010/011";break;case '}':p="110/010/010/001/010/010/110";break;
            case '|':p="1/1/1/1/1/1/1";break;case '~':p="00000/00000/01001/10110/00000/00000/00000";break;
            case 0x00b1:p="00100/00100/11111/00100/00100/00000/11111";break;
            case 0x00b7:p="00/00/00/11/00/00/00";break;
            case 0x00d7:p="00000/10001/01010/00100/01010/10001/00000";break;
            case 0x2014:case 0x2500:case 0x2501:p="0000000/0000000/0000000/1111111/0000000/0000000/0000000";break;
            case 0x20a9:p="10001/10001/11111/10101/11111/10101/01010";break;
            case 0x2161:p="1001/1001/1001/1001/1001/1001/1001";break;
            case 0x2192:p="0001000/0000100/0000010/1111111/0000010/0000100/0001000";break;
            case 0x2304:p="00000/00000/10001/01010/00100/00000/00000";break;
            default:p="11111/10001/10101/10001/10101/10001/11111";
        }
        String[] rows=p.split("/");int width=rows[0].length();g.advance=Math.min(16,width*2+2);
        for(int y=0;y<rows.length;y++)for(int x=0;x<width;x++)if(rows[y].charAt(x)=='1'){int xx=x*2+1,yy=y*2+1;g.dot(xx,yy);g.dot(xx+1,yy);g.dot(xx,yy+1);g.dot(xx+1,yy+1);}
        return g;
    }
    private static byte[] bytes(Writer w)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(b);w.write(d);d.flush();return b.toByteArray();}
    private interface Writer{void write(DataOutputStream d)throws IOException;}
    private static void zeros(DataOutputStream d,int n)throws IOException{for(int i=0;i<n;i++)d.writeByte(0);}
    private static int checksum(byte[] b){int s=0;for(int i=0;i<b.length;i+=4){int n=0;for(int j=0;j<4;j++)n=(n<<8)|(i+j<b.length?b[i+j]&255:0);s+=n;}return s;}
    private static byte[] glyph(Grid g)throws IOException{
        ArrayList<int[]> rs=new ArrayList<>();boolean[][] seen=new boolean[16][16];
        for(int y=0;y<16;y++)for(int x=0;x<16;x++)if(g.p[y][x]&&!seen[y][x]){int x2=x+1;while(x2<16&&g.p[y][x2]&&!seen[y][x2])x2++;int y2=y+1;outer:while(y2<16){for(int i=x;i<x2;i++)if(!g.p[y2][i]||seen[y2][i])break outer;y2++;}for(int j=y;j<y2;j++)for(int i=x;i<x2;i++)seen[j][i]=true;rs.add(new int[]{x*UNIT,(15-y2)*UNIT,x2*UNIT,(15-y)*UNIT});}
        if(rs.isEmpty())return new byte[0];
        int xmin=1024,xmax=-1024,ymin=1024,ymax=-1024;for(int[] r:rs){xmin=Math.min(xmin,r[0]);ymin=Math.min(ymin,r[1]);xmax=Math.max(xmax,r[2]);ymax=Math.max(ymax,r[3]);}
        final int a=xmin,b=ymin,c=xmax,e=ymax;
        return bytes(d->{d.writeShort(rs.size());d.writeShort(a);d.writeShort(b);d.writeShort(c);d.writeShort(e);for(int i=1;i<=rs.size();i++)d.writeShort(i*4-1);d.writeShort(0);for(int i=0;i<rs.size()*4;i++)d.writeByte(1);int last=0;for(int[] r:rs){for(int v:new int[]{r[0],r[0],r[2],r[2]}){d.writeShort(v-last);last=v;}}last=0;for(int[] r:rs){for(int v:new int[]{r[1],r[3],r[3],r[1]}){d.writeShort(v-last);last=v;}}});
    }
    static byte[] build()throws IOException{
        TreeMap<Integer,Integer> map=new TreeMap<>();ArrayList<Grid> gs=new ArrayList<>();gs.add(ascii(0));
        for(int c=32;c<=126;c++){map.put(c,gs.size());gs.add(ascii(c));}
        for(int c:new int[]{0x00b1,0x00b7,0x00d7,0x2014,0x203a,0x20a9,0x2161,0x2192,0x2212,0x2304,0x2500,0x2501,0xff0b}){map.put(c,gs.size());gs.add(ascii(c));}
        for(int c=0xac00;c<=0xd7a3;c++){map.put(c,gs.size());gs.add(hangul(c));}
        int count=gs.size();ByteArrayOutputStream glyf=new ByteArrayOutputStream();int[] loc=new int[count+1];int[] bearings=new int[count];
        for(int i=0;i<count;i++){loc[i]=glyf.size();byte[] data=glyph(gs.get(i));glyf.write(data);while(glyf.size()%4!=0)glyf.write(0);if(data.length>=10)bearings[i]=(short)(((data[2]&255)<<8)|(data[3]&255));}loc[count]=glyf.size();
        TreeMap<String,byte[]> tables=new TreeMap<>();tables.put("glyf",glyf.toByteArray());
        tables.put("loca",bytes(d->{for(int n:loc)d.writeInt(n);}));
        tables.put("hmtx",bytes(d->{for(int i=0;i<count;i++){d.writeShort(gs.get(i).advance*UNIT);d.writeShort(bearings[i]);}}));
        tables.put("head",bytes(d->{d.writeInt(0x10000);d.writeInt(0x10000);d.writeInt(0);d.writeInt(0x5f0f3cf5);d.writeShort(3);d.writeShort(EM);d.writeLong(0);d.writeLong(0);d.writeShort(0);d.writeShort(-64);d.writeShort(1024);d.writeShort(960);d.writeShort(0);d.writeShort(9);d.writeShort(2);d.writeShort(1);d.writeShort(0);}));
        tables.put("hhea",bytes(d->{d.writeInt(0x10000);d.writeShort(960);d.writeShort(-128);d.writeShort(64);d.writeShort(1024);d.writeShort(0);d.writeShort(0);d.writeShort(1024);d.writeShort(1);d.writeShort(0);d.writeShort(0);zeros(d,8);d.writeShort(0);d.writeShort(count);}));
        tables.put("maxp",bytes(d->{d.writeInt(0x10000);d.writeShort(count);d.writeShort(1024);d.writeShort(256);d.writeShort(0);d.writeShort(0);d.writeShort(2);for(int i=0;i<7;i++)d.writeShort(0);d.writeShort(0);}));
        tables.put("OS/2",bytes(d->{d.writeShort(0);d.writeShort(840);d.writeShort(400);d.writeShort(5);d.writeShort(0);d.writeShort(650);d.writeShort(600);d.writeShort(0);d.writeShort(75);d.writeShort(650);d.writeShort(600);d.writeShort(0);d.writeShort(350);d.writeShort(64);d.writeShort(256);d.writeShort(0);zeros(d,10);d.writeInt(1);d.writeInt(1<<24);d.writeInt(0);d.writeInt(0);d.writeBytes("DOTS");d.writeShort(64);d.writeShort(32);d.writeShort(0xff0b);d.writeShort(960);d.writeShort(-128);d.writeShort(64);d.writeShort(960);d.writeShort(128);}));
        ArrayList<int[]> seg=new ArrayList<>();for(Map.Entry<Integer,Integer> e:map.entrySet()){int cp=e.getKey(),gi=e.getValue();if(!seg.isEmpty()){int[] prev=seg.get(seg.size()-1);if(cp==prev[1]+1&&gi-cp==prev[2]){prev[1]=cp;continue;}}seg.add(new int[]{cp,cp,gi-cp});}seg.add(new int[]{65535,65535,1});int n=seg.size(),pow=Integer.highestOneBit(n);
        byte[] sub=bytes(d->{d.writeShort(4);d.writeShort(16+8*n);d.writeShort(0);d.writeShort(n*2);d.writeShort(pow*2);d.writeShort(Integer.numberOfTrailingZeros(pow));d.writeShort(n*2-pow*2);for(int[] s:seg)d.writeShort(s[1]);d.writeShort(0);for(int[] s:seg)d.writeShort(s[0]);for(int[] s:seg)d.writeShort(s[2]);for(int i=0;i<n;i++)d.writeShort(0);});
        tables.put("cmap",bytes(d->{d.writeShort(0);d.writeShort(2);d.writeShort(0);d.writeShort(3);d.writeInt(20);d.writeShort(3);d.writeShort(1);d.writeInt(20);d.write(sub);}));
        String[] names={"Original procedural Hangul pixel type",FAMILY,"Regular","ConvenienceDot-1",FAMILY,"Version 1.0","ConvenienceDot-Regular"};int[] ids={0,1,2,3,4,5,6};
        tables.put("name",bytes(d->{d.writeShort(0);d.writeShort(names.length);d.writeShort(6+12*names.length);int off=0;for(int i=0;i<names.length;i++){byte[] a=names[i].getBytes("UTF-16BE");d.writeShort(3);d.writeShort(1);d.writeShort(0x409);d.writeShort(ids[i]);d.writeShort(a.length);d.writeShort(off);off+=a.length;}for(String s:names)d.write(s.getBytes("UTF-16BE"));}));
        tables.put("post",bytes(d->{d.writeInt(0x30000);d.writeInt(0);d.writeShort(-64);d.writeShort(64);zeros(d,20);}));
        int num=tables.size(),p=Integer.highestOneBit(num),off=12+16*num;Map<String,Integer> offsets=new TreeMap<>();for(Map.Entry<String,byte[]> e:tables.entrySet()){offsets.put(e.getKey(),off);off+=(e.getValue().length+3)&~3;}
        byte[] font=bytes(d->{d.writeInt(0x10000);d.writeShort(num);d.writeShort(p*16);d.writeShort(Integer.numberOfTrailingZeros(p));d.writeShort(num*16-p*16);for(Map.Entry<String,byte[]> e:tables.entrySet()){d.writeBytes(e.getKey());d.writeInt(checksum(e.getValue()));d.writeInt(offsets.get(e.getKey()));d.writeInt(e.getValue().length);}for(byte[] b:tables.values()){d.write(b);zeros(d,(-b.length)&3);}});
        int adj=0xb1b0afba-checksum(font),i=offsets.get("head")+8;for(int j=0;j<4;j++)font[i+j]=(byte)(adj>>>(24-j*8));return font;
    }
}
