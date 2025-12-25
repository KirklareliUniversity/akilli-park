public class ParkSlot {
    private final String parkKodu;
    private final String durum;
    private final String plaka;

    public ParkSlot(String parkKodu, String durum, String plaka) {
        this.parkKodu = parkKodu;
        this.durum = durum;
        this.plaka = plaka;
    }

    public String getParkKodu() { return parkKodu; }
    public String getDurum() { return durum; }
    public String getPlaka() { return plaka; }
}
