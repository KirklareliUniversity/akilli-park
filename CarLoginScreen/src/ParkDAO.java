import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkDAO implements ParkSubject {

    private final List<ParkObserver> observers = new ArrayList<>();

    // =======================
    // DB BAĞLANTI (TEK VE NET)
    // =======================
    public Connection baglan() throws SQLException {
        String url = "jdbc:sqlserver://localhost:1433;"
                + "databaseName=AkilliOtoparkDB;"
                + "encrypt=false;"
                + "trustServerCertificate=true;";

        return DriverManager.getConnection(url, "nurProje", "5959");
    }

    // =======================
    // OBSERVER
    // =======================
    @Override
    public void addObserver(ParkObserver observer) {
        if (!observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(ParkObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(ParkSlot slot) {
        for (ParkObserver o : observers) {
            o.onSlotStatusChanged(slot);
        }
    }

    // =======================
    // PARK ALANLARI
    // =======================
    public List<ParkSlot> getAllSlots() {
        List<ParkSlot> list = new ArrayList<>();
        String sql = "SELECT parkKodu, durum, plaka FROM dbo.ParkAlanlari";

        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new ParkSlot(
                        rs.getString("parkKodu"),
                        rs.getString("durum"),
                        rs.getString("plaka")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateSlot(String parkKodu, String durum, String plaka) {
        String sql = """
                UPDATE dbo.ParkAlanlari
                SET durum = ?, plaka = ?
                WHERE parkKodu = ?
                """;

        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, durum);
            ps.setString(2, plaka);
            ps.setString(3, parkKodu);

            if (ps.executeUpdate() > 0) {
                notifyObservers(new ParkSlot(parkKodu, durum, plaka));
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // =======================
    // ADMIN - USER EKLE
    // =======================
    public boolean addUser(String plaka, String sifre) {
        String sql = "INSERT INTO Araclar (plaka, sifre) VALUES (?, ?)";

        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, plaka);
            ps.setString(2, sifre);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =======================
    // ADMIN - USER SİL
    // =======================
    public boolean deleteUser(String plaka) {
        String sql = "DELETE FROM Araclar WHERE plaka = ?";

        try (Connection c = baglan();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, plaka);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
