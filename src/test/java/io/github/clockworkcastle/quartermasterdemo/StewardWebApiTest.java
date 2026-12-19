package io.github.clockworkcastle.quartermasterdemo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import java.util.prefs.Preferences;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import io.github.clockworkcastle.steward.StewardAction;
import io.github.clockworkcastle.steward.Spends;
import io.github.clockworkcastle.steward.StewardAllowance;
import io.github.clockworkcastle.steward.Calls;

/**
 * use-steward-web-api (outside the template's package, so its component scan leaves this app alone): the template serves Steward's web API at /api/allowances (an app can move it), finds the app's
 * StewardAction and Calls beans through Steward, lists it as "Allowances" in the API docs, and has no allowance URLs of its own.
 */
@SpringBootTest(classes = StewardWebApiTest.TestApp.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StewardWebApiTest {

    static final String ID = "steward" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("management.endpoints.web.exposure.include", () -> "health,steward");
        r.add("local-app.name", () -> "Notes App");
        r.add("local-app.publisher", () -> "local-app-tests");
        r.add("local-app.id", () -> ID);
        r.add("steward.store", () -> "memory");
        r.add("steward.catch-up-on-start", () -> "false");
    }

    @AfterAll
    static void forget() throws Exception {
        Preferences.userRoot().node("local-app-tests/" + ID).removeNode();
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApp {
        /** Two actions, each a class of its own: sync has a calls list, share doesn't. */
        @Spends("notes-api") record Sync() implements StewardAction {}
        @Spends("notes-api") record Share() implements StewardAction {}

        @Bean StewardAllowance notesAllowance() {
            return new StewardAllowance() {
                public String resource() { return "notes-api"; }
                public long limit() { return 1000; }
                public Period period() { return Period.DAY; }
            };
        }
        @Bean Calls syncCalls() { return Calls.of(Sync.class, () -> List.of(new Calls.Entry("Shopping list", null, null, true))); }
    }

    @LocalServerPort
    int port;

    HttpResponse<String> get(String path) throws Exception {
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void stewardsWebApiIsAtApiAllowances() throws Exception {
        assertThat(get("/api/allowances").body()).contains("\"resource\":\"notes-api\"");
        assertThat(get("/api/allowances/actions/sync/estimate?units=3").body()).contains("\"text\":\"3 calls · 1000 remaining\"");
        assertThat(get("/api/allowances/actions/sync/calls").body()).contains("Shopping list");
        assertThat(get("/api/allowances/actions/share/calls").statusCode()).isEqualTo(404);
        assertThat(get("/api/allowances/actions/nothing/estimate?units=1").statusCode()).isEqualTo(400);
    }

    @Test
    void stewardsActuatorEndpointAnswersOverHttp() throws Exception {   // its class isn't public: Actuator still calls it
        assertThat(get("/actuator/steward").body()).contains("\"resource\":\"notes-api\"");
        assertThat(get("/actuator/steward/notes-api").statusCode()).isEqualTo(200);
        assertThat(get("/actuator/steward/notes-api/sync").body()).contains("Shopping list");
    }

    @Test
    void theTemplateHasNoAllowanceUrlsOfItsOwn() throws Exception {
        assertThat(get("/api/steward").statusCode()).isEqualTo(404);              // its old place
        assertThat(get("/api/steward/allowances").statusCode()).isEqualTo(404);
        assertThat(get("/allowances").statusCode()).isEqualTo(404);                // Steward's own default, not used here
    }

    @Test
    void theApiDocsGroupItAsAllowances() throws Exception {
        String docs = get("/v3/api-docs").body();
        assertThat(docs).contains("\"/api/allowances\"").contains("\"name\":\"Allowances\"").doesNotContain("steward-web-controller");
    }

    @Test
    void anAppCanMoveIt() {   // the template's default is under the app's own settings
        new ApplicationContextRunner().withUserConfiguration(Defaults.class)
                .run(c -> assertThat(c.getEnvironment().getProperty("steward.web.base-path")).isEqualTo("/api/allowances"));
        new ApplicationContextRunner().withUserConfiguration(Defaults.class).withPropertyValues("steward.web.base-path=/steward")
                .run(c -> assertThat(c.getEnvironment().getProperty("steward.web.base-path")).isEqualTo("/steward"));
    }

    @Configuration(proxyBeanMethods = false)
    @PropertySource("classpath:local-app-defaults.properties")   // as LocalAppAutoConfiguration loads it
    static class Defaults {
    }
}
