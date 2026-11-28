package spring.reservations.reservations;

import jakarta.persistence.*;

import java.util.Objects;

@Table(name = "rooms")
@Entity
public class RoomEntity {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id")
    private Long roomId;

    @Column(name = "title")
    private String title;

    @Column(name = "img")
    private String img;

    protected RoomEntity() {

    }

    public RoomEntity(Long id, Long roomId, String title, String img) {
        this.id = Objects.requireNonNull(id);
        this.roomId = Objects.requireNonNull(roomId);
        this.title = Objects.requireNonNull(title);
        this.img = Objects.requireNonNull(img);
    }

    public Long getId() {
        return id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getTitle() {
        return title;
    }

    public String getImg() {
        return img;
    }
}
