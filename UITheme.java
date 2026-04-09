import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class UITheme {
    // ── Theme state ───────────────────────────────────
    public static boolean darkMode = false;

    // ── Light palette ─────────────────────────────────
    public static Color BG          = new Color(0xF1F5F9);
    public static Color CARD        = Color.WHITE;
    public static Color PRIMARY     = new Color(0x4F46E5);
    public static Color PRIMARY_DK  = new Color(0x3730A3);
    public static Color PRIMARY_LT  = new Color(0xEEF2FF);
    public static Color ACCENT      = new Color(0x06B6D4);
    public static Color SUCCESS     = new Color(0x10B981);
    public static Color DANGER      = new Color(0xEF4444);
    public static Color WARNING     = new Color(0xF59E0B);
    public static Color TEXT        = new Color(0x1E293B);
    public static Color TEXT_MUTED  = new Color(0x64748B);
    public static Color BORDER      = new Color(0xE2E8F0);
    public static Color SIDEBAR_BG  = new Color(0x1E1B4B);
    public static Color SIDEBAR_TXT = new Color(0xC7D2FE);
    public static Color SIDEBAR_SEL = new Color(0x4F46E5);
    public static Color TABLE_ALT   = new Color(0xF8FAFC);
    public static Color TABLE_HEAD  = new Color(0xF1F5F9);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 13);

    public static void toggleDarkMode() {
        darkMode = !darkMode;
        if (darkMode) {
            BG         = new Color(0x0F172A);
            CARD       = new Color(0x1E293B);
            TEXT       = new Color(0xF1F5F9);
            TEXT_MUTED = new Color(0x94A3B8);
            BORDER     = new Color(0x334155);
            TABLE_ALT  = new Color(0x1E293B);
            TABLE_HEAD = new Color(0x0F172A);
            PRIMARY_LT = new Color(0x1E1B4B);
        } else {
            BG         = new Color(0xF1F5F9);
            CARD       = Color.WHITE;
            TEXT       = new Color(0x1E293B);
            TEXT_MUTED = new Color(0x64748B);
            BORDER     = new Color(0xE2E8F0);
            TABLE_ALT  = new Color(0xF8FAFC);
            TABLE_HEAD = new Color(0xF1F5F9);
            PRIMARY_LT = new Color(0xEEF2FF);
        }
    }

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("ScrollBar.thumb", new Color(0xCBD5E1));
        UIManager.put("ScrollBar.track", BG);
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bg;
        public RoundedPanel(int radius, Color bg) { this.radius=radius; this.bg=bg; setOpaque(false); }
        public void setBg(Color c) { this.bg=c; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);
            g2.dispose(); super.paintComponent(g);
        }
    }

    public static class ModernButton extends JButton {
        private final Color base, hover;
        private boolean isHovered=false;
        public ModernButton(String text,Color base,Color hover) {
            super(text); this.base=base; this.hover=hover;
            setFont(FONT_BOLD); setForeground(Color.WHITE);
            setFocusPainted(false); setBorderPainted(false); setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(getPreferredSize().width+30,40));
            addMouseListener(new java.awt.event.MouseAdapter(){
                public void mouseEntered(java.awt.event.MouseEvent e){isHovered=true;repaint();}
                public void mouseExited(java.awt.event.MouseEvent e){isHovered=false;repaint();}
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isHovered?hover:base);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
            super.paintComponent(g2); g2.dispose();
        }
    }

    public static JTextField styledField(String placeholder) {
        JTextField f=new JTextField(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        f.setFont(FONT_BODY); f.setForeground(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(10,BORDER),BorderFactory.createEmptyBorder(8,12,8,12)));
        f.setOpaque(false); f.setPreferredSize(new Dimension(f.getPreferredSize().width,42));
        return f;
    }

    public static JPasswordField styledPassword() {
        JPasswordField f=new JPasswordField(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.dispose(); super.paintComponent(g);
            }
        };
        f.setFont(FONT_BODY); f.setForeground(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(10,BORDER),BorderFactory.createEmptyBorder(8,12,8,12)));
        f.setOpaque(false); f.setPreferredSize(new Dimension(f.getPreferredSize().width,42));
        return f;
    }

    public static <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> cb=new JComboBox<>(items);
        cb.setFont(FONT_BODY); cb.setBackground(CARD); cb.setForeground(TEXT);
        cb.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(10,BORDER),BorderFactory.createEmptyBorder(4,8,4,8)));
        cb.setPreferredSize(new Dimension(cb.getPreferredSize().width,42));
        return cb;
    }

    public static JTextArea styledTextArea() {
        JTextArea ta=new JTextArea(4,20);
        ta.setFont(FONT_BODY); ta.setForeground(TEXT); ta.setBackground(CARD);
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        return ta;
    }

    public static JLabel label(String text,Font font,Color color) {
        JLabel l=new JLabel(text); l.setFont(font); l.setForeground(color); return l;
    }
    public static JLabel fieldLabel(String text) { return label(text,FONT_BOLD,TEXT); }

    public static class RoundedBorder extends AbstractBorder {
        private final int radius; private final Color color;
        public RoundedBorder(int radius,Color color){this.radius=radius;this.color=color;}
        @Override public void paintBorder(Component c,Graphics g,int x,int y,int w,int h){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.drawRoundRect(x,y,w-1,h-1,radius,radius); g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c){return new Insets(4,8,4,8);}
    }

    // ── Badge label ───────────────────────────────────
    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                g2.dispose(); super.paintComponent(g);
            }
        };
        l.setFont(FONT_SMALL); l.setForeground(fg); l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(3,10,3,10));
        return l;
    }

    // ── Styled scroll pane ────────────────────────────
    public static JScrollPane styledScroll(JTable table) {
        JScrollPane s=new JScrollPane(table);
        s.setBorder(BorderFactory.createCompoundBorder(new RoundedBorder(12,BORDER),BorderFactory.createEmptyBorder()));
        s.getViewport().setBackground(CARD);
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    // ── Styled table ──────────────────────────────────
    public static void styleTable(javax.swing.table.DefaultTableModel model, JTable t) {
        t.setRowHeight(42); t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0,0));
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(TABLE_HEAD);
        t.getTableHeader().setForeground(TEXT_MUTED);
        t.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        t.getTableHeader().setPreferredSize(new Dimension(0,40));
        javax.swing.table.DefaultTableCellRenderer cr=new javax.swing.table.DefaultTableCellRenderer();
        cr.setBorder(BorderFactory.createEmptyBorder(0,14,0,14));
        for(int i=0;i<t.getColumnCount();i++) t.getColumnModel().getColumn(i).setCellRenderer(cr);
    }
}
