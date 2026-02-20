package QuizSystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage extends JFrame {

    JTextField txtUser;
    JPasswordField txtPass;

    public LoginPage() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        setTitle("Student Login");
        setSize(450,350);
        getContentPane().setLayout(null);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(30,39,46));

        JLabel title = new JLabel("STUDENT LOGIN", JLabel.CENTER);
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
        l2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        l2.setForeground(Color.WHITE);
        getContentPane().add(l2);

        txtPass = new JPasswordField();
        txtPass.setBounds(180,170,170,35);
        txtPass.setFont(new Font("Segoe UI",Font.PLAIN,14));
        getContentPane().add(txtPass);

        JButton login = new JButton("Login");
        login.setBounds(90,240,120,40);
        styleButton(login);
        getContentPane().add(login);

        JButton register = new JButton("Register");
        register.setBounds(230,240,120,40);
        styleButton(register);
        getContentPane().add(register);

        login.addActionListener(e -> loginStudent());
        register.addActionListener(e -> {
            new RegisterPage();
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

    void loginStudent() {

        String uid = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM students WHERE uid=? AND password=?");
            ps.setString(1, uid);
            ps.setString(2, pass);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                JOptionPane.showMessageDialog(this,"Login Successful!");
                new QuizGame(uid);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,"Invalid Login");
            }

        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}
