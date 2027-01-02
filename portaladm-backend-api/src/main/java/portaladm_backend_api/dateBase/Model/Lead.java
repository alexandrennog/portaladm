package portaladm_backend_api.dateBase.Model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/** Pedido de demonstração, vindo do formulário do site ou cadastrado à mão no painel. */
@Entity
@Table(name = "leads", indexes = {
        @Index(name = "idx_leads_status", columnList = "status"),
        @Index(name = "idx_leads_created_at", columnList = "created_at")
})
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    /** Sempre em minúsculas. */
    @Column(nullable = false, length = 200)
    private String email;

    @Column(nullable = false, length = 120)
    private String company;

    @Column(nullable = false, length = 60)
    private String segment;

    @Column(nullable = false, length = 30)
    private String phone;

    /** Quantidade de lojas, como o lead escolheu no formulário ("2 a 5 lojas"). */
    @Column(nullable = false, length = 40)
    private String stores;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeadStatus status;

    /** Exigido pelo JPA. */
    protected Lead() {
    }

    public Lead(String name, String email, String company, String segment, String phone, String stores,
            LeadStatus status, Instant createdAt) {
        this.name = name;
        this.email = email;
        this.company = company;
        this.segment = segment;
        this.phone = phone;
        this.stores = stores;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void update(String name, String email, String company, String segment, String phone, String stores, LeadStatus status) {
        this.name = name;
        this.email = email;
        this.company = company;
        this.segment = segment;
        this.phone = phone;
        this.stores = stores;
        this.status = status;
    }

    public void setStatus(LeadStatus status) {
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCompany() {
        return company;
    }

    public String getSegment() {
        return segment;
    }

    public String getPhone() {
        return phone;
    }

    public String getStores() {
        return stores;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public LeadStatus getStatus() {
        return status;
    }
}
