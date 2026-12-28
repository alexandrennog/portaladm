package portaladm_backend_api.support;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Pedido, resposta e cadeia de filtros HTTP mínimos, para testar filtros sem subir servidor. */
public final class FakeHttp {

    public final String method;
    public final String uri;
    public final Map<String, String> headers = new HashMap<>();
    public final Map<String, Object> attributes = new HashMap<>();

    public final Map<String, String> responseHeaders = new HashMap<>();
    public int responseStatus;
    public String responseContentType;
    public String responseEncoding;
    public final StringWriter responseBody = new StringWriter();
    /** Quantas vezes o filtro chamou o próximo da cadeia. */
    public int chainCalls;

    public FakeHttp(String method, String uri) {
        this.method = method;
        this.uri = uri;
    }

    public FakeHttp header(String name, String value) {
        headers.put(name.toLowerCase(), value);
        return this;
    }

    public HttpServletRequest request() {
        return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { HttpServletRequest.class },
                (proxy, m, args) -> switch (m.getName()) {
                    case "getMethod" -> method;
                    case "getRequestURI" -> uri;
                    case "getHeader" -> headers.get(((String) args[0]).toLowerCase());
                    case "setAttribute" -> {
                        attributes.put((String) args[0], args[1]);
                        yield null;
                    }
                    case "getAttribute" -> attributes.get((String) args[0]);
                    default -> throw new UnsupportedOperationException(m.getName());
                });
    }

    public HttpServletResponse response() {
        return (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { HttpServletResponse.class },
                (proxy, m, args) -> {
                    switch (m.getName()) {
                        case "setHeader":
                            responseHeaders.put((String) args[0], (String) args[1]);
                            return null;
                        case "setStatus":
                            responseStatus = (Integer) args[0];
                            return null;
                        case "setContentType":
                            responseContentType = (String) args[0];
                            return null;
                        case "setCharacterEncoding":
                            responseEncoding = (String) args[0];
                            return null;
                        case "getWriter":
                            return new PrintWriter(responseBody, true);
                        default:
                            throw new UnsupportedOperationException(m.getName());
                    }
                });
    }

    public FilterChain chain() {
        return (request, response) -> chainCalls++;
    }
}
