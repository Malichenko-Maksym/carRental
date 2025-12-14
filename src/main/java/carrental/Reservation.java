package carrental;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.*;

@Getter
public final class Reservation {
    private final UUID id;
    private final CarType carType;
    private final LocalDateTime start;
    private final LocalDateTime end; // exclusive

    public Reservation(CarType carType, LocalDateTime start, LocalDateTime end) {
        this.id = UUID.randomUUID();
        this.carType = Objects.requireNonNull(carType, "carType");
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("end must be after start");
        }
    }

    // Overlap for half-open intervals: [start, end)
    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return start.isBefore(otherEnd) && otherStart.isBefore(end);
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", carType=" + carType +
                ", start=" + start +
                ", end=" + end +
                '}';
    }
}
