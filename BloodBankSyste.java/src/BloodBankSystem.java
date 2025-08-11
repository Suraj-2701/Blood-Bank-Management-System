import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;

class BackgroundPanel extends JPanel {
    private Image backgroundImage;
    
    public BackgroundPanel(String filePath) {
        backgroundImage = new ImageIcon(filePath).getImage();
        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }
}

public class BloodBankSystem extends JFrame {
    private JTextField nameField, contactField, cityField, searchField;
    private JComboBox<String> bloodGroupBox;
    private JTextArea displayArea;
    private JTabbedPane tabbedPane;

    String url = "jdbc:mysql://localhost:3306/bloodbank";
    String user = "root";  
    String password = "System";  

    public static void main(String[] args) {
        new BloodBankSystem();
    }

    public BloodBankSystem() {
        setTitle("Blood Bank Management System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel donorPanel = createDonorPanel();
        tabbedPane.addTab("Add Donor", donorPanel);

        JPanel viewPanel = createViewPanel();
        tabbedPane.addTab("View/Search Donors", viewPanel);

        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createDonorPanel() {
        BackgroundPanel panel = new BackgroundPanel("D:\\4kMICROPOJECTS\\Java\\vscode\\bloodbankimg.jpg");
        panel.setBorder(new TitledBorder("Donor Registration"));

        JLabel titleLabel = new JLabel("Blood Bank Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.white);
        titleLabel.setBounds(150, 10, 400, 30);
        
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(50, 70, 100, 25);
        nameLabel.setForeground(Color.WHITE);
        nameField = new JTextField();
        nameField.setBounds(150, 70, 200, 25);

        JLabel bloodLabel = new JLabel("Blood Group:");
        bloodLabel.setBounds(50, 110, 100, 25);
        bloodLabel.setForeground(Color.WHITE);
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        bloodGroupBox = new JComboBox<>(bloodGroups);
        bloodGroupBox.setBounds(150, 110, 200, 25);

        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setBounds(50, 150, 100, 25);
        contactLabel.setForeground(Color.WHITE);
        contactField = new JTextField();
        contactField.setBounds(150, 150, 200, 25);

        JLabel cityLabel = new JLabel("City:");
        cityLabel.setBounds(50, 190, 100, 25);
        cityLabel.setForeground(Color.WHITE);
        cityField = new JTextField();
        cityField.setBounds(150, 190, 200, 25);

        JButton addButton = new JButton("Add Donor");
        addButton.setBounds(150, 230, 140, 30);
        addButton.addActionListener(e -> addDonor());

        panel.add(titleLabel);
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(bloodLabel);
        panel.add(bloodGroupBox);
        panel.add(contactLabel);
        panel.add(contactField);
        panel.add(cityLabel);
        panel.add(cityField);
        panel.add(addButton);

        return panel;
    }

    private JPanel createViewPanel() {
        BackgroundPanel panel = new BackgroundPanel("D:\\4kMICROPOJECTS\\Java\\vscode\\bloodbankimg.jpg");
        panel.setBorder(new TitledBorder("Search/View Donors"));

        JLabel titleLabel = new JLabel("Blood Bank Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(150, 10, 400, 30);

        JLabel searchLabel = new JLabel("Search (Name/Blood Group):");
        searchLabel.setBounds(50, 50, 200, 25);
        searchLabel.setForeground(Color.WHITE);
        searchField = new JTextField();
        searchField.setBounds(250, 50, 200, 25);
        JButton searchButton = new JButton("Search");
        searchButton.setBounds(470, 50, 100, 25);
        searchButton.addActionListener(e -> searchDonors());

        JButton viewButton = new JButton("View All Donors");
        viewButton.setBounds(250, 90, 150, 30);
        viewButton.addActionListener(e -> viewDonors());

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBounds(50, 140, 600, 250);

        panel.add(titleLabel);
        panel.add(searchLabel);
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(viewButton);
        panel.add(scrollPane);

        return panel;
    }

    private void addDonor() {
        String name = nameField.getText();
        String bloodGroup = (String) bloodGroupBox.getSelectedItem();
        String contact = contactField.getText();
        String city = cityField.getText();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO donors (name, blood_group, contact, city) VALUES (?, ?, ?, ?)")) {
            stmt.setString(1, name);
            stmt.setString(2, bloodGroup);
            stmt.setString(3, contact);
            stmt.setString(4, city);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Donor Added Successfully");
            clearFields();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void searchDonors() {
        String searchQuery = searchField.getText().trim();
        if (searchQuery.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name or blood group to search.");
            return;
        }

        displayArea.setText("ID\tName\t\t\tBlood Group\tContact\tCity\n");
        displayArea.append("-------------------------------------------------------------------------------------------------------------------------------\n");

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM donors WHERE name LIKE ? OR blood_group = ?")) {
            stmt.setString(1, "%" + searchQuery + "%");
            stmt.setString(2, searchQuery);
            ResultSet rs = stmt.executeQuery();

            boolean found = false;
            while (rs.next()) {
                displayArea.append(rs.getInt("id") + "\t" + rs.getString("name") + "\t\t" + rs.getString("blood_group") + "\t" + rs.getString("contact") + "\t" + rs.getString("city") + "\n");
                found = true;
            }

            if (!found) {
                displayArea.append("No matching donors found.\n");
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void viewDonors() {
        displayArea.setText("ID\tName\t\t\tBlood Group\tContact\tCity\n");
        displayArea.append("-------------------------------------------------------------------------------------------------------------------------------\n");

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM donors")) {
            while (rs.next()) {
                displayArea.append(rs.getInt("id") + "\t" + rs.getString("name") + "\t\t" + rs.getString("blood_group") + "\t" + rs.getString("contact") + "\t" + rs.getString("city") + "\n");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        contactField.setText("");
        cityField.setText("");
        searchField.setText("");
}
}
