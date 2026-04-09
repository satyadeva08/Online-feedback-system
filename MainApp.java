import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainApp extends JFrame {
    int userId; String userName, userRole;
    JPanel contentArea = new JPanel(new CardLayout());
    JPanel sidebar;
    DashboardPanel dashboardPanel;
    FeedbackPanel feedbackPanel;
    MyFeedbackPanel myFeedbackPanel;
    TeachersPanel teachersPanel;
    AllFeedbackPanel allFeedbackPanel;
    UsersPanel usersPanel;

    String[] studentNav = {"Dashboard","Submit Feedback","My Feedback"};
    String[] adminNav   = {"Dashboard","Submit Feedback","My Feedback","Manage Teachers","All Feedback","Manage Users"};
    String[] navIcons   = {"⊞","✏","☆","👤","☰","⚙"};
    ButtonGroup navGroup = new ButtonGroup();

    public MainApp(int userId, String userName, String userRole) {
        this.userId=userId; this.userName=userName; this.userRole=userRole;
        setTitle("FeedbackHub — College Portal");
        setSize(1200,720); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); setMinimumSize(new Dimension(1000,620));
        UITheme.applyGlobalDefaults();
        buildPages();
        JPanel main=new JPanel(new BorderLayout());
        main.add(buildSidebar(),BorderLayout.WEST);
        main.add(contentArea,BorderLayout.CENTER);
        setContentPane(main);
        showPage("Dashboard"); setVisible(true);
    }

    void buildPages() {
        dashboardPanel   = new DashboardPanel(userId,userName,userRole);
        feedbackPanel    = new FeedbackPanel(userId);
        myFeedbackPanel  = new MyFeedbackPanel(userId);
        teachersPanel    = new TeachersPanel();
        allFeedbackPanel = new AllFeedbackPanel();
        usersPanel       = new UsersPanel();
        contentArea.setBackground(UITheme.BG);
        contentArea.add(dashboardPanel,  "Dashboard");
        contentArea.add(feedbackPanel,   "Submit Feedback");
        contentArea.add(myFeedbackPanel, "My Feedback");
        contentArea.add(teachersPanel,   "Manage Teachers");
        contentArea.add(allFeedbackPanel,"All Feedback");
        contentArea.add(usersPanel,      "Manage Users");
    }

    JPanel buildSidebar() {
        sidebar=new JPanel();
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240,getHeight()));

        // Logo
        JPanel logoRow=new JPanel(new FlowLayout(FlowLayout.LEFT,16,0));
        logoRow.setOpaque(false); logoRow.setBorder(BorderFactory.createEmptyBorder(24,8,20,8));
        JLabel logoIcon=new JLabel("🎓"); logoIcon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,30));
        JPanel logoTxt=new JPanel(new GridLayout(2,1,0,1)); logoTxt.setOpaque(false);
        logoTxt.add(UITheme.label("FeedbackHub",new Font("Segoe UI",Font.BOLD,17),Color.WHITE));
        logoTxt.add(UITheme.label("College Portal",UITheme.FONT_SMALL,new Color(0x818CF8)));
        logoRow.add(logoIcon); logoRow.add(logoTxt);
        sidebar.add(logoRow);
        sidebar.add(divider());
        sidebar.add(Box.createVerticalStrut(8));

        // Section label
        JLabel navLbl=UITheme.label("  MAIN MENU",new Font("Segoe UI",Font.BOLD,10),new Color(0x6366F1));
        navLbl.setBorder(BorderFactory.createEmptyBorder(6,20,8,0));
        navLbl.setAlignmentX(Component.LEFT_ALIGNMENT); sidebar.add(navLbl);

        // Nav
        String[] nav=userRole.equals("admin")?adminNav:studentNav;
        for(int i=0;i<nav.length;i++){
            sidebar.add(navButton(nav[i],navIcons[i]));
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(divider());

        // Dark mode toggle
        JPanel toggleRow=new JPanel(new BorderLayout(10,0));
        toggleRow.setOpaque(false); toggleRow.setBorder(BorderFactory.createEmptyBorder(12,16,8,16));
        toggleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        JLabel moonLbl=UITheme.label("🌙  Dark Mode",UITheme.FONT_BODY,UITheme.SIDEBAR_TXT);
        JToggleButton dmToggle=new JToggleButton("OFF");
        dmToggle.setFont(UITheme.FONT_SMALL); dmToggle.setForeground(UITheme.SIDEBAR_TXT);
        dmToggle.setBackground(new Color(0x312E81)); dmToggle.setBorderPainted(false);
        dmToggle.setFocusPainted(false); dmToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dmToggle.setPreferredSize(new Dimension(48,24));
        dmToggle.addActionListener(e -> {
            UITheme.toggleDarkMode();
            dmToggle.setText(UITheme.darkMode?"ON":"OFF");
            SwingUtilities.updateComponentTreeUI(this);
            contentArea.setBackground(UITheme.BG);
            sidebar.setBackground(UITheme.SIDEBAR_BG);
            repaint(); revalidate();
        });
        toggleRow.add(moonLbl,BorderLayout.CENTER); toggleRow.add(dmToggle,BorderLayout.EAST);
        sidebar.add(toggleRow);

        sidebar.add(divider());

        // User card
        JPanel userCard=new JPanel(new BorderLayout(12,0));
        userCard.setOpaque(false); userCard.setBorder(BorderFactory.createEmptyBorder(12,16,10,16));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE,64));
        JLabel av=new JLabel(String.valueOf(userName.charAt(0)).toUpperCase(),SwingConstants.CENTER){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY); g2.fillOval(0,0,getWidth(),getHeight()); g2.dispose();
                super.paintComponent(g);
            }
        };
        av.setFont(new Font("Segoe UI",Font.BOLD,16)); av.setForeground(Color.WHITE);
        av.setOpaque(false); av.setPreferredSize(new Dimension(40,40));
        JPanel info=new JPanel(new GridLayout(2,1,0,2)); info.setOpaque(false);
        info.add(UITheme.label(userName,UITheme.FONT_BOLD,Color.WHITE));
        String roleDisplay=userRole.substring(0,1).toUpperCase()+userRole.substring(1);
        info.add(UITheme.label(roleDisplay,UITheme.FONT_SMALL,new Color(0x818CF8)));
        userCard.add(av,BorderLayout.WEST); userCard.add(info,BorderLayout.CENTER);
        sidebar.add(userCard);

        // Logout button
        sidebar.add(buildLogoutBtn());
        sidebar.add(Box.createVerticalStrut(14));
        return sidebar;
    }

    JButton buildLogoutBtn() {
        JButton btn=new JButton("⏻   Sign Out"){
            boolean h=false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){h=true;repaint();}
                public void mouseExited(MouseEvent e){h=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(h?new Color(0xDC2626):new Color(0x3730A3));
                g2.fillRoundRect(12,2,getWidth()-24,getHeight()-4,10,10); g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_BOLD); btn.setForeground(new Color(0xFCA5A5));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10,24,10,24));
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> {
            if(JOptionPane.showConfirmDialog(this,"Sign out of FeedbackHub?","Confirm Sign Out",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE)==JOptionPane.YES_OPTION){
                dispose(); new LoginPage();
            }
        });
        return btn;
    }

    JSeparator divider(){
        JSeparator s=new JSeparator(); s.setForeground(new Color(0x312E81));
        s.setBackground(new Color(0x312E81)); s.setMaximumSize(new Dimension(Integer.MAX_VALUE,1)); return s;
    }

    JToggleButton navButton(String label,String icon){
        JToggleButton btn=new JToggleButton(icon+"   "+label){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(isSelected()){
                    g2.setColor(new Color(0x4338CA));
                    g2.fillRoundRect(10,2,getWidth()-20,getHeight()-4,10,10);
                    g2.setColor(new Color(0x818CF8));
                    g2.fillRoundRect(0,10,4,getHeight()-20,4,4);
                } else if(getModel().isRollover()){
                    g2.setColor(new Color(0x2D2B6B));
                    g2.fillRoundRect(10,2,getWidth()-20,getHeight()-4,10,10);
                }
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_BODY); btn.setForeground(UITheme.SIDEBAR_TXT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));
        btn.setBorder(BorderFactory.createEmptyBorder(12,20,12,20));
        navGroup.add(btn);
        btn.addActionListener(e -> {
            btn.setForeground(Color.WHITE); showPage(label);
            java.util.Enumeration<AbstractButton> btns=navGroup.getElements();
            while(btns.hasMoreElements()){AbstractButton b=btns.nextElement();if(b!=btn)b.setForeground(UITheme.SIDEBAR_TXT);}
        });
        return btn;
    }

    void showPage(String name){
        if(name.equals("Submit Feedback"))  feedbackPanel.refresh();
        if(name.equals("My Feedback"))      myFeedbackPanel.refresh();
        if(name.equals("All Feedback"))     allFeedbackPanel.refresh();
        if(name.equals("Manage Teachers"))  teachersPanel.refresh();
        if(name.equals("Dashboard"))        dashboardPanel.refresh();
        if(name.equals("Manage Users"))     usersPanel.refresh();
        ((CardLayout)contentArea.getLayout()).show(contentArea,name);
    }
}
