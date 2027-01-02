package portaladm_backend_api.utils;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Teto das listas sem paginação (o painel lê a lista inteira de uma vez). Sem {@code ?limit=} vêm até
 * {@value #DEFAULT} itens; o máximo é {@value #MAX}. Valores fora disso são ajustados, nunca recusados.
 */
public final class ListLimit {

    public static final int DEFAULT = 500;
    public static final int MAX = 1000;

    private ListLimit() {
    }

    public static Pageable of(Integer limit) {
        int size = limit == null ? DEFAULT : Math.min(Math.max(limit, 1), MAX);
        return PageRequest.of(0, size);
    }
}
