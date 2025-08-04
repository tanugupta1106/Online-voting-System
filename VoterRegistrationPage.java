import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class VoterRegistrationPage {
    // ✅ Database connection info — adjust as needed
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/voting_system?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "1234";

    public VoterRegistrationPage() {
        JFrame frame = new JFrame("New Voter Registration");
        frame.setSize(450, 600);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        panel.add(new JLabel("New Voter Registration", SwingConstants.CENTER));
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JTextField usernameField = createTextField("Username", panel);
        JPasswordField passwordField = createPasswordField("Password", panel);
        JPasswordField confirmPasswordField = createPasswordField("Confirm Password", panel);
        JTextField emailField = createTextField("Email ID", panel);

        // ✅ Voter ID: example = 10 digits
        JTextField idField = createTextField("Voter ID (10 digits)", panel);
        idField.setText("1234567890");
        idField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (idField.getText().equals("1234567890")) {
                    idField.setText("");
                }
            }
        });

        JTextField ageField = createTextField("Age", panel);
        JTextField addressField = createTextField("Address", panel);

        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderBox.setBorder(BorderFactory.createTitledBorder("Gender"));
        genderBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        panel.add(genderBox);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton signupButton = new JButton("Signup");
        signupButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(signupButton);

        frame.add(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        signupButton.addActionListener(evt -> registerNewVoter(
            usernameField.getText().trim(),
            new String(passwordField.getPassword()).trim(),
            new String(confirmPasswordField.getPassword()).trim(),
            emailField.getText().trim(),
            idField.getText().trim(),
            ageField.getText().trim(),
            addressField.getText().trim(),
            (String) genderBox.getSelectedItem(),
            frame
        ));
    }

    private void registerNewVoter(String username, String password, String confirmPassword,
                                  String email, String voterId, String ageText,
                                  String address, String gender, JFrame frame) {
        // ✅ Basic validation
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Username cannot be empty!");
            return;
        }
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Password cannot be empty!");
            return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(frame, "Passwords do not match!");
            return;
        }
        if (password.length() < 6 || !password.matches(".*\\d.*") || !password.matches(".*[a-zA-Z].*")) {
            JOptionPane.showMessageDialog(frame, "Password must be ≥6 characters and include letters & numbers.");
            return;
        }
        if (email.isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(frame, "Invalid email!");
            return;
        }

        // ✅ Voter ID must be exactly 10 digits
        if (!voterId.matches("^\\d{10}$")) {
            JOptionPane.showMessageDialog(frame,
                "Invalid Voter ID!\nIt must be exactly 10 digits.\n");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age < 18) {
                JOptionPane.showMessageDialog(frame, "You must be at least 18 years old to register.");
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Age must be a number!");
            return;
        }

        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Address cannot be empty!");
            return;
        }

        // ✅ Save to MySQL
        String sqlSelect = "SELECT voter_id FROM vote WHERE voter_id = ?";
        String sqlInsert = "INSERT INTO vote " +
            "(username, password, email, voter_id, age, address, gender) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement psCheck = conn.prepareStatement(sqlSelect);
             PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {

            psCheck.setString(1, voterId);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    JOptionPane.showMessageDialog(frame, "This Voter ID is already registered!");
                    return;
                }
            }

            psInsert.setString(1, username);
            psInsert.setString(2, password); // ✔ Use hashing in production!
            psInsert.setString(3, email);
            psInsert.setString(4, voterId);
            psInsert.setInt(5, age);
            psInsert.setString(6, address);
            psInsert.setString(7, gender);

            psInsert.executeUpdate();
            JOptionPane.showMessageDialog(frame, "Registered Successfully!");
            frame.dispose();
        }
        catch (SQLIntegrityConstraintViolationException ke) {
            JOptionPane.showMessageDialog(frame, "Error: Voter ID already exists.\nPlease check and try again.");
        }
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Database error:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JTextField createTextField(String title, JPanel panel) {
        JTextField tf = new JTextField();
        tf.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(tf);
        return tf;
    }

    private static JPasswordField createPasswordField(String title, JPanel panel) {
        JPasswordField pf = new JPasswordField();
        pf.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(pf);
        return pf;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(VoterRegistrationPage::new);
    }
}
