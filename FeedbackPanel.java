import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class FeedbackPanel extends JPanel {
    int userId;
    JComboBox<String> teacherCombo;
    JComboBox<Integer> ratingBox=UITheme.styledCombo(new Integer[]{5,4,3,2,1});
    JTextArea messageArea=UITheme.styledTextArea();
    java.util.List<Integer> teacherIds=new ArrayList<>();

    public FeedbackPanel(int userId) {
        this.userId=userId; setBackground(UITheme.BG); setLayout(new BorderLayout());
        teacherCombo=UITheme.styledCombo(new String[]{"Loading..."});
        buildUI();
    }

    void buildUI() {
        JPanel outer=new JPanel(new GridBagLayout()); outer.setOpaque(false);
        UITheme.RoundedPanel card=new UITheme.RoundedPanel(16,UITheme.CARD);
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(32,40,32,40));
        card.setPreferredSize(new Dimension(560,520));

        JLabel title=UITheme.label("✏  Submit Feedback",UITheme.FONT_TITLE,UITheme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub=UITheme.label("Share your honest experience with a teacher",UITheme.FONT_BODY,UITheme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title); card.add(Box.createVerticalStrut(4)); card.add(sub);

        // Notice badge
        JLabel notice=UITheme.badge("  One review per teacher  ",new Color(0xFEF3C7),new Color(0x92400E));
        notice.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(12)); card.add(notice);
        card.add(Box.createVerticalStrut(24));

        addField(card,"Select Teacher",teacherCombo);

        // Rating row
        JPanel ratingRow=new JPanel(new BorderLayout(12,0)); ratingRow.setOpaque(false);
        ratingRow.setAlignmentX(Component.LEFT_ALIGNMENT); ratingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        ratingBox.setPreferredSize(new Dimension(110,44));
        JLabel hint=UITheme.label("5=Excellent  4=Good  3=Average  2=Poor  1=Bad",UITheme.FONT_SMALL,UITheme.TEXT_MUTED);
        ratingRow.add(ratingBox,BorderLayout.WEST); ratingRow.add(hint,BorderLayout.CENTER);
        addFieldCustom(card,"Rating ★",ratingRow);

        JScrollPane msgScroll=new JScrollPane(messageArea);
        msgScroll.setBorder(new UITheme.RoundedBorder(10,UITheme.BORDER));
        msgScroll.setAlignmentX(Component.LEFT_ALIGNMENT); msgScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE,130));
        addFieldCustom(card,"Your Feedback",msgScroll);

        // char counter
        JLabel charCount=UITheme.label("0 / 500 characters",UITheme.FONT_SMALL,UITheme.TEXT_MUTED);
        charCount.setAlignmentX(Component.LEFT_ALIGNMENT);
        messageArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            void up(){int n=messageArea.getText().length();charCount.setText(n+" / 500 characters");charCount.setForeground(n>500?UITheme.DANGER:UITheme.TEXT_MUTED);}
            public void insertUpdate(javax.swing.event.DocumentEvent e){up();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){up();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){up();}
        });
        card.add(charCount); card.add(Box.createVerticalStrut(24));

        UITheme.ModernButton submitBtn=new UITheme.ModernButton("Submit Feedback  →",UITheme.PRIMARY,UITheme.PRIMARY_DK);
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,46)); submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(submitBtn);
        outer.add(card); add(outer,BorderLayout.CENTER);
        submitBtn.addActionListener(e->submit());
    }

    void addField(JPanel p,String label,JComponent field){
        JLabel lbl=UITheme.fieldLabel(label); lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl); p.add(Box.createVerticalStrut(6));
        field.setAlignmentX(Component.LEFT_ALIGNMENT); field.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        p.add(field); p.add(Box.createVerticalStrut(16));
    }
    void addFieldCustom(JPanel p,String label,JComponent field){
        JLabel lbl=UITheme.fieldLabel(label); lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl); p.add(Box.createVerticalStrut(6));
        field.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(field); p.add(Box.createVerticalStrut(16));
    }

    public void refresh(){
        try{
            teacherCombo.removeAllItems(); teacherIds.clear();
            ResultSet rs=Database.getAllTeachers();
            while(rs.next()){teacherIds.add(rs.getInt("id"));teacherCombo.addItem(rs.getString("name")+" — "+rs.getString("subject"));}
        }catch(Exception ex){ex.printStackTrace();}
    }

    void submit(){
        if(teacherCombo.getItemCount()==0){JOptionPane.showMessageDialog(this,"No teachers available.");return;}
        String msg=messageArea.getText().trim();
        if(msg.isEmpty()){JOptionPane.showMessageDialog(this,"Please write your feedback.");return;}
        if(msg.length()>500){JOptionPane.showMessageDialog(this,"Feedback too long (max 500 characters).");return;}
        int teacherId=teacherIds.get(teacherCombo.getSelectedIndex());
        int rating=(Integer)ratingBox.getSelectedItem();
        try{
            if(Database.hasAlreadyReviewed(userId,teacherId)){
                JOptionPane.showMessageDialog(this,"You have already reviewed this teacher.\nYou can only submit one review per teacher.","Duplicate Review",JOptionPane.WARNING_MESSAGE);
                return;
            }
            Database.submitFeedback(userId,teacherId,rating,msg);
            messageArea.setText(""); ratingBox.setSelectedIndex(0);
            showToast("✓  Feedback submitted successfully!",UITheme.SUCCESS);
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }

    void showToast(String msg, Color color){
        JDialog toast=new JDialog();
        toast.setUndecorated(true); toast.setSize(340,56); toast.setLocationRelativeTo(this);
        JLabel lbl=new JLabel(msg,SwingConstants.CENTER);
        lbl.setFont(UITheme.FONT_BOLD); lbl.setForeground(Color.WHITE); lbl.setBackground(color); lbl.setOpaque(true);
        toast.add(lbl); toast.setVisible(true);
        new javax.swing.Timer(2200,e->toast.dispose()).start();
    }
}
