package portaladm_backend_api.dateBase.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.dateBase.Model.UserSession;

public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {

    Optional<UserSession> findByTokenHash(String tokenHash);

    /** Encerra todas as sessões do usuário (ex.: usuário apagado). */
    @Transactional
    @Modifying
    @Query("delete from UserSession s where s.userId = :userId")
    void revokeAllOf(@Param("userId") UUID userId);

    /** Encerra as sessões do usuário, menos a atual (ex.: depois de trocar a senha). */
    @Transactional
    @Modifying
    @Query("delete from UserSession s where s.userId = :userId and s.id <> :keepId")
    void revokeOthers(@Param("userId") UUID userId, @Param("keepId") UUID keepId);

    @Transactional
    @Modifying
    @Query("delete from UserSession s where s.expiresAt <= :now")
    void purgeExpired(@Param("now") Instant now);
}
