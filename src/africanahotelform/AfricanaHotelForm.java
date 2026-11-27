/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package africanahotelform;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
public class AfricanaHotelForm  extends JFrame{

   private static final String DB_URL =
            "jdbc:mysql://localhost:3306/africana_hotel?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "flozy@2006";

    private final JTextField nameField = new JTextField(20);
    private final JTextField dobField = new JTextField(20);
    private final JComboBox<String> cityCombo = new JComboBox<>(new String[] {
            "Nairobi", "Mombasa", "Kisumu", "Nakuru", "Eldoret",
            "Thika", "Nyeri", "Meru", "Kakamega", "Kisii",
            "Kitale", "Machakos", "Malindi", "Garissa", "Lamu",
            "Naivasha", "Kericho", "Bungoma", "Embu", "Nanyuki",
            "Migori", "Homa Bay", "Kilifi", "Voi", "Isiolo",
            "Busia", "Wajir", "Mandera", "Marsabit", "Lodwar"
    });

    private final List<Client> clients = new ArrayList<>();
    private int currentIndex = -1;

    public AfricanaHotelForm() {
        setTitle("Africana Hotel - Client Records");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 330);
        setLocationRelativeTo(null);
        setResizable(false);
        buildForm();
        loadRecords();
    }

    private void buildForm() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel heading = new JLabel("Africana Hotel", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        main.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(9, 6, 9, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addField(fields, c, 0, "Client Name:", nameField);
        addField(fields, c, 1, "D.O.B (yyyy-MM-dd):", dobField);
        addField(fields, c, 2, "City:", cityCombo);
        main.add(fields, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save");
        JButton nextButton = new JButton("Next");
        JButton previousButton = new JButton("Previous");
        JButton exitButton = new JButton("Exit");

        saveButton.addActionListener(e -> saveRecord());
        nextButton.addActionListener(e -> moveNext());
        previousButton.addActionListener(e -> movePrevious());
        exitButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttons.add(saveButton);
        buttons.add(nextButton);
        buttons.add(previousButton);
        buttons.add(exitButton);
        main.add(buttons, BorderLayout.SOUTH);

        setContentPane(main);

        // Ctrl+N starts a blank record without adding another visible button.
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("control N"), "newRecord");
        getRootPane().getActionMap().put("newRecord", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                startNewRecord();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints c,
                          int row, String label, JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void loadRecords() {
        int oldId = currentIndex >= 0 && currentIndex < clients.size()
                ? clients.get(currentIndex).id : -1;

        clients.clear();
        String sql = "SELECT id, client_name, dob, city FROM clients ORDER BY id";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clients.add(new Client(
                        rs.getInt("id"),
                        rs.getString("client_name"),
                        rs.getDate("dob").toLocalDate(),
                        rs.getString("city")
                ));
            }

            if (clients.isEmpty()) {
                currentIndex = -1;
                clearForm();
                return;
            }

            currentIndex = 0;
            if (oldId != -1) {
                for (int i = 0; i < clients.size(); i++) {
                    if (clients.get(i).id == oldId) {
                        currentIndex = i;
                        break;
                    }
                }
            }
            showCurrentRecord();

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void showCurrentRecord() {
        if (clients.isEmpty() || currentIndex < 0) {
            clearForm();
            return;
        }

        Client client = clients.get(currentIndex);
        nameField.setText(client.name);
        dobField.setText(client.dob.toString());
        cityCombo.setSelectedItem(client.city);
        setTitle("Africana Hotel - Client " + (currentIndex + 1)
                + " of " + clients.size());
    }

    private void clearForm() {
        nameField.setText("");
        dobField.setText("");
        cityCombo.setSelectedIndex(0);
        setTitle("Africana Hotel - New Client");
    }

    private void moveNext() {
        if (clients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no records yet.");
            return;
        }
        currentIndex = (currentIndex + 1) % clients.size();
        showCurrentRecord();
    }

    private void movePrevious() {
        if (clients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no records yet.");
            return;
        }
        currentIndex = (currentIndex - 1 + clients.size()) % clients.size();
        showCurrentRecord();
    }

    private void startNewRecord() {
        currentIndex = -1;
        clearForm();
        nameField.requestFocusInWindow();
    }

    private void saveRecord() {
        String name = nameField.getText().trim();
        String dobText = dobField.getText().trim();
        String city = (String) cityCombo.getSelectedItem();

        if (name.isEmpty() || dobText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter the client's name and date of birth.");
            return;
        }

        LocalDate dob;
        try {
            dob = LocalDate.parse(dobText); // Expected format: yyyy-MM-dd
            if (dob.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Date of birth cannot be in the future.");
                return;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter the date as yyyy-MM-dd, for example 2001-05-23.");
            return;
        }

        boolean isNew = currentIndex == -1;
        String sql = isNew
                ? "INSERT INTO clients (client_name, dob, city) VALUES (?, ?, ?)"
                : "UPDATE clients SET client_name = ?, dob = ?, city = ? WHERE id = ?";

        try (Connection con = connect();
             PreparedStatement ps = isNew
                     ? con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
                     : con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setDate(2, Date.valueOf(dob));
            ps.setString(3, city);

            if (!isNew) {
                ps.setInt(4, clients.get(currentIndex).id);
            }

            ps.executeUpdate();

            if (isNew) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int newId = keys.getInt(1);
                        loadRecords();
                        for (int i = 0; i < clients.size(); i++) {
                            if (clients.get(i).id == newId) {
                                currentIndex = i;
                                break;
                            }
                        }
                        showCurrentRecord();
                    } else {
                        loadRecords();
                    }
                }
            } else {
                loadRecords();
            }

            JOptionPane.showMessageDialog(this,
                    isNew ? "New client saved successfully."
                          : "Client record updated successfully.");

        } catch (SQLException ex) {
            showDatabaseError(ex);
        }
    }

    private void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not connect to or use the database.\n"
                + ex.getMessage()
                + "\n\nCheck the MySQL service, database name, username, password "
                + "and MySQL Connector/J.",
                "Database error", JOptionPane.ERROR_MESSAGE);
    }

    private static class Client {
        int id;
        String name;
        LocalDate dob;
        String city;

        Client(int id, String name, LocalDate dob, String city) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.city = city;
        }
    }


    public static void main(String[] args) {
              SwingUtilities.invokeLater(() -> new AfricanaHotelForm().setVisible(true));
    }
    
}
