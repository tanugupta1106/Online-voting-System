import javax.swing.*;
import java.awt.*;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VotingSystemUI {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Voting System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout());

        //--------------------------------------------
        // Top Navigation Bar
        //--------------------------------------------
        JPanel navBar = new JPanel();
        navBar.setLayout(new FlowLayout(FlowLayout.LEFT));
        String[] navItems = {
                "Home",
                "New Voter Registration",
                "Voter Signin",
                "Result",
                "About"
        };

        //--------------------------------------------
        // Main panel with CardLayout and background
        //--------------------------------------------
        BackgroundPanel mainPanel = new BackgroundPanel("istockphoto-2166506436-612x612.jpg");
        mainPanel.setLayout(new CardLayout());

        //--------------------------------------------
        // HOME PANEL
        //--------------------------------------------
        JPanel homePanel = new JPanel();
        homePanel.setOpaque(false); // Make transparent to see background
        homePanel.setLayout(new BoxLayout(homePanel, BoxLayout.Y_AXIS));
        homePanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel titleLabel = new JLabel("🏠 Welcome to the Online Voting System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // If you want BOLD text, JTextArea does not support it well — better use JEditorPane
        JEditorPane welcomeText = new JEditorPane();
        welcomeText.setContentType("text/html");
        welcomeText.setText(
                "<html>" +
                        "<body style='font-family: Arial; Font.Bold; font-size: 18px;'>" +
                        "This platform allows registered voters to cast their votes securely and conveniently.<br><br>" +
                        "<b>Key Features:</b><br>" +
                        "✔ Voter Registration<br>" +
                        "✔ Secure Voting Process<br>" +
                        "✔ Live Voting Results<br>" +
                        "✔ Admin Dashboard for Management<br><br>" +
                        "Use the navigation bar above to get started." +
                        "</body></html>"
        );
        welcomeText.setEditable(false);
        welcomeText.setOpaque(false);
        welcomeText.setAlignmentX(Component.CENTER_ALIGNMENT);

        homePanel.add(titleLabel);
        homePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        homePanel.add(welcomeText);

        //--------------------------------------------
        // Add only Home to mainPanel
        //--------------------------------------------
        mainPanel.add(homePanel, "Home");

        //--------------------------------------------
        // Nav buttons
        //--------------------------------------------
        for (String item : navItems) {
            JButton navButton = new JButton(item);
            navBar.add(navButton);

            navButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    CardLayout cl = (CardLayout) (mainPanel.getLayout());
                    if (item.equals("Home")) {
                        cl.show(mainPanel, "Home");
                    } else if (item.equals("New Voter Registration")) {
                        SwingUtilities.invokeLater(() -> new VoterRegistrationPage());
                    } else if (item.equals("Voter Signin")) {
                        SwingUtilities.invokeLater(() -> new SigninPage());
                    } else if (item.equals("Result")) {
                        SwingUtilities.invokeLater(() -> new Result());
                    } else if (item.equals("About")) {
                        SwingUtilities.invokeLater(() -> new AboutPage());
                    } else {
                        JOptionPane.showMessageDialog(frame, item + " page not implemented yet.");
                    }
                }
            });
        }

        //--------------------------------------------
        // Add nav bar, main panel, and footer
        //--------------------------------------------
        frame.add(navBar, BorderLayout.NORTH);
        frame.add(mainPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel("Welcome to Voting System", SwingConstants.CENTER);
        frame.add(footer, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}

//--------------------------------------------
// ✅ BackgroundPanel with 50% opacity
//--------------------------------------------

// ✅ This must be OUTSIDE the VotingSystemUI class:
class BackgroundPanel extends JPanel {
    private Image backgroundImage;

    public BackgroundPanel(String fileName) {
        backgroundImage = new ImageIcon(fileName).getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
        g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        g2d.dispose();
    }
}