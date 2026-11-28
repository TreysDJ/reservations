package spring.reservations.reservations;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Null;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Objects;

public record ReservationCreateResponseDTO(
        @Null
        Long id,

        @Nonnull
        Long userId,

        @Nonnull
        Long roomId,

        @Nonnull
        LocalDate startDate,

        @Nonnull
        LocalDate endDate,

        ReservationStatus status
) {
        public ReservationCreateResponseDTO {
                Objects.requireNonNull(userId);
                Objects.requireNonNull(roomId);
                Objects.requireNonNull(startDate);
                Objects.requireNonNull(endDate);
        }
}
