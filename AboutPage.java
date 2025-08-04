import javax.swing.*;
import java.awt.*;

public class AboutPage extends JFrame {

    public AboutPage() {
        setTitle("About Voting System");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // So only this window closes

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("About Voting System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JTextArea info = new JTextArea(
                "This Voting System project provides a secure and transparent platform " +
                "for online elections.\n\nFeatures:\n" +
                "✔ Secure Voter Registration\n" +
                "✔ Voter and Admin Login\n" +
                "✔ Real-time Voting Results\n" +
                "✔ Admin Management\n\n" +
                "Developed by: Tanishka \nContact: tanishka@example.com"
        );
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(info), BorderLayout.CENTER);

        add(panel);
        setVisible(true);
    }

    public static void main(String[] args) {
        new AboutPage();
    }
}

