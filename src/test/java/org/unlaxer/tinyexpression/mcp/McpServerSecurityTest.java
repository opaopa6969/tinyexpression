package org.unlaxer.tinyexpression.mcp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.junit.Test;

/** Issue #95: the bind address, Bearer authentication and the refusal to expose JAVA_CODE. */
public class McpServerSecurityTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String INITIALIZE = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"initialize\"}";
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Test
    public void listensOnLoopbackByDefault() throws Exception {
        for (McpServer server : new McpServer[] {
                new McpServer(0, false),
                McpServer.fromEnvironment(Map.of("PORT", "0")),
                // Java code allowed but bound to loopback: no token needed.
                McpServer.fromEnvironment(Map.of("PORT", "0", "TINYEXPR_ALLOW_JAVA_CODE", "true")),
                McpServer.fromEnvironment(Map.of("PORT", "0", "TINYEXPR_BIND", " "))}) {
            try {
                assertEquals("127.0.0.1", server.boundAddress().getAddress().getHostAddress());
                assertFalse(server.requiresAuthentication());
            } finally {
                server.stop();
            }
        }
    }

    @Test
    public void tokenIsRequiredWhenConfigured() throws Exception {
        McpServer server = McpServer.fromEnvironment(Map.of("PORT", "0", "TINYEXPR_AUTH_TOKEN", "s3cret-token"));
        server.start();
        try {
            assertTrue(server.requiresAuthentication());
            int port = server.boundAddress().getPort();
            HttpResponse<String> missing = post(port, null);
            assertEquals(401, missing.statusCode());
            assertTrue(missing.headers().firstValue("WWW-Authenticate").orElse("").startsWith("Bearer"));
            assertEquals(-32001, MAPPER.readTree(missing.body()).at("/error/code").asInt());
            assertEquals(401, post(port, "Bearer wrong-token").statusCode());
            assertEquals(401, post(port, "Basic s3cret-token").statusCode());
            assertEquals(401, post(port, "Bearer s3cret-token-and-more").statusCode());
            HttpResponse<String> accepted = post(port, "Bearer s3cret-token");
            assertEquals(200, accepted.statusCode());
            JsonNode body = MAPPER.readTree(accepted.body());
            assertEquals("tinyexpression-mcp", body.at("/result/serverInfo/name").asText());
            assertEquals(200, post(port, "bearer s3cret-token").statusCode());
            // The health check stays open for the gateway.
            HttpResponse<String> health = client.send(HttpRequest.newBuilder()
                    .uri(URI.create("http://127.0.0.1:" + port + "/healthz")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, health.statusCode());
        } finally {
            server.stop();
        }
    }

    @Test
    public void noTokenMeansNoAuthentication() throws Exception {
        McpServer server = McpServer.fromEnvironment(Map.of("PORT", "0", "TINYEXPR_AUTH_TOKEN", ""));
        server.start();
        try {
            assertFalse(server.requiresAuthentication());
            assertEquals(200, post(server.boundAddress().getPort(), null).statusCode());
        } finally {
            server.stop();
        }
    }

    @Test
    public void refusesToExposeJavaCodeWithoutToken() throws Exception {
        IllegalStateException refused = assertThrows(IllegalStateException.class,
                () -> McpServer.fromEnvironment(Map.of(
                        "PORT", "0", "TINYEXPR_BIND", "0.0.0.0", "TINYEXPR_ALLOW_JAVA_CODE", "true")));
        assertTrue(refused.getMessage(), refused.getMessage().contains("TINYEXPR_AUTH_TOKEN"));
        assertThrows(IllegalStateException.class,
                () -> new McpServer("0.0.0.0", 0, true, "  "));
        // The rule itself, without binding a public address in the test.
        InetAddress any = InetAddress.getByName("0.0.0.0");
        assertThrows(IllegalStateException.class, () -> McpServer.checkExposure(any, true, null));
        McpServer.checkExposure(any, true, "s3cret-token");
        McpServer.checkExposure(any, false, null);
        McpServer.checkExposure(InetAddress.getByName("127.0.0.1"), true, null);
        McpServer.checkExposure(InetAddress.getByName("::1"), true, null);
    }

    private HttpResponse<String> post(int port, String authorization) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + "/mcp"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(INITIALIZE));
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
