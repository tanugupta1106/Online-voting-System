import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class VotingPage {
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/voting_system?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    private final int voterId;
    private final String username;

    public VotingPage(int voterId, String username) {
        this.voterId = voterId;
        this.username = username;

        JFrame frame = new JFrame("Cast Your Vote");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        p.add(new JLabel("Hello, " + username + " — please select your candidate:"));
        p.add(Box.createRigidArea(new Dimension(0, 10)));

        String[] candidates = {
            "BJP (Bharatiya Janata Party)",
            "INC (Indian National Congress)",
            "AAP (Aam Aadmi Party)",
            "NCP (Nationalist Congress Party)",
            "BSP (Bahujan Samaj Party)",
            "NOTA (None Of The Above)"
        };

        ButtonGroup group = new ButtonGroup();
        JPanel opts = new JPanel();
        opts.setLayout(new BoxLayout(opts, BoxLayout.Y_AXIS));
        for (String c : candidates) {
            JRadioButton rb = new JRadioButton(c);
            rb.setActionCommand(c);
            group.add(rb);
            opts.add(rb);
        }

        p.add(opts);
        p.add(Box.createRigidArea(new Dimension(0, 20)));
        JButton voteBtn = new JButton("Submit Vote");
        voteBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(voteBtn);

        voteBtn.addActionListener(e -> {
            ButtonModel sel = group.getSelection();
            if (sel == null) {
                JOptionPane.showMessageDialog(frame, "Please select a candidate.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String candidate = sel.getActionCommand();
            try {
                insertVote(candidate);
                JOptionPane.showMessageDialog(frame, "Your vote for \"" + candidate + "\" has been recorded.\nThank you!",
                                              "Vote Recorded", JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
            } catch (com.mysql.cj.jdbc.exceptions.MysqlDataTruncation dup) {
                // session may not use vendor-specific exception
                JOptionPane.showMessageDialog(frame, "You've already voted. Only one vote allowed.", "Duplicate Vote", JOptionPane.WARNING_MESSAGE);
            } catch (SQLIntegrityConstraintViolationException dup) {
                // standard JDBC 1.6+ exception for duplicate primary key
                JOptionPane.showMessageDialog(frame, "You've already voted. One vote per person only.", "Duplicate Vote", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Error saving vote:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        frame.getContentPane().add(p);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void insertVote(String candidate) throws SQLException {
        String sql = "INSERT INTO voting(voter_id, candidate) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ps.setString(2, candidate);
            ps.executeUpdate();
        }
    }
}
