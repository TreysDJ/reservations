package spring.reservations.reservations;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.Null;

import java.util.Objects;

record Room(
        @Null
        Long id,

        @Nonnull
        Long roomId,

        @Nonnull String title,

        @Nonnull String img
) {
        public Room {
                Objects.requireNonNull(roomId, "roomId cannot be null");
                Objects.requireNonNull(title, "title cannot be null");
                Objects.requireNonNull(img, "img cannot be null");
        }
}