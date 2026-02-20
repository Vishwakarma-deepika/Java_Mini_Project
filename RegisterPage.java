package QuizSystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterPage extends JFrame {

    JTextField txtUser;
    JPasswordField txtPass, txtConfirm;

    public RegisterPage() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        setTitle("Student Register");
        setSize(450,400);
        getContentPane().setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(30,39,46));

        JLabel title = new JLabel("REGISTER STUDENT", JLabel.CENTER);
        title.setBounds(0,40,450,40);
        title.setFont(new Font("Segoe UI",Font.BOLD,26));
        title.setForeground(Color.WHITE);
        getContentPane().add(title);

        JLabel l1 = new JLabel("User ID:");
        l1.setBounds(90,120,100,30);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l1.setForeground(Color.WHITE);
        getContentPane().add(l1);

        txtUser = new JTextField();
        txtUser.setBounds(180,120,170,35);
        txtUser.setFont(new Font("Segoe UI",Font.PLAIN,14));
        getContentPane().add(txtUser);

        JLabel l2 = new JLabel("Password:");
        l2.setBounds(90,170,100,30);
        l2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l2.setForeground(Color.WHITE);
        getContentPane().add(l2);

        txtPass = new JPasswordField();
        txtPass.setBounds(180,170,170,35);
        txtPass.setFont(new Font("Segoe UI",Font.PLAIN,14));
        getContentPane().add(txtPass);

        JLabel l3 = new JLabel("Confirm:");
        l3.setBounds(90,220,100,30);
        l3.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l3.setForeground(Color.WHITE);
        getContentPane().add(l3);

        txtConfirm = new JPasswordField();
        txtConfirm.setBounds(180,220,170,35);
        txtConfirm.setFont(new Font("Segoe UI",Font.PLAIN,14));
        getContentPane().add(txtConfirm);

        JButton register = new JButton("Register");
        register.setBounds(90,290,120,40);
        styleButton(register);
        getContentPane().add(register);

        JButton back = new JButton("Back");
        back.setBounds(230,290,120,40);
        styleButton(back);
        getContentPane().add(back);

        register.addActionListener(e -> registerStudent());
        back.addActionListener(e -> {
            new LoginPage();
            dispose();
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    void styleButton(JButton btn){
        btn.setBackground(new Color(52,152,219));
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
    }

    void registerStudent(){

        String uid = txtUser.getText();
        String pass = new String(txtPass.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if(!pass.equals(confirm)){
            JOptionPane.showMessageDialog(this,"Passwords do not match!");
            return;
        }

        try{
            Connection con = DBConnection.getConnection();

            PreparedStatement check = con.prepareStatement(
                    "SELECT * FROM students WHERE uid=?");
            check.setString(1, uid);
            ResultSet rs = check.executeQuery();

            if(rs.next()){
                JOptionPane.showMessageDialog(this,"User already exists!");
            } else {

                PreparedStatement insert = con.prepareStatement(
                        "INSERT INTO students VALUES(?,?)");
                insert.setString(1, uid);
                insert.setString(2, pass);
                insert.executeUpdate();

                JOptionPane.showMessageDialog(this,"Registration Successful!");

                new LoginPage();   // 🔥 After register open login
                dispose();
            }

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
