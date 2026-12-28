package portaladm_backend_api.support;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.dateBase.Repository.UserRepository;

/** UserRepository na memória (sem banco, sem Mockito). Só implementa o que os services usam. */
public class FakeUserRepository implements InvocationHandler {

    private final Map<UUID, User> data = new LinkedHashMap<>();
    private final UserRepository proxy = (UserRepository) Proxy.newProxyInstance(
            UserRepository.class.getClassLoader(), new Class<?>[] { UserRepository.class }, this);
    private RuntimeException failNextSave;

    /** Última paginação pedida e o termo da última busca (null se foi listagem sem busca). */
    public Pageable lastPageable;
    public String lastSearchName;
    public String lastSearchEmail;
    public int saveCalls;

    public UserRepository repository() {
        return proxy;
    }

    /** Põe um usuário "já salvo" (com id e data). */
    public User add(User user) {
        return persist(user);
    }

    /** O próximo save/saveAndFlush lança este erro (ex.: violação do índice único do email). */
    public void failNextSaveWith(RuntimeException error) {
        this.failNextSave = error;
    }

    public List<User> all() {
        return new ArrayList<>(data.values());
    }

    private User persist(User user) {
        if (user.getId() == null) {
            Reflect.set(user, "id", UUID.randomUUID());
        }
        if (user.getCreatedAt() == null) {
            Reflect.set(user, "createdAt", Instant.now());
        }
        data.put(user.getId(), user);
        return user;
    }

    private static boolean contains(String text, String term) {
        return text.toLowerCase(Locale.ROOT).contains(term.toLowerCase(Locale.ROOT));
    }

    private PageImpl<User> page(List<User> matches, Pageable pageable) {
        lastPageable = pageable;
        List<User> sorted = new ArrayList<>(matches);
        sorted.sort(Comparator.comparing(User::getCreatedAt).reversed().thenComparing(User::getId));
        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }

    @Override
    public Object invoke(Object self, Method method, Object[] args) {
        switch (method.getName()) {
            case "save":
            case "saveAndFlush": {
                saveCalls++;
                if (failNextSave != null) {
                    RuntimeException error = failNextSave;
                    failNextSave = null;
                    throw error;
                }
                return persist((User) args[0]);
            }
            case "findById":
                return Optional.ofNullable(data.get((UUID) args[0]));
            case "existsByEmail":
                return data.values().stream().anyMatch(u -> u.getEmail().equals(args[0]));
            case "existsByEmailAndIdNot":
                return data.values().stream().anyMatch(u -> u.getEmail().equals(args[0]) && !u.getId().equals(args[1]));
            case "findByEmail":
                return data.values().stream().filter(u -> u.getEmail().equals(args[0])).findFirst();
            case "count":
                return (long) data.size();
            case "delete":
                data.remove(((User) args[0]).getId());
                return null;
            case "findAll":
                if (args != null && args.length == 1 && args[0] instanceof Pageable pageable) {
                    lastSearchName = null;
                    lastSearchEmail = null;
                    return page(new ArrayList<>(data.values()), pageable);
                }
                return all();
            case "findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase": {
                lastSearchName = (String) args[0];
                lastSearchEmail = (String) args[1];
                List<User> matches = data.values().stream()
                        .filter(u -> contains(u.getName(), lastSearchName) || contains(u.getEmail(), lastSearchEmail))
                        .toList();
                return page(matches, (Pageable) args[2]);
            }
            case "toString":
                return "FakeUserRepository";
            case "hashCode":
                return System.identityHashCode(self);
            case "equals":
                return self == args[0];
            default:
                throw new UnsupportedOperationException("FakeUserRepository não implementa " + method.getName());
        }
    }
}
