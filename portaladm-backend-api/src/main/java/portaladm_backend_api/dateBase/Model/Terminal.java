package portaladm_backend_api.dateBase.Model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/** Caixa (PDV) de uma loja do cliente, com a versão do sistema instalada. */
@Entity
@Table(name = "terminals",
        uniqueConstraints = @UniqueConstraint(name = "uk_terminals_customer_store_name", columnNames = { "customer_id", "store_name", "name" }),
        indexes = @Index(name = "idx_terminals_customer", columnList = "customer_id"))
public class Terminal {

    /** Sem comunicar por mais tempo que isto, o terminal aparece como offline. */
    public static final Duration ONLINE_WINDOW = Duration.ofMinutes(15);

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** O cliente não muda depois do cadastro. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_terminals_customer"))
    private Customer customer;

    @Column(name = "store_name", nullable = false, length = 120)
    private String store;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "app_version", nullable = false, length = 30)
    private String version;

    /** Última vez que o sistema do caixa falou com o servidor. Nulo até a primeira comunicação. */
    @Column(name = "last_seen")
    private Instant lastSeen;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Exigido pelo JPA. */
    protected Terminal() {
    }

    public Terminal(Customer customer, String store, String name, String version) {
        this.customer = customer;
        this.store = store;
        this.name = name;
        this.version = version;
    }

    public void update(String store, String name, String version) {
        this.store = store;
        this.name = name;
        this.version = version;
    }

    /** Online = comunicou nos últimos 15 minutos. */
    public boolean isOnlineAt(Instant now) {
        return lastSeen != null && lastSeen.isAfter(now.minus(ONLINE_WINDOW));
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

    public String getStore() {
        return store;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
