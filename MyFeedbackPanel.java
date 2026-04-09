import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.sql.*;

public class MyFeedbackPanel extends JPanel {
    int userId; DefaultTableModel model; JTable table;
    JTextField searchField=UITheme.styledField("Search by teacher or subject...");

    public MyFeedbackPanel(int userId){
        this.userId=userId; setBackground(UITheme.BG); setLayout(new BorderLayout()); buildUI();
    }

    void buildUI(){
        JPanel inner=new JPanel(new BorderLayout(0,14)); inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(28,28,28,28));

        JPanel header=new JPanel(new BorderLayout()); header.setOpaque(false);
        JPanel hLeft=new JPanel(new GridLayout(2,1,0,4)); hLeft.setOpaque(false);
        hLeft.add(UITheme.label("My Feedback",UITheme.FONT_TITLE,UITheme.TEXT));
        hLeft.add(UITheme.label("Feedback you have submitted",UITheme.FONT_BODY,UITheme.TEXT_MUTED));
        UITheme.ModernButton delBtn=new UITheme.ModernButton("Delete Selected",UITheme.DANGER,new Color(0xDC2626));
        delBtn.setPreferredSize(new Dimension(160,40));
        header.add(hLeft,BorderLayout.WEST); header.add(delBtn,BorderLayout.EAST);

        model=new DefaultTableModel(new String[]{"ID","Teacher","Subject","Rating","Message","Date"},0){public boolean isCellEditable(int r,int c){return false;}};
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
        table.getColumnModel().getColumn(3).setMaxWidth(110);
        table.getColumnModel().getColumn(5).setMaxWidth(120);

        JPanel center=new JPanel(new BorderLayout(0,10)); center.setOpaque(false);
        center.add(searchField,BorderLayout.NORTH); center.add(UITheme.styledScroll(table),BorderLayout.CENTER);
        inner.add(header,BorderLayout.NORTH); inner.add(center,BorderLayout.CENTER);
        add(inner);

        searchField.getDocument().addDocumentListener(new DocumentListener(){
            public void insertUpdate(DocumentEvent e){filter();}
            public void removeUpdate(DocumentEvent e){filter();}
            public void changedUpdate(DocumentEvent e){filter();}
        });
        delBtn.addActionListener(e->{
            int row=table.getSelectedRow(); if(row==-1){JOptionPane.showMessageDialog(this,"Select a row.");return;}
            int id=(int)model.getValueAt(row,0);
            if(JOptionPane.showConfirmDialog(this,"Delete this feedback?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                try{Database.deleteFeedback(id);refresh();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
            }
        });
    }

    void filter(){
        String q=searchField.getText().toLowerCase().trim();
        TableRowSorter<DefaultTableModel> s=new TableRowSorter<>(model); table.setRowSorter(s);
        if(q.isEmpty()){s.setRowFilter(null);return;}
        s.setRowFilter(RowFilter.regexFilter("(?i)"+q,1,2,4));
    }

    public void refresh(){
        model.setRowCount(0);
        try{
            ResultSet rs=Database.getMyFeedback(userId);
            while(rs.next()){
                String stars="★".repeat(rs.getInt("rating"))+"☆".repeat(5-rs.getInt("rating"));
                String date=rs.getString("submitted_at"); if(date!=null&&date.length()>=10) date=date.substring(0,10);
                model.addRow(new Object[]{rs.getInt("id"),rs.getString("teacher"),rs.getString("subject"),stars,rs.getString("message"),date});
            }
        }catch(Exception ex){ex.printStackTrace();}
    }
}
