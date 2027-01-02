package portaladm_backend_api.dateBase.Model;

import java.time.Instant;
import java.time.LocalDate;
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
import jakarta.persistence.UniqueConstraint;

/** Licença de uso do Nascomercio emitida para um cliente. */
@Entity
@Table(name = "licenses",
        uniqueConstraints = @UniqueConstraint(name = "uk_licenses_key", columnNames = "license_key"),
        indexes = @Index(name = "idx_licenses_customer", columnList = "customer_id"))
public class License {

    /** A partir de quantos dias antes do fim a licença passa a "a vencer". */
    public static final int EXPIRING_DAYS = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Gerada pela API e nunca muda. ("key" é palavra reservada em alguns bancos, por isso o nome da coluna.) */
    @Column(name = "license_key", nullable = false, updatable = false, length = 30)
    private String licenseKey;

    /** O cliente não muda depois da emissão. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_licenses_customer"))
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LicensePlan plan;

    @Column(name = "terminal_limit", nullable = false)
    private int terminalLimit;

    @Column(name = "expires_at", nullable = false)
    private LocalDate expiresAt;

    /** Bloqueio manual, independente da validade. */
    @Column(nullable = false)
    private boolean blocked;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Exigido pelo JPA. */
    protected License() {
    }

    public License(String licenseKey, Customer customer, LicensePlan plan, int terminalLimit, LocalDate expiresAt) {
        this.licenseKey = licenseKey;
        this.customer = customer;
        this.plan = plan;
        this.terminalLimit = terminalLimit;
        this.expiresAt = expiresAt;
    }

    public void update(LicensePlan plan, int terminalLimit, LocalDate expiresAt) {
        this.plan = plan;
        this.terminalLimit = terminalLimit;
        this.expiresAt = expiresAt;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    /**
     * Renova somando {@code months} meses à validade. Se a licença já venceu, conta a partir de {@code today}
     * (senão o cliente ficaria "renovado" mas ainda vencido).
     */
    public void renew(int months, LocalDate today) {
        LocalDate base = expiresAt.isBefore(today) ? today : expiresAt;
        this.expiresAt = base.plusMonths(months);
    }

    /** Bloqueada vence tudo; depois, vencida (antes de hoje); depois, a vencer (até 30 dias); senão, ativa. */
    public LicenseStatus statusOn(LocalDate today) {
        if (blocked) {
            return LicenseStatus.BLOCKED;
        }
        if (expiresAt.isBefore(today)) {
            return LicenseStatus.EXPIRED;
        }
        if (!expiresAt.isAfter(today.plusDays(EXPIRING_DAYS))) {
            return LicenseStatus.EXPIRING;
        }
        return LicenseStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getLicenseKey() {
        return licenseKey;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LicensePlan getPlan() {
        return plan;
    }

    public int getTerminalLimit() {
        return terminalLimit;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
