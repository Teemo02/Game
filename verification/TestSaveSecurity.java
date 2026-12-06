package com.example.myconvenience;
import java.io.*;
import java.nio.file.*;
import java.util.Date;
public class TestSaveSecurity {
    static void write(Path p,Object o) throws Exception {
        try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(p))) {out.writeObject(o);}
    }
    public static void main(String[] args) throws Exception {
        Path p=Files.createTempFile("save-test", ".sav");
        try {
            GameData g=new GameData(); g.money=123456; g.log("test");
            g.history.add(new GameData.History(1,1,1,0,0));
            g.daily.add(new GameData.Daily(1,2,3)); g.effects.add(new GameData.Effect("fixed",1.2,3));
            write(p,g); GameData r=SaveSecurity.read(p);
            if(r.money!=g.money || r.products.length!=35 || r.history.size()!=1 || r.daily.size()!=1 || r.effects.size()!=1) throw new AssertionError();
            for(Object bad:new Object[]{new Date(),new int[1000001],"wrong root"}) {
                write(p,bad); try {SaveSecurity.read(p);throw new AssertionError("accepted invalid save");} catch(InvalidClassException|InvalidObjectException expected){}
            }
            try(RandomAccessFile f=new RandomAccessFile(p.toFile(),"rw")){f.setLength(64L*1024*1024+1);}
            try {SaveSecurity.read(p);throw new AssertionError();} catch(IOException expected){}
            System.out.println("Save security tests passed");
        } finally {Files.deleteIfExists(p);}
    }
}
