package com.example.myconvenience;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class Desktop extends JFrame {
    static String deltaHtml(String value,String delta) { return "<html>"+value+(delta.isEmpty()?"":" <font color='#A34236'>"+delta+"</font>")+"</html>"; }
    static String priceHtml(long base,long actual) { return base==actual?Improvements.num(actual)+"원":"<html><s>"+Improvements.num(base)+"원</s><br><font color='#A34236'>"+Improvements.num(actual)+"원<br>"+(actual<base?"SALE ":"")+String.format(java.util.Locale.KOREA,"%+.1f%%",100.0*(actual-base)/base)+"</font></html>"; }
    static String priceRatioHtml(Product p,long configured,long actual) {
        String ratio=String.format(java.util.Locale.KOREA,"%.1f%%",100.0*configured/p.base).replace(".0%","%");
        String effective=String.format(java.util.Locale.KOREA,"%.1f%%",100.0*actual/p.base).replace(".0%","%");
        if(configured==actual)return Improvements.num(actual)+"원 ("+ratio+")";
        return "<html>설정 "+Improvements.num(configured)+"원 ("+ratio+")<br><font color='#A34236'>"+Improvements.num(actual)+"원 ("+effective+")<br>"+(actual<configured?"SALE ":"")+String.format(java.util.Locale.KOREA,"%+.1f%%",100.0*(actual-configured)/configured)+"</font></html>";
    }
    static final Color PAPER=new Color(242, 219, 170), INK=new Color(62, 43, 35), LINE=new Color(185,
            176, 157);
    static final Color CARD=new Color(255, 237, 194), SOFT=new Color(222, 173, 107);
    GameData g;
    GameData draftOwner;
    long[] purchaseDraft=new long[35];
    int purchaseStep=1;
    GameSystem sys;
    boolean paused;
    int modal;
    long last=System.nanoTime();
    JPanel root, stats, actions;
    JLabel day, modeInfo, stateInfo, money, warningTitle;
    JPanel warning;
    JTextPane warningText;
    JScrollPane warningScroll;
    JProgressBar progress;
    JTextPane journal;
    javax.swing.Timer timer;
    int scale=100;
    final Path dir=Paths.get(System.getProperty("user.home"), ".myconvenience-pc");
    final EndingGallery gallery=new EndingGallery(dir);
    int lastEnding=-1;
    boolean newGallery;
    public static void main(String[] a) {
        SwingUtilities.invokeLater(()-> {
            theme();
            new Desktop().setVisible(true);
        });
    }

    static final Font DOT=loadDot();
    static Font loadDot(){
        try { Font f=Font.createFont(Font.TRUETYPE_FONT,new ByteArrayInputStream(DotFontSource.build()));
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f); return f;
        } catch(Exception ex){throw new IllegalStateException("Pixel font initialization",ex);}
    }
    static Font dot(int n,boolean bold){return DOT.deriveFont(bold?Font.BOLD:Font.PLAIN,(float)n);}
    static void pixelFrame(Graphics g,int x,int y,int w,int h,Color fill,Color edge){
        PixelTheme.frame(g,x,y,w,h,fill,edge);
    }
    public static class DotScroll extends javax.swing.plaf.basic.BasicScrollBarUI {
        public static javax.swing.plaf.ComponentUI createUI(JComponent c){return new DotScroll();}
        protected JButton createDecreaseButton(int o){return zero();}
        protected JButton createIncreaseButton(int o){return zero();}
        private JButton zero(){JButton b=new JButton();b.setPreferredSize(new Dimension(0,0));return b;}
        protected void paintTrack(Graphics g,JComponent c,Rectangle r){g.setColor(new Color(0xe3c99a));g.fillRect(r.x,r.y,r.width,r.height);g.setColor(new Color(0x795238));g.drawRect(r.x,r.y,r.width-1,r.height-1);}
        protected void paintThumb(Graphics g,JComponent c,Rectangle r){if(r.isEmpty()||!c.isEnabled())return;pixelFrame(g,r.x+1,r.y+1,r.width-2,r.height-2,new Color(0xb88b53),new Color(0x795238));}
    }
    static void theme() {
        UIDefaults defaults=UIManager.getDefaults();
        for(Object k:Collections.list(defaults.keys())){Object v=defaults.get(k);if(v instanceof Font f)UIManager.put(k,new javax.swing.plaf.FontUIResource(dot(Math.max(12,f.getSize()),f.isBold())));}
        UIManager.put("ScrollBarUI",DotScroll.class.getName());
        UIManager.put(DotScroll.class.getName(),DotScroll.class);
        UIManager.put("Button.font",new javax.swing.plaf.FontUIResource(dot(16,false)));
        for(String k:new String[] {
            "Panel.background", "Viewport.background", "ScrollPane.background", "Table.background",
                    "TableHeader.background", "ComboBox.background", "TextField.background",
                    "TextArea.background", "OptionPane.background"
        })UIManager.put(k, PAPER);
        for(String k:new String[] {
            "Label.foreground", "Table.foreground", "Button.foreground", "ComboBox.foreground"
        })UIManager.put(k, INK);
        UIManager.put("Table.selectionBackground", new Color(218, 210, 191));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.thumb", LINE);
        UIManager.put("ScrollBar.track", PAPER);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Table.gridColor", new Color(220, 214, 200));
        UIManager.put("ComboBox.selectionBackground", SOFT);
        UIManager.put("ComboBox.selectionForeground", INK);
        UIManager.put("ComboBox.font", dot(17,false));
    }

    static class SoftCombo<T> extends JComboBox<T> {
        SoftCombo(T[] items) { super(items); setOpaque(false); setBorder(BorderFactory.createEmptyBorder(3,8,3,8)); setUI(new javax.swing.plaf.basic.BasicComboBoxUI(){
            protected JButton createArrowButton(){ JButton b=new SoftButton("");b.setIcon(new PixelActionIcon(0));return b; }
            public void paintCurrentValueBackground(Graphics g, Rectangle r, boolean focus) { }
        }); }
        protected void paintComponent(Graphics g){ Graphics2D a=(Graphics2D)g.create(); a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF); pixelFrame(a,0,0,getWidth(),getHeight(),SOFT,new Color(0x795238)); a.dispose(); super.paintComponent(g); }
    }
    static class SoftField extends JTextField {
        SoftField(String text){this(text,0);}
        SoftField(String text,int columns){super(text,columns);setOpaque(false);setBorder(BorderFactory.createEmptyBorder(4,8,4,8));}
        protected void paintComponent(Graphics g){Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);pixelFrame(a,0,0,getWidth(),getHeight(),CARD,hasFocus()?new Color(0x929579):new Color(0x795238));a.dispose();super.paintComponent(g);}
    }
    static class SoftButton extends JButton {
        SoftButton(String s) {
            super(s);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        protected void paintComponent(Graphics g) {
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            Color base=getClientProperty("actionColor") instanceof Color c?c:SOFT;
            a.setColor(!isEnabled()?new Color(235, 231, 221):getModel().isPressed()||
                    Boolean.TRUE.equals(getClientProperty("active"))?new Color(190, 203, 141):getModel().isRollover()?PixelTheme.mix(base,Color.WHITE,12):base);
            PixelTheme.button(a,getWidth(),getHeight(),a.getColor(),getModel().isPressed());

            if(hasFocus()) {
                int off=getModel().isPressed()?1:0;
                PixelTheme.outline(a,1,1+off,getWidth()-2,getHeight()-2-off,new Color(0x52684c));
            }
            a.dispose();
            super.paintComponent(g);
        }
    }

    static class Gauge extends JProgressBar {
        Gauge(int max) {
            super(0, max);
            setOpaque(false);
            setBorderPainted(false);
            setBorder(BorderFactory.createEmptyBorder());
            setPreferredSize(new Dimension(100, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        }
        protected void paintBorder(Graphics g) {
        }
        protected void paintComponent(Graphics g) {
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int w=getWidth(), h=getHeight();
            a.setColor(new Color(220, 214, 200));
            a.fillRect(0,0,w,h);
            a.setColor(new Color(0x795238)); a.drawRect(0,0,w-1,h-1);
            a.setColor(new Color(146, 149, 121));
            int n=(int)Math.round(Math.max(0,w-2)*getPercentComplete());
            if(n>0)a.fillRect(1,1,n,Math.max(0,h-2));
            a.dispose();
        }
    }

    static class ShopArt extends JComponent {
        boolean tall;
        ShopArt(boolean t) {
            tall=t;
            setPreferredSize(new Dimension(200, 100));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        }
        protected void paintComponent(Graphics g) {
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            a.translate(getWidth()/2-65, 0);
            int[] colors={0x79523b,0xa87753,0xf2d7a2,0x365e51,0x7fa38b,0xe7b46b};
            PixelShop.rect(a,0xc5ad88,8,87,115,4);
            PixelShop.rect(a,colors[0],19,29,92,58);
            PixelShop.rect(a,colors[2],21,31,88,54);
            for(int y=34;y<85;y+=9)for(int x=23;x<108;x+=14){PixelShop.rect(a,0xd2af80,x,y,10,1);PixelShop.rect(a,0xe8c996,x+3,y+4,6,1);}
            PixelShop.rect(a,colors[0],13,20,104,16);
            PixelShop.rect(a,colors[3],15,22,100,11);
            PixelShop.rect(a,0xaad7a5,15,23,100,2);
            PixelShop.rect(a,colors[5],15,32,100,2);
            for(int i=0;i<10;i++){int x=15+i*10;PixelShop.rect(a,i%2==0?0x81a18a:0xf9e8c9,x,35,10,10);PixelShop.rect(a,0x654c3d,x,45,10,1);}
            PixelShop.framed(a,colors[0],0x93b9bc,26,49,43,32);
            PixelShop.rect(a,0x668d94,29,52,37,26);
            for(int y=59;y<78;y+=8){for(int x=31;x<65;x+=7){PixelShop.rect(a,0xf2c46f,x,y-4,4,4);PixelShop.rect(a,0xc67756,x+2,y-2,2,2);}PixelShop.rect(a,0xe3cd9c,29,y,37,1);}
            PixelShop.rect(a,0xe5efdf,30,53,14,2);PixelShop.rect(a,colors[0],47,50,2,30);
            PixelShop.framed(a,colors[0],0x799b9e,77,49,24,36);
            PixelShop.rect(a,0xc4e0d8,79,51,9,30);PixelShop.rect(a,0x466f75,89,51,2,32);
            PixelShop.rect(a,0xf9df9f,92,64,2,7);
            PixelShop.rect(a,0xbf8254,74,85,30,3);
            PixelShop.rect(a,0x537f52,12,70,6,9);PixelShop.rect(a,0x83a768,8,73,12,5);
            PixelShop.rect(a,0xac7653,10,79,9,7);
            a.dispose();
        }
    }

    static class LineIcon implements Icon {
        int type;
        LineIcon(int t) {
            type=t;
        }
        public int getIconWidth() {
            return 24;
        }
        public int getIconHeight() {
            return 24;
        }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D a=(Graphics2D)g.create();
            a.translate(x, y);
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            a.setColor(new Color(117, 109, 93));
            a.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch(type) {
                case 0:a.drawRoundRect(3, 9, 18, 12, 3, 3);
                a.drawLine(7, 9, 11, 3);
                a.drawLine(17, 9, 13, 3);
                break;
                case 1:a.drawPolygon(new int[] {
                    3, 13, 21, 21, 11, 3
                }, new int[] {
                    11, 3, 3, 11, 21, 13
                }, 6);
                a.drawOval(15, 6, 3, 3);
                break;
                case 2:a.drawRect(3, 5, 18, 16);
                a.drawLine(3, 10, 21, 10);
                a.drawLine(12, 5, 12, 10);
                break;
                case 3:a.drawRoundRect(3, 3, 18, 18, 3, 3);
                for(int i=7; i<20; i+=5)a.drawLine(7, i, 17, i);
                break;
                default:a.drawRoundRect(3, 3, 18, 18, 3, 3);
                a.drawRect(7, 4, 10, 6);
                a.drawRect(7, 14, 10, 7);
            }
            a.dispose();
        }
    }
    JButton[] speedButtons=new JButton[7];
    JLabel[] values=new JLabel[8];
    JLabel goalText;
    Gauge goalGauge;
    javax.swing.border.Border cardBorder() {
        return BorderFactory.createEmptyBorder(14, 16, 14, 16);
    }

    JScrollPane scroll(Component c) {
        JScrollPane z=new JScrollPane(c);
        z.setBorder(BorderFactory.createEmptyBorder());
        z.setOpaque(false);
        z.getViewport().setOpaque(false);
        z.getVerticalScrollBar().setUnitIncrement(18);
        for(JScrollBar bar:new JScrollBar[] {
            z.getVerticalScrollBar(), z.getHorizontalScrollBar()
        }) {
            bar.setUI(new DotScroll());
            bar.setPreferredSize(new Dimension(12, 12));
        }
        return z;
    }

    void wide(JPanel p, JButton b) {
        b.setAlignmentX(.5f);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(48, b.getPreferredSize().height)));
        add(p, b);
    }
    Desktop() {
        super("나의 편의점");
        java.net.URL icon = Desktop.class.getResource("/store-icon.png");
        if (icon != null) {
            setIconImage(new ImageIcon(icon).getImage());
        }
        setSize(1280, 720);
        setMinimumSize(new Dimension(960, 540));
        addComponentListener(new ComponentAdapter(){ public void componentResized(ComponentEvent e){ resizeUI(); } });
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                exit(false);
            }
        });
        mainScreen();
        timer=new javax.swing.Timer(50, e->tick());
        timer.start();
        key("SPACE", ()-> {
            if(g!=null&&modal==0&&g.pending==0)paused=!paused;
        });
        for(int i=0; i<6; i++) {
            final int s=new int[] {
                1, 2, 4, 6, 8, 16
            }
            [i];
            key(""+(i+1), ()-> {
                if(g!=null&&modal==0&&g.pending==0) {
                    g.speed=s;
                    paused=false;
                }
            });
        }
        key("F1", ()->manage(0));
        key("F2", ()->manage(1));
        key("F3", ()->manage(2));
        key("F4", ()->manage(3));
        key("F5", ()->slots(true));
        key("F6", this::catalog);
        key("F11", ()->setExtendedState(getExtendedState()==MAXIMIZED_BOTH?NORMAL:MAXIMIZED_BOTH));
        key("ESCAPE", ()-> {
            if(g!=null&&modal==0&&g.pending==0)menu();
        });
    }

    double uiFactor(){return Math.min(getWidth()/1280.0,getHeight()/720.0)*scale/100.0;}
    void resizeUI(){
        double f=uiFactor();
        if(root!=null)ResponsiveUI.apply(root,Boolean.TRUE.equals(root.getClientProperty("fitScreen"))?Math.min(f,Math.min(getWidth()/1280.0,getHeight()/720.0)):f);
        if(getGlassPane().isVisible())ResponsiveUI.apply(getGlassPane(),f);
        for(Window w:getOwnedWindows())if(w instanceof JDialog d&&d.isShowing()&&!(d.getContentPane() instanceof JComponent jc&&Boolean.TRUE.equals(jc.getClientProperty("eventLayout"))))ResponsiveUI.apply(d.getContentPane(),d.getTitle().equals("편의점 운영 안내")?Math.min(d.getWidth()/1160.0,d.getHeight()/680.0):f);
    }
    void key(String k, Runnable r) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(k), k);
        getRootPane().getActionMap().put(k, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        });
    }

    Font font(int n, boolean bold) {
        return dot(n,bold);
    }

    JLabel label(String s, int n) {
        JLabel l=new JLabel(s);
        l.setFont(font(n, n>=22));
        l.setForeground(INK);
        return l;
    }

    static class RoundPanel extends JPanel {
        Color fill;
        RoundPanel(Color c) {
            fill=c;
            setOpaque(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            a.setColor(fill);
            pixelFrame(a,0,0,getWidth(),getHeight(),fill,new Color(0x795238));
            a.dispose();
            super.paintComponent(g);
        }
    }

    JPanel card(Color c, boolean vertical) {
        JPanel p=new RoundPanel(c);
        if(vertical)p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(cardBorder());
        return p;
    }

    JPanel panel() {
        JPanel p=new JPanel();
        p.setOpaque(false);
        p.setBackground(PAPER);
        return p;
    }

    JPanel vertical() {
        JPanel p=panel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    JButton button(String s, Runnable r) {
        JButton b=new SoftButton(s);
        b.setFont(font(18, false));
        b.setBackground(PAPER);
        b.setForeground(INK);
        b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        b.addActionListener(e->{GameAudio.play("click");r.run();});
        return b;
    }

    void add(JPanel p, Component c) {
        p.add(c);
        p.add(Box.createVerticalStrut(8));
    }

    void screen(JPanel p) {
        root=p;
        p.setOpaque(true);
        p.setBackground(PAPER);
        p.setBorder(BorderFactory.createCompoundBorder(new PixelTheme.TimberBorder(6),BorderFactory.createEmptyBorder(16,24,16,24)));
        setContentPane(p);
        resizeUI();
        revalidate();
        repaint();
    }

    void centered(String title, String subtitle, String[] names, Runnable[] runs) {
        JPanel p=vertical();
        p.add(Box.createVerticalGlue());
        JLabel h=label(title, 36);
        h.setAlignmentX(.5f);
        add(p, h);
        JLabel sub=label(subtitle, 18);
        sub.setAlignmentX(.5f);
        add(p, sub);
        for(int i=0; i<names.length; i++) {
            JButton b=button(names[i], runs[i]);
            b.setAlignmentX(.5f);
            b.setMaximumSize(new Dimension(650, 60));
            add(p, b);
        }
        p.add(Box.createVerticalGlue());
        screen(p);
    }

    void mainScreen() {
        GameAudio.music("");
        g=null;lastEnding=-1;
        JPanel menu=new JPanel(new GridBagLayout()) {
            final javax.swing.Timer animation=new javax.swing.Timer(120,e->repaint());
            public void addNotify(){super.addNotify();animation.start();}
            public void removeNotify(){animation.stop();super.removeNotify();}
            protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D a=(Graphics2D)g.create();PixelShop.menuArt(a,getWidth(),getHeight());a.dispose();}
        };
        JPanel p=card(CARD,true);p.setPreferredSize(new Dimension(440,gallery.count()>0?410:350));
        JLabel h=label("나의 편의점",36);h.setAlignmentX(.5f);add(p,h);
        JLabel sub=label("작은 편의점에서 시작하는 새로운 인생",16);sub.setAlignmentX(.5f);add(p,sub);
        String[] names={"새 게임","이어하기","환경 설정","게임 종료"};Runnable[] runs={this::mode,()->slots(false),this::settings,()->exit(false)};
        for(int i=0;i<names.length;i++){JButton b=button(names[i],runs[i]);b.setAlignmentX(.5f);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,56));add(p,b);}
        if(gallery.count()>0){
            SoftButton b=new SoftButton((newGallery?"★ NEW · ":"")+"엔딩 갤러리 ("+gallery.count()+"/14)"){
                final javax.swing.Timer flash=new javax.swing.Timer(550,e->{putClientProperty("actionColor",getClientProperty("actionColor")==null?new Color(0xF5D885):null);repaint();});
                public void addNotify(){super.addNotify();if(newGallery)flash.start();}
                public void removeNotify(){flash.stop();super.removeNotify();}
            };
            b.setFont(font(19,true));b.addActionListener(e->galleryScreen());b.setAlignmentX(.5f);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,56));add(p,b);
        }
        menu.add(p);screen(menu);
    }

    void mode(){screen(modePanel(false,this::challengeMode,()->start(true),this::mainScreen,t->start(false,t)));}
    void challengeMode(){screen(modePanel(true,this::challengeMode,()->start(true),this::mode,t->start(false,t)));}
    static JPanel modePanel(boolean challenge,Runnable next,Runnable unlimited,Runnable back,java.util.function.LongConsumer start){
        JPanel p=new JPanel(new BorderLayout(10,10));p.setOpaque(false);p.putClientProperty("fitScreen",true);
        JPanel head=new JPanel(new GridLayout(2,1,0,2));head.setOpaque(false);
        head.add(centerText(challenge?"도전 목표 선택":"게임 모드 선택",32));head.add(centerText(challenge?"목표 금액을 선택하고 게임 시작":"원하는 게임 모드를 선택하세요",18));p.add(head,BorderLayout.NORTH);
        JPanel main=new JPanel(new BorderLayout(8,8));main.setOpaque(false);
        JPanel cards=new JPanel(new GridLayout(1,challenge?3:2,14,0));cards.setOpaque(false);
        JButton go=modeButton("게임 시작",()->{});long[] chosen={0};go.setEnabled(false);
        if(challenge){
            java.util.List<JButton> picks=new ArrayList<>();
            for(long target:GameConfig.CHALLENGE_TARGETS){
                JPanel c=modeCard();JLabel difficulty=centerText(target==100000000L?"쉬움":target==500000000L?"보통":"어려움",22);difficulty.setForeground(target==100000000L?new Color(0x31582A):target==500000000L?new Color(0x875315):new Color(0xA34236));c.add(difficulty);c.add(centerText(GameConfig.targetName(target),32));JButton pick=modeButton("선택",()->{});picks.add(pick);pick.addActionListener(e->{for(JButton b:picks){b.putClientProperty("active",b==pick);b.setText(b==pick?"선택됨":"선택");b.repaint();}chosen[0]=target;go.setEnabled(true);});JPanel pickRow=new JPanel(new FlowLayout(FlowLayout.CENTER,0,0));pickRow.setOpaque(false);pick.setPreferredSize(new Dimension(180,38));pickRow.add(pick);c.add(pickRow);cards.add(c);
            }
            go.addActionListener(e->{if(chosen[0]>0)start.accept(chosen[0]);});
        }else{
            for(int i=0;i<2;i++){boolean u=i==1;JPanel c=modeCard();c.add(new ShopArt(u));c.add(centerText(u?"무한 모드":"도전 모드",26));c.add(modeButton(u?"무한 모드 시작":"도전 모드 선택",u?unlimited:next));cards.add(c);}
        }
        main.add(cards,BorderLayout.CENTER);
        JPanel conditions=new JPanel(new BorderLayout(4,6));conditions.setOpaque(false);conditions.add(centerText("공통 시작 조건",22),BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(2,3,8,4));grid.setOpaque(false);
        String[][] info={{"초기 자금",Improvements.num(GameConfig.START_MONEY)+"원"},{"초기 평판",""+GameConfig.START_REPUTATION},{"기본 상품","10종"},{"전체 상품","35종"},{"기본 운영비",Improvements.num(GameConfig.DAILY_COST)+"원"},{"하루 진행 시간",GameConfig.DAY_SECONDS+"초"}};
        for(String[] x:info){JPanel c=modeCard();c.add(centerText(x[0],16));c.add(centerText(x[1],20));grid.add(c);}
        conditions.add(grid);JLabel note=centerText("두 모드 모두 운영 상황에 따라 파산할 수 있습니다.",16);note.setForeground(new Color(0xA34236));conditions.add(note,BorderLayout.SOUTH);main.add(conditions,BorderLayout.SOUTH);p.add(main);
        JPanel footer=new JPanel(new GridLayout(1,challenge?2:1,10,0));footer.setOpaque(false);footer.add(modeButton("돌아가기",back));if(challenge)footer.add(go);p.add(footer,BorderLayout.SOUTH);return p;
    }
    static JPanel modeCard(){JPanel c=new JPanel(new GridLayout(0,1,0,4));c.setBackground(CARD);c.setBorder(BorderFactory.createCompoundBorder(new PixelTheme.TimberBorder(5),BorderFactory.createEmptyBorder(3,7,3,7)));return c;}
    static JLabel centerText(String s,int n){JLabel l=new JLabel(s,SwingConstants.CENTER);l.setFont(dot(n,n>=22));l.setForeground(INK);return l;}
    static JButton modeButton(String text,Runnable run){JButton b=new SoftButton(text);b.setFont(dot(20,true));b.setForeground(INK);b.setBorder(BorderFactory.createEmptyBorder(9,12,9,12));b.addActionListener(e->{GameAudio.play("click");run.run();});return b;}

    void start(boolean u){start(u,GameConfig.TARGET_MONEY);}
    void start(boolean u,long target) {
        lastEnding=-1;
        g=new GameData();
        g.unlimited=u;
        g.targetMoney=GameConfig.validTarget(target)?target:GameConfig.TARGET_MONEY;
        g.log("편의점 영업을 시작했습니다.");
        sys=new GameSystem(g);
        sys.galleryReward=gallery::lotteryReward;
        sys.startDay();
        paused=true;
        game();
        guide();
        paused=false;
        last=System.nanoTime();
        refresh();
    }

    String fmt(long n) {
        return String.format("%,d", n);
    }

    String won(long n) {
        return fmt(n)+"원";
    }

    int unlocked() {
        int n=0;
        for(Product p:g.products)if(p.unlocked)n++;
        return n;
    }

    JButton effectButton, debtButton;
    JTextPane effectSummary;
    EffectAutoScroll effectAutoScroll;
    JLabel effectVisitors, effectCost;
    JLabel debtAmount;
    JTextArea debtInfo;
    void game() {
        GameAudio.music("game");
        JPanel p=panel();
        p.setLayout(new BorderLayout(10, 8));
        JPanel top=card(SOFT, true);
        top.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        JPanel bar=panel();
        bar.setLayout(new BorderLayout());
        day=label("", 28);
        day.setText(g.day+"일차");
        bar.add(day);
        JPanel meta=panel();
        meta.setLayout(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        modeInfo=label("", 18);
        meta.add(modeInfo);
        JSeparator sep=new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 28));
        meta.add(sep);
        stateInfo=label("", 18);
        meta.add(stateInfo);
        JButton menuButton=button("메뉴", this::menu);
        menuButton.putClientProperty("actionColor", new Color(213, 204, 183));
        meta.add(menuButton);
        bar.add(meta, BorderLayout.EAST);
        add(top, bar);
        progress=new Gauge(GameConfig.DAY_TICKS);
        add(top, progress);
        JPanel speeds=panel();
        speeds.setLayout(new GridLayout(1, 7, 8, 0));
        speedButtons[0]=button("", ()-> {
            paused=!paused;
            refresh();
        });
        speedButtons[0].setIcon(new Icon() {
            public int getIconWidth() {
                return 18;
            }
            public int getIconHeight() {
                return 18;
            }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(INK);
                g.fillRoundRect(x+3, y+2, 4, 14, 2, 2);
                g.fillRoundRect(x+11, y+2, 4, 14, 2, 2);
            }
        });
        speedButtons[0].setToolTipText("일시정지 / 재개");
        speeds.add(speedButtons[0]);
        int si=1;
        for(int s:new int[] {
            1, 2, 4, 6, 8, 16
        }) {
            speedButtons[si]=button(s+"×", ()-> {
                g.speed=s;
                paused=false;
                refresh();
            });
            speeds.add(speedButtons[si++]);
        }
        add(top, speeds);
        warning=panel();
        warning.setLayout(new BorderLayout(8, 0));
        warning.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new
                Color(163, 66, 54)), BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        warningTitle=label("재고 부족 경고", 16);
        warningTitle.setForeground(new Color(163, 66, 54));
        JPanel wh=panel();
        wh.setLayout(new BorderLayout());
        wh.add(warningTitle);
        JButton warningBuy=button("부족 상품 매입하기", ()->manage(0, true)); warningBuy.setBorder(BorderFactory.createEmptyBorder(3,8,3,8)); warning.add(warningBuy, BorderLayout.EAST);
        warning.add(wh, BorderLayout.WEST);
        warningText=new JTextPane();
        warningText.setEditable(false);
        warningText.setFont(font(17, true));
        warningText.setForeground(new Color(163, 66, 54));
        warningText.setBackground(PAPER);
        warningScroll=scroll(warningText);
        warningScroll.setBorder(null);
        warningScroll.setPreferredSize(new Dimension(100,22));
        warningScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED); warningScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        warning.add(warningScroll, BorderLayout.CENTER);
        warning.setVisible(false);
        top.add(warning);
        effectButton=button("적용 중인 효과", this::showEffects);
        JPanel effectRow=new JPanel(new BorderLayout(8,0));effectRow.setOpaque(false);
        effectSummary=new JTextPane();effectSummary.setEditable(false);effectSummary.setFont(font(16,true));effectSummary.setBackground(SOFT);
        effectSummary.setMargin(new Insets(0,0,0,0));
        JScrollPane effectScroll=scroll(effectSummary);effectScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);effectScroll.setPreferredSize(new Dimension(300,46));effectAutoScroll=new EffectAutoScroll(effectScroll);
        JPanel effectLines=new JPanel(new BorderLayout(0,1));effectLines.setOpaque(false);
        effectLines.add(effectScroll,BorderLayout.CENTER);
        JPanel comparisonRows=new JPanel(new GridLayout(2,1,0,0));comparisonRows.setOpaque(false);
        effectVisitors=label("방문객: 0 → 0명",16);effectCost=label("운영비: 0 → 0원",16);
        comparisonRows.add(effectVisitors);comparisonRows.add(effectCost);effectLines.add(comparisonRows,BorderLayout.SOUTH);
        effectRow.add(effectLines,BorderLayout.CENTER);effectButton.setText("상세보기");effectRow.add(effectButton,BorderLayout.EAST);top.add(effectRow);
        p.add(top, BorderLayout.NORTH);
        class StatsPanel extends RoundPanel implements Scrollable {
            StatsPanel(){super(CARD);setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));}
            public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
            public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 16;}
            public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(16,r.height-16);}
            public boolean getScrollableTracksViewportWidth(){return true;}
            public boolean getScrollableTracksViewportHeight(){return getParent()!=null && getPreferredSize().height<=getParent().getHeight();}
        }
        stats=new StatsPanel();
        stats.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        stats.add(label("경영 현황", 20));
        money=label("", 28);
        stats.add(money);
        goalText=label(Improvements.growth(g), 16);
        stats.add(goalText);
        goalGauge=new Gauge(10000);
        stats.add(goalGauge);
        goalText.setVisible(true);
        goalGauge.setVisible(!g.unlimited);
        String[] labels= {
            "평판", "총 재고", "오늘 매출", "일일 운영비", "오늘 방문객", "고정 방문객", "평균 방문객", "해금 상품"
        };
        JPanel metrics=panel();
        metrics.setLayout(new GridLayout(4, 2, 6, 2));
        for(int i=0; i<labels.length; i++) {
            JPanel cell=card(SOFT, true);
            cell.setBorder(BorderFactory.createEmptyBorder(1, 8, 1, 8));
            cell.add(label(labels[i], 15));
            values[i]=label("", 17);
            values[i].setFont(font(17, true));
            cell.add(values[i]);
            cell.setMinimumSize(new Dimension(0,0));
            metrics.add(cell);
        }
        metrics.setAlignmentX(0);
        stats.add(metrics);
        journal=new JTextPane();
        journal.setEditable(false);
        journal.setFont(font(17, false));
        journal.setBackground(CARD);
        JPanel right=card(CARD, false);
        right.setLayout(new BorderLayout(0, 4));
        right.setBorder(cardBorder());
        JPanel rightTop=vertical();
        JPanel loan=card(SOFT, true);
        loan.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JPanel loanRow=panel();
        loanRow.setLayout(new BorderLayout(8, 0));
        debtAmount=label("", 20);
        loanRow.add(debtAmount);
        debtButton=button("대출금 상환", this::repay);
        debtButton.putClientProperty("actionColor", new Color(0xE5CDB5));
        loanRow.add(debtButton, BorderLayout.EAST);
        loanRow.setAlignmentX(0f);
        loan.add(loanRow);
        debtInfo=new JTextArea();
        debtInfo.setFont(font(15, false));
        debtInfo.setForeground(INK);
        debtInfo.setOpaque(false);
        debtInfo.setEditable(false);
        debtInfo.setFocusable(false);
        debtInfo.setLineWrap(true);
        debtInfo.setWrapStyleWord(true);
        debtInfo.setBorder(null);
        debtInfo.setAlignmentX(0f);
        loan.add(debtInfo);
        loan.setAlignmentX(0f);
        rightTop.add(loan);
        rightTop.add(label("경영 기록", 22));
        
        right.add(rightTop, BorderLayout.NORTH);
        journal.setMargin(new Insets(4, 4, 4, 4));
        JScrollPane journalScroll=scroll(journal);
        JPanel recordBody=panel();
        PixelShop shop=new PixelShop(g);
        // Allocate the shop only from the record column, reserving room for the log.
        recordBody.setLayout(new LayoutManager() {
            public void addLayoutComponent(String name, Component c) {}
            public void removeLayoutComponent(Component c) {}
            public Dimension preferredLayoutSize(Container c) {return new Dimension(400,200);}
            public Dimension minimumLayoutSize(Container c) {return new Dimension(100,70);}
            public void layoutContainer(Container c) {
                int w=c.getWidth(), h=c.getHeight();
                int gap=Math.max(2,(int)Math.round(6*uiFactor()));
                int logMin=Math.max(1,(int)Math.round(88*uiFactor()));
                int shopH=Math.max(0,Math.min((int)(h*.58),h-logMin-gap));
                shop.setBounds(0,0,w,shopH);
                journalScroll.setBounds(0,shopH+gap,w,Math.max(0,h-shopH-gap));
            }
        });
        recordBody.add(shop);recordBody.add(journalScroll);
        right.add(recordBody,BorderLayout.CENTER);
        JScrollPane statsScroll=scroll(stats); statsScroll.setBorder(null); statsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); statsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, statsScroll, right);
        split.setBorder(null);
        split.setDividerSize(12);
        split.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI() {
            public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider() {
                return new javax.swing.plaf.basic.BasicSplitPaneDivider(this) {
                    public void paint(Graphics g) {
                        g.setColor(PAPER);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });
        split.setResizeWeight(.35);
        split.addComponentListener(new ComponentAdapter(){public void componentResized(ComponentEvent e){split.setDividerLocation(.35);}});
        split.setDividerLocation(Math.max(300,(int)(getWidth()*.35)));
        p.add(split,BorderLayout.CENTER);
        actions=panel();
        actions.setLayout(new GridLayout(1, 6, 8, 0));
        String[] names= {
            "상품 매입 F1", "가격 설정 F2", "재고 확인 F3", "상세 기록 F4", "게임 저장 F5"
        };
        for(int i=0; i<5; i++) {
            final int j=i;
            JButton action=button("<html><center>"+names[i].substring(0, names[i].length()-3)+
                    "<br><font color='#756D5D'>F"+(i+1)+"</font></center></html>", ()-> {
                if(j==4)slots(true);
                else manage(j);
            });
            action.putClientProperty("actionColor", new Color[] {
                new Color(0xD5E2CC), new Color(0xEADCC0), new Color(0xCFDFE7), new Color(0xDDD5E8), new
                        Color(0xE7D1C5)
            }
            [i]);
            action.setIcon(new LineIcon(i));
            action.setBorder(BorderFactory.createEmptyBorder(6, 5, 6, 5));
            actions.add(action);
        }
        JButton catalogButton=
                button("<html><center>사건 목록<br><font color='#756D5D'>F6</font></center></html>", this::
                catalog);
        catalogButton.putClientProperty("actionColor", new Color(0xDFE2D0));
        actions.add(catalogButton);
        p.add(actions, BorderLayout.SOUTH);
        screen(p);
        p.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        refresh();
    }

    void refresh() {
        repaint();
        if(g==null||stats==null)return;
        day.setText(g.day+"일차");
        debtAmount.setText("남은 대출금 "+won(g.debt));
        debtAmount.setForeground(g.debt==0?new Color(0x527653):new Color(0xA34236));
        String debtText=debtDisplay(g);
        if(!debtText.equals(debtInfo.getText()))debtInfo.setText(debtText);
        debtButton.setVisible(g.debt>0);
        modeInfo.setText(g.modeName());
        stateInfo.setText(paused?"일시 정지":g.speed+"배속");
        progress.setValue(g.tick);
        refreshWarning();
        if(effectSummary!=null){
            String summary=Improvements.summary(g);
            if(!summary.equals(effectSummary.getText())){effectSummary.setText(summary);javax.swing.text.StyledDocument doc=effectSummary.getStyledDocument();int pos=0;for(String line:summary.split("\n")){javax.swing.text.SimpleAttributeSet style=new javax.swing.text.SimpleAttributeSet();javax.swing.text.StyleConstants.setForeground(style,line.startsWith("[버프]")?new Color(0x31582A):line.startsWith("[디버프]")?new Color(0x913D2B):INK);doc.setCharacterAttributes(pos,line.length(),style,false);pos+=line.length()+1;}effectSummary.setCaretPosition(0);if(effectAutoScroll!=null)effectAutoScroll.reset();}
            String[] comparison=Improvements.comparison(g).split("\n",2);
            effectVisitors.setText(comparison[0]);effectCost.setText(comparison[1]);
        }
        values[0].setToolTipText(Improvements.repStatus(g)+" · 기본 방문객 "+fmt(g.baseFixed())+"명");
        money.setToolTipText(Improvements.growth(g));
        goalText.setText(Improvements.growth(g));
        money.setText(won(g.money));
        goalGauge.setValue((int)Math.min(10000, Math.max(0, 10000.0*g.money/g.goalMoney())));
        String[] a= {
            fmt(g.rep), fmt(g.stock())+"개", won(g.revenue), won(g.cost()), fmt(g.visitors)+"명",
                    fmt(g.effectiveFixed())+"명", g.day==1?"—":fmt(g.average())+"명", unlocked()+" / 35종"
        };
        a[0]="<html>"+fmt(g.rep)+" · "+Improvements.REP_NAMES[Improvements.repTier(g)]+"<br><font color='#31582A' size='-1'>방문객 "+String.format("%+d",g.baseFixed()-GameConfig.BASE_VISITORS)+"명</font></html>";
        a[3]="<html>"+won(g.cost())+"<br><font color='#913D2B' size='-1'>방문객 +"+won(Math.max(0,g.fixed())*GameConfig.visitorCost(g.day))+"</font></html>";
        a[5]=deltaHtml(fmt(g.effectiveFixed())+"명",Improvements.delta(g.effectiveFixed()-g.baseFixed(),"명"));
        for(int i=0; i<a.length; i++) {
            if(!a[i].equals(values[i].getText()))values[i].setText(a[i]);
            if(i!=0&&i!=3&&i!=5)values[i].setToolTipText(a[i]);
        }
        values[3].setToolTipText("기본 "+won(GameConfig.DAILY_COST)+" + 고정 방문객 비용 "+won(Math.max(0,g.fixed())*GameConfig.visitorCost(g.day))+" · 사건 등 조정 "+won(g.cost()-GameConfig.DAILY_COST-Math.max(0,g.fixed())*GameConfig.visitorCost(g.day))+" → 최종 "+won(g.cost()));
        values[5].setToolTipText(Improvements.comparison(g));
        values[1].setForeground(g.stock()==0?new Color(163, 66, 54):INK);
        int[] ss= {
            0, 1, 2, 4, 6, 8, 16
        };
        for(int i=0; i<ss.length; i++) {
            speedButtons[i].putClientProperty("active", paused?i==0:ss[i]==g.speed);
            speedButtons[i].repaint();
        }
        StringBuilder b=new StringBuilder();
        for(int i=g.messages.size()-1; i>=0; i--)b.append(g.messages.get(i)).append("\n");
        String t=b.toString();
        if(!t.equals(journal.getText())) {
            journal.setText(t);
            colorJournal(journal);
            journal.setCaretPosition(0);
        }
    }

    void colorJournal(JTextPane pane) {
        String t=pane.getText();
        int pos=0;
        for(String line:t.split("\n", -1)) {
            if(line.contains("품절")||line.contains("재고 부족")||line.contains("소진 임박")||
                    line.contains("추가 대출")||line.contains("이자 발생")) {
                javax.swing.text.SimpleAttributeSet at=new javax.swing.text.SimpleAttributeSet();
                javax.swing.text.StyleConstants.setForeground(at, line.contains("소진 임박")?new Color(165,
                        95, 20):new Color(163, 66, 54));
                javax.swing.text.StyleConstants.setBold(at, true);
                pane.getStyledDocument().setCharacterAttributes(pos, line.length(), at, false);
            }
            pos+=line.length()+1;
        }
    }

    void refreshWarning() {
        if(warning==null)return;
        ArrayList<Product> list=new ArrayList<>();
        for(int level=3; level>=1; level--)for(Product x:g.products)if(StockStatus.level(g,
                x)==level)list.add(x);
        int count=list.size();
        warningTitle.setText("재고 경고 · "+count+"종"+StockStatus.penalty(g));
        StringBuilder b=new StringBuilder();
        for(int i=0; i<Math.min(3, count); i++) {
            if(i>0)b.append(" · ");
            Product x=list.get(i);
            b.append(x.name).append(" ").append(StockStatus.text(g, x));
        }
        if(count>3)b.append(" 외 ").append(count-3).append("종");
        String t=b.toString();
        if(!t.equals(warningText.getText())) {
            warningText.setText(t);
            int pos=0;
            for(int i=0; i<Math.min(3, count); i++) {
                Product x=list.get(i);
                String part=x.name+" "+StockStatus.text(g, x);
                javax.swing.text.SimpleAttributeSet at=new javax.swing.text.SimpleAttributeSet();
                javax.swing.text.StyleConstants.setForeground(at, StockStatus.level(g,
                        x)==1?new Color(165, 95, 20):new Color(163, 66, 54));
                javax.swing.text.StyleConstants.setBold(at, true);
                warningText.getStyledDocument().setCharacterAttributes(pos, part.length(), at, false);
                pos+=part.length()+3;
            }
        }
        if(warning.isVisible()!=(count>0)) {
            if(count>0)GameAudio.play("stock");
            warning.setVisible(count>0);
            root.revalidate();
            root.repaint();
        }
    }

    JTextArea guideText(String text, Color color, boolean bold) {
        JTextArea t=new JTextArea(text);
        t.setFont(font(15, bold));
        t.setForeground(color);
        t.setOpaque(false);
        t.setEditable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setAlignmentX(0);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, t.getPreferredSize().height+24));
        return t;
    }

    JLabel guideLabel(String text, int size, Color color, boolean bold) {
        JLabel l=label(text, size);
        l.setForeground(color);
        l.setFont(font(size, bold));
        l.setAlignmentX(.5f);
        return l;
    }

    JButton guideButton(String text, Color color) {
        JButton b=button(text, ()-> {
        });
        b.putClientProperty("actionColor", color);
        b.setFont(font(14, false));
        b.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        b.setFocusable(false);
        b.setAlignmentX(.5f);
        return b;
    }

    JPanel guidePreview(int i) {
        Color red=new Color(163, 66, 54), green=new Color(213, 226, 204);
        JPanel p=card(CARD, true);
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        p.setPreferredSize(new Dimension(250, 110));
        p.add(Box.createVerticalGlue());
        String[] lines=GuideCatalog.CARDS[i][1].split("\\n");
        if(i==0||i==1) {
            JLabel name=guideLabel(i==0?"삼각김밥":"삼각김밥 · 기준가 1,800원", 15, INK, false);
            p.add(name);
            if(i==0)p.add(guideLabel("750원", 13, LINE, false));
            JPanel r=panel();
            r.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 2));
            r.add(guideButton("−", SOFT));
            r.add(guideLabel(i==0?"100":"2,700원", 18, i==0?INK:red, true));
            r.add(guideButton("＋", SOFT));
            p.add(r);
            if(i==0) {
                JButton b=guideButton("추천 매입", green);
                b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                p.add(b);
            } else p.add(guideLabel("기준가 대비 150%", 14, red, true));
        } else if(i==2) {
            p.add(guideLabel(lines[0], 15, INK, true));
            p.add(Box.createVerticalStrut(8));
            Gauge gauge=new Gauge(100);
            gauge.setValue(65);
            p.add(gauge);
            JPanel r=panel();
            r.setLayout(new GridLayout(1, 7, 3, 0));
            for(String x:new String[] {
                "Ⅱ", "1×", "2×", "4×", "6×", "8×", "16×"
            })r.add(guideButton(x, x.equals("1×")?green:SOFT));
            p.add(Box.createVerticalStrut(8));
            p.add(r);
        } else {
            for(int j=0; j<lines.length; j++) {
                String x=lines[j];
                if((i==5||i==6)&&j==lines.length-1||i==8&&j>0) {
                    JButton b=guideButton(x, i==5?new Color(234, 220, 192):SOFT);
                    b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
                    p.add(b);
                } else p.add(guideLabel(x, j==1&&(i==4||i==5)?22:15, (i==3&&j>0||(i==4||i==5)&&j==1)?red:
                        INK, j==1));
                p.add(Box.createVerticalStrut(3));
            }
        }
        p.add(Box.createVerticalGlue());
        return p;
    }

    void guide() {
        JPanel p=card(CARD, false);
        p.setLayout(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JPanel header=panel();
        header.setLayout(new BorderLayout());
        header.add(label("편의점 운영 안내", 26), BorderLayout.WEST);
        p.add(header, BorderLayout.NORTH);
        JPanel center=panel();
        center.setLayout(new BorderLayout(6, 6));
        JLabel heading=label("", 20);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        center.add(heading, BorderLayout.NORTH);
        JPanel rows=panel();
        rows.setLayout(new GridLayout(3, 1, 6, 6));
        center.add(rows);
        p.add(center);
        JPanel footer=panel();
        footer.setLayout(new BorderLayout());
        JLabel count=label("", 18);
        count.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(count);
        p.add(footer, BorderLayout.SOUTH);
        JDialog d=dialog("편의점 운영 안내", p, 1160, 680);
        d.setUndecorated(true);
        JButton close=button("",d::dispose);close.setIcon(new PixelActionIcon(1));header.add(close, BorderLayout.EAST);
        int[] page= {
            0
        };
        JButton prev=button("이전", ()-> {
        }), next=button("다음", ()-> {
        });
        footer.add(prev, BorderLayout.WEST);
        footer.add(next, BorderLayout.EAST);
        Runnable render=()-> {
            heading.setText(GuideCatalog.PAGES[page[0]]+(page[0]==0?"  ·  초기 300만 원 / 대출 5,000만 원 / "+
                    (g.unlimited?"무한 모드":g.modeName()):""));
            count.setText((page[0]+1)+" / "+GuideCatalog.PAGES.length);
            prev.setEnabled(page[0]>0);
            next.setText(page[0]==GuideCatalog.PAGES.length-1?"완료":"다음");
            rows.removeAll();
            if(page[0]>=3){
                rows.setLayout(new BorderLayout());
                rows.add(ReputationGuide.panel(page[0]-3),BorderLayout.CENTER);
                ResponsiveUI.apply(rows,Math.min(d.getWidth()/1160.0,d.getHeight()/680.0));
                rows.revalidate(); rows.repaint(); return;
            }
            rows.setLayout(new GridLayout(3,1,6,6));
            for(int i=page[0]*3; i<page[0]*3+3; i++) {
                String[] item=GuideCatalog.CARDS[i];
                JPanel row=card(SOFT, false);
                row.setLayout(new BorderLayout(14, 0));
                row.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                JPanel preview=guidePreview(i);
                row.add(preview, BorderLayout.WEST);
                JPanel info=panel();
                info.setLayout(new BorderLayout(0,5));
                JLabel guideTitle=label((i%3+1)+". "+item[0],24);guideTitle.setFont(dot(24,true));info.add(guideTitle,BorderLayout.NORTH);
                JPanel details=panel();
                details.setLayout(new GridLayout(0,1,0,3));
                for(String line:GuideCatalog.LISTS[i]){
                    String[] pair=line.split("｜",2);
                    JPanel entry=panel();entry.setLayout(new BorderLayout(12,0));
                    boolean warning=pair[0].contains("주의")||pair[0].contains("파산")||pair[0].contains("연체");
                    Color color=warning?new Color(0x913D2B):INK;
                    JLabel key=label(pair[0],19);key.setFont(dot(19,true));key.setForeground(color);
                    key.setPreferredSize(new Dimension(210,27));
                    JLabel value=label(pair[1],19);value.setForeground(color);
                    entry.add(key,BorderLayout.WEST);entry.add(value,BorderLayout.CENTER);details.add(entry);
                }
                info.add(details,BorderLayout.CENTER);
                row.add(info);
                rows.add(row);
            }
            ResponsiveUI.apply(rows,Math.min(d.getWidth()/1160.0,d.getHeight()/680.0));
            rows.revalidate();
            rows.repaint();
        };
        prev.addActionListener(e-> {
            if(page[0]>0) {
                page[0]--;
                render.run();
            }
        });
        next.addActionListener(e-> {
            if(page[0]==GuideCatalog.PAGES.length-1)d.dispose();
            else {
                page[0]++;
                render.run();
            }
        });
        render.run();
        show(d);
    }

    void catalog() {
        if(g==null||g.ended||modal>0||g.pending!=0)return;
        JPanel p=card(CARD, false);
        p.setLayout(new BorderLayout(8, 8));
        JPanel head=vertical();
        head.add(label("사건 목록", 26));
        head.add(label("발견한 사건 "+GuideCatalog.count(g)+" / "+EventData.NORMAL_COUNT, 18));
        JComboBox<String> filter=new SoftCombo<>(new String[] {
            "전체", "발견", "미발견"
        });
        Gauge discovered=new Gauge(EventData.NORMAL_COUNT); discovered.setValue(GuideCatalog.count(g)); head.add(discovered);
        head.add(filter);
        p.add(head, BorderLayout.NORTH);
        DefaultTableModel model=new DefaultTableModel(new String[] {
            "번호", "사건명", "구분"
        }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table=new JTable(model);
        table.setFont(font(17, false));
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(new Color(0xA69780));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean selected,boolean focus,int r,int c){
                super.getTableCellRendererComponent(t,v,selected,focus,r,c);setBorder(BorderFactory.createEmptyBorder(4,12,4,12));
                setBackground(selected?SOFT:r%2==0?CARD:PAPER);setForeground(c==2&&"일회성".equals(v)?new Color(0xA34236):"???".equals(v)?new Color(0x817969):INK);return this;
            }
        });
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        Runnable fill=()-> {
            model.setRowCount(0);
            for(int i=1; i<=EventData.MAX_ID; i++) {
                if(i==101)continue;
                boolean seen=GuideCatalog.seen(g, i);
                if(filter.getSelectedIndex()==1&&!seen||filter.getSelectedIndex()==2&&seen)continue;
                model.addRow(new Object[] {
                    String.format("%03d", GuideCatalog.displayNumber(i)), GuideCatalog.name(g, i), EventSystem.contractEvent(i)?"계약 재제안":EventSystem.once(i)?"일회성":"반복 가능"
                });
            }
        };
        filter.addActionListener(e->fill.run());
        fill.run();
        p.add(scroll(table));
        JDialog d=dialog("사건 목록", p, 760, 600);
        p.add(button("돌아가기", d::dispose), BorderLayout.SOUTH);
        show(d);
    }

    long lastSaleSound;
    void tick() {
        long now=System.nanoTime(), dt=Math.max(0, (now-last)/1000000);
        last+=dt*1000000;
        if(g==null||g.ended)return;
        g.playTime+=dt;
        if(modal>0)return;
        if(paused) {
            refresh();
            return;
        }
        g.carry+=dt*g.speed;
        long soldBefore=g.totalSold;
        while(g.carry>=500&&!g.ended&&g.pending==0) {
            g.carry-=500;
            sys.tick();
        }
        if(g.totalSold>soldBefore&&System.currentTimeMillis()-lastSaleSound>1200){lastSaleSound=System.currentTimeMillis();GameAudio.play("sale");}
        refresh();
        if(g.pending!=0) {
            g.carry=0;
            event();
        }
        if(g!=null&&g.ended)ending();
    }

    void showEffects() {
        Component old=getGlassPane();
        JPanel overlay=new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics gr) {
                gr.setColor(new Color(55,49,38,100));
                gr.fillRect(0,0,getWidth(),getHeight());
            }
        };
        overlay.setOpaque(false);
        JPanel panel=card(CARD,true);
        panel.setBorder(BorderFactory.createEmptyBorder(16,20,16,20));
        Runnable close=()->{overlay.setVisible(false);setGlassPane(old);modal--;last=System.nanoTime();refresh();};
        JPanel head=new JPanel(new BorderLayout()); head.setOpaque(false);
        head.add(label("현재 적용 중인 효과",22),BorderLayout.CENTER);
        head.add(button("X",close),BorderLayout.EAST); panel.add(head);
        JTextArea total=new JTextArea(Improvements.totals(g)+"\n"+Improvements.comparison(g));
        total.setEditable(false);total.setLineWrap(true);total.setWrapStyleWord(true);total.setFont(font(17,true));total.setBackground(SOFT);
        JScrollPane ts=scroll(total);ts.setPreferredSize(new Dimension(560,75));ts.setMaximumSize(new Dimension(Integer.MAX_VALUE,75));panel.add(ts);
        JPanel rows=card(CARD,true);
        LinkedHashMap<Integer,JPanel> groups=new LinkedHashMap<>();
        for(GameData.Effect e:g.effects) {
            int source=e.drawIndex>0?-e.drawIndex:e.eventId;JPanel group=groups.get(source);
            if(group==null) {
                group=card(SOFT,true);group.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
                group.add(guideText(Improvements.effectSource(e),INK,true));
                groups.put(source,group);rows.add(group);rows.add(Box.createVerticalStrut(8));
            }
            JTextArea line=guideText(Improvements.effect(e.type,e.factor,e.days)+(e.targetId>0?" · "+g.products[e.targetId-1].name:""),INK,false);
            line.setMaximumSize(new Dimension(Integer.MAX_VALUE,Integer.MAX_VALUE));
            line.setForeground(Improvements.good(e)?new Color(82,118,83):new Color(163,66,54));group.add(line);
        }
        JScrollPane sc=scroll(rows);sc.setPreferredSize(new Dimension(650,350));sc.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);panel.add(sc);
        panel.add(label("바깥 영역을 클릭하면 닫힙니다.",14));
        overlay.add(panel);overlay.addMouseListener(new MouseAdapter(){public void mousePressed(MouseEvent e){if(!panel.getBounds().contains(e.getPoint()))close.run();}});
        overlay.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"),"close");
        overlay.getActionMap().put("close",new AbstractAction(){public void actionPerformed(ActionEvent e){close.run();}});
        modal++;setGlassPane(overlay);overlay.setVisible(true);overlay.requestFocusInWindow();resizeUI();
    }

    JDialog dialog(String title, Container content, int w, int h) {
        JDialog d=new JDialog(this, title, true);
        boolean tutorial=title.equals("편의점 운영 안내");
        if(!tutorial)d.setUndecorated(true);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        if(content instanceof JPanel cp && cp.getBorder()==
                null)cp.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel shell=new JPanel(new BorderLayout());
        shell.setBackground(PAPER);
        shell.add(content);
        if(!tutorial)decorateDialog(d,shell,title);
        d.setContentPane(shell);
        d.setSize(Math.min(ResponsiveUI.px(w,uiFactor()), getWidth()), Math.min(ResponsiveUI.px(h,uiFactor()), getHeight()));
        d.setLocationRelativeTo(this);
        return d;
    }

    // Keep the game window and tutorial unchanged; style secondary windows only.
    void decorateDialog(JDialog d,JPanel shell,String title) {
        Color edge=new Color(0x795238);
        shell.setBorder(new PixelTheme.TimberBorder(6));
        JPanel bar=new JPanel(new BorderLayout(8,0)) {
            @Override protected void paintComponent(Graphics g) {pixelFrame(g,0,0,getWidth(),getHeight(),SOFT,edge);}
        };
        bar.setOpaque(false);bar.setBorder(BorderFactory.createEmptyBorder(5,12,5,5));
        JLabel caption=label(title,19);bar.add(caption,BorderLayout.CENTER);
        JButton close=button("",d::dispose);close.setIcon(new PixelActionIcon(1));close.setPreferredSize(new Dimension(42,32));close.setToolTipText("닫기");bar.add(close,BorderLayout.EAST);
        MouseAdapter drag=new MouseAdapter(){Point start;public void mousePressed(MouseEvent e){start=e.getLocationOnScreen();}public void mouseDragged(MouseEvent e){if(start==null)return;Point now=e.getLocationOnScreen();d.setLocation(d.getX()+now.x-start.x,d.getY()+now.y-start.y);start=now;}};
        for(Component c:new Component[]{bar,caption}){c.addMouseListener(drag);c.addMouseMotionListener(drag);}
        shell.add(bar,BorderLayout.NORTH);
        shell.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"),"pixelClose");
        shell.getActionMap().put("pixelClose",new AbstractAction(){public void actionPerformed(ActionEvent e){d.dispose();}});
    }
    static JPanel unlockToastPanel(GameData game,int id){
        Product product=game.products[id];
        JPanel pane=new JPanel(new GridBagLayout());
        pane.setBackground(CARD);
        pane.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x795238),2),BorderFactory.createEmptyBorder(16,24,16,24)));
        GridBagConstraints c=new GridBagConstraints();c.gridx=0;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;c.insets=new Insets(3,0,3,0);
        String[] lines={"신규 상품 해금!",product.name,"영구 해금 완료","매입가 "+Improvements.num(Improvements.unit(game,product))+"원","기본 판매가 "+Improvements.num(product.base)+"원","상품 매입 및 가격 설정에서 확인하세요."};
        int[] sizes={26,30,20,19,19,20};
        for(int i=0;i<lines.length;i++){
            JLabel l=new JLabel(lines[i],SwingConstants.CENTER);l.setFont(dot(sizes[i],i<3||i==5));l.setForeground(i==2||i==5?new Color(0x31582A):INK);
            pane.add(l,c);c.gridy++;
            if(i==0){JLabel art=new JLabel(PixelShop.icon("p"+id,96),SwingConstants.CENTER);pane.add(art,c);c.gridy++;}
        }
        return pane;
    }
    void showUnlockToast(int id){
        if(g==null||g.ended||!isShowing())return;
        JPanel pane=unlockToastPanel(g,id);
        JLayeredPane layer=getLayeredPane();layer.add(pane,JLayeredPane.POPUP_LAYER);
        Runnable center=()->{Dimension size=pane.getPreferredSize();int w=Math.min(layer.getWidth(),size.width),h=Math.min(layer.getHeight(),size.height);pane.setBounds((layer.getWidth()-w)/2,(layer.getHeight()-h)/2,w,h);};
        ComponentAdapter resize=new ComponentAdapter(){public void componentResized(ComponentEvent e){center.run();}};
        layer.addComponentListener(resize);center.run();layer.revalidate();layer.repaint();
        javax.swing.Timer timer=new javax.swing.Timer(5000,e->{layer.removeComponentListener(resize);layer.remove(pane);layer.revalidate();layer.repaint();});timer.setRepeats(false);timer.start();
    }
    void pixelMessage(Component owner,String message){
        Window parent=owner instanceof Window w?w:SwingUtilities.getWindowAncestor(owner);
        JDialog d=new JDialog(parent,"알림",Dialog.ModalityType.APPLICATION_MODAL);d.setUndecorated(true);d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel shell=new JPanel(new BorderLayout());shell.setBackground(PAPER);decorateDialog(d,shell,"알림");
        JTextArea text=new JTextArea(message);text.setFont(font(18,false));text.setEditable(false);text.setLineWrap(true);text.setWrapStyleWord(true);text.setBackground(PAPER);text.setForeground(INK);text.setBorder(BorderFactory.createEmptyBorder(14,18,14,18));shell.add(new JScrollPane(text));
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.add(button("확인",d::dispose));shell.add(bottom,BorderLayout.SOUTH);d.setContentPane(shell);d.setSize(Math.min(620,getWidth()),Math.min(280,getHeight()));d.setLocationRelativeTo(parent);ResponsiveUI.apply(shell,uiFactor());d.setVisible(true);
    }

    void show(JDialog d) {
        modal++;
        Component old=getGlassPane();
        JPanel shade=new JPanel() {
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(55, 49, 38, 95));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        shade.setOpaque(false);
        setGlassPane(shade);
        shade.setVisible(true);
        try {
            if(!(d.getContentPane() instanceof JComponent jc&&Boolean.TRUE.equals(jc.getClientProperty("eventLayout"))))ResponsiveUI.apply(d.getContentPane(),d.getTitle().equals("편의점 운영 안내")?Math.min(d.getWidth()/1160.0,d.getHeight()/680.0):uiFactor());
            d.setVisible(true);
        } finally {
            shade.setVisible(false);
            setGlassPane(old);
            old.setVisible(modal>1);
            modal--;
            last=System.nanoTime();
        }
        if(g!=null&&!g.ended)refresh();
    }

    boolean confirm(String title, String msg, String yes) {
        JPanel p=vertical();
        p.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JLabel ct=label(title, 26);
        ct.setAlignmentX(.5f);
        add(p, ct);
        JLabel cm=label(msg, 18);
        cm.setAlignmentX(.5f);
        add(p, cm);
        JPanel row=panel();
        boolean[] ok= {
            false
        };
        JDialog d=dialog(title, p, 600, 220);
        row.setLayout(new GridLayout(1, 2, 12, 0));
        row.add(button(yes, ()-> {
            ok[0]=true;
            d.dispose();
        }));
        row.add(button("취소", d::dispose));
        add(p, row);
        show(d);
        return ok[0];
    }

    static String debtDisplay(GameData g) {
        String s=Debt.summary(g);
        int i=s.lastIndexOf(" · ");
        return i<0?s:s.substring(0, i)+"\n"+s.substring(i+3);
    }

    void repay() {
        if(g.pending!=0||g.ended||modal>0||g.debt==0)return;
        JPanel p=new JPanel(new BorderLayout(0,8));p.setOpaque(false);
        JPanel top=vertical();
        for(JLabel l:new JLabel[]{label("보유 자금 "+won(g.money),20),label("남은 대출금 "+won(g.debt),20)}) {
            l.setAlignmentX(0f); l.setHorizontalAlignment(SwingConstants.LEFT); top.add(l);
        }
        JTextArea info=new JTextArea(debtDisplay(g));info.setFont(font(16,false));info.setForeground(INK);info.setOpaque(false);info.setEditable(false);info.setFocusable(false);info.setLineWrap(true);info.setWrapStyleWord(true);info.setAlignmentX(0f);top.add(info);
        p.add(top,BorderLayout.NORTH);
        JPanel center=new JPanel(new GridLayout(4,1,0,6));center.setOpaque(false);
        JTextField field=new SoftField("0");field.setFont(font(20,false));center.add(field);
        JPanel quick=panel();quick.setLayout(new GridLayout(1,4,4,0));
        for(long n:new long[]{100000,1000000,10000000,Long.MAX_VALUE})quick.add(button(n==Long.MAX_VALUE?"최대":"+"+n/10000+"만",()->{long v=amount(field.getText());field.setText(Long.toString(Math.min(Math.min(g.money,g.debt),n==Long.MAX_VALUE?n:Debt.add(Math.max(0,v),n))));}));
        center.add(quick);
        JPanel preview=new JPanel(new GridLayout(3,1));preview.setOpaque(false);
        JLabel[] forecast={label("",16),label("",16),label("",16)};for(JLabel l:forecast){l.setHorizontalAlignment(SwingConstants.LEFT);preview.add(l);}
        center.add(preview);JLabel status=label("",14);center.add(status);p.add(center,BorderLayout.CENTER);
        JDialog d=dialog("대출금 상환 · 시간 정지",p,680,540);
        JButton ok=button("상환 확정",()->{if(Debt.pay(g,amount(field.getText()))){GameAudio.play(g.debt==0?"paid":"debt");sys.check();d.dispose();}});ok.putClientProperty("actionColor",new Color(0xC5D8B8));
        Runnable update=()->{long n=amount(field.getText());boolean valid=n>0&&n<=g.money&&n<=g.debt;ok.setEnabled(valid);long projected=valid?n:0;String[] lines=Debt.preview(g,projected).split("\n");for(int i=0;i<3;i++)forecast[i].setText(lines[i]);status.setText(valid?"상환 예정: "+won(n):n==0?"상환 금액을 입력하세요.":"상환 가능한 금액을 입력하세요.");};
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){update.run();}public void removeUpdate(javax.swing.event.DocumentEvent e){update.run();}public void changedUpdate(javax.swing.event.DocumentEvent e){update.run();}});
        JPanel row=panel();row.setLayout(new GridLayout(1,2,8,0));row.add(ok);row.add(button("취소",d::dispose));p.add(row,BorderLayout.SOUTH);update.run();show(d);
        if(g.ended)ending();
    }

    static long amount(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch(Exception e) {
            return -1;
        }
    }

    static class EventChoiceButton extends SoftButton {
        final JTextPane content=new JTextPane();
        Icon choiceIcon;
        EventChoiceButton(String title, String detail, Font font) {
            super("");
            setFont(font);
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            content.setOpaque(false);
            content.setEditable(false);
            content.setBorder(null);
            content.setMargin(new Insets(0, 0, 0, 0));
            content.setFont(font);
            content.setForeground(INK);
            javax.swing.text.StyledDocument doc=content.getStyledDocument();
            try {
                appendLine(doc,title,new Color(0x222820),true,4,1);
                
                java.util.ArrayList<String> rows=new java.util.ArrayList<>();
                String amount=null, ratio=null;
                for(String row:detail.split("\\n")) {
                    if(row.contains(" · 비용: ")) {String[] parts=row.split(" · 비용: ",2); ratio="비용 · "+parts[0]; amount=parts[1];}
                    else if(row.startsWith("비용: ")) amount=row.substring(4).trim();
                    else if(row.startsWith("보유 자금 손실:"))ratio=row;
                    else rows.add(row);
                }
                for(int k=0;k<rows.size();k++){String row=rows.get(k);if(row.equals("[계약 조건]")&&k+1<rows.size()){row+=" "+rows.get(++k);}else if(row.startsWith("계약 자금")&&k+1<rows.size()&&rows.get(k+1).startsWith("계약 한도")){row+=" · "+rows.get(++k).replace("계약 한도: ","한도 ");}else if(row.equals("[계약 효과]")&&k+1<rows.size()){row+=" "+rows.get(++k);}else if(row.startsWith("개당 차익")&&k+1<rows.size()&&rows.get(k+1).equals("상품 영구 해금")){row+=" · "+rows.get(++k);}appendLine(doc,row,row.startsWith("[")?new Color(0x8A5A15):effectColor(row),row.startsWith("[")||row.contains("증가")||row.contains("감소")||row.contains("영구")||row.startsWith("선택 불가"),0,0);}
                if(amount!=null){appendLine(doc,"비용 "+amount,new Color(0x913D2B),true,4,0);if(ratio!=null)appendLine(doc,ratio.replace("비용 · ",""),new Color(0x913D2B),false,0,0);}
            if(doc.getLength()>0)doc.remove(doc.getLength()-1,1);
            } catch(javax.swing.text.BadLocationException e) {throw new IllegalStateException(e);}
            getAccessibleContext().setAccessibleName(title+" "+detail);
        }
        void appendLine(javax.swing.text.StyledDocument doc,String line,Color color,boolean bold,int extra,int gap) throws javax.swing.text.BadLocationException {
            javax.swing.text.SimpleAttributeSet a=new javax.swing.text.SimpleAttributeSet();
            javax.swing.text.StyleConstants.setAlignment(a,javax.swing.text.StyleConstants.ALIGN_CENTER);
            javax.swing.text.StyleConstants.setFontFamily(a,getFont().getFamily());
            javax.swing.text.StyleConstants.setFontSize(a,getFont().getSize()+extra);
            javax.swing.text.StyleConstants.setBold(a,bold);
            javax.swing.text.StyleConstants.setForeground(a,color);
            javax.swing.text.StyleConstants.setSpaceBelow(a,gap);
            int pos=doc.getLength(); doc.insertString(pos,line+"\n",a);doc.setParagraphAttributes(pos,line.length()+1,a,false);
        }
        static Color effectColor(String row){
            if(row.contains("충족")&&!row.contains("미충족")||row.contains("영구 해금")||row.contains("개당 차익")||row.contains("면제")||row.contains("획득")||row.contains("평판")&&row.contains("증가"))return new Color(0x24552a);
            if(row.contains("미충족")||row.contains("손실")||row.startsWith("비용:")||row.startsWith("선택 불가")||row.startsWith("신규 대출")||row.contains("평판")&&row.contains("감소"))return new Color(0x8a241b);
            if(row.contains("운영비")||row.contains("매입가"))return row.contains("증가")?new Color(0x8a241b):row.contains("감소")?new Color(0x24552a):INK;
            if(row.contains("방문객")||row.contains("수요")||row.contains("판매가"))return row.contains("증가")?new Color(0x24552a):row.contains("감소")?new Color(0x8a241b):INK;
            return INK;
        }
        void fitFont(int n){
            javax.swing.text.StyledDocument doc=content.getStyledDocument();
            for(int i=0;i<doc.getLength();){javax.swing.text.Element run=doc.getCharacterElement(i);int end=Math.min(doc.getLength(),run.getEndOffset());javax.swing.text.AttributeSet old=run.getAttributes();Object original=old.getAttribute("originalSize");int base=original instanceof Integer v?v:javax.swing.text.StyleConstants.getFontSize(old);javax.swing.text.SimpleAttributeSet a=new javax.swing.text.SimpleAttributeSet();a.addAttribute("originalSize",base);javax.swing.text.StyleConstants.setFontSize(a,Math.max(9,n+base-19));doc.setCharacterAttributes(i,end-i,a,false);i=end;}
        }
        int iconSpace(){return choiceIcon==null?0:choiceIcon.getIconWidth()+14;}
        int fit(int width) {
            content.setFont(getFont());
            Insets in=getInsets();
            content.setSize(Math.max(1, width-in.left-in.right-iconSpace()), Short.MAX_VALUE);
            return Math.max(36, content.getPreferredSize().height+in.top+in.bottom+2);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Insets in=getInsets();
            int w=Math.max(1, getWidth()-in.left-in.right-iconSpace());
            content.setSize(w, Short.MAX_VALUE);
            int h=content.getPreferredSize().height;
            content.setSize(w, h);
            if(choiceIcon!=null)choiceIcon.paintIcon(this,g,in.left,Math.max(2,(getHeight()-choiceIcon.getIconHeight())/2));
            Graphics2D a=(Graphics2D)g.create(in.left+iconSpace(), Math.max(in.top, (getHeight()-h)/2), w, h);
            if(!isEnabled())a.setComposite(AlphaComposite.SrcOver.derive(.85f));
            content.paint(a);
            a.dispose();
        }
    }

    void event() {
        GameAudio.play("event");
        int id=g.pending;
        class EventPanel extends JPanel implements Scrollable {
            EventPanel() {
                setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                setBackground(CARD);
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            }
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }
            public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
                return 18;
            }
            public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
                return Math.max(18, r.height-18);
            }
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }
            public boolean getScrollableTracksViewportHeight() {
                return getPreferredSize().height <= getParent().getHeight();
            }
        }
        EventPanel p=new EventPanel();
        JComponent art=PixelShop.banner(id);
        art.setAlignmentX(.5f); add(p,art);
        for(JLabel h:new JLabel[] {
            label("특별 사건 · 시간 정지", 19), label(EventData.N[id], 23)
        }) {
            h.setAlignmentX(.5f);
            h.setHorizontalAlignment(SwingConstants.CENTER);
            add(p, h);
        }
        JDialog d=new JDialog(this,EventData.N[id],true);
        d.setUndecorated(true);
        Rectangle bounds=getContentPane().getBounds();
        Point origin=getContentPane().getLocationOnScreen();
        d.setBounds(origin.x,origin.y,bounds.width,bounds.height);
        d.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        ArrayList<EventChoiceButton> buttons=new ArrayList<>();
        if(EventBalance.forced(id)) {
            JLabel h=label("피해 규모가 결정되었습니다. 확인하면 손실이 적용됩니다.", 16);
            h.setAlignmentX(.5f);
            add(p, h);
        }
        ArrayList<Event> opts=EventData.options(g, id, sys.random);
        boolean guaranteed=id==57&&sys.lotteryReward();
        if(guaranteed)for(Event o:opts)if(o.type.equals("lottery"))o.label=o.label.replace("실제 1등 확률 15배","당첨 확률 100%").replace("장당 15배","당첨 확률 100%");
        JTextArea description=new JTextArea(EventArtwork.opening(id));description.setEditable(false);description.setOpaque(false);description.setLineWrap(true);description.setWrapStyleWord(true);description.setFont(font(18,false));description.setForeground(INK);description.setMaximumSize(new Dimension(Integer.MAX_VALUE,90));add(p,description);
        boolean unlockOffer=opts.stream().anyMatch(o->o.product>=0&&!g.products[o.product].unlocked);
        if(unlockOffer){JLabel badge=label("★ 신규 상품 해금 가능",20);badge.setForeground(new Color(0x98651B));badge.setAlignmentX(.5f);add(p,badge);}
        String note=guaranteed?"갤러리 수집 보상 · 복권 구매 시 당첨 확정":PixelData.eventNote(id,opts);
        if(!note.isEmpty()){ JLabel hint=label(note,15);hint.setForeground(new Color(0x795238));hint.setAlignmentX(.5f);add(p,hint); }
        for(int i=0; i<opts.size(); i++) {
            Event o=opts.get(i);
            final int j=i;
            String detail=EventData.details(g,o);
            if(guaranteed&&o.type.equals("lottery"))detail=detail.replace("실제 당첨 확률의 15배","당첨 확률 100%");
            EventChoiceButton btn=new EventChoiceButton(o.label, detail, font(19, false)); btn.choiceIcon=o.product>=0||o.targetId>0?PixelShop.icon("p"+(o.product>=0?o.product:o.targetId-1),24):new PixelActionIcon(o.cash>0?3:o.cash<0?4:2);
            btn.putClientProperty("actionColor",o.product>=0?new Color(0xF5D885):o.forced?new Color(0xe5b2a2):o.cash>0||o.rep>0?new Color(0xb4df9a):o.cash<0||o.rep<0?new Color(0xf4d5a1):CARD);
            btn.addActionListener(e-> {
                if(!Debt.allowed(g,o))return;
                boolean newly=o.product>=0&&!g.products[o.product].unlocked;
                int oldExpansion=g.expansionStage;EventSystem.apply(sys, o, j);if(g.expansionStage>oldExpansion)GameAudio.play("expand");
                boolean unlockedNow=newly&&g.products[o.product].unlocked;
                d.dispose();
                if(unlockedNow){GameAudio.play("unlock");int productId=o.product;SwingUtilities.invokeLater(()->showUnlockToast(productId));}
            });
            btn.setEnabled(Debt.allowed(g, o));
            btn.setAlignmentX(.5f);
            buttons.add(btn);
            add(p, btn);
        }
        ToolTipManager.sharedInstance().mouseExited(new MouseEvent(this,MouseEvent.MOUSE_EXITED,System.currentTimeMillis(),0,-1,-1,0,false));
        JPanel eventShell=PixelShop.eventBackground();eventShell.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));eventShell.putClientProperty("eventLayout",true);eventShell.setLayout(new GridBagLayout());GridBagConstraints eventConstraints=new GridBagConstraints();eventConstraints.gridx=0;eventConstraints.weightx=.57;eventConstraints.weighty=1;eventConstraints.fill=GridBagConstraints.BOTH;eventConstraints.insets=new Insets(0,0,0,12);eventShell.add(p,eventConstraints);
        JPanel portrait=PixelShop.portrait(id);portrait.setPreferredSize(new Dimension(Math.max(210,bounds.width*46/100),550));p.setPreferredSize(new Dimension(0,0));portrait.setPreferredSize(new Dimension(0,0));eventConstraints.gridx=1;eventConstraints.weightx=.43;eventConstraints.insets=new Insets(0,0,0,0);eventShell.add(portrait,eventConstraints);d.setContentPane(eventShell);
        p.setLayout(new LayoutManager(){
            public void addLayoutComponent(String n,Component c){} public void removeLayoutComponent(Component c){}
            public Dimension preferredLayoutSize(Container c){return new Dimension(500,550);}public Dimension minimumLayoutSize(Container c){return new Dimension(220,300);}
            public void layoutContainer(Container c){
                Insets in=c.getInsets();int w=Math.max(1,c.getWidth()-in.left-in.right),h=Math.max(1,c.getHeight()-in.top-in.bottom),gap=3;
                java.util.List<Component> heads=new ArrayList<>();for(Component child:c.getComponents())if(!(child instanceof EventChoiceButton)&&!(child instanceof Box.Filler))heads.add(child);
                int banner=Math.min(105,h/7),fontSize=Math.min(24,Math.max(19,h/28)),total=0;
                int[] heights=new int[heads.size()];
                for(int f=fontSize;f>=9;f--){total=0;for(int i=0;i<heads.size();i++){Component x=heads.get(i);if(x==art)heights[i]=banner;else if(x instanceof JTextArea t){t.setFont(dot(Math.max(10,f),true));t.setSize(w,Short.MAX_VALUE);heights[i]=t.getPreferredSize().height;}else if(x instanceof JLabel l){l.setFont(dot(Math.max(10,f+(l.getText().equals(EventData.N[id])?3:0)),true));heights[i]=l.getPreferredSize().height;}total+=heights[i]+gap;}
                    for(EventChoiceButton btn:buttons){btn.fitFont(f);total+=btn.fit(w)+gap;}if(total<=h||f==9)break;if(banner>45)banner-=10;}
                int excess=Math.min(22,Math.max(0,h-total)/Math.max(1,buttons.size())),y=in.top;
                for(int i=0;i<heads.size();i++){heads.get(i).setBounds(in.left,y,w,heights[i]);y+=heights[i]+gap;}
                for(int i=0;i<buttons.size();i++){EventChoiceButton btn=buttons.get(i);int bh=Math.min(btn.fit(w)+excess,Math.max(0,h+in.top-y));btn.setBounds(in.left,y,w,Math.min(bh,Math.max(0,h+in.top-y)));y+=bh+gap;}
                for(Component child:c.getComponents())if(child instanceof Box.Filler)child.setBounds(0,0,0,0);
            }
        });d.validate();
        show(d);
    }

    static String eventEscape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    Path file(int i) {
        return dir.resolve("slot"+i+".sav");
    }

    GameData load(int i) {
        try {
            GameData loaded=SaveSecurity.read(file(i));
            loaded.normalizeSave();
            Product[] fresh=Product.create();
            for(int k=0; k<fresh.length&&loaded.products!=null&&k<loaded.products.length; k++) {
                Product old=loaded.products[k];
                if(old==null)continue;
                fresh[k].stock=old.stock;
                fresh[k].sold=old.sold;
                fresh[k].salesRevenue=old.salesRevenue;fresh[k].copyStats(old);
                fresh[k].newUnlock=old.newUnlock;
                fresh[k].unlocked=old.unlocked;
                fresh[k].price=Math.max(fresh[k].base/2, Math.min(fresh[k].base*Improvements.maxPrice(loaded)/100, old.price));
            }
            loaded.products=fresh;
            return loaded;
        } catch(Exception e) {
            if(Files.exists(file(i)))System.err.println("Save slot "+i+": "+e);
            return null;
        }
    }

    boolean save(int i) {
        try {
            Files.createDirectories(dir);
            Path tmp=dir.resolve("slot.tmp");
            try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(tmp))) {
                out.writeObject(g);
            }
            Files.move(tmp, file(i), StandardCopyOption.REPLACE_EXISTING);GameAudio.play("save");
            return true;
        } catch(Exception e) {
            pixelMessage(this, e.toString());
            return false;
        }
    }

    void slots(boolean saving) {
        if(saving&&(g==null||g.pending!=0))return;
        JPanel p=vertical();
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JPanel outer=panel();
        outer.setLayout(new BorderLayout(0, 8));
        JDialog d=dialog(saving?"게임 저장":"이어하기", outer, 850, 650);
        JPanel headbar=panel();
        headbar.setLayout(new BorderLayout());
        headbar.add(label(saving?"게임 저장":"이어하기", 26));
        headbar.add(button("돌아가기", d::dispose), BorderLayout.EAST);
        outer.add(headbar, BorderLayout.NORTH);
        outer.add(scroll(p));
        for(int i=1; i<=5; i++) {
            final int n=i;
            GameData s=load(i);
            JPanel card=card(CARD, false);
            card.setLayout(new BorderLayout());
            card.setBorder(cardBorder());
            JPanel head=panel();
            head.setLayout(new BorderLayout());
            head.add(label("슬롯 "+i, 22));
            if(s!=null) {
                JLabel del=label("삭제", 18);
                del.setForeground(Color.RED.darker());
                del.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                del.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        if(confirm("저장 데이터 삭제", "기존 데이터는 복구할 수 없습니다.", "삭제")) {
                            try {
                                Files.deleteIfExists(file(n));
                                d.dispose();
                                slots(saving);
                            } catch(IOException ex) {
                                pixelMessage(d, ex.toString());
                            }
                        }
                    }
                });
                head.add(del, BorderLayout.EAST);
            }
            card.add(head, BorderLayout.NORTH);
            JButton b=button(s==null?"비어 있음":s.day+"일차 · "+won(s.money)+" · 평판 "+s.rep+" · 재고 "+
                    fmt(s.stock())+" · "+s.modeName(), ()-> {
                if(saving) {
                    if(s==null||confirm("저장 데이터 덮어쓰기", "기존 데이터를 덮어쓰시겠습니까?", "저장")) {
                        if(save(n))d.dispose();
                    }
                } else if(s!=null) {
                    lastEnding=-1;
                    g=s;
                    sys=new GameSystem(g);
        sys.galleryReward=gallery::lotteryReward;
                    paused=false;
                    d.dispose();
                    game();
                }
            });
            b.setEnabled(saving||s!=null);
            card.add(b);
            add(p, card);
        }
        show(d);
    }

    static long stockNumber(Object a) {
        String t=a.toString();
        return t.equals("품절")?0:Long.parseLong(t.substring(0, t.indexOf("개")));
    }

    void manage(int mode) {
        manage(mode, false);
    }

    void manage(int mode, boolean shortage) {
        if(g==null||g.pending!=0||modal>0)return;
        JPanel p=panel();
        p.setLayout(new BorderLayout(10, 10));
        String title=new String[] {
            "상품 매입", "가격 설정", "재고 확인", "상세 경영기록"
        }
        [mode];
        JDialog d=dialog(title, p, 1200, 680);
        JPanel heading=panel();
        heading.setLayout(new BorderLayout());
        heading.add(label(title+" · 시간 정지", 26));
        JPanel headingActions=new JPanel(new FlowLayout(FlowLayout.RIGHT,5,0));headingActions.setOpaque(false);
        if(mode==0||mode==2){JButton unlock=button("상품 해금 조건",()->unlockGuide(d));unlock.setIcon(new PixelActionIcon(2));unlock.putClientProperty("actionColor",new Color(0xA8C88F));unlock.setFont(dot(18,true));headingActions.add(unlock);}
        headingActions.add(button("돌아가기",d::dispose));heading.add(headingActions,BorderLayout.EAST);
        p.add(heading, BorderLayout.NORTH);
        JPanel bottom=panel();
        bottom.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        p.add(bottom, BorderLayout.SOUTH);
        if(mode==3) {
            JPanel records=panel();
            records.setLayout(new BorderLayout(0, 8));
            JPanel tabs=panel();
            tabs.setLayout(new GridLayout(1, 3, 8, 0));
            Trend chart=new Trend(g, 8);
            JPanel chartCards=new JPanel(new CardLayout());chartCards.setOpaque(false);chartCards.add(chart,"trend");chartCards.add(ProductAnalytics.salesPanel(g),"products");
            JButton[] choices=new JButton[3];
            for(int i=0; i<3; i++) {
                final int index=i;
                choices[i]=button(index==2?"상품별 매출":AnalysisData.TABS[i], ()-> {
                    if(index==2)((CardLayout)chartCards.getLayout()).show(chartCards,"products");else{chart.k=AnalysisData.KEYS[index];chart.repaint();((CardLayout)chartCards.getLayout()).show(chartCards,"trend");}
                    for(int j=0; j<3; j++) {
                        choices[j].putClientProperty("active", j==index);
                        choices[j].repaint();
                    }
                });
                choices[i].putClientProperty("active", i==0);
                tabs.add(choices[i]);
            }
            JPanel upper=panel();
            upper.setLayout(new BorderLayout(0, 8));
            JPanel analysisTools=new JPanel(new BorderLayout(8,0));analysisTools.setOpaque(false);analysisTools.add(tabs);
            upper.add(analysisTools, BorderLayout.NORTH);
            upper.add(chartCards);
            records.add(upper, BorderLayout.NORTH);
            JPanel list=panel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.add(label("일차별 상세 기록 · 선택하여 펼치기", 18));
            if(g.daily.isEmpty())list.add(label("영업 종료 후 기록이 표시됩니다.", 16));
            for(int i=g.daily.size()-1; i>=0; i--) {
                long[] v=g.daily.get(i).values;
                JPanel item=panel();
                item.setLayout(new BorderLayout());
                JTextArea detail=new JTextArea(AnalysisData.detail(v));
                detail.setEditable(false);
                detail.setFont(font(15, false));
                detail.setBackground(CARD);
                detail.setVisible(false);
                JButton toggle=button(v[0]+"일차   |   매출 "+won(v[3])+"   |   보유 자금 "+won(v[8])+
                        "   |   평판 "+(AnalysisData.valid(v, 9)?v[9]:"—"), ()-> {
                    detail.setVisible(!detail.isVisible());
                    item.revalidate();
                    list.revalidate();
                });
                item.add(toggle, BorderLayout.NORTH);
                item.add(detail);
                list.add(item);
            }
            JTextPane journalAll=new JTextPane();
            journalAll.setEditable(false);
            journalAll.setFont(font(15, false));
            StringBuilder logs=new StringBuilder("전체 경영기록\n");
            for(int i=g.messages.size()-1; i>=0; i--)logs.append(g.messages.get(i)).append('\n');
            journalAll.setText(logs.toString());
            colorJournal(journalAll);
            journalAll.setVisible(true);journalAll.setBackground(CARD);journalAll.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x795238)),BorderFactory.createEmptyBorder(7,8,7,8)));
            journalAll.setAlignmentX(0f);
            JButton journalToggle=button("전체 경영기록 접기",()->{});
            journalToggle.addActionListener(e->{journalAll.setVisible(!journalAll.isVisible());journalToggle.setText(journalAll.isVisible()?"전체 경영기록 접기":"전체 경영기록 펼치기");list.revalidate();list.repaint();});
            JPanel journalControls=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));journalControls.setOpaque(false);journalControls.setAlignmentX(0f);journalControls.add(journalToggle);list.add(journalControls);
            list.add(journalAll);
            records.add(scroll(list));
            p.add(records);
        } else {
            manageRows(mode, shortage, p, heading, bottom, d);
        }
        show(d);
        if(mode==0&&Boolean.TRUE.equals(d.getRootPane().getClientProperty("shopDraw"))){
            managementBox();
            // Rebuild the purchase screen after cash, stock or buy-price changes.
            SwingUtilities.invokeLater(()->{if(g!=null&&!g.ended)manage(0,shortage);});
        }
    }

    JLabel conditionLabel(String text,boolean ok){JLabel l=label((ok?"충족 · ":"미충족 · ")+text,15);l.setForeground(ok?new Color(0x31582A):new Color(0xA34236));return l;}
    void unlockGuide(JDialog owner){
        JDialog d=new JDialog(owner,"상품 해금 조건",true);d.setUndecorated(true);
        JPanel shell=new JPanel(new BorderLayout(8,8));shell.setBackground(PAPER);decorateDialog(d,shell,"상품 해금 조건");
        JPanel rows=new JPanel(new GridLayout(0,2,8,8));rows.setOpaque(false);
        for(int i=0;i<g.products.length;i++){Product x=g.products[i];if(x.event==0)continue;
            boolean repOk=g.rep>=x.rep, cashOk=g.money>=EventBalance.contractCost(g,x), debtOk=!Debt.contractRestricted(g);JPanel tile=new JPanel(new BorderLayout(8,4));tile.setBackground(x.unlocked?new Color(0xD2E5B4):new Color(0xE1DDD0));tile.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(x.unlocked?new Color(0x638052):new Color(0xA99D89)),BorderFactory.createEmptyBorder(7,8,7,8)));
            JLabel title=label(x.name+" · "+(x.unlocked?"해금 완료":"미해금"),19);title.setForeground(x.unlocked?new Color(0x31582A):new Color(0x514940));tile.add(title,BorderLayout.NORTH);
            JPanel conditions=new JPanel(new GridLayout(0,1,0,3));conditions.setOpaque(false);conditions.add(label("관련 사건: "+EventData.N[x.event],15));
            if(x.unlocked){JLabel ready=label("해금 완료 · 상품 매입 가능",17);ready.setForeground(new Color(0x31582A));conditions.add(ready);}else{conditions.add(conditionLabel("평판 "+g.rep+" / "+x.rep,repOk));conditions.add(conditionLabel("계약 비용 "+won(EventBalance.contractCost(g,x))+(cashOk?" · 자금 충분":" · 자금 부족"),cashOk));conditions.add(conditionLabel(debtOk?"계약 제한 없음":"미납 이자 상환 필요",debtOk));}tile.add(conditions);
            Icon original=PixelShop.icon("p"+i,46);Icon faded=new Icon(){public int getIconWidth(){return original.getIconWidth();}public int getIconHeight(){return original.getIconHeight();}public void paintIcon(Component c,Graphics gr,int x,int y){Graphics2D a=(Graphics2D)gr.create();a.setComposite(AlphaComposite.SrcOver.derive(.42f));original.paintIcon(c,a,x,y);a.dispose();}};JLabel icon=new JLabel(x.unlocked?original:faded);tile.add(icon,BorderLayout.WEST);rows.add(tile);
        }
        shell.add(scroll(rows));d.setContentPane(shell);d.setSize(Math.min(1000,getWidth()-30),Math.min(620,getHeight()-30));d.setLocationRelativeTo(owner);ResponsiveUI.apply(shell,Math.min(1,uiFactor()));d.setVisible(true);
    }

    void productSales(JDialog owner){
        JPanel panel=new JPanel(new BorderLayout(8,8));panel.setBackground(CARD);
        JComboBox<String> period=new SoftCombo<>(new String[]{"최근 7일","최근 30일","누적 (신규 집계)"});
        JComboBox<String> metric=new SoftCombo<>(new String[]{"수요","판매량","매출","추정 매출총이익"});
        JPanel top=new JPanel(new GridLayout(0,1,4,4));top.setOpaque(false);
        top.add(label("상품별 분석 · 해금 상품만",20));top.add(period);top.add(metric);
        top.add(label("매출총이익 = 매출 − 추정 매입원가 (운영비 제외)",14));
        panel.add(top,BorderLayout.NORTH);
        JPanel rows=vertical();panel.add(scroll(rows));
        Runnable update=()->{
            rows.removeAll();int days=new int[]{7,30,0}[period.getSelectedIndex()],kind=metric.getSelectedIndex();
            Product[] sorted=ProductAnalytics.ranked(g,days,kind);long max=1;
            for(Product product:sorted)max=Math.max(max,Math.abs(product.metric(g.day,days,kind)));
            int rank=0;
            for(Product product:sorted){
                long v=product.metric(g.day,days,kind),rev=product.metric(g.day,days,2),profit=product.metric(g.day,days,3);
                JPanel row=vertical();add(row,label(++rank+"위  "+product.name+" · "+(kind<2?fmt(v)+"회":won(v)),17));
                Gauge bar=new Gauge(10000);bar.setValue((int)(10000.0*Math.abs(v)/max));add(row,bar);
                add(row,label("수요 "+fmt(product.metric(g.day,days,0))+" · 판매 "+fmt(product.metric(g.day,days,1))+" · 이익률 "+(rev==0?"—":String.format("%.1f%%",100.0*profit/rev)),14));
                add(row,new ProductAnalytics.Spark(g,product,days==0?30:days,kind));add(rows,row);
            }rows.revalidate();rows.repaint();
        };
        period.addActionListener(e->update.run());metric.addActionListener(e->update.run());update.run();
        JDialog detail=new JDialog(owner,"상품별 분석",true);detail.setUndecorated(true);
        JPanel shell=new JPanel(new BorderLayout());shell.setBackground(PAPER);decorateDialog(detail,shell,"상품별 분석");shell.add(panel);
        detail.setContentPane(shell);detail.setSize(Math.min(780,getWidth()),Math.min(680,getHeight()));detail.setLocationRelativeTo(owner);
        panel.add(button("닫기",detail::dispose),BorderLayout.SOUTH);ResponsiveUI.apply(shell,uiFactor());detail.setVisible(true);
    }

    static final class ManageList extends JPanel implements Scrollable {
        ManageList(){setOpaque(false);setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int o,int d){return 18;}
        public int getScrollableBlockIncrement(Rectangle r,int o,int d){return Math.max(18,r.height-18);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
    static final class ManageColumns implements LayoutManager {
        final double[] weights;
        ManageColumns(int mode){weights=mode==0?new double[]{.22,.14,.14,.14,.20,.16}:mode==1?new double[]{.23,.15,.23,.26,.13}:new double[]{.65,.35};}
        public void addLayoutComponent(String n,Component c){}
        public void removeLayoutComponent(Component c){}
        public Dimension preferredLayoutSize(Container p){int h=0;for(Component c:p.getComponents())h=Math.max(h,c.getPreferredSize().height);Insets i=p.getInsets();return new Dimension(700,h+i.top+i.bottom);}
        public Dimension minimumLayoutSize(Container p){return new Dimension(0,preferredLayoutSize(p).height);}
        public void layoutContainer(Container p){Insets in=p.getInsets();int n=p.getComponentCount(), gap=8,w=Math.max(0,p.getWidth()-in.left-in.right-gap*(n-1)),h=Math.max(0,p.getHeight()-in.top-in.bottom),x=in.left;double cum=0;int prev=0;for(int k=0;k<n;k++){cum+=weights[k];int end=k==n-1?w:(int)Math.round(w*cum);Component c=p.getComponent(k);c.setBounds(x,in.top,Math.max(0,end-prev),h);x+=end-prev+gap;prev=end;}}
    }
    static long affordableQuantity(long money,long[] q,long[] costs,int index,long requested) {
        long remaining=Math.max(0,money);
        for(int i=0;i<q.length;i++)if(i!=index&&costs[i]>0){
            if(q[i]>remaining/costs[i])return 0;
            remaining-=q[i]*costs[i];
        }
        return Math.max(0,Math.min(Math.min(1000000,requested),remaining/Math.max(1,costs[index])));
    }
    static JPanel shopDrawBanner(GameData game,Runnable open){
        JPanel banner=new JPanel(new BorderLayout(12,0));
        banner.setBackground(new Color(0xF1D494));
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x8D6131),1),
                BorderFactory.createEmptyBorder(4,12,4,8)));
        JLabel info=new JLabel("<html><b>뽑기</b> 16종 · 각 6.25% · 보유 자금 15%</html>");
        info.setFont(dot(19,false));info.setForeground(INK);
        banner.add(info,BorderLayout.CENTER);
        JButton draw=new SoftButton("뽑기 열기  ▶");
        draw.setFont(dot(22,true));draw.setForeground(new Color(0x382513));
        draw.setBorder(BorderFactory.createEmptyBorder(8,18,8,18));
        draw.putClientProperty("actionColor",new Color(0xE5A84D));
        draw.setPreferredSize(new Dimension(230,48));
        draw.addActionListener(e->open.run());
        banner.add(draw,BorderLayout.EAST);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE,banner.getPreferredSize().height));
        banner.setAlignmentX(0f);
        return banner;
    }

    static Dimension comboFullSize(JComboBox<?> c){
        FontMetrics fm=c.getFontMetrics(c.getFont());int width=0;
        for(int i=0;i<c.getItemCount();i++)width=Math.max(width,fm.stringWidth(String.valueOf(c.getItemAt(i))));
        return new Dimension(Math.max(c.getPreferredSize().width,width+54),Math.max(36,c.getPreferredSize().height));
    }
    static Dimension stepNumberSize(JLabel l){
        return new Dimension(Math.max(90,l.getFontMetrics(l.getFont()).stringWidth("1,000")+24),36);
    }
    static int stepBoxHeight(JPanel actions){return actions.getComponentCount()==0?0:actions.getComponent(0).getPreferredSize().height;}
    void manageRows(int mode, boolean shortage, JPanel p, JPanel heading, JPanel bottom, JDialog d) {
        if(draftOwner!=g) {
            draftOwner=g;
            Arrays.fill(purchaseDraft, 0);
            purchaseStep=1;
        }
        ArrayList<Product> list=new ArrayList<>();
        for(Product x:g.products)if(x.unlocked)list.add(x);
        int n=list.size();
        long[] q=new long[n], costs=new long[n];
        JTextField[] fields=new JTextField[n];
        JLabel[] totals=new JLabel[n];
        JPanel[] rows=new JPanel[n];
        int[] step= {
            purchaseStep
        };
        JLabel[] sums= {
            label("", 22), label("", 22), label("", 22)
        };
        JButton[] commit= {
            null
        };
        JPanel body=new ManageList();
        JPanel header=vertical();
        heading.setAlignmentX(0f);header.add(heading);
        if(mode==0){
            
            JPanel popular=new JPanel(new BorderLayout(10,0));popular.setBackground(CARD);popular.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x795238)),BorderFactory.createEmptyBorder(4,8,4,8)));
            JLabel title=label("이번 주 인기 상품",19);title.setForeground(new Color(0x31582A));popular.add(title,BorderLayout.WEST);
            JPanel ranks=new JPanel(new GridLayout(1,3,8,0));ranks.setOpaque(false);int rank=0;
            for(Product item:ProductAnalytics.ranked(g,7,0)){long v=item.metric(g.day,7,0);if(v<=0||rank>=3)break;JLabel l=label((++rank)+"위 "+item.name+" ("+fmt(v)+"회)",17);l.setIcon(PixelShop.icon("p"+Arrays.asList(g.products).indexOf(item),22));l.setForeground(new Color(0x31582A));ranks.add(l);}
            if(rank==0)ranks.add(label("아직 집계된 수요 없음",16));popular.add(ranks);popular.setAlignmentX(0f);header.add(popular);
        }
        JPanel tools=panel();
        tools.setLayout(new BorderLayout(8,0));
        JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));filters.setOpaque(false);tools.add(filters,BorderLayout.NORTH);
        JPanel actions=new JPanel();actions.setLayout(new BoxLayout(actions,BoxLayout.X_AXIS));actions.setOpaque(false);JPanel actionRow=new JPanel(new FlowLayout(FlowLayout.RIGHT,0,0));actionRow.setOpaque(false);actionRow.add(actions);tools.add(actionRow,BorderLayout.SOUTH);
        JComboBox<String> order=new SoftCombo<>(new String[] {
            "기본 순서", "재고 부족 우선", "재고 많은 순"
        }), filter=new SoftCombo<>(new String[] {
            "전체 상품", "재고 부족", "품절 상품", "소진 임박", "경고 상품 전체"
        }), tab=new SoftCombo<>(new String[] {
            "전체 상품", "기본 상품", "해금 상품", "신규 해금"
        });
        for(JComboBox<?> c:new JComboBox[] {
            order, filter, tab
        }) {
            c.setFont(font(16, false));
            c.setPreferredSize(comboFullSize(c));
        }
        filters.add(tab);
        if(mode!=1) {
            filters.add(order);
            filters.add(filter);
        }
        JLabel units=label(fmt(step[0]), 17);
        JButton down=button("−", ()-> {
            step[0]=step[0]==1?1000:step[0]/10;
            purchaseStep=step[0];
            units.setText(fmt(step[0]));
        }), up=button("+", ()-> {
            step[0]=step[0]==1000?1:step[0]*10;
            purchaseStep=step[0];
            units.setText(fmt(step[0]));
        });
        if(mode==0) {
            JPanel stepBox=new JPanel(new FlowLayout(FlowLayout.CENTER,4,0));stepBox.setBackground(CARD);stepBox.setBorder(BorderFactory.createLineBorder(new Color(0x795238)));
            JLabel stepLabel=label("증감 단위", 16);stepBox.add(stepLabel);stepBox.add(down);units.setFont(dot(21,true));units.setHorizontalAlignment(SwingConstants.CENTER);units.setPreferredSize(stepNumberSize(units));stepBox.add(units);stepBox.add(up);stepBox.setAlignmentY(1f);stepBox.setMaximumSize(stepBox.getPreferredSize());actions.add(stepBox);actions.add(Box.createHorizontalStrut(5));
        }
        if(mode==2) {
            header.add(label("총 재고 "+fmt(g.stock())+"개  ·  해금 상품 "+unlocked()+" / 35종", 18));
        }
        tools.setAlignmentX(0f);header.add(tools);
        if(mode==1)header.add(label("판매가 설정 범위: 50% ~ "+Improvements.maxPrice(g)+"% · "+(Improvements.certified(g)?"프리미엄 인증 완료":"프리미엄 인증 전"),17));
        p.add(header, BorderLayout.NORTH);
        JScrollPane listScroll=scroll(body);
        listScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        listScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        p.add(listScroll, BorderLayout.CENTER);
        Runnable update=()-> {
            long total=0, num=0, saving=0;
            for(int i=0; i<n; i++) {
                total+=q[i]*costs[i];
                num+=q[i];
                saving+=q[i]*(list.get(i).buy-costs[i]);
                if(totals[i]!=null)totals[i].setText(mode==0?won(q[i]*costs[i]):
                        priceRatioHtml(list.get(i),q[i],Improvements.salePrice(g,list.get(i),q[i])));
            }
            sums[0].setText(fmt(num)+"개");
            sums[1].setText(deltaHtml(won(total),Improvements.delta(-saving,"원")));
            sums[1].setForeground(new Color(163, 66, 54));
            sums[2].setText(won(g.money-total));
            sums[2].setForeground(total>g.money?new Color(163, 66, 54):new Color(48, 80, 51));
            if(commit[0]!=null)commit[0].setEnabled(total>0&&total<=g.money&&g.factor("blocked")!=0);
        };
        long[] recBase=mode==0?Improvements.recommend(g,false):null, recActual=mode==0?Improvements.recommend(g):null;
        for(int i=0; i<n; i++) {
            final int j=i;
            Product x=list.get(i);
            costs[i]=Improvements.unit(g,x);
            q[i]=mode==1?x.price:mode==0?affordableQuantity(g.money,q,costs,i,purchaseDraft[Arrays.asList(g.products).indexOf(x)]):0;
            if(mode==0)purchaseDraft[Arrays.asList(g.products).indexOf(x)]=q[i];
            JPanel row=card(CARD, false);
            row.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            row.setLayout(new ManageColumns(mode));
            JLabel name=label((x.newUnlock?"NEW · ":"")+(x.event==0?"":"["+Improvements.rank(x)+"] ")+x.name, 17);
            if(mode==0) { int id=Arrays.asList(g.products).indexOf(x); name.setText(deltaHtml((x.newUnlock?"NEW · ":"")+x.name+"<br>추천 "+recActual[id]+"개",Improvements.delta(recActual[id]-recBase[id],"개"))); }
            if(x.newUnlock)name.setForeground(new Color(0x98651B));
            name.setIcon(PixelShop.icon("p"+Arrays.asList(g.products).indexOf(x),Math.max(32,40*scale/100)));
            name.setIconTextGap(8);
            name.setToolTipText(x.name);
            row.setMinimumSize(new Dimension(0,48*scale/100));
            row.add(name);
            if(mode!=1) {
                JLabel stock=label(StockStatus.text(g, x), 17);
                stock.setHorizontalAlignment(SwingConstants.LEFT);
                int l=StockStatus.level(g, x);
                stock.setForeground(l>=2?new Color(163, 66, 54):l==1?new Color(165, 95, 20):INK);
                if(l>=2)stock.setFont(font(17, true));
                row.add(stock);
            }
            if(mode==0) {
                row.add(label(priceHtml(x.buy,costs[i]), 15));
                row.add(label(priceHtml(x.price,Improvements.salePrice(g,x,x.price)), 15));
            }
            if(mode==1)row.add(label(won(x.base), 17));
            if(mode!=2) {
                boolean fixed=mode==1&&(x.name.equals("담배")||x.name.equals("복권"));
                JTextField f=new SoftField(Long.toString(q[i]), 4);
                fields[i]=f;
                f.setFont(font(17, false));
                f.setHorizontalAlignment(JTextField.CENTER);
                f.setEnabled(!fixed);
                f.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                Runnable read=()-> {
                    try {
                        long v=Long.parseLong(f.getText().replace(",", ""));
                        q[j]=mode==0?affordableQuantity(g.money,q,costs,j,v):Math.max(x.base/2,
                                Math.min(x.base*Improvements.maxPrice(g)/100, v));
                    } catch(Exception ignored) {
                    }
                    if(mode==0)purchaseDraft[Arrays.asList(g.products).indexOf(x)]=q[j];
                    f.setText(Long.toString(q[j]));
                    update.run();
                };
                if(mode==0)((javax.swing.text.AbstractDocument)f.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter(){
                    @Override public void insertString(FilterBypass fb,int off,String text,javax.swing.text.AttributeSet a)throws javax.swing.text.BadLocationException{replace(fb,off,0,text,a);}
                    @Override public void replace(FilterBypass fb,int off,int len,String text,javax.swing.text.AttributeSet a)throws javax.swing.text.BadLocationException{
                        String old=fb.getDocument().getText(0,fb.getDocument().getLength());
                        String next=old.substring(0,off)+(text==null?"":text)+old.substring(off+len);
                        if(next.isEmpty()){fb.replace(off,len,text,a);return;}
                        if(!next.matches("[0-9,]+"))return;
                        long v;try{v=Long.parseLong(next.replace(",",""));}catch(NumberFormatException e){v=Long.MAX_VALUE;}
                        long allowed=affordableQuantity(g.money,q,costs,j,v);
                        fb.replace(0,old.length(),Long.toString(allowed),a);
                    }
                });
                if(!fixed)f.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                    void changed() {
                        try {
                            long v=Long.parseLong(f.getText().replace(",", ""));
                            q[j]=mode==0?affordableQuantity(g.money,q,costs,j,v):Math.max(x.base/2,Math.min(x.base*Improvements.maxPrice(g)/100,v));
                        } catch(Exception e) {
                            if(mode==0)q[j]=0;
                        }
                        if(mode==0)purchaseDraft[Arrays.asList(g.products).indexOf(x)]=q[j];
                        update.run();
                    }
                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        changed();
                    }
                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        changed();
                    }
                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        changed();
                    }
                });
                f.addActionListener(e->read.run());
                f.addFocusListener(new FocusAdapter() {
                    public void focusLost(FocusEvent e) {
                        read.run();
                    }
                });
                JPanel input=panel();
                input.setLayout(new BorderLayout(3, 0));
                input.add(f);
                for(int sign:new int[] {
                    -1, 1
                }) {
                    JButton b=button(sign<0?"−":"+", ()-> {
                        read.run();
                        long v=mode==0?q[j]+sign*step[0]:Math.round(q[j]+sign*x.base*0.05);
                        f.setText(Long.toString(v));
                        read.run();
                    });
                    javax.swing.Timer repeat=new javax.swing.Timer(80, ev-> {
                        if(b.isShowing()&&b.isEnabled()&&b.getModel().isPressed()) {
                            for(java.awt.event.ActionListener al:
                                    b.getActionListeners())al.actionPerformed(new
                                    java.awt.event.ActionEvent(b, 0, "repeat"));
                        } else ((javax.swing.Timer)ev.getSource()).stop();
                    });
                    repeat.setInitialDelay(400);
                    b.addMouseListener(new MouseAdapter() {
                        public void mousePressed(MouseEvent e) {
                            if(b.isEnabled())repeat.start();
                        }
                        public void mouseReleased(MouseEvent e) {
                            repeat.stop();
                        }
                        public void mouseExited(MouseEvent e) {
                            repeat.stop();
                        }
                    });
                    b.setBorder(BorderFactory.createEmptyBorder(4, 7, 4, 7));
                    b.setEnabled(!fixed);
                    input.add(b, sign<0?BorderLayout.WEST:BorderLayout.EAST);
                }
                row.add(input);
                totals[i]=label("", mode==1?15:17);
                totals[i].setHorizontalAlignment(SwingConstants.RIGHT);
                row.add(totals[i]);
                if(mode==1) {
                    JButton reset=button(fixed?"고정":"복원", ()-> {
                        f.setText(Integer.toString(x.base));
                        read.run();
                    });
                    reset.setEnabled(!fixed);
                    row.add(reset);
                }
            }
            row.setPreferredSize(new Dimension(700,Math.max(row.getPreferredSize().height, mode==0?84:mode==1?96:48)));row.setMinimumSize(new Dimension(0,row.getPreferredSize().height));row.setMaximumSize(new Dimension(Integer.MAX_VALUE,row.getPreferredSize().height));
            rows[i]=row;
        }
        Runnable view=()-> {
            body.removeAll();
            ArrayList<Integer> ids=new ArrayList<>();
            for(int i=0; i<n; i++) {
                Product x=list.get(i);
                int l=StockStatus.level(g, x), f=filter.getSelectedIndex(), t=tab.getSelectedIndex();
                if((t==0||t==1&&Arrays.asList(g.products).indexOf(x)<10||t==2&&
                        Arrays.asList(g.products).indexOf(x)>=10||t==3&&x.newUnlock)&&(mode==1||f==0||f==1&&l>=2||f==2&&l==
                        3||f==3&&l==1||f==4&&l>0))ids.add(i);
            }
            if(order.getSelectedIndex()!=0)ids.sort((a, b)->Long.compare(list.get(a).stock,
                    list.get(b).stock)*(order.getSelectedIndex()==1?1:-1));
            ids.sort(Comparator.comparing((Integer i)->!list.get(i).newUnlock));
            if(mode==2) {
                JPanel labels=panel();
                labels.setLayout(new BorderLayout());
                labels.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
                labels.add(label("상품명", 17), BorderLayout.WEST);
                labels.add(label("현재 재고", 17), BorderLayout.EAST);
                labels.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(32,
                        labels.getPreferredSize().height)));
                body.add(labels);
                for(int i:ids) {
                    body.add(rows[i]);
                    body.add(Box.createVerticalStrut(4));
                }
            } else {
                JPanel labels=panel();
                labels.setLayout(new ManageColumns(mode));
                labels.setBorder(BorderFactory.createEmptyBorder(4,10,4,10));
                for(String text:mode==0?new String[] {
                    "상품", "재고", "실제 매입가", "실제 판매가", "매입 수량", "합계"
                }
                :new String[] {
                    "상품", "기준 판매가", "설정 가격 (±5%p)", "실제 판매가 / 비율", "복원"
                })labels.add(label(text, 17));
                labels.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(30,
                        labels.getPreferredSize().height)));
                body.add(labels);
                for(int i:ids) {
                    body.add(rows[i]);
                    body.add(Box.createVerticalStrut(3));
                }
            }
            body.revalidate();
            body.repaint();
        };
        order.addActionListener(e->view.run());
        filter.addActionListener(e->view.run());
        tab.addActionListener(e->view.run());
        if(shortage) {
            filter.setSelectedIndex(4);
            order.setSelectedIndex(1);
        }
        view.run();
        update.run();
        Runnable sync=()-> {
            for(int i=0; i<n; i++)if(fields[i]!=null)fields[i].postActionEvent();
        };
        if(mode==0) {
            long[] baseRec=Improvements.recommend(g,false), actualRec=Improvements.recommend(g);
            header.add(label(deltaHtml("예상 방문객 "+fmt(g.effectiveFixed())+"명 · 추천 "+fmt(Arrays.stream(actualRec).sum())+"개",Improvements.delta(Arrays.stream(actualRec).sum()-Arrays.stream(baseRec).sum(),"개")),16));
            JButton reset=button("수량 초기화", ()-> {
                for(JTextField f:fields)f.setText("0");
                sync.run();
            });reset.setAlignmentY(1f);actions.add(reset);actions.add(Box.createHorizontalStrut(5));
            JButton recommend=button("추천 매입", ()-> {
                long[] suggested=Improvements.recommend(g);
                if(Arrays.stream(suggested).sum()==0)pixelMessage(this,"추천 매입 없음: 재고 충분, 매입 제한 또는 운영비 확보 후 예산 부족");
                for(JTextField f:fields)f.setText("0");
                for(int i=0; i<n;
                        i++)fields[i].setText(Long.toString(suggested[Arrays.asList(g.products).indexOf(list.get(i))]));
                sync.run();
            });
            JButton drawButton=button("뽑기",()->{d.getRootPane().putClientProperty("shopDraw",Boolean.TRUE);d.dispose();});
            drawButton.setIcon(new PixelActionIcon(5));drawButton.setBorder(BorderFactory.createEmptyBorder(4,10,4,10));
            JPanel pair=new JPanel(new GridLayout(2,1,0,2));pair.setOpaque(false);pair.add(drawButton);pair.add(recommend);pair.setAlignmentY(1f);Dimension common=new Dimension(recommend.getPreferredSize());int rowHeight=Math.max(common.height,stepBoxHeight(actions));pair.setPreferredSize(new Dimension(common.width,rowHeight*2+2));pair.setMaximumSize(pair.getPreferredSize());reset.setPreferredSize(new Dimension(reset.getPreferredSize().width,rowHeight));reset.setMaximumSize(reset.getPreferredSize());Component stepControl=actions.getComponent(0);stepControl.setPreferredSize(new Dimension(stepControl.getPreferredSize().width,rowHeight));stepControl.setMaximumSize(stepControl.getPreferredSize());actions.add(pair);
            bottom.setLayout(new GridLayout(1, 4, 10, 0));
            String[] captions= {
                "총 매입 수량", "총 매입 비용", "매입 후 잔액"
            };
            for(int k=0; k<3; k++) {
                JPanel info=card(CARD, true);
                info.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                info.add(label(captions[k], 16));
                info.add(sums[k]);
                bottom.add(info);
            }
            commit[0]=button("매입 확정", ()-> {
                sync.run();
                long total=0;
                for(int i=0; i<n; i++)total+=q[i]*costs[i];
                if(total>g.money||g.factor("blocked")==0) {
                    GameAudio.play("warning");confirm("매입 불가", "매입할 수 없습니다.", "확인");
                    return;
                }
                if(total==0)return;
                if(g.money-total<g.cost()&&!confirm("운영비 부족 경고", "매입 후 운영비가 부족할 수 있습니다.", "매입"))return;
                for(int i=0; i<n; i++){list.get(i).acquire(q[i],costs[i]);if(q[i]>0)list.get(i).newUnlock=false;}
                g.money-=total;
                g.purchases+=total;
                g.totalPurchases+=total;
                g.log("상품 매입 "+won(total));GameAudio.play("buy");
                Arrays.fill(purchaseDraft, 0);
                for(JTextField f:fields)f.setText("0");
                d.dispose();
            });
            commit[0].putClientProperty("actionColor", new Color(197, 216, 184));
            commit[0].setFont(font(22, true));
            bottom.add(commit[0]);
            update.run();
        } else if(mode==1) {
            bottom.add(button("전체 기본 가격 복원", ()-> {
                for(int i=0; i<n; i++)fields[i].setText(Integer.toString(list.get(i).base));
                sync.run();
            }));
            JButton priceApply=button("가격 적용", ()-> {
                sync.run();
                for(int i=0; i<n; i++)list.get(i).price=(int)q[i];
                g.log("상품 판매 가격을 변경했습니다.");
                d.dispose();
            });
            priceApply.putClientProperty("actionColor", new Color(197, 216, 184));
            bottom.add(priceApply);
        } else {
            p.remove(bottom);
        }
    }

    void menu() {
        if(g==null||g.pending!=0||modal>0)return;
        JPanel p=vertical();
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 18, 28));
        JLabel heading=label("게임 메뉴", 28);
        heading.setAlignmentX(.5f);
        add(p, heading);
        JLabel sub=label("게임이 일시 정지되었습니다.", 16);
        sub.setAlignmentX(.5f);
        add(p, sub);
        JDialog d=dialog("게임 메뉴", scroll(p), 480, Math.min(520, 100+5*(56*scale/100+8)));
        wide(p, button("게임 계속하기", d::dispose));
        wide(p, button("게임 저장", ()->slots(true)));
        wide(p, button("환경 설정", this::settings));
        wide(p, button("메인 화면으로", ()-> {
            d.dispose();
            exit(true);
        }));
        wide(p, button("게임 종료", ()-> {
            d.dispose();
            exit(false);
        }));
        show(d);
    }

    void managementBox(){
        JPanel content=new JPanel(new BorderLayout(8,8));content.setBackground(CARD);content.setBorder(BorderFactory.createCompoundBorder(new PixelTheme.TimberBorder(6),BorderFactory.createEmptyBorder(9,15,9,15)));
        JPanel top=vertical();JPanel drawHeader=new JPanel(new BorderLayout());drawHeader.setOpaque(false);drawHeader.add(label("뽑기",22),BorderLayout.WEST);top.add(drawHeader);JComponent chest=new JComponent(){protected void paintComponent(Graphics g){java.awt.image.BufferedImage im=DrawArt.render(0);int w=Math.min(getWidth(),getHeight()*192/112),h=w*112/192;Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);a.drawImage(im,(getWidth()-w)/2,0,w,h,null);a.dispose();}};chest.setPreferredSize(new Dimension(380,125));chest.setMaximumSize(new Dimension(Integer.MAX_VALUE,125));top.add(chest);JLabel costLabel=centerText("보유 자금의 15% 소모",22);costLabel.setAlignmentX(.5f);top.add(costLabel);JLabel limited=centerText("최근 7일 최대 2회 · 지속 효과 5일",15);limited.setAlignmentX(.5f);top.add(limited);content.add(top,BorderLayout.NORTH);
        JPanel footer=vertical();JLabel result=centerText("",15);result.setAlignmentX(.5f);add(footer,result);
        JDialog d=new JDialog(this,"뽑기",true);d.setUndecorated(true);d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel shade=new JPanel(new GridBagLayout()){protected void paintComponent(Graphics g){super.paintComponent(g);g.setColor(new Color(45,35,25,120));g.fillRect(0,0,getWidth(),getHeight());}};shade.setBackground(PAPER);shade.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){d.dispose();}});content.addMouseListener(new MouseAdapter(){});shade.add(content);d.setContentPane(shade);d.setBounds(getBounds());d.getRootPane().registerKeyboardAction(e->d.dispose(),KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),JComponent.WHEN_IN_FOCUSED_WINDOW);
        content.setPreferredSize(new Dimension(450,380));
        JButton draw=button("뽑기",()->{});draw.setIcon(new PixelActionIcon(5));
        JLabel status=centerText("",16);status.setAlignmentX(.5f);add(footer,status);
        JButton odds=button("상세 확률",()->{JPanel list=vertical();for(int i=0;i<ManagementBox.NAMES.length;i++){JLabel line=label(ManagementBox.PROBABILITY+"% · "+ManagementBox.NAMES[i]+" / "+ManagementBox.description(i),15);line.setForeground(i<8?new Color(0x31582A):i==8?INK:new Color(0x913D2B));add(list,line);}JDialog details=new JDialog(d,"상세 확률",true);details.setUndecorated(true);JPanel shell=new JPanel(new BorderLayout());shell.setBackground(PAPER);decorateDialog(details,shell,"상세 확률");shell.add(scroll(list));details.setContentPane(shell);details.setSize(Math.min(730,getWidth()-40),Math.min(570,getHeight()-40));details.setLocationRelativeTo(d);details.setVisible(true);});odds.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));JButton close=button("",d::dispose);close.setIcon(new PixelActionIcon(1));close.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));JPanel corners=new JPanel(new FlowLayout(FlowLayout.RIGHT,4,0));corners.setOpaque(false);JButton history=button("기록",()->{
            JPanel rows=vertical();java.util.List<String> records=ManagementBox.history(g);
            if(records.isEmpty())add(rows,label("아직 뽑기 기록이 없습니다.",18));
            for(String record:records){JTextArea line=new JTextArea(record);line.setFont(font(17,false));line.setForeground(INK);line.setEditable(false);line.setLineWrap(true);line.setWrapStyleWord(true);line.setBackground(CARD);line.setBorder(BorderFactory.createEmptyBorder(7,10,7,10));add(rows,line);}
            JDialog details=new JDialog(d,"뽑기 기록",true);details.setUndecorated(true);JPanel shell=new JPanel(new BorderLayout());shell.setBackground(PAPER);decorateDialog(details,shell,"뽑기 기록 · 최신순");shell.add(scroll(rows));details.setContentPane(shell);details.setSize(Math.min(680,getWidth()-40),Math.min(450,getHeight()-40));details.setLocationRelativeTo(d);details.setVisible(true);
        });history.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));corners.add(history);corners.add(odds);corners.add(close);drawHeader.add(corners,BorderLayout.EAST);
        Runnable update=()->{
            draw.setText("뽑기");
            draw.setEnabled(ManagementBox.available(g));
            status.setText("<html><center>보유 자금 "+won(g.money)+"<br>뽑기 비용 "+won(ManagementBox.cost(g))+"<br>남은 횟수 "+ManagementBox.remaining(g)+"/2회</center></html>");
        };
        draw.addActionListener(e->{
            if(!ManagementBox.available(g))return;
            GameAudio.play("shake");String outcome=ManagementBox.draw(sys);result.setText(outcome);update.run();
            JDialog pop=new JDialog(d,"뽑기 결과",true);pop.setUndecorated(true);pop.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            JPanel shell=new JPanel(new BorderLayout());shell.setBackground(PAPER);decorateDialog(pop,shell,"뽑기 결과");
            JPanel body=new JPanel(new BorderLayout(0,8));body.setOpaque(false);body.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));shell.add(body);
            JLabel heading=label("상자를 여는 중...",24);heading.setHorizontalAlignment(SwingConstants.CENTER);body.add(heading,BorderLayout.NORTH);
            JPanel bottom=vertical();JLabel effect=label(" ",18);effect.setHorizontalAlignment(SwingConstants.CENTER);add(bottom,effect);
            JButton ok=button("확인",pop::dispose);ok.setEnabled(false);wide(bottom,ok);body.add(bottom,BorderLayout.SOUTH);
            int split=outcome.indexOf(" · ");String name=split<0?outcome:outcome.substring(0,split),detail=split<0?"":outcome.substring(split+3);
            int index=java.util.Arrays.asList(ManagementBox.NAMES).indexOf(name);
            DrawArt art=new DrawArt(()->{GameAudio.play(index<8?"good":"bad");heading.setText(name+" 당첨!");effect.setText(detail);effect.setForeground(index<8?new Color(0x31582A):index==8?INK:new Color(0x913D2B));ok.setEnabled(true);});body.add(art);
            pop.setContentPane(shell);ResponsiveUI.apply(shell,uiFactor());pop.setSize(Math.min(ResponsiveUI.px(560,uiFactor()),getWidth()),Math.min(ResponsiveUI.px(420,uiFactor()),getHeight()));pop.setLocationRelativeTo(d);pop.setVisible(true);update.run();
        });
        update.run();draw.setBorder(BorderFactory.createEmptyBorder(5,22,5,22));draw.setAlignmentX(.5f);footer.add(draw);content.add(footer,BorderLayout.CENTER);show(d);
    }

    void exit(boolean main) {
        if(g!=null&&!g.ended) {
            if(g.pending!=0)return;
            if(!confirm("종료 확인", "저장하지 않은 진행 내용은 사라집니다.", "종료"))return;
        }
        if(main)mainScreen();
        else System.exit(0);
    }

    void settings() {
        JPanel p=panel();
        p.setLayout(new BorderLayout(12, 16));
        JDialog d=dialog("환경 설정", p, 650, 500);
        JPanel top=panel();
        top.setLayout(new BorderLayout());
        top.add(label("환경 설정", 26), BorderLayout.WEST);
        p.add(top, BorderLayout.NORTH);
        JPanel form=card(CARD, false);
        form.setLayout(new GridLayout(6, 2, 12, 5));
        JComboBox<String> sizes=new SoftCombo<>(new String[] {
            "1280 × 720", "1600 × 900", "1920 × 1080"
        });
        JComboBox<Integer> scales=new SoftCombo<>(new Integer[] {
            100, 125, 150
        });
        scales.setSelectedItem(scale);
        String current=getWidth()+" × "+getHeight();
        sizes.setSelectedItem(current);
        if(sizes.getSelectedIndex()<0)sizes.setSelectedIndex(0);
        for(JComboBox<?> c:new JComboBox[] {
            sizes, scales
        }) {
            c.setFont(font(17, false));
            c.setBackground(SOFT);
            c.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            c.setFocusable(false);
        }
        boolean[] full= {
            getExtendedState()==MAXIMIZED_BOTH
        };
        JButton toggle=button(full[0]?"전체 화면":"창 모드", ()-> {
        });
        toggle.addActionListener(e-> {
            full[0]=!full[0];
            toggle.setText(full[0]?"전체 화면":"창 모드");
        });
        form.add(label("화면 모드", 18));
        form.add(toggle);
        form.add(label("해상도", 18));
        form.add(sizes);
        form.add(label("UI 크기 (%)", 18));
        form.add(scales);
        JSlider bgm=new JSlider(0,100,GameAudio.bgm),sfx=new JSlider(0,100,GameAudio.sfx);
        JCheckBox mute=new JCheckBox("전체 음소거",GameAudio.mute);mute.setFont(font(17,false));mute.setOpaque(false);
        JLabel bLabel=label("배경음악 "+bgm.getValue()+"%",17),sLabel=label("효과음 "+sfx.getValue()+"%",17);
        bgm.addChangeListener(e->bLabel.setText("배경음악 "+bgm.getValue()+"%"));sfx.addChangeListener(e->sLabel.setText("효과음 "+sfx.getValue()+"%"));
        form.add(bLabel);form.add(bgm);form.add(sLabel);form.add(sfx);form.add(mute);form.add(button("기본값 복원",()->{bgm.setValue(40);sfx.setValue(60);mute.setSelected(false);}));
        p.add(form, BorderLayout.CENTER);
        JPanel buttons=panel();
        buttons.setLayout(new GridLayout(1, 2, 12, 0));
        buttons.add(button("설정 적용", ()-> {
            GameAudio.configure(bgm.getValue(),sfx.getValue(),mute.isSelected());
            scale=(Integer)scales.getSelectedItem();
            String[] v=sizes.getSelectedItem().toString().split(" × ");
            setExtendedState(NORMAL);
            setSize(Integer.parseInt(v[0]), Integer.parseInt(v[1]));
            if(full[0])setExtendedState(MAXIMIZED_BOTH);
            d.dispose();
            if(g==null)mainScreen();
            else if(g.ended)ending();else game();
        }));
        buttons.add(button("돌아가기", d::dispose));
        p.add(buttons, BorderLayout.SOUTH);
        show(d);
    }

    void ending() {
        if(lastEnding<0){lastEnding=gallery.choose(g,sys.random);if(lastEnding<0){report();return;}try{boolean first=!gallery.has(lastEnding);gallery.unlock(lastEnding);if(first){newGallery=true;GameAudio.play("ending");}}catch(IOException ex){pixelMessage(this,"갤러리 저장 실패: "+ex.getMessage());}}
        GameAudio.music(lastEnding==12?"lottery":lastEnding==13?"bankrupt":"retire");if(lastEnding<13)GameAudio.play("goal");
        JPanel outer=new JPanel(new BorderLayout(10,10));JPanel header=vertical();add(header,label((newGallery?"★ NEW ENDING · ":"")+EndingGallery.NAMES[lastEnding],30));add(header,label("엔딩 수집 "+gallery.count()+"/14 · 은퇴 12종 / 복권 / 파산",16));add(header,label(g.reason+" · 최종 자금 "+won(g.money),18));outer.add(header,BorderLayout.NORTH);
        outer.add(EndingGallery.art(lastEnding,true),BorderLayout.CENTER);JPanel bottom=vertical();if(lastEnding<12){add(bottom,label(PixelData.NAMES[lastEnding]+" · 은퇴 후 이야기",18));add(bottom,label(EndingGallery.LINES[lastEnding],20));}else add(bottom,label(lastEnding==12?"뜻밖의 당첨으로 모든 빚을 정리하고 새 삶을 시작합니다.":"편의점 운영을 마쳤습니다. 다음 도전에서는 자금과 재고를 관리해 보세요.",18));wide(bottom,button("경영 결과 확인",this::report));outer.add(bottom,BorderLayout.SOUTH);screen(outer);
    }
    void galleryScreen(){
        newGallery=false;
        JPanel outer=new JPanel(new BorderLayout(12,12));JPanel head=vertical();add(head,label("엔딩 갤러리 · "+gallery.count()+"/14",30));add(head,label("도전 목표 달성 및 대출 전액 상환: 은퇴 12종 · 복권 당첨: 1종 · 파산: 1종",16));Gauge gauge=new Gauge(14);gauge.setValue(gallery.count());gauge.setPreferredSize(new Dimension(100,24));gauge.setMaximumSize(new Dimension(Integer.MAX_VALUE,24));add(head,gauge);outer.add(head,BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(0,3,12,12));grid.setOpaque(false);for(int i=0;i<14;i++){final int id=i;JPanel tile=new JPanel(new BorderLayout(4,4));tile.setBackground(CARD);JComponent preview=gallery.has(i)?EndingGallery.art(i,false):new JLabel("미해금",SwingConstants.CENTER);preview.setPreferredSize(new Dimension(220,145));tile.add(preview);JButton open=button(gallery.has(i)?EndingGallery.NAMES[i]:"잠김 · "+(i<12?"은퇴 "+(i+1):i==12?"복권":"파산"),()->galleryDetail(id));open.setEnabled(gallery.has(i));tile.add(open,BorderLayout.SOUTH);if(gallery.has(i))preview.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){galleryDetail(id);}});grid.add(tile);}outer.add(scroll(grid));outer.add(button("메인 화면으로 돌아가기",this::mainScreen),BorderLayout.SOUTH);screen(outer);
    }
    void galleryDetail(int id){if(!gallery.has(id))return;JPanel outer=new JPanel(new BorderLayout(8,8));outer.add(label(EndingGallery.NAMES[id],28),BorderLayout.NORTH);outer.add(EndingGallery.art(id,false));outer.add(button("갤러리로 돌아가기",this::galleryScreen),BorderLayout.SOUTH);screen(outer);}

    static final class ReportBody extends JPanel implements Scrollable {
        ReportBody(){setOpaque(false);setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));}
        public Dimension getPreferredScrollableViewportSize(){return getPreferredSize();}
        public int getScrollableUnitIncrement(Rectangle r,int orientation,int direction){return 18;}
        public int getScrollableBlockIncrement(Rectangle r,int orientation,int direction){return Math.max(18,r.height-18);}
        public boolean getScrollableTracksViewportWidth(){return true;}
        public boolean getScrollableTracksViewportHeight(){return false;}
    }
    JPanel reportCard(String title,String... lines){ JPanel p=card(CARD,true); add(p,label(title,22)); for(String line:lines)add(p,label(line,17)); return p; }
    void report() {
        GameData s=g; JPanel outer=new JPanel(new BorderLayout(12,12)); JPanel body=new ReportBody();
        add(body,label("경영 결산 보고서",32)); add(body,label((s.win?"은퇴 성공":"경영 종료 · 파산")+" · "+s.reason,18));
        add(body,label("경영 기간 "+s.day+"일 · 플레이 시간 "+s.playTime/60000+"분",17));
        JPanel totals=new JPanel(new GridLayout(1,2,12,12)); totals.setOpaque(false); totals.add(reportCard("최종 보유 자금",won(s.money)));totals.add(reportCard("최종 순자산 (재고 제외)",won(s.money-s.debt)));add(body,totals);
        JPanel grid=new JPanel(new GridLayout(2,2,12,12));grid.setOpaque(false);
        long net=s.totalRevenue-s.totalPurchases-s.totalCost;
        grid.add(reportCard("01. 영업 결산","누적 매출  "+won(s.totalRevenue),"상품 매입비  "+won(s.totalPurchases),"누적 운영비  "+won(s.totalCost),"영업 잔여액  "+won(net),"매입비 비율  "+ratio(s.totalPurchases,s.totalRevenue),"운영비 비율  "+ratio(s.totalCost,s.totalRevenue),"영업 잔여액 비율  "+ratio(net,s.totalRevenue)));
        grid.add(reportCard("02. 대출 결산","초기 대출금  50,000,000원","누적 상환액  "+won(s.debtPaid),"남은 대출금  "+won(s.debt),"누적 이자  "+won(s.debtInterest),"상환 상태  "+(s.debt==0?"완료":"미상환"),"전액 상환까지  "+won(s.debt)));
        grid.add(reportCard("03. 경영 성과","최종 평판  "+s.rep+" (초기 대비 "+(s.rep-10)+")","누적 방문객  "+fmt(s.totalVisitors)+"명","누적 판매량  "+fmt(s.totalSold)+"개","평균 일일 방문객  "+fmt(s.totalVisitors/Math.max(1,s.day))+"명","평균 일일 매출  "+won(s.totalRevenue/Math.max(1,s.day)),"발생 사건  "+s.eventCount+"회"));
        Trend trend=new Trend(s,8);trend.setPreferredSize(new Dimension(350,250));grid.add(trend);add(body,grid);
        JPanel goal=reportCard("05. 목표 달성 현황",s.unlimited?"무한 모드 · 목표 없음":"목표 금액  "+won(s.goalMoney()),s.unlimited?"최종 자금  "+won(s.money):"최종 보유 자금 기준  "+goalRatio(s.money,s.goalMoney()));goal.setAlignmentX(0f);
        for(Component c:body.getComponents()) if(c instanceof JComponent j)j.setAlignmentX(0f);
        if(!s.unlimited){add(goal,label("최종 보유 자금  "+won(s.money),17));add(goal,label("남은 금액  "+won(Math.max(0,s.goalMoney()-s.money)),17)); Gauge bar=new Gauge(1000000); bar.setValue((int)Math.max(0,Math.min(1000000,1000000.0*s.money/s.goalMoney()))); bar.setPreferredSize(new Dimension(100,30));bar.setMaximumSize(new Dimension(Integer.MAX_VALUE,30));bar.setAlignmentX(0f);add(goal,bar);JPanel ticks=new JPanel(new GridLayout(1,5));ticks.setOpaque(false);String[] marks={"0%","25%","50%","75%","100%"};for(int i=0;i<5;i++){JLabel mark=label(marks[i],14);mark.setHorizontalAlignment(i==0?SwingConstants.LEFT:i==4?SwingConstants.RIGHT:SwingConstants.CENTER);ticks.add(mark);}ticks.setMaximumSize(new Dimension(Integer.MAX_VALUE,24));ticks.setAlignmentX(0f);add(goal,ticks);} add(body,goal);
        outer.add(scroll(body),BorderLayout.CENTER);outer.add(button("메인 화면으로 돌아가기",this::mainScreen),BorderLayout.SOUTH);screen(outer);
    }
    static String goalRatio(long a,long b){return java.math.BigDecimal.valueOf(a).multiply(java.math.BigDecimal.valueOf(100)).divide(java.math.BigDecimal.valueOf(b),7,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+"%";}
    String ratio(long a,long b){return String.format(java.util.Locale.KOREA,"%.2f%%",b==0?0:100.0*a/b);}
}
