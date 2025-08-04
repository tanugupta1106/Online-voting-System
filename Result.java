import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Result extends JFrame {

  private static final String DB_URL  =
      "jdbc:mysql://localhost:3306/voting_system"
        + "?useSSL=false&serverTimezone=UTC";
  private static final String DB_USER = "root";
  private static final String DB_PASS = "1234";

  public Result() {
    super("Voting Results");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setSize(600, 400);
    setLocationRelativeTo(null);

    String[] columnNames = {"Candidate / Party", "Total Votes"};
    DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);

    String query = "SELECT candidate, COUNT(*) AS total_votes "
                 + "FROM voting "
                 + "GROUP BY candidate "
                 + "ORDER BY total_votes DESC";

    try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
         PreparedStatement pst = conn.prepareStatement(query);
         ResultSet rs = pst.executeQuery()) {

      if (!rs.isBeforeFirst()) { // no data
        tableModel.addRow(new Object[]{"No votes yet", 0});
      } else {
        while (rs.next()) {
          String candidate = rs.getString("candidate");
          int votes = rs.getInt("total_votes");
          tableModel.addRow(new Object[]{candidate, votes});
        }
      }

    } catch (SQLException ex) {
      JOptionPane.showMessageDialog(this,
        "Database error fetching results:\n" + ex.getMessage(),
        "Error", JOptionPane.ERROR_MESSAGE);
      ex.printStackTrace();
      tableModel.addRow(new Object[]{"N/A", "Error"});
    }

    JTable table = new JTable(tableModel);
    JScrollPane scroll = new JScrollPane(table);

    JLabel lbl = new JLabel("Voting Results", JLabel.CENTER);
    lbl.setFont(new Font("Arial", Font.BOLD, 20));

    add(lbl, BorderLayout.NORTH);
    add(scroll, BorderLayout.CENTER);

    setVisible(true);
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(Result::new);
  }
}
