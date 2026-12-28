package portaladm_backend_api.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;

import portaladm_backend_api.DTO.CreateUserRequest;
import portaladm_backend_api.DTO.PageResponse;
import portaladm_backend_api.DTO.UpdateUserRequest;
import portaladm_backend_api.DTO.UserResponse;
import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.exception.EmailAlreadyInUseException;
import portaladm_backend_api.exception.ForbiddenException;
import portaladm_backend_api.exception.InvalidRequestException;
import portaladm_backend_api.exception.ResourceNotFoundException;
import portaladm_backend_api.support.FakePasswordEncoder;
import portaladm_backend_api.support.FakeUserRepository;
import portaladm_backend_api.support.FakeUserSessionRepository;
import portaladm_backend_api.support.Reflect;
import portaladm_backend_api.support.TestData;

class UserServiceTest {

    private FakeUserRepository users;
    private FakeUserSessionRepository sessions;
    private UserService service;

    @BeforeEach
    void setUp() {
        users = new FakeUserRepository();
        sessions = new FakeUserSessionRepository();
        service = new UserService(users.repository(), sessions.repository(), new FakePasswordEncoder());
    }

    private User addUser(String name, String email, Instant createdAt) {
        User user = TestData.user(name, email, "senha1234");
        Reflect.set(user, "createdAt", createdAt);
        return users.add(user);
    }

    // ---------- create ----------

    @Test
    @DisplayName("create grava o usuário com a senha codificada")
    void createStoresHashedPassword() {
        UserResponse response = service.create(new CreateUserRequest("Ana", "ana@x.com", "senha1234"));

        assertEquals("Ana", response.name());
        assertEquals("ana@x.com", response.email());
        assertEquals(1, users.all().size());
        assertEquals("enc:senha1234", users.all().get(0).getPasswordHash());
        assertNotEquals("senha1234", users.all().get(0).getPasswordHash());
    }

    @Test
    @DisplayName("create com email já usado dá 409 e não grava")
    void createRejectsDuplicateEmail() {
        users.add(TestData.user("Ana", "ana@x.com", "senha1234"));

        assertThrows(EmailAlreadyInUseException.class, () -> service.create(new CreateUserRequest("Outra", "ana@x.com", "senha1234")));

        assertEquals(1, users.all().size());
        assertEquals(0, users.saveCalls);
    }

    @Test
    @DisplayName("create: duas requisições disputando o email (erro do índice único) viram 409")
    void createHandlesRaceOnUniqueIndex() {
        users.failNextSaveWith(new DataIntegrityViolationException("uk_users_email"));

        EmailAlreadyInUseException error = assertThrows(EmailAlreadyInUseException.class,
                () -> service.create(new CreateUserRequest("Ana", "ana@x.com", "senha1234")));

        assertEquals(409, error.getStatus().value());
    }

    // ---------- cadastro inicial ----------

    @Test
    @DisplayName("createFirstUser cria o administrador quando não existe nenhum usuário")
    void createFirstUserOnEmptyTable() {
        UserResponse response = service.createFirstUser(new CreateUserRequest("Admin", "admin@x.com", "senha1234"));

        assertEquals("admin@x.com", response.email());
        assertEquals(1, users.all().size());
        assertEquals("enc:senha1234", users.all().get(0).getPasswordHash());
    }

    @Test
    @DisplayName("createFirstUser depois que já existe usuário: 403 e nada é gravado")
    void createFirstUserWhenUsersExist() {
        users.add(TestData.user("Ana", "ana@x.com", "senha1234"));

        ForbiddenException error = assertThrows(ForbiddenException.class,
                () -> service.createFirstUser(new CreateUserRequest("Intruso", "intruso@x.com", "senha1234")));

        assertEquals(403, error.getStatus().value());
        assertTrue(error.getMessage().contains("cadastro inicial"));
        assertEquals(1, users.all().size());
        assertEquals(0, users.saveCalls);
    }

    // ---------- list ----------

    @Test
    @DisplayName("list sem busca usa a paginação padrão, dos mais novos para os mais antigos")
    void listDefaults() {
        addUser("Velho", "velho@x.com", Instant.parse("2026-01-01T00:00:00Z"));
        addUser("Novo", "novo@x.com", Instant.parse("2026-06-01T00:00:00Z"));

        PageResponse<UserResponse> page = service.list(null, 0, 20);

        assertEquals(0, users.lastPageable.getPageNumber());
        assertEquals(20, users.lastPageable.getPageSize());
        assertEquals(Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id")), users.lastPageable.getSort());
        assertNull(users.lastSearchName, "sem busca não deve filtrar");
        assertEquals("Novo", page.content().get(0).name());
        assertEquals("Velho", page.content().get(1).name());
        assertEquals(2, page.totalElements());
        assertEquals(1, page.totalPages());
    }

    @Test
    @DisplayName("list limita o tamanho da página a 100 e o mínimo a 1")
    void listClampsSize() {
        service.list(null, 0, 500);
        assertEquals(100, users.lastPageable.getPageSize());

        service.list(null, 0, 0);
        assertEquals(1, users.lastPageable.getPageSize());

        service.list(null, 0, -3);
        assertEquals(1, users.lastPageable.getPageSize());
    }

    @Test
    @DisplayName("list não aceita página negativa")
    void listClampsPage() {
        service.list(null, -2, 20);

        assertEquals(0, users.lastPageable.getPageNumber());
    }

    @Test
    @DisplayName("list pagina de verdade")
    void listPaginates() {
        for (int i = 1; i <= 5; i++) {
            addUser("U" + i, "u" + i + "@x.com", Instant.parse("2026-01-0" + i + "T00:00:00Z"));
        }

        PageResponse<UserResponse> last = service.list(null, 2, 2);

        assertEquals(1, last.content().size());
        assertEquals("U1", last.content().get(0).name());
        assertEquals(2, last.page());
        assertEquals(2, last.size());
        assertEquals(5, last.totalElements());
        assertEquals(3, last.totalPages());
    }

    @Test
    @DisplayName("list com busca em branco lista tudo")
    void listBlankSearchListsAll() {
        addUser("Ana", "ana@x.com", Instant.now());

        service.list("   ", 0, 20);

        assertNull(users.lastSearchName);
    }

    @Test
    @DisplayName("list com busca tira os espaços e procura em nome e email, sem diferenciar maiúsculas")
    void listSearches() {
        addUser("Ana Souza", "ana@x.com", Instant.parse("2026-01-01T00:00:00Z"));
        addUser("Bruno", "bruno@loja.com", Instant.parse("2026-01-02T00:00:00Z"));

        PageResponse<UserResponse> byName = service.list("  ANA ", 0, 20);
        assertEquals("ANA", users.lastSearchName);
        assertEquals("ANA", users.lastSearchEmail);
        assertEquals(1, byName.totalElements());
        assertEquals("Ana Souza", byName.content().get(0).name());

        assertEquals("Bruno", service.list("@loja", 0, 20).content().get(0).name());
        assertEquals(0, service.list("zzz", 0, 20).totalElements());
    }

    // ---------- get ----------

    @Test
    @DisplayName("get devolve o usuário")
    void getFound() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));

        assertEquals("Ana", service.get(ana.getId()).name());
    }

    @Test
    @DisplayName("get de id que não existe dá 404 citando o id")
    void getMissing() {
        UUID id = UUID.randomUUID();

        ResourceNotFoundException error = assertThrows(ResourceNotFoundException.class, () -> service.get(id));

        assertEquals(404, error.getStatus().value());
        assertTrue(error.getMessage().contains(id.toString()));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update troca nome e email e preserva a senha")
    void updateChangesProfileOnly() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));

        UserResponse response = service.update(ana.getId(), new UpdateUserRequest("Ana Maria", "ana.maria@x.com"));

        assertEquals("Ana Maria", response.name());
        assertEquals("ana.maria@x.com", response.email());
        assertEquals("enc:senha1234", ana.getPasswordHash());
    }

    @Test
    @DisplayName("update pode manter o próprio email")
    void updateKeepingOwnEmail() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));

        assertEquals("Nova", service.update(ana.getId(), new UpdateUserRequest("Nova", "ana@x.com")).name());
    }

    @Test
    @DisplayName("update com email de outro usuário dá 409 e não altera")
    void updateRejectsEmailOfAnotherUser() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));
        users.add(TestData.user("Bruno", "bruno@x.com", "senha1234"));

        assertThrows(EmailAlreadyInUseException.class, () -> service.update(ana.getId(), new UpdateUserRequest("Ana", "bruno@x.com")));

        assertEquals("ana@x.com", ana.getEmail());
    }

    @Test
    @DisplayName("update de usuário inexistente dá 404")
    void updateMissing() {
        assertThrows(ResourceNotFoundException.class, () -> service.update(UUID.randomUUID(), new UpdateUserRequest("A", "a@x.com")));
    }

    @Test
    @DisplayName("update: disputa de email no banco vira 409")
    void updateHandlesRace() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));
        users.failNextSaveWith(new DataIntegrityViolationException("uk_users_email"));

        assertThrows(EmailAlreadyInUseException.class, () -> service.update(ana.getId(), new UpdateUserRequest("Ana", "novo@x.com")));
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete apaga o usuário e encerra as sessões dele")
    void deleteRemovesUserAndSessions() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));
        User bruno = users.add(TestData.user("Bruno", "bruno@x.com", "senha1234"));
        sessions.addWithToken(bruno.getId(), "t1", Instant.now().plusSeconds(60));

        service.delete(bruno.getId(), ana.getId());

        assertEquals(1, users.all().size());
        assertEquals(java.util.List.of(bruno.getId()), sessions.revokedAllOf);
        assertTrue(sessions.all().isEmpty());
    }

    @Test
    @DisplayName("ninguém apaga o próprio usuário")
    void deleteSelfIsRejected() {
        User ana = users.add(TestData.user("Ana", "ana@x.com", "senha1234"));

        InvalidRequestException error = assertThrows(InvalidRequestException.class, () -> service.delete(ana.getId(), ana.getId()));

        assertTrue(error.getMessage().contains("próprio usuário"));
        assertEquals(1, users.all().size());
        assertTrue(sessions.revokedAllOf.isEmpty());
    }

    @Test
    @DisplayName("delete de usuário inexistente dá 404")
    void deleteMissing() {
        assertThrows(ResourceNotFoundException.class, () -> service.delete(UUID.randomUUID(), UUID.randomUUID()));
    }
}
