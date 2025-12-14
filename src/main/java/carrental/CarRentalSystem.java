package carrental;

import java.time.LocalDateTime;
import java.util.*;

public class CarRentalSystem {
    private final Map<CarType, Integer> capacityByType;
    private final Map<CarType, List<Reservation>> reservationsByType;

    public CarRentalSystem(Map<CarType, Integer> capacityByType) {
        Objects.requireNonNull(capacityByType, "capacityByType");

        EnumMap<CarType, Integer> caps = new EnumMap<>(CarType.class);
        for (CarType type : CarType.values()) {
            Integer cap = capacityByType.get(type);
            if (cap == null) cap = 0;
            if (cap < 0) throw new IllegalArgumentException("capacity cannot be negative for " + type);
            caps.put(type, cap);
        }

        this.capacityByType = Collections.unmodifiableMap(caps);

        EnumMap<CarType, List<Reservation>> res = new EnumMap<>(CarType.class);
        for (CarType type : CarType.values()) {
            res.put(type, new ArrayList<>());
        }
        this.reservationsByType = res;
    }

    public Reservation reserve(CarType type, LocalDateTime start, int numberOfDays) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(start, "start");
        if (numberOfDays <= 0) {
            throw new IllegalArgumentException("numberOfDays must be > 0");
        }

        LocalDateTime end = start.plusDays(numberOfDays);

        int capacity = capacityByType.get(type);
        if (capacity == 0) {
            throw new NoCarsAvailableException("No cars of type " + type + " exist in the fleet");
        }

        List<Reservation> list = reservationsByType.get(type);
        int overlapping = 0;
        for (Reservation r : list) {
            if (r.overlaps(start, end)) overlapping++;
        }

        if (overlapping >= capacity) {
            throw new NoCarsAvailableException("No " + type + " available for " + start + " to " + end);
        }

        Reservation created = new Reservation(type, start, end);
        list.add(created);
        return created;
    }

    public boolean isAvailable(CarType type, LocalDateTime start, int numberOfDays) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(start, "start");
        if (numberOfDays <= 0) return false;

        LocalDateTime end = start.plusDays(numberOfDays);
        int capacity = capacityByType.get(type);
        if (capacity == 0) return false;

        int overlapping = 0;
        for (Reservation r : reservationsByType.get(type)) {
            if (r.overlaps(start, end)) overlapping++;
        }
        return overlapping < capacity;
    }

    public List<Reservation> getReservations(CarType type) {
        Objects.requireNonNull(type, "type");
        return Collections.unmodifiableList(reservationsByType.get(type));
    }

    public Map<CarType, Integer> getCapacityByType() {
        return capacityByType;
    }
}
