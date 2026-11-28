package spring.reservations.reservations;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import spring.reservations.reservations.availability.ReservationAvaillabilityService;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Service
public class ReservationService {
    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int DEFAULT_PAGE_NUMBER = 0;
    private static final long TIME_FOR_PAYMENT = 15;

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final ReservationAvaillabilityService availlabilityService;
    private final ReservationMapper mapper;
    private final TransactionTemplate tx;
    private final TransactionTemplate txRead;

    public ReservationService(@Nonnull ReservationRepository reservationRepository, @Nonnull RoomRepository roomRepository, @Nonnull ReservationMapper mapper, @Nonnull ReservationAvaillabilityService availlabilityService, @Nonnull PlatformTransactionManager txManager, @Nonnull ReservationCreateRequestValidator reservationCreateRequestValidator) {
        this.reservationRepository = Objects.requireNonNull(reservationRepository);
        this.roomRepository = Objects.requireNonNull(roomRepository);
        this.availlabilityService = Objects.requireNonNull(availlabilityService);
        this.mapper = Objects.requireNonNull(mapper);
        this.tx = new TransactionTemplate(txManager);
        this.txRead = new TransactionTemplate(txManager);
        this.txRead.setReadOnly(true);
    }

    public Reservation getReservationById(@Nonnull Long id) {
        ReservationEntity reservationEntity = txRead.execute(status -> reservationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Not found reservation by id = " + id)));
        return mapper.toDomain(reservationEntity);
    }

    public List<Reservation> findAllByFilter(@Nonnull ReservationsFindFilter filter) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : DEFAULT_PAGE_SIZE;
        int pageNumber = filter.pageNumber() != null ? filter.pageNumber() : DEFAULT_PAGE_NUMBER;

        Pageable pageable = Pageable.ofSize(pageSize).withPage(pageNumber);

        return txRead.execute(status -> {
            List<ReservationEntity> allEntities = reservationRepository.findAllByFilter(filter.roomId(), filter.userId(), pageable);

            return allEntities.stream().map(mapper::toDomain).toList();
        });
    }

    public List<Room> getAllRooms() {
        return txRead.execute(status -> {
            List<Room> allRoomEntities = roomRepository.findAllRooms();
            return allRoomEntities.stream().toList();
        });
    }

    public List<Reservation> getMyReservations(@Nonnull Long id) {
        return txRead.execute(status -> {
            List<Reservation> allReservations = reservationRepository.findMyReservations(id, ReservationStatus.CANCELLED);
            return allReservations.stream().toList();
        });
    }

    public Reservation createReservation(
            @Nonnull Long userId,
            @Nonnull Long roomId,
            @Nonnull LocalDate startDate,
            @Nonnull LocalDate endDate
    ) {
        ZonedDateTime startDateZd = startDate.atTime(HotelConstants.CHECK_IN_TIME).atZone(HotelConstants.HOTEL_ZONE);

        ZonedDateTime endDateZd = endDate.atTime(HotelConstants.CHECK_OUT_TIME).atZone(HotelConstants.HOTEL_ZONE);

        Reservation reservationToCreate = new Reservation(null, userId, roomId, startDateZd, endDateZd, null);


        if (reservationToCreate.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }

        if (!reservationToCreate.endDate().isAfter(reservationToCreate.startDate())) {
            throw new IllegalArgumentException("Start date must be earlier then end date");
        }

        return tx.execute(status -> {
            RoomEntity roomEntity = roomRepository.findRoomByIdWithLock(reservationToCreate.roomId());

            if (roomEntity == null) {
                throw new EntityNotFoundException("Not found roomEntity by id=" + reservationToCreate.roomId());
            }

            boolean isConflict = availlabilityService.isReservationConflict(reservationToCreate.roomId(), reservationToCreate.startDate(), reservationToCreate.endDate());

            if (isConflict) {
                throw new IllegalArgumentException("Cannot create reservation: RoomEntity ID or Date is incorrect");
            }

            ReservationEntity entityToSave = mapper.toEntity(reservationToCreate);
            entityToSave.setStatus(ReservationStatus.PENDING);
            entityToSave.setRoomId(reservationToCreate.roomId());
            entityToSave.setTimeForPayment(Instant.now().plus(TIME_FOR_PAYMENT, ChronoUnit.MINUTES));
            ReservationEntity savedEntity = reservationRepository.save(entityToSave);
            return mapper.toDomain(savedEntity);
        });
    }

    public void cancelReservation(@Nonnull Long id) {
        tx.executeWithoutResult(status -> {
            ReservationEntity reservationEntity = reservationRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Reservation with id=" + id + " not found"));

            if (reservationEntity.getStatus().equals(ReservationStatus.APPROVED)) {
                throw new IllegalArgumentException("Cannot cancel reservation: status=APPROVED");
            }

            if (reservationEntity.getStatus().equals(ReservationStatus.CANCELLED)) {
                return;
            }

            reservationEntity.setStatus(ReservationStatus.CANCELLED);
            reservationRepository.save(reservationEntity);
            log.info("Successfully cancelled reservation: id={}", id);
        });
    }

    public Reservation approveReservation(@Nonnull Long id) {
        try {
            return tx.execute(status -> {
                ReservationEntity reservationEntity = reservationRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Reservation with id=" + id + " not found"));

                if (reservationEntity.getStatus() == ReservationStatus.APPROVED) {
                    return mapper.toDomain(reservationEntity);
                }

                if (reservationEntity.getStatus() == ReservationStatus.CANCELLED) {
                    throw new IllegalStateException("Cannot approve reservation: status=CANCELLED");
                }
                reservationEntity.setStatus(ReservationStatus.APPROVED);
                ReservationEntity savedEntity = reservationRepository.save(reservationEntity);
                return mapper.toDomain(savedEntity);
            });
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new IllegalStateException("Reservation was already modified, id=" + id, e);
        }
    }

    public void cancelExpiredReservations() {
        List<Long> expiredReservations = reservationRepository.findExpiredReservations(Instant.now(), ReservationStatus.PENDING);

        for (Long reservationId : expiredReservations) {
            try {
                cancelReservation(reservationId);
            } catch (ObjectOptimisticLockingFailureException e) {
                log.info("Failed to cancel modified reservation id=" + reservationId, e);
            } catch (Exception e) {
                log.error("Failde to cancel expired reservation id=" + reservationId, e);
            }
        }
    }
}
