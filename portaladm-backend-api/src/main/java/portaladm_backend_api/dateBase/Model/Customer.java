package portaladm_backend_api.dateBase.Model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/** Empresa que usa o Nascomercio. */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    /** Pessoa de contato na empresa. */
    @Column(nullable = false, length = 120)
    private String contact;

    /** Sempre em minúsculas. */
    @Column(nullable = false, length = 200)
    private String email;

    /** Cliente desde. */
    @Column(nullable = false)
    private LocalDate since;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Exigido pelo JPA. */
    protected Customer() {
    }

    public Customer(String name, String city, String contact, String email, LocalDate since) {
        this.name = name;
        this.city = city;
        this.contact = contact;
        this.email = email;
        this.since = since;
    }

    public void update(String name, String city, String contact, String email, LocalDate since) {
        this.name = name;
        this.city = city;
        this.contact = contact;
        this.email = email;
        this.since = since;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getSince() {
        return since;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
