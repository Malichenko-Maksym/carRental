package carrentalTest;

import carrental.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TestCarRentalSystem {

    private CarRentalSystem systemWithCaps(int sedans, int suvs, int vans) {
        Map<CarType, Integer> caps = new EnumMap<>(CarType.class);
        caps.put(CarType.SEDAN, sedans);
        caps.put(CarType.SUV, suvs);
        caps.put(CarType.VAN, vans);
        return new CarRentalSystem(caps);
    }

    @Test
    void reservesCarOfGivenTypeAtDesiredDateTimeForGivenNumberOfDays() {
        CarRentalSystem system = systemWithCaps(2, 1, 1);

        LocalDateTime start = LocalDateTime.of(2026, 1, 10, 9, 30);
        Reservation r = system.reserve(CarType.SEDAN, start, 3);

        assertNotNull(r.getId());
        assertEquals(CarType.SEDAN, r.getCarType());
        assertEquals(start, r.getStart());
        assertEquals(start.plusDays(3), r.getEnd());
        assertEquals(1, system.getReservations(CarType.SEDAN).size());
    }

    @Test
    void limitedNumberOfCarsPerTypeIsEnforcedForOverlappingReservations() {
        CarRentalSystem system = systemWithCaps(1, 0, 0);

        LocalDateTime t0 = LocalDateTime.of(2026, 2, 1, 10, 0);
        system.reserve(CarType.SEDAN, t0, 2);

        LocalDateTime overlappingStart = t0.plusHours(1);
        assertThrows(NoCarsAvailableException.class,
                () -> system.reserve(CarType.SEDAN, overlappingStart, 1));
    }

    @Test
    void allowsReservationsWhenTheyDoNotOverlapEvenIfCapacityIsOne() {
        CarRentalSystem system = systemWithCaps(1, 0, 0);

        LocalDateTime t0 = LocalDateTime.of(2026, 3, 1, 10, 0);
        system.reserve(CarType.SEDAN, t0, 2);

        LocalDateTime nonOverlappingStart = t0.plusDays(2); // end is exclusive, so this is OK
        Reservation r2 = system.reserve(CarType.SEDAN, nonOverlappingStart, 1);

        assertEquals(2, system.getReservations(CarType.SEDAN).size());
        assertEquals(nonOverlappingStart, r2.getStart());
    }

    @Test
    void supportsAllThreeCarTypesWithSeparateCapacities() {
        CarRentalSystem system = systemWithCaps(1, 1, 1);

        LocalDateTime start = LocalDateTime.of(2026, 4, 5, 12, 0);

        assertDoesNotThrow(() -> system.reserve(CarType.SEDAN, start, 1));
        assertDoesNotThrow(() -> system.reserve(CarType.SUV, start, 1));
        assertDoesNotThrow(() -> system.reserve(CarType.VAN, start, 1));
    }

    @Test
    void isAvailableReflectsCapacityAndOverlaps() {
        CarRentalSystem system = systemWithCaps(2, 0, 0);

        LocalDateTime start = LocalDateTime.of(2026, 5, 1, 8, 0);
        assertTrue(system.isAvailable(CarType.SEDAN, start, 1));

        system.reserve(CarType.SEDAN, start, 2);
        assertTrue(system.isAvailable(CarType.SEDAN, start.plusHours(1), 1));

        system.reserve(CarType.SEDAN, start.plusHours(2), 1);
        assertFalse(system.isAvailable(CarType.SEDAN, start.plusHours(3), 1));
    }

    @Test
    void rejectsInvalidNumberOfDays() {
        CarRentalSystem system = systemWithCaps(1, 1, 1);
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);

        assertThrows(IllegalArgumentException.class, () -> system.reserve(CarType.SEDAN, start, 0));
        assertThrows(IllegalArgumentException.class, () -> system.reserve(CarType.SEDAN, start, -2));
        assertFalse(system.isAvailable(CarType.SEDAN, start, 0));
    }
}
