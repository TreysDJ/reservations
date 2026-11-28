package spring.reservations.reservations;

import jakarta.annotation.Nonnull;

import java.util.Objects;

public record RoomGetResponseDTO(
        @Nonnull Long roomId,

        @Nonnull String title,

        @Nonnull String img
) {
    public RoomGetResponseDTO {
        Objects.requireNonNull(roomId);
        Objects.requireNonNull(title);
        Objects.requireNonNull(img);
    }
}
