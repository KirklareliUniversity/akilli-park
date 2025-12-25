
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class ParkUI extends JFrame implements ParkObserver {

    private enum SlotStatus { EMPTY, RESERVED, OCCUPIED }

    private final int PRICE_PER_HOUR = 30;

    private final Color BG = new Color(28, 30, 33);
    private final Color ROAD = new Color(55, 55, 55);
    private final Color ROAD_LINE = new Color(240, 200, 70);

    private final Color EMPTY = new Color(46, 213, 115);
    private final Color RESERVED = new Color(255, 200, 50);
    private final Color OCCUPIED = new Color(255, 71, 87);
    private final Color SELECTED = new Color(90, 120, 255);

    private final ParkDAO dao = new ParkDAO();
    private final List<SlotButton> allSlots = new ArrayList<>();
    private SlotButton selectedSlot = null;

    private JComboBox<String> süreBox;
    private final String plaka;

    public ParkUI(String plaka) {
        this.plaka = plaka;
        dao.addObserver(this);

        setTitle("39 PARK | Alan Yönetimi");
        setSize(1150, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(header(), BorderLayout.NORTH);
        add(center(), BorderLayout.CENTER);
        add(bottom(), BorderLayout.SOUTH);

        loadFromDB();
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(20, 30, 10, 30));

        JLabel title = new JLabel("39 PARK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel(" | Alan Yönetimi");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        sub.setForeground(Color.LIGHT_GRAY);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);

        JButton back = new JButton("← Geri");
        back.addActionListener(e -> {
            dispose();
            new CarLoginScreen().setVisible(true);
        });

        p.add(left, BorderLayout.WEST);
        p.add(back, BorderLayout.EAST);
        return p;
    }

    private JPanel center() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setBackground(BG);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 20, 10, 20);

        c.gridx = 0;
        main.add(slotColumn(1, 4), c);

        c.gridx = 1;
        main.add(roadPanel(), c);

        c.gridx = 2;
        main.add(slotColumn(5, 8), c);

        return main;
    }

    private JPanel slotColumn(int start, int end) {
        JPanel p = new JPanel(new GridLayout(4, 1, 20, 20));
        p.setOpaque(false);

        for (int i = start; i <= end; i++) {
            SlotButton b = new SlotButton("P-" + i);
            allSlots.add(b);
            b.addActionListener(e -> select(b));
            p.add(b);
        }
        return p;
    }

    private JPanel roadPanel() {
        JPanel road = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                g2.setColor(ROAD);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(ROAD_LINE);
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_BEVEL, 0, new float[]{20, 20}, 0));

                g2.drawLine(getWidth() / 2, 10, getWidth() / 2, getHeight() - 10);
            }
        };
        road.setPreferredSize(new Dimension(90, 520));
        return road;
    }

    private JPanel bottom() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(10, 10, 20, 10));

        süreBox = new JComboBox<>(new String[]{
                "1 Saat", "2 Saat", "4 Saat", "6 Saat",
                "8 Saat", "12 Saat", "Tüm Gün"
        });

        JButton reserve = new JButton("Rezerve Et");
        JButton occupy = new JButton("Yeri Ayır");

        reserve.setBackground(RESERVED);
        occupy.setBackground(OCCUPIED);

        reserve.addActionListener(e -> update(SlotStatus.RESERVED));
        occupy.addActionListener(e -> update(SlotStatus.OCCUPIED));

        p.add(new JLabel("Süre Seç:"));
        p.add(süreBox);
        p.add(reserve);
        p.add(occupy);

        return p;
    }

    private void select(SlotButton b) {
        if (b.status != SlotStatus.EMPTY) return;
        if (selectedSlot != null) selectedSlot.selected = false;
        selectedSlot = b;
        b.selected = true;
        repaint();
    }

    private void update(SlotStatus s) {
        if (selectedSlot == null) return;

        int hours = parseHours((String) süreBox.getSelectedItem());
        int total = hours * PRICE_PER_HOUR;

        JOptionPane.showMessageDialog(this,
                "Park Yeri: " + selectedSlot.code +
                        "\nSüre: " + hours + " Saat" +
                        "\nSaatlik Ücret: 30 TL" +
                        "\n\nTOPLAM: " + total + " TL",
                "Rezervasyon Bilgisi",
                JOptionPane.INFORMATION_MESSAGE);

        dao.updateSlot(selectedSlot.code, s.name(), plaka);
    }

    private int parseHours(String s) {
        if (s.equals("Tüm Gün")) return 24;
        return Integer.parseInt(s.split(" ")[0]);
    }

    private void loadFromDB() {
        for (ParkSlot s : dao.getAllSlots()) {
            for (SlotButton b : allSlots) {
                if (b.code.equalsIgnoreCase(s.getParkKodu())) {
                    b.status = SlotStatus.valueOf(s.getDurum());
                }
            }
        }
        repaint();
    }

    @Override
    public void onSlotStatusChanged(ParkSlot slot) {
        loadFromDB();
    }

    private class SlotButton extends JButton {
        String code;
        SlotStatus status = SlotStatus.EMPTY;
        boolean selected = false;

        SlotButton(String c) {
            code = c;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setPreferredSize(new Dimension(260, 85));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;

            Color color = selected ? SELECTED :
                    status == SlotStatus.OCCUPIED ? OCCUPIED :
                            status == SlotStatus.RESERVED ? RESERVED : EMPTY;

            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Float(
                    0, 0, getWidth(), getHeight(), 20, 20
            ));

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString(code, 20, 30);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString(status.name(), 20, 55);
        }
    }
}
