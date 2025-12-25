public interface ParkSubject {
    void addObserver(ParkObserver o);
    void removeObserver(ParkObserver o);
    void notifyObservers(ParkSlot slot);
}
