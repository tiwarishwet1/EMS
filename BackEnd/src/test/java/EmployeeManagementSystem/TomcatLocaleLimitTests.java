package EmployeeManagementSystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class TomcatLocaleLimitTests {

    @LocalServerPort
    private int port;

    @Test
    void loginAcceptsMoreThanTenAcceptLanguageLocalesWithCors() throws Exception {
        String manyLocales = "en-US,en;q=0.9,en-GB;q=0.8,hi;q=0.7,mr;q=0.6,fr;q=0.5,"
            + "de;q=0.4,es;q=0.3,it;q=0.2,ja;q=0.1,ko;q=0.1,pt;q=0.1,zh-CN;q=0.1";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + "/api/auth/login"))
            .header("Content-Type", "application/json")
            .header("Origin", "http://localhost:4200")
            .header("Accept-Language", manyLocales)
            .POST(HttpRequest.BodyPublishers.ofString("{\"identifier\":\"abcd\",\"password\":\"1234\"}"))
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
        assertEquals(
            "http://localhost:4200",
            response.headers().firstValue("Access-Control-Allow-Origin").orElse(""));
        assertTrue(response.body().contains("Invalid username/email or password"));
    }
}
