package arg.jorge.mainquest;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.Builder;
import java.util.Map;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class AbstractApiTest {
    protected static final String LOCAL_SERVER = "http://localhost";

    @LocalServerPort
    private int puerto;

    protected int puerto() {
        return this.puerto;
    }

    protected URI buildURLForPath(String path) {
        return URI.create(LOCAL_SERVER + ":" + puerto() + path);
    }

    protected HttpRequest buildRequest(String forPath, Map<String, String> headers) {
        URI uri = buildURLForPath(forPath);

        Builder req = HttpRequest.newBuilder(uri).GET();
        for (String key : headers.keySet()) {
            req.header(key, headers.get(key));
        }

        return req.build();
    }
}