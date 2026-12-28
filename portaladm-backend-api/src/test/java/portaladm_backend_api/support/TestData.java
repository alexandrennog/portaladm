package portaladm_backend_api.support;

import portaladm_backend_api.dateBase.Model.User;

public final class TestData {

    private TestData() {
    }

    /** Usuário com "hash" do FakePasswordEncoder para a senha informada. */
    public static User user(String name, String email, String rawPassword) {
        return new User(name, email, "enc:" + rawPassword);
    }
}
