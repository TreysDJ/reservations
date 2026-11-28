package spring.reservations.reservations;

import jakarta.annotation.Nonnull;

import java.time.LocalDate;
import java.util.Objects;

public record ReservationGetResponseDTO(
        @Nonnull Long id,

        @Nonnull Long roomId,

        @Nonnull LocalDate startDate,

        @Nonnull LocalDate endDate,

        @Nonnull ReservationStatus status
) {
    public ReservationGetResponseDTO {
        Objects.requireNonNull(id);
        Objects.requireNonNull(roomId);
        Objects.requireNonNull(startDate);
        Objects.requireNonNull(endDate);
        Objects.requireNonNull(startDate);
    }
}
