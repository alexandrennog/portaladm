package portaladm_backend_api.DTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import portaladm_backend_api.dateBase.Model.User;
import portaladm_backend_api.support.FakeUserRepository;
import portaladm_backend_api.support.Reflect;
import portaladm_backend_api.support.TestData;

class ResponsesTest {

    @Test
    @DisplayName("UserResponse copia id, nome, email e data, e nada de senha")
    void userResponseFromUser() {
        User user = new FakeUserRepository().add(TestData.user("Ana", "ana@x.com", "segredo123"));
        Instant created = Instant.parse("2026-05-01T10:00:00Z");
        Reflect.set(user, "createdAt", created);

        UserResponse response = UserResponse.from(user);

        assertEquals(user.getId(), response.id());
        assertEquals("Ana", response.name());
        assertEquals("ana@x.com", response.email());
        assertEquals(created, response.createdAt());
        assertTrue(!response.toString().contains("segredo123") && !response.toString().contains("enc:"));
    }

    @Test
    @DisplayName("PageResponse converte o conteúdo e copia os números da página")
    void pageResponseFromPage() {
        PageImpl<Integer> page = new PageImpl<>(List.of(1, 2), PageRequest.of(1, 2), 5);

        PageResponse<String> response = PageResponse.from(page, n -> "n" + n);

        assertEquals(List.of("n1", "n2"), response.content());
        assertEquals(1, response.page());
        assertEquals(2, response.size());
        assertEquals(5L, response.totalElements());
        assertEquals(3, response.totalPages());
    }
}
