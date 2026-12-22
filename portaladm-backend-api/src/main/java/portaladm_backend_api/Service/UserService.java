package portaladm_backend_api.Service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import portaladm_backend_api.DTO.CreateUserRequest;
import portaladm_backend_api.DTO.UserResponse;
import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.dateBase.Repository.UserRepository;
import portaladm_backend_api.exception.EmailAlreadyInUseException;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** O request já chega validado e normalizado (veja CreateUserRequest). */
    @Transactional
    public UserResponse create(CreateUserRequest request) {

        if (users.existsByEmail(request.email())) {
            throw new EmailAlreadyInUseException(request.email());
        }

        User user = new User(request.name(), request.email(), passwordEncoder.encode(request.password()));
        
        try {
            // saveAndFlush faz o INSERT agora, para pegar aqui o email duplicado de duas requisições simultâneas.
            return UserResponse.from(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyInUseException(request.email());
        }
    }
}
