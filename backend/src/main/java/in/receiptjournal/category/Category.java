package in.receiptjournal.category;

import in.receiptjournal.user.AppUser;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;
    @Column(nullable = false, length = 80) private String name;
    @Column(nullable = false, length = 10) private String type;
    @Column(nullable = false, length = 7) private String color;
    @Column(nullable = false) private boolean archived;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected Category() {}
    public Category(AppUser user, String name, String type, String color) {
        this.id = UUID.randomUUID(); this.user = user; this.name = name; this.type = type;
        this.color = color; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public AppUser getUser() { return user; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getColor() { return color; }
    public boolean isArchived() { return archived; }
    public void update(String name, String type, String color) { this.name = name; this.type = type; this.color = color; }
    public void archive() { this.archived = true; }
}
