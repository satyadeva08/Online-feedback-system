import javax.swing.*;
import java.awt.*;

public class RegisterPage extends JFrame {
    JTextField nameField=UITheme.styledField("Full Name");
    JTextField emailField=UITheme.styledField("Email");
    JPasswordField passField=UITheme.styledPassword();
    JPasswordField confirmField=UITheme.styledPassword();
    JComboBox<String> roleBox=UITheme.styledCombo(new String[]{"student","admin"});

    public RegisterPage(){
        setTitle("FeedbackHub — Register"); setSize(920,640);
        setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null); setResizable(true);

        JPanel root=new JPanel(new GridLayout(1,2));

        // Left
        JPanel left=new JPanel(new GridBagLayout()); left.setBackground(UITheme.SIDEBAR_BG);
        JPanel li=new JPanel(); li.setLayout(new BoxLayout(li,BoxLayout.Y_AXIS)); li.setOpaque(false);
        li.setBorder(BorderFactory.createEmptyBorder(0,36,0,36));
        JLabel icon=new JLabel("✨",SwingConstants.CENTER); icon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,56)); icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h1=UITheme.label("Join FeedbackHub",new Font("Segoe UI",Font.BOLD,24),Color.WHITE); h1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h2=UITheme.label("College Portal",new Font("Segoe UI",Font.PLAIN,16),new Color(0x818CF8)); h2.setAlignmentX(Component.CENTER_ALIGNMENT);
        li.add(icon); li.add(Box.createVerticalStrut(16)); li.add(h1); li.add(Box.createVerticalStrut(4)); li.add(h2); li.add(Box.createVerticalStrut(28));
        String[][] perks={{"✓","Submit teacher feedback"},{"✓","Track your review history"},{"✓","View ratings & analytics"},{"✓","Secure & private"}};
        for(String[] p:perks){
            JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,8,4)); row.setOpaque(false); row.setAlignmentX(Component.CENTER_ALIGNMENT);
            row.add(UITheme.label(p[0],UITheme.FONT_BOLD,new Color(0x34D399)));
            row.add(UITheme.label(p[1],UITheme.FONT_BODY,new Color(0xC7D2FE)));
            li.add(row);
        }
        left.add(li);

        // Right — scrollable
        JPanel right=new JPanel(new BorderLayout()); right.setBackground(UITheme.CARD);
        JPanel formContent=new JPanel(); formContent.setOpaque(false); formContent.setLayout(new BoxLayout(formContent,BoxLayout.Y_AXIS));
        formContent.setBorder(BorderFactory.createEmptyBorder(36,42,36,42));

        JLabel title=UITheme.label("Create Account",UITheme.FONT_TITLE,UITheme.TEXT); title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub=UITheme.label("Fill in your details to get started",UITheme.FONT_BODY,UITheme.TEXT_MUTED); sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContent.add(title); formContent.add(Box.createVerticalStrut(4)); formContent.add(sub); formContent.add(Box.createVerticalStrut(26));

        Dimension mx=new Dimension(Integer.MAX_VALUE,44);
        nameField.setMaximumSize(mx); emailField.setMaximumSize(mx); passField.setMaximumSize(mx); confirmField.setMaximumSize(mx); roleBox.setMaximumSize(mx);
        addRow(formContent,"Full Name",nameField); addRow(formContent,"Email Address",emailField);
        addRow(formContent,"Register As",roleBox); addRow(formContent,"Password",passField);
        addRow(formContent,"Confirm Password",confirmField);
        formContent.add(Box.createVerticalStrut(22));

        UITheme.ModernButton regBtn=new UITheme.ModernButton("Create Account  →",UITheme.PRIMARY,UITheme.PRIMARY_DK);
        regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,46)); regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContent.add(regBtn); formContent.add(Box.createVerticalStrut(16));

        JPanel linkRow=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); linkRow.setOpaque(false); linkRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        linkRow.add(UITheme.label("Already have an account?  ",UITheme.FONT_SMALL,UITheme.TEXT_MUTED));
        JButton loginLink=new JButton("Sign In"); loginLink.setFont(new Font("Segoe UI",Font.BOLD,13));
        loginLink.setForeground(UITheme.PRIMARY); loginLink.setBorderPainted(false); loginLink.setContentAreaFilled(false);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); loginLink.setFocusPainted(false);
        linkRow.add(loginLink); formContent.add(linkRow);

        JScrollPane scroll=new JScrollPane(formContent);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(UITheme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        right.add(scroll,BorderLayout.CENTER);

        root.add(left); root.add(right); setContentPane(root);
        regBtn.addActionListener(e->doRegister());
        loginLink.addActionListener(e->{dispose();new LoginPage();});
        setVisible(true);
    }

    void addRow(JPanel p,String label,JComponent f){
        JLabel l=UITheme.fieldLabel(label); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(6)); f.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(f); p.add(Box.createVerticalStrut(14));
    }

    void doRegister(){
        String name=nameField.getText().trim(),email=emailField.getText().trim();
        String pass=new String(passField.getPassword()),confirm=new String(confirmField.getPassword());
        String role=(String)roleBox.getSelectedItem();
        if(name.isEmpty()||email.isEmpty()||pass.isEmpty()){JOptionPane.showMessageDialog(this,"All fields are required.");return;}
        if(!email.contains("@")||!email.contains(".")){JOptionPane.showMessageDialog(this,"Please enter a valid email address.");return;}
        if(!pass.equals(confirm)){JOptionPane.showMessageDialog(this,"Passwords do not match.");return;}
        if(pass.length()<4){JOptionPane.showMessageDialog(this,"Password must be at least 4 characters.");return;}
        try{
            if(Database.emailExists(email)){JOptionPane.showMessageDialog(this,"Email already registered.");return;}
            Database.register(name,email,pass,role);
            JOptionPane.showMessageDialog(this,"Account created! Please sign in."); dispose(); new LoginPage();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }
}
