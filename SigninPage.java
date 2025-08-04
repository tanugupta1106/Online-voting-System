import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SigninPage {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/voting_system?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    public SigninPage() {
        JFrame frame = new JFrame("Voter Sign‑in");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(360, 260);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel label = new JLabel("Enter your credentials:");
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(label);
        p.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextField usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));
        p.add(usernameField);
        p.add(Box.createRigidArea(new Dimension(0, 10)));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));
        p.add(passwordField);
        p.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton signinBtn = new JButton("Sign In");
        signinBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(signinBtn);

        frame.getContentPane().add(p);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        signinBtn.addActionListener(evt -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Username and password required.",
                                              "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement st = conn.prepareStatement("SELECT voter_id FROM vote WHERE username = ? AND password = ?")) {
                st.setString(1, username);
                st.setString(2, password);

                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) {
                        int voterId = rs.getInt("voter_id");
                        frame.dispose();
                        SwingUtilities.invokeLater(() -> new VotingPage(voterId, username));
                    } else {
                        JOptionPane.showMessageDialog(frame, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Database error:\n" + ex.getMessage(),
                                              "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SigninPage::new);
    }
}
