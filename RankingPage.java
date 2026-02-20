package QuizSystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class RankingPage extends JFrame {

    JTable table;
    DefaultTableModel model;

    public RankingPage(){

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        setTitle("Result and Ranking Board");
        setSize(800,500);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30,39,46));

        // ===== TITLE =====
        JLabel title = new JLabel("TOP 10 STUDENT RANKING", JLabel.CENTER);
        title.setFont(new Font("Segoe UI",Font.BOLD,24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));
        getContentPane().add(title,BorderLayout.NORTH);

        // ===== TABLE =====
        String[] columns = {"Rank","User ID","Score","Percentage","Accuracy"};
        model = new DefaultTableModel(columns,0);
        table = new JTable(model);

        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI",Font.PLAIN,15));
        table.setGridColor(new Color(60,80,100));
        table.setSelectionBackground(new Color(52,152,219));
        table.setSelectionForeground(Color.WHITE);
        table.setBackground(new Color(44,62,80));
        table.setForeground(Color.WHITE);

        // Center alignment renderer
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for(int i=0;i<table.getColumnCount();i++){
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // ===== HEADER STYLE =====
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,16));
        header.setBackground(new Color(52,152,219));
        header.setForeground(Color.BLACK);
        
     // 🔥 CENTER HEADER TEXT
        DefaultTableCellRenderer headerRenderer =
                (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(new Color(30,39,46));
        getContentPane().add(scrollPane,BorderLayout.CENTER);

        // ===== EXIT BUTTON =====
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(30,39,46));

        JButton exitBtn = new JButton("Exit");
        styleButton(exitBtn, new Color(231,76,60));
        bottomPanel.add(exitBtn);

        getContentPane().add(bottomPanel,BorderLayout.SOUTH);

        exitBtn.addActionListener(e -> System.exit(0));

        loadRanking();

        setVisible(true);
    }

    // ===== BUTTON STYLE =====
    void styleButton(JButton btn, Color color){
        btn.setBackground(color);
        btn.setForeground(new Color(0, 0, 0));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10,25,10,25));
    }

    // ===== LOAD DATA =====
    void loadRanking(){

        try{
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT * FROM results ORDER BY score DESC LIMIT 10");

            int rank = 1;

            while(rs.next()){

                String uid = rs.getString("uid");
                int score = rs.getInt("score");
                int total = rs.getInt("total");

                double percentage = ((double)score/total)*100;
                double accuracy = percentage;

                model.addRow(new Object[]{
                        rank,
                        uid,
                        score,
                        String.format("%.2f",percentage)+"%",
                        String.format("%.2f",accuracy)+"%"
                });

                rank++;
            }

            highlightTopThree();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // ===== TOP 3 HIGHLIGHT =====
    void highlightTopThree(){

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column){

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                setHorizontalAlignment(JLabel.CENTER);
                setForeground(Color.WHITE);

                if(row == 0){
                    setBackground(new Color(241,196,15)); // Gold
                }
                else if(row == 1){
                    setBackground(new Color(189,195,199)); // Silver
                }
                else if(row == 2){
                    setBackground(new Color(205,127,50)); // Bronze
                }
                else{
                    setBackground(new Color(44,62,80)); // Normal rows
                }

                return this;
            }
        });
    }
}
