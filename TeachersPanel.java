import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.sql.*;

public class TeachersPanel extends JPanel {
    DefaultTableModel model; JTable table;
    JTextField nameField=UITheme.styledField("Teacher name");
    JTextField deptField=UITheme.styledField("Department");
    JTextField subjField=UITheme.styledField("Subject");
    JTextField searchField=UITheme.styledField("Search teachers...");

    public TeachersPanel(){setBackground(UITheme.BG);setLayout(new BorderLayout());buildUI();}

    void buildUI(){
        JPanel inner=new JPanel(new BorderLayout(16,0)); inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(28,28,28,28));

        // Left
        JPanel left=new JPanel(new BorderLayout(0,12)); left.setOpaque(false);
        JPanel hdr=new JPanel(new GridLayout(2,1,0,4)); hdr.setOpaque(false);
        hdr.add(UITheme.label("Manage Teachers",UITheme.FONT_TITLE,UITheme.TEXT));
        hdr.add(UITheme.label("Add, view and remove teachers",UITheme.FONT_BODY,UITheme.TEXT_MUTED));

        model=new DefaultTableModel(new String[]{"ID","Name","Department","Subject","Added"},0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if(!isRowSelected(row)) c.setBackground(row%2==0?UITheme.CARD:UITheme.TABLE_ALT);
                else c.setBackground(UITheme.PRIMARY_LT);
                return c;
            }
        };
        UITheme.styleTable(model,table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setMaxWidth(120);

        UITheme.ModernButton delBtn=new UITheme.ModernButton("Delete Selected Teacher",UITheme.DANGER,new Color(0xDC2626));
        delBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));

        JPanel tableArea=new JPanel(new BorderLayout(0,10)); tableArea.setOpaque(false);
        tableArea.add(searchField,BorderLayout.NORTH); tableArea.add(UITheme.styledScroll(table),BorderLayout.CENTER);

        left.add(hdr,BorderLayout.NORTH); left.add(tableArea,BorderLayout.CENTER); left.add(delBtn,BorderLayout.SOUTH);

        // Right form card
        UITheme.RoundedPanel card=new UITheme.RoundedPanel(16,UITheme.CARD);
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26,26,26,26));
        card.setPreferredSize(new Dimension(290,100));

        JLabel formTitle=UITheme.label("Add New Teacher",UITheme.FONT_HEADING,UITheme.TEXT);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(formTitle); card.add(Box.createVerticalStrut(6));
        JLabel formSub=UITheme.label("Fill all fields to add",UITheme.FONT_SMALL,UITheme.TEXT_MUTED);
        formSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(formSub); card.add(Box.createVerticalStrut(20));
        addRow(card,"Full Name",nameField); addRow(card,"Department",deptField); addRow(card,"Subject",subjField);
        card.add(Box.createVerticalStrut(8));
        UITheme.ModernButton addBtn=new UITheme.ModernButton("+ Add Teacher",UITheme.SUCCESS,new Color(0x059669));
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE,44)); addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(addBtn);

        inner.add(left,BorderLayout.CENTER); inner.add(card,BorderLayout.EAST);
        add(inner);

        searchField.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){filter();}
            public void removeUpdate(DocumentEvent e){filter();}
            public void changedUpdate(DocumentEvent e){filter();}
        });
        addBtn.addActionListener(e->addTeacher());
        delBtn.addActionListener(e->deleteTeacher());
    }

    void addRow(JPanel p,String label,JTextField field){
        JLabel lbl=UITheme.fieldLabel(label); lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT); field.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));
        p.add(lbl); p.add(Box.createVerticalStrut(5)); p.add(field); p.add(Box.createVerticalStrut(14));
    }

    void filter(){
        String q=searchField.getText().toLowerCase().trim();
        TableRowSorter<DefaultTableModel> s=new TableRowSorter<>(model); table.setRowSorter(s);
        if(q.isEmpty()){s.setRowFilter(null);return;}
        s.setRowFilter(RowFilter.regexFilter("(?i)"+q,1,2,3));
    }

    void addTeacher(){
        String n=nameField.getText().trim(),d=deptField.getText().trim(),s=subjField.getText().trim();
        if(n.isEmpty()||d.isEmpty()||s.isEmpty()){JOptionPane.showMessageDialog(this,"All fields required.");return;}
        try{Database.addTeacher(n,d,s);nameField.setText("");deptField.setText("");subjField.setText("");refresh();}
        catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    void deleteTeacher(){
        int row=table.getSelectedRow(); if(row==-1){JOptionPane.showMessageDialog(this,"Select a teacher.");return;}
        int id=(int)model.getValueAt(row,0);
        if(JOptionPane.showConfirmDialog(this,"Delete this teacher?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{Database.deleteTeacher(id);refresh();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
        }
    }

    public void refresh(){
        model.setRowCount(0);
        try{
            ResultSet rs=Database.getAllTeachers();
            while(rs.next()){
                String d=rs.getString("added_at"); if(d!=null&&d.length()>=10) d=d.substring(0,10);
                model.addRow(new Object[]{rs.getInt("id"),rs.getString("name"),rs.getString("department"),rs.getString("subject"),d});
            }
        }catch(Exception ex){ex.printStackTrace();}
    }
}
