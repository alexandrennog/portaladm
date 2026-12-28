package portaladm_backend_api.Service;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.CreateUserRequest;
import portaladm_backend_api.DTO.PageResponse;
import portaladm_backend_api.DTO.UpdateUserRequest;
import portaladm_backend_api.DTO.UserResponse;
import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.dateBase.Repository.UserRepository;
import portaladm_backend_api.dateBase.Repository.UserSessionRepository;
import portaladm_backend_api.exception.EmailAlreadyInUseException;
import portaladm_backend_api.exception.ForbiddenException;
import portaladm_backend_api.exception.InvalidRequestException;
import portaladm_backend_api.exception.ResourceNotFoundException;

@Service
public class UserService {

    private static final int MAX_PAGE_SIZE = 100;
    /** Mais novos primeiro. O id desempata, para a paginação não repetir nem pular itens. */
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

    private final UserRepository users;
    private final UserSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, UserSessionRepository sessions, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
    }

    /** O request já chega validado e normalizado (veja CreateUserRequest). */
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new EmailAlreadyInUseException(request.email());
        }

        User user = new User(request.name(), request.email(), passwordEncoder.encode(request.password()));
        return save(user);
    }

    /**
     * Cadastro do primeiro administrador, liberado sem login só enquanto não existe nenhum usuário.
     * Depois disso, qualquer tentativa recebe 403 e novos usuários só entram por POST /api/v1/user (com login).
     */
    @Transactional
    public UserResponse createFirstUser(CreateUserRequest request) {
        if (users.count() > 0) {
            throw new ForbiddenException("O cadastro inicial já foi feito. Entre com um usuário existente.");
        }
        return create(request);
    }

    /** {@code search} é opcional. Página fora dos limites é ajustada: tamanho de 1 a 100, página a partir de 0. */
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(String search, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), NEWEST_FIRST);

        String term = search == null ? "" : search.strip();
        Page<User> result = term.isEmpty()
                ? users.findAll(pageable)
                : users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(term, term, pageable);
        return PageResponse.from(result, UserResponse::from);
    }

    @Transactional(readOnly = true)
    public UserResponse get(UUID id) {
        return UserResponse.from(find(id));
    }

    @Transactional
    public UserResponse update(UUID id, UpdateUserRequest request) {
        User user = find(id);
        if (users.existsByEmailAndIdNot(request.email(), id)) {
            throw new EmailAlreadyInUseException(request.email());
        }

        user.update(request.name(), request.email());
        return save(user);
    }

    /**
     * Apaga o usuário e encerra as sessões dele. Ninguém apaga o próprio usuário: assim sempre sobra
     * alguém para entrar (e o cadastro do primeiro usuário, que só abre com a tabela vazia, nunca reabre).
     */
    @Transactional
    public void delete(UUID id, UUID currentUserId) {
        if (id.equals(currentUserId)) {
            throw new InvalidRequestException("Você não pode apagar o seu próprio usuário.");
        }
        User user = find(id);
        sessions.revokeAllOf(id);
        users.delete(user);
    }

    private User find(UUID id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    }

    private UserResponse save(User user) {
        try {
            // saveAndFlush faz o INSERT/UPDATE agora, para pegar aqui o email duplicado de duas requisições simultâneas.
            return UserResponse.from(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyInUseException(user.getEmail());
        }
    }
}
