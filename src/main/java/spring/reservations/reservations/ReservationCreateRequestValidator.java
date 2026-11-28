package spring.reservations.reservations;

import jakarta.annotation.Nonnull;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ReservationCreateRequestValidator {
    public void validate(@Nonnull ReservationCreateRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }
        if (requestDTO.roomId() == null) {
            throw new IllegalArgumentException("RoomEntity ID cannot be null");
        }

        if (requestDTO.startDate() == null || requestDTO.endDate() == null) {
            throw new IllegalArgumentException("Dates cannot be null");
        }

        if (!requestDTO.startDate().isBefore(requestDTO.endDate())) {
            throw new IllegalArgumentException("Start date must be earlier than end date");
        }

        LocalDate today = LocalDate.now(HotelConstants.HOTEL_ZONE);
        LocalDate startLocal = requestDTO.startDate();
        if (startLocal.isBefore(today)) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }
    }
}
