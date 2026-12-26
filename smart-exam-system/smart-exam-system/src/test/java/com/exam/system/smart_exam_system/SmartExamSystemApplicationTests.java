package com.exam.system.smart_exam_system;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("prod")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:exam;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SmartExamSystemApplicationTests {
    @LocalServerPort int port;

    @Test
    void productionRoutes() throws Exception {
        var client = HttpClient.newHttpClient();
        var base = URI.create("http://localhost:" + port);
        var health = HttpRequest.newBuilder(base.resolve("/health")).build();
        var exams = HttpRequest.newBuilder(base.resolve("/api/exams")).build();
        var body = HttpResponse.BodyHandlers.ofString();
        assertThat(client.send(health, body).statusCode()).isEqualTo(200);
        assertThat(client.send(exams, body).statusCode()).isEqualTo(401);
        var registration = HttpRequest.newBuilder(base.resolve("/api/users/register"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("""
                {"name":"Test","email":"test@example.org","password":"test-only","role":"ROLE_TEACHER"}
                """)).build();
        var response = client.send(registration, body);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("ROLE_STUDENT").doesNotContain("password");
    }
}
