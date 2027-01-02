package portaladm_backend_api.dateBase.Model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Registro de um backup do cliente (local e/ou na nuvem). */
@Entity
@Table(name = "backups", indexes = {
        @Index(name = "idx_backups_customer", columnList = "customer_id"),
        @Index(name = "idx_backups_performed_at", columnList = "performed_at")
})
public class Backup {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** O cliente não muda depois do registro. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_backups_customer"))
    private Customer customer;

    /** Quando o backup foi feito. */
    @Column(name = "performed_at", nullable = false)
    private Instant performedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BackupKind kind;

    @Column(name = "size_mb", nullable = false)
    private double sizeMb;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BackupStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Exigido pelo JPA. */
    protected Backup() {
    }

    public Backup(Customer customer, Instant performedAt, BackupKind kind, double sizeMb, BackupStatus status) {
        this.customer = customer;
        this.performedAt = performedAt;
        this.kind = kind;
        this.sizeMb = sizeMb;
        this.status = status;
    }

    public void update(Instant performedAt, BackupKind kind, double sizeMb, BackupStatus status) {
        this.performedAt = performedAt;
        this.kind = kind;
        this.sizeMb = sizeMb;
        this.status = status;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Instant getPerformedAt() {
        return performedAt;
    }

    public BackupKind getKind() {
        return kind;
    }

    public double getSizeMb() {
        return sizeMb;
    }

    public BackupStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
