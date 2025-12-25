import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class CarLoginScreen extends JFrame {

    private static final Color BG_COLOR = new Color(18, 30, 49);
    private static final Color FIELD_BG_COLOR = new Color(40, 53, 75);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color PLACEHOLDER_COLOR = Color.LIGHT_GRAY;
    private static final Color BLUE_BUTTON_COLOR = new Color(0, 123, 255);

    private JTextField userField;
    private JPasswordField passField;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CarLoginScreen().setVisible(true));
    }

    public CarLoginScreen() {
        setTitle("39 PARK | Giriş Yap");
        setSize(500, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 40, 10, 40);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        ImageIcon logoIcon = new ImageIcon("src/img/39PARKLOGO.png");
        Image scaled = logoIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaled));
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 0;
        gbc.insets.bottom = 15;
        mainPanel.add(logoLabel, gbc);


        JLabel titleLabel = new JLabel("39 PARK GİRİŞ");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 1;
        gbc.insets.bottom = 30;
        mainPanel.add(titleLabel, gbc);


        userField = new JTextField("Plaka Gir");
        styleTextField(userField, "Plaka Gir");
        gbc.gridy = 2;
        mainPanel.add(userField, gbc);


        passField = new JPasswordField();
        stylePasswordField(passField, "Şifre Gir");
        gbc.gridy = 3;
        mainPanel.add(passField, gbc);


        JButton loginButton = new JButton("Giriş Yap");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginButton.setBackground(BLUE_BUTTON_COLOR);
        loginButton.setForeground(TEXT_COLOR);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(100, 50));

        gbc.gridy = 4;
        gbc.insets.top = 20;
        mainPanel.add(loginButton, gbc);

        loginButton.addActionListener(e -> login());

        add(mainPanel);
    }


    private void login() {
        String plaka = userField.getText().trim();
        String sifre = new String(passField.getPassword()).trim();

        if (plaka.isEmpty() || sifre.isEmpty() || plaka.equalsIgnoreCase("Plaka Gir")) {
            JOptionPane.showMessageDialog(this, "Bilgileri doldur");
            return;
        }

        // ADMIN
        if (plaka.equalsIgnoreCase("admin") && sifre.equals("12345")) {
            JOptionPane.showMessageDialog(this, "Admin girişi başarılı");
            dispose();
            new AdminFrame().setVisible(true);
            return;
        }

        // NORMAL USER
        if (kontrol(plaka.toUpperCase(), sifre)) {
            dispose();
            new ParkUI(plaka.toUpperCase()).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Hatalı giriş");
        }
    }

    // DB
    private boolean kontrol(String p, String s) {
        try (Connection c = DriverManager.getConnection(
                "jdbc:sqlserver://localhost:1433;databaseName=AkilliOtoparkDB;encrypt=false;trustServerCertificate=true;",
                "nurProje",
                "5959")) {

            PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM dbo.Araclar WHERE plaka=? AND sifre=?");
            ps.setString(1, p);
            ps.setString(2, s);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    private void styleTextField(JTextField field, String placeholder) {
        field.setBackground(FIELD_BG_COLOR);
        field.setForeground(PLACEHOLDER_COLOR);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_COLOR);
                }
            }

            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(PLACEHOLDER_COLOR);
                }
            }
        });
    }

    private void stylePasswordField(JPasswordField field, String placeholder) {
        field.setText(placeholder);
        field.setEchoChar((char) 0);
        field.setBackground(FIELD_BG_COLOR);
        field.setForeground(PLACEHOLDER_COLOR);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (String.valueOf(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('•');
                    field.setForeground(TEXT_COLOR);
                }
            }

            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setText(placeholder);
                    field.setEchoChar((char) 0);
                    field.setForeground(PLACEHOLDER_COLOR);
                }
            }
        });
    }
}
