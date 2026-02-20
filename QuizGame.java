package QuizSystem;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;

public class QuizGame extends JFrame {

    String currentUser;
    JLabel lblQuestion, lblTitle, lblProgress;
    JRadioButton rb1, rb2, rb3, rb4;
    ButtonGroup bg;
    int questionId = 1;
    int score = 0;
    int totalQuestions = 15;

    HashMap<Integer, Integer> answers = new HashMap<>();

    public QuizGame(String uid) {

        currentUser = uid;

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        setTitle("Quiz - " + uid);
        setSize(700, 520);
        setLocationRelativeTo(null);
        getContentPane().setLayout(null);
        getContentPane().setBackground(new Color(30,39,46));

        // TITLE
        lblTitle = new JLabel("ONLINE QUIZ SYSTEM", JLabel.CENTER);
        lblTitle.setBounds(0, 20, 700, 40);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        getContentPane().add(lblTitle);

        // PROGRESS
        lblProgress = new JLabel("Question 1 / " + totalQuestions);
        lblProgress.setBounds(50, 70, 250, 30);
        lblProgress.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblProgress.setForeground(Color.LIGHT_GRAY);
        getContentPane().add(lblProgress);

        // QUESTION
        lblQuestion = new JLabel();
        lblQuestion.setBounds(50, 110, 600, 40);
        lblQuestion.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblQuestion.setForeground(Color.WHITE);
        getContentPane().add(lblQuestion);

        rb1 = createRB(50, 170);
        rb2 = createRB(50, 210);
        rb3 = createRB(50, 250);
        rb4 = createRB(50, 290);

        bg = new ButtonGroup();
        bg.add(rb1); bg.add(rb2); bg.add(rb3); bg.add(rb4);

        // BACK BUTTON
        JButton back = new JButton("Back");
        back.setBounds(220, 380, 120, 40);
        styleButton(back, new Color(231,76,60));  // red style
        getContentPane().add(back);

        // NEXT BUTTON
        JButton next = new JButton("Next");
        next.setBackground(new Color(238, 130, 238));
        next.setFont(new Font("Tahoma", Font.BOLD, 17));
        next.setBounds(360, 380, 120, 40);
        styleButton(next, new Color(52,152,219)); // blue style
        getContentPane().add(next);

        back.addActionListener(e -> previousQuestion());
        next.addActionListener(e -> nextQuestion());

        loadQuestion();
        setVisible(true);
    }

    // Styled Radio Buttons
    JRadioButton createRB(int x, int y) {
        JRadioButton rb = new JRadioButton();
        rb.setBounds(x, y, 500, 35);
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        rb.setForeground(Color.WHITE);
        rb.setBackground(new Color(30,39,46));
        rb.setFocusPainted(false);
        getContentPane().add(rb);
        return rb;
    }

    // Styled Buttons
    void styleButton(JButton btn, Color color) {
        btn.setBackground(new Color(238, 130, 238));
        btn.setForeground(new Color(0, 0, 0));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
    }

    void nextQuestion() {

        int selected = getSelectedOption();

        if (selected == 0) {
            JOptionPane.showMessageDialog(this, "Please select an option!");
            return;
        }

        answers.put(questionId, selected);

        if (questionId < totalQuestions) {
            questionId++;
            loadQuestion();
        } else {
            calculateScore();
            saveResult();
            new RankingPage();
            dispose();
        }
    }

    void previousQuestion() {

        if (questionId > 1) {
            questionId--;
            loadQuestion();
        }
    }

    int getSelectedOption() {
        if (rb1.isSelected()) return 1;
        if (rb2.isSelected()) return 2;
        if (rb3.isSelected()) return 3;
        if (rb4.isSelected()) return 4;
        return 0;
    }

    void loadQuestion() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM questions WHERE id=?");
            ps.setInt(1, questionId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                lblProgress.setText("Question " + questionId + " / " + totalQuestions);
                lblQuestion.setText(rs.getString("question"));
                rb1.setText(rs.getString("option1"));
                rb2.setText(rs.getString("option2"));
                rb3.setText(rs.getString("option3"));
                rb4.setText(rs.getString("option4"));

                bg.clearSelection();

                // restore previous selection
                if (answers.containsKey(questionId)) {
                    int ans = answers.get(questionId);
                    if (ans == 1) rb1.setSelected(true);
                    if (ans == 2) rb2.setSelected(true);
                    if (ans == 3) rb3.setSelected(true);
                    if (ans == 4) rb4.setSelected(true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void calculateScore() {
        score = 0;
        try {
            Connection con = DBConnection.getConnection();
            for (int i : answers.keySet()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT correct FROM questions WHERE id=?");
                ps.setInt(1, i);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && answers.get(i) == rs.getInt("correct"))
                    score++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void saveResult() {
        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement check = con.prepareStatement(
                    "SELECT * FROM results WHERE uid=?");
            check.setString(1, currentUser);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                PreparedStatement update = con.prepareStatement(
                        "UPDATE results SET score=?, total=? WHERE uid=?");
                update.setInt(1, score);
                update.setInt(2, totalQuestions);
                update.setString(3, currentUser);
                update.executeUpdate();
            } else {
                PreparedStatement insert = con.prepareStatement(
                        "INSERT INTO results VALUES(?,?,?)");
                insert.setString(1, currentUser);
                insert.setInt(2, score);
                insert.setInt(3, totalQuestions);
                insert.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
