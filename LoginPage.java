import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage extends JFrame {
    JTextField emailField=UITheme.styledField("Email");
    JPasswordField passField=UITheme.styledPassword();

    public LoginPage(){
        setTitle("FeedbackHub — Sign In");
        setSize(920,580); setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); setResizable(false);

        JPanel root=new JPanel(new GridLayout(1,2));

        // Left branding
        JPanel left=new JPanel(new GridBagLayout()); left.setBackground(UITheme.SIDEBAR_BG);
        JPanel li=new JPanel(); li.setLayout(new BoxLayout(li,BoxLayout.Y_AXIS)); li.setOpaque(false);
        li.setBorder(BorderFactory.createEmptyBorder(0,36,0,36));

        JLabel icon=new JLabel("🎓",SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,60)); icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h1=UITheme.label("FeedbackHub",new Font("Segoe UI",Font.BOLD,28),Color.WHITE); h1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h2=UITheme.label("College Portal",new Font("Segoe UI",Font.PLAIN,16),new Color(0x818CF8)); h2.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel tag=UITheme.label("Your voice shapes better education",UITheme.FONT_SMALL,new Color(0x6366F1)); tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        li.add(icon); li.add(Box.createVerticalStrut(16));
        li.add(h1); li.add(Box.createVerticalStrut(4)); li.add(h2);
        li.add(Box.createVerticalStrut(20)); li.add(tag);
        left.add(li);

        // Right form
        JPanel right=new JPanel(new GridBagLayout()); right.setBackground(UITheme.CARD);
        JPanel form=new JPanel(); form.setOpaque(false); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(340,400));

        JLabel title=UITheme.label("Welcome back",UITheme.FONT_TITLE,UITheme.TEXT); title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub=UITheme.label("Sign in to your account",UITheme.FONT_BODY,UITheme.TEXT_MUTED); sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));

        UITheme.ModernButton loginBtn=new UITheme.ModernButton("Sign In  →",UITheme.PRIMARY,UITheme.PRIMARY_DK);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,46)); loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel linkRow=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); linkRow.setOpaque(false); linkRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        linkRow.add(UITheme.label("Don't have an account?  ",UITheme.FONT_SMALL,UITheme.TEXT_MUTED));
        JButton regLink=new JButton("Register"); regLink.setFont(new Font("Segoe UI",Font.BOLD,13));
        regLink.setForeground(UITheme.PRIMARY); regLink.setBorderPainted(false); regLink.setContentAreaFilled(false);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); regLink.setFocusPainted(false);
        linkRow.add(regLink);



        form.add(title); form.add(Box.createVerticalStrut(4)); form.add(sub);
        form.add(Box.createVerticalStrut(28));
        addRow(form,"Email address",emailField); addRow(form,"Password",passField);
        form.add(Box.createVerticalStrut(20)); form.add(loginBtn);
        form.add(Box.createVerticalStrut(16)); form.add(linkRow);


        right.add(form); root.add(left); root.add(right); setContentPane(root);

        loginBtn.addActionListener(e->doLogin());
        passField.addActionListener(e->doLogin());
        regLink.addActionListener(e->{dispose();new RegisterPage();});
        setVisible(true);
    }

    void addRow(JPanel p,String label,JComponent f){
        JLabel l=UITheme.fieldLabel(label); l.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(6));
        f.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(f); p.add(Box.createVerticalStrut(16));
    }

    void doLogin(){
        String email=emailField.getText().trim(); String pass=new String(passField.getPassword()).trim();
        if(email.isEmpty()||pass.isEmpty()){JOptionPane.showMessageDialog(this,"Please fill in all fields.","Error",JOptionPane.ERROR_MESSAGE);return;}
        if(!email.contains("@")){JOptionPane.showMessageDialog(this,"Please enter a valid email address.","Error",JOptionPane.ERROR_MESSAGE);return;}
        try{
            ResultSet rs=Database.login(email,pass);
            if(rs.next()){dispose();new MainApp(rs.getInt("id"),rs.getString("name"),rs.getString("role"));}
            else JOptionPane.showMessageDialog(this,"Invalid email or password.","Login Failed",JOptionPane.ERROR_MESSAGE);
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }
}
