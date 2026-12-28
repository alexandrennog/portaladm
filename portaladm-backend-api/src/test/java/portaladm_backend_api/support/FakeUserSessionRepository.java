package portaladm_backend_api.support;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import portaladm_backend_api.dateBase.Model.UserSession;
import portaladm_backend_api.dateBase.Repository.UserSessionRepository;

/** UserSessionRepository na memória. Guarda o hash junto da sessão (a entidade não expõe getter). */
public class FakeUserSessionRepository implements InvocationHandler {

    private final Map<UUID, UserSession> data = new LinkedHashMap<>();
    private final Map<UUID, String> hashes = new LinkedHashMap<>();
    private final UserSessionRepository proxy = (UserSessionRepository) Proxy.newProxyInstance(
            UserSessionRepository.class.getClassLoader(), new Class<?>[] { UserSessionRepository.class }, this);

    /** Hashes procurados por findByTokenHash, na ordem. */
    public final List<String> lookedUpHashes = new ArrayList<>();
    public final List<UUID> revokedAllOf = new ArrayList<>();
    /** Pares {userId, keepId} de revokeOthers. */
    public final List<UUID[]> revokedOthers = new ArrayList<>();
    public int purgeCalls;

    public UserSessionRepository repository() {
        return proxy;
    }

    public List<UserSession> all() {
        return new ArrayList<>(data.values());
    }

    public String hashOf(UserSession session) {
        return hashes.get(session.getId());
    }

    /** Cria uma sessão direto no "banco", com o token (em texto) que o teste quiser. */
    public UserSession addWithToken(UUID userId, String token, Instant expiresAt) {
        UserSession session = new UserSession(userId, Tokens.sha256(token), Instant.now(), expiresAt);
        return store(session, Tokens.sha256(token));
    }

    private UserSession store(UserSession session, String hash) {
        if (session.getId() == null) {
            Reflect.set(session, "id", UUID.randomUUID());
        }
        data.put(session.getId(), session);
        hashes.put(session.getId(), hash);
        return session;
    }

    @Override
    public Object invoke(Object self, Method method, Object[] args) {
        switch (method.getName()) {
            case "save": {
                UserSession session = (UserSession) args[0];
                return store(session, (String) Reflect.get(session, "tokenHash"));
            }
            case "findByTokenHash": {
                lookedUpHashes.add((String) args[0]);
                return data.values().stream().filter(s -> args[0].equals(hashes.get(s.getId()))).findFirst();
            }
            case "deleteById":
                data.remove((UUID) args[0]);
                hashes.remove((UUID) args[0]);
                return null;
            case "revokeAllOf": {
                revokedAllOf.add((UUID) args[0]);
                removeIf(s -> s.getUserId().equals(args[0]));
                return null;
            }
            case "revokeOthers": {
                revokedOthers.add(new UUID[] { (UUID) args[0], (UUID) args[1] });
                removeIf(s -> s.getUserId().equals(args[0]) && !s.getId().equals(args[1]));
                return null;
            }
            case "purgeExpired": {
                purgeCalls++;
                removeIf(s -> s.isExpired((Instant) args[0]));
                return null;
            }
            case "toString":
                return "FakeUserSessionRepository";
            case "hashCode":
                return System.identityHashCode(self);
            case "equals":
                return self == args[0];
            default:
                throw new UnsupportedOperationException("FakeUserSessionRepository não implementa " + method.getName());
        }
    }

    private void removeIf(java.util.function.Predicate<UserSession> condition) {
        data.values().removeIf(session -> {
            boolean remove = condition.test(session);
            if (remove) {
                hashes.remove(session.getId());
            }
            return remove;
        });
    }
}
