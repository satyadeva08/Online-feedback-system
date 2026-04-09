import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class DashboardPanel extends JPanel {
    int userId; String userName, userRole;
    JLabel totalFB, totalStudents, totalTeachers, avgRating;
    DefaultTableModel topModel;
    ChartPanel ratingChart, monthChart;

    public DashboardPanel(int userId, String userName, String userRole) {
        this.userId=userId; this.userName=userName; this.userRole=userRole;
        setBackground(UITheme.BG); setLayout(new BorderLayout());
        buildUI();
    }

    void buildUI() {
        JScrollPane scroll = new JScrollPane(buildInner());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UITheme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll);
    }

    JPanel buildInner() {
        JPanel inner=new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner,BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(28,28,28,28));

        // Header
        JLabel greeting=UITheme.label("Welcome back, "+userName+" 👋",UITheme.FONT_TITLE,UITheme.TEXT);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub=UITheme.label("Here's your feedback system at a glance",UITheme.FONT_BODY,UITheme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(greeting); inner.add(Box.createVerticalStrut(4)); inner.add(sub);
        inner.add(Box.createVerticalStrut(24));

        // Stat cards
        totalFB=bigNum("—"); totalStudents=bigNum("—"); totalTeachers=bigNum("—"); avgRating=bigNum("—");
        JPanel stats=new JPanel(new GridLayout(1,4,16,0));
        stats.setOpaque(false); stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE,120));
        stats.add(statCard("Total Feedback","All submitted reviews",totalFB,UITheme.PRIMARY,"📝"));
        stats.add(statCard("Students","Registered students",totalStudents,UITheme.ACCENT,"🎓"));
        stats.add(statCard("Teachers","Active teachers",totalTeachers,UITheme.SUCCESS,"👨‍🏫"));
        stats.add(statCard("Avg Rating","Overall rating",avgRating,UITheme.WARNING,"⭐"));
        inner.add(stats);
        inner.add(Box.createVerticalStrut(24));

        // Charts row
        ratingChart=new ChartPanel("Rating Distribution",UITheme.PRIMARY);
        monthChart=new ChartPanel("Monthly Submissions",UITheme.ACCENT);
        JPanel charts=new JPanel(new GridLayout(1,2,16,0));
        charts.setOpaque(false); charts.setAlignmentX(Component.LEFT_ALIGNMENT);
        charts.setMaximumSize(new Dimension(Integer.MAX_VALUE,240));
        charts.add(ratingChart); charts.add(monthChart);
        inner.add(charts);
        inner.add(Box.createVerticalStrut(24));

        // Top teachers
        JLabel tTitle=UITheme.label("🏆  Top Rated Teachers",UITheme.FONT_HEADING,UITheme.TEXT);
        tTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(tTitle); inner.add(Box.createVerticalStrut(12));

        topModel=new DefaultTableModel(new String[]{"Teacher","Subject","Avg Rating","Total Reviews"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable topTable=buildTable(topModel);
        JScrollPane tScroll=UITheme.styledScroll(topTable);
        tScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        tScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE,220));
        inner.add(tScroll);
        return inner;
    }

    JPanel statCard(String title, String sub, JLabel valLbl, Color accent, String icon) {
        UITheme.RoundedPanel card=new UITheme.RoundedPanel(16,UITheme.CARD);
        card.setLayout(new BorderLayout(0,0));
        card.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));

        // top accent strip
        JPanel strip=new JPanel(); strip.setBackground(accent);
        strip.setPreferredSize(new Dimension(4,10)); strip.setOpaque(true);
        card.add(strip,BorderLayout.WEST);

        JPanel right=new JPanel(new BorderLayout(0,4)); right.setOpaque(false);
        right.setBorder(BorderFactory.createEmptyBorder(0,12,0,0));

        JPanel topRow=new JPanel(new BorderLayout()); topRow.setOpaque(false);
        JLabel iconLbl=UITheme.label(icon,new Font("Segoe UI Emoji",Font.PLAIN,20),accent);
        JLabel titleLbl=UITheme.label(title,UITheme.FONT_SMALL,UITheme.TEXT_MUTED);
        topRow.add(titleLbl,BorderLayout.CENTER); topRow.add(iconLbl,BorderLayout.EAST);

        JLabel subLbl=UITheme.label(sub,UITheme.FONT_SMALL,UITheme.TEXT_MUTED);
        right.add(topRow,BorderLayout.NORTH);
        right.add(valLbl,BorderLayout.CENTER);
        right.add(subLbl,BorderLayout.SOUTH);
        card.add(right,BorderLayout.CENTER);
        return card;
    }

    JLabel bigNum(String v) {
        JLabel l=new JLabel(v); l.setFont(new Font("Segoe UI",Font.BOLD,34)); l.setForeground(UITheme.TEXT); return l;
    }

    JTable buildTable(DefaultTableModel m) {
        JTable t=new JTable(m){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if(!isRowSelected(row)) c.setBackground(row%2==0?UITheme.CARD:UITheme.TABLE_ALT);
                else c.setBackground(UITheme.PRIMARY_LT);
                return c;
            }
        };
        UITheme.styleTable(m,t); return t;
    }

    public void refresh() {
        try {
            ResultSet rs=Database.getStats();
            if(rs.next()){
                totalFB.setText(String.valueOf(rs.getInt("total_feedback")));
                totalStudents.setText(String.valueOf(rs.getInt("total_students")));
                totalTeachers.setText(String.valueOf(rs.getInt("total_teachers")));
                double avg=rs.getDouble("avg_rating");
                avgRating.setText(avg==0?"—":String.format("%.1f",avg));
            }
            topModel.setRowCount(0);
            ResultSet top=Database.getTopTeachers();
            while(top.next()){
                String stars="★".repeat((int)Math.round(top.getDouble("avg_rating")))+"☆".repeat(5-(int)Math.round(top.getDouble("avg_rating")));
                topModel.addRow(new Object[]{top.getString("name"),top.getString("subject"),top.getDouble("avg_rating")+" "+stars,top.getInt("count")+" reviews"});
            }
            // update charts
            int[] ratingData=new int[5];
            ResultSet rd=Database.getRatingDistribution();
            while(rd.next()){int r=rd.getInt("rating");if(r>=1&&r<=5)ratingData[r-1]=rd.getInt("count");}
            ratingChart.setBarData(new String[]{"★1","★2","★3","★4","★5"},ratingData,new Color[]{new Color(0xEF4444),new Color(0xF97316),new Color(0xF59E0B),new Color(0x84CC16),new Color(0x10B981)});

            int[] mData=new int[12]; String[] mLabels={"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
            ResultSet mr=Database.getMonthlyFeedback();
            while(mr.next()){int m=Integer.parseInt(mr.getString("month"))-1;if(m>=0&&m<12)mData[m]=mr.getInt("count");}
            monthChart.setBarData(mLabels,mData,null);
        } catch(Exception ex){ex.printStackTrace();}
    }

    // ── Embedded bar chart ────────────────────────────
    static class ChartPanel extends UITheme.RoundedPanel {
        private String[] labels; private int[] values; private Color[] colors;
        private final String title; private final Color defaultColor;

        ChartPanel(String title, Color defaultColor) {
            super(14,UITheme.CARD); this.title=title; this.defaultColor=defaultColor;
            setPreferredSize(new Dimension(300,220));
        }

        void setBarData(String[] labels,int[] values,Color[] colors){
            this.labels=labels; this.values=values; this.colors=colors; repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),pad=16,topPad=44;

            g2.setFont(UITheme.FONT_BOLD); g2.setColor(UITheme.TEXT);
            g2.drawString(title,pad,28);

            if(labels==null||values==null){g2.dispose();return;}

            int max=1; for(int v:values) if(v>max)max=v;
            int n=labels.length,chartH=h-topPad-30,chartW=w-pad*2;
            int barW=Math.max(8,(chartW/n)-8);

            for(int i=0;i<n;i++){
                int barH=(int)((double)values[i]/max*chartH);
                int x=pad+(chartW/n)*i+(chartW/n-barW)/2;
                int y=topPad+chartH-barH;
                Color c=colors!=null?colors[i]:defaultColor;
                g2.setColor(c);
                g2.fillRoundRect(x,y,barW,Math.max(barH,2),6,6);

                // value label on bar
                if(values[i]>0){
                    g2.setColor(UITheme.TEXT_MUTED); g2.setFont(UITheme.FONT_SMALL);
                    String val=String.valueOf(values[i]);
                    FontMetrics fm=g2.getFontMetrics();
                    g2.drawString(val,x+(barW-fm.stringWidth(val))/2,y-4);
                }

                // x label
                g2.setColor(UITheme.TEXT_MUTED); g2.setFont(UITheme.FONT_SMALL);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(labels[i],x+(barW-fm.stringWidth(labels[i]))/2,h-8);
            }
            g2.dispose();
        }
    }
}
