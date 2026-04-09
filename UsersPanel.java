import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.sql.*;

public class UsersPanel extends JPanel {
    DefaultTableModel model; JTable table;
    JTextField searchField=UITheme.styledField("Search by name, email or role...");

    public UsersPanel(){setBackground(UITheme.BG);setLayout(new BorderLayout());buildUI();}

    void buildUI(){
        JPanel inner=new JPanel(new BorderLayout(0,14)); inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(28,28,28,28));

        JPanel header=new JPanel(new BorderLayout()); header.setOpaque(false);
        JPanel hLeft=new JPanel(new GridLayout(2,1,0,4)); hLeft.setOpaque(false);
        hLeft.add(UITheme.label("Manage Users",UITheme.FONT_TITLE,UITheme.TEXT));
        hLeft.add(UITheme.label("View and manage all registered users",UITheme.FONT_BODY,UITheme.TEXT_MUTED));
        UITheme.ModernButton delBtn=new UITheme.ModernButton("Delete Selected User",UITheme.DANGER,new Color(0xDC2626));
        delBtn.setPreferredSize(new Dimension(180,40));
        header.add(hLeft,BorderLayout.WEST); header.add(delBtn,BorderLayout.EAST);

        model=new DefaultTableModel(new String[]{"ID","Name","Email","Role","Joined"},0){public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model){
            public Component prepareRenderer(TableCellRenderer r,int row,int col){
                Component c=super.prepareRenderer(r,row,col);
                if(!isRowSelected(row)){
                    c.setBackground(row%2==0?UITheme.CARD:UITheme.TABLE_ALT);
                    // color role column
                    if(col==3){
                        String role=String.valueOf(model.getValueAt(row,3));
                        if(role.equals("admin")) c.setForeground(UITheme.PRIMARY);
                        else if(role.equals("student")) c.setForeground(UITheme.SUCCESS);
                        else c.setForeground(UITheme.TEXT_MUTED);
                    } else c.setForeground(UITheme.TEXT);
                } else { c.setBackground(UITheme.PRIMARY_LT); c.setForeground(UITheme.TEXT); }
                return c;
            }
        };
        UITheme.styleTable(model,table);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setMaxWidth(100);
        table.getColumnModel().getColumn(4).setMaxWidth(120);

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
            int row=table.getSelectedRow(); if(row==-1){JOptionPane.showMessageDialog(this,"Select a user.");return;}
            int id=(int)model.getValueAt(row,0);
            String name=String.valueOf(model.getValueAt(row,1));
            String role=String.valueOf(model.getValueAt(row,3));
            if(role.equals("admin")){JOptionPane.showMessageDialog(this,"Cannot delete admin accounts.");return;}
            if(JOptionPane.showConfirmDialog(this,"Delete user: "+name+"?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                try{Database.deleteUser(id);refresh();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
            }
        });
    }

    void filter(){
        String q=searchField.getText().toLowerCase().trim();
        TableRowSorter<DefaultTableModel> s=new TableRowSorter<>(model); table.setRowSorter(s);
        if(q.isEmpty()){s.setRowFilter(null);return;}
        s.setRowFilter(RowFilter.regexFilter("(?i)"+q,1,2,3));
    }

    public void refresh(){
        model.setRowCount(0);
        try{
            ResultSet rs=Database.getAllUsers();
            while(rs.next()){
                String d=rs.getString("created_at"); if(d!=null&&d.length()>=10) d=d.substring(0,10);
                model.addRow(new Object[]{rs.getInt("id"),rs.getString("name"),rs.getString("email"),rs.getString("role"),d});
            }
        }catch(Exception ex){ex.printStackTrace();}
    }
}
