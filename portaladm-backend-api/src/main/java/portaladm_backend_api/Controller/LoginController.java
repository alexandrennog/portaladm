package portaladm_backend_api.Controller;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import portaladm_backend_api.DTO.ChangePasswordRequest;
import portaladm_backend_api.DTO.CreateUserRequest;
import portaladm_backend_api.DTO.LoginRequest;
import portaladm_backend_api.DTO.LoginResponse;
import portaladm_backend_api.DTO.UserResponse;
import portaladm_backend_api.Service.AuthService;
import portaladm_backend_api.Service.UserService;
import portaladm_backend_api.utils.CurrentUser;

/**
 * Quem pode chamar o quê é decidido no SecurityConfig: {@code login} e {@code setup} são públicos,
 * o resto exige token. {@code @AuthenticationPrincipal} entrega o usuário que o BearerTokenFilter identificou.
 */
@RestController
@RequestMapping("api/v1/auth")
public class LoginController {

    private final AuthService authService;
    private final UserService userService;

    public LoginController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        // no-store: a resposta tem o token e não pode ficar em cache de proxy ou navegador.
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(authService.login(request));
    }

    /** Cria o primeiro administrador. Só funciona enquanto a tabela de usuários está vazia (depois, 403). */
    @PostMapping("/setup")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse setup(@Valid @RequestBody CreateUserRequest request) {
        return userService.createFirstUser(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal CurrentUser current) {
        authService.logout(current);
    }

    /** Quem está logado. O painel usa para saber se a sessão ainda vale. */
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal CurrentUser current) {
        return authService.me(current);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal CurrentUser current, @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(current, request);
    }
}
