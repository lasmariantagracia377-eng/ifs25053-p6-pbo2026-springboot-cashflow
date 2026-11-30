package org.delcom.ifs25053springbootcashflow.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25053springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class OpenAiTest {
    private HttpServer server;
    private int status = 200;
    private String body = "{}";
    private String receivedBody;
    private String receivedAuth;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", ex -> {
            receivedBody = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            receivedAuth = ex.getRequestHeaders().getFirst("Authorization");
            byte[] out = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, out.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(out); }
        });
        server.start();
    }

    @AfterEach
    void stop() { server.stop(0); }

    private OpenAiFinanceService service() {
        return new OpenAiFinanceService("http://127.0.0.1:" + server.getAddress().getPort() + "/v1/", "kunci", "model-x");
    }

    private static String completion(String content) { return "{\"choices\":[{\"message\":{\"content\":" + Json.quote(content) + "}}]}"; }

    @Test
    void success() throws Exception {
        body = completion("```json\n[1,"
                + "{\"description\":\"Gaji\",\"amount\":5000000,\"type\":\"income\"},"
                + "{\"description\":\"Makan\",\"amount\":25000.4,\"type\":\"EXPENSE\"},"
                + "{\"description\":\" \",\"amount\":10,\"type\":\"INCOME\"},"
                + "{\"amount\":10,\"type\":\"INCOME\"},"
                + "{\"description\":\"x\",\"amount\":\"10\",\"type\":\"INCOME\"},"
                + "{\"description\":\"x\",\"amount\":0,\"type\":\"INCOME\"},"
                + "{\"description\":\"x\",\"amount\":5,\"type\":\"OTHER\"},"
                + "{\"description\":\"x\",\"amount\":5}]\n```");
        List<AiGeneratedTransaction> r = service().generateTransactions("gaji \"masuk\"");
        assertEquals(2, r.size());
        assertEquals("Gaji", r.get(0).description());
        assertEquals(5_000_000, r.get(0).amount());
        assertEquals(TransactionType.INCOME, r.get(0).type());
        assertEquals(25_000, r.get(1).amount());
        assertEquals(TransactionType.EXPENSE, r.get(1).type());
        assertEquals("Bearer kunci", receivedAuth);
        assertTrue(receivedBody.contains("model-x"));
        assertTrue(receivedBody.contains("gaji \\\"masuk\\\""));
    }

    @Test
    void noValidItems() {
        body = completion("[1]");
        assertThrows(DomainException.class, () -> service().generateTransactions("x"));
    }

    @Test
    void noArrayInContent() {
        body = completion("tidak ada daftar");
        assertThrows(DomainException.class, () -> service().generateTransactions("x"));
        body = completion("] x [");
        assertThrows(DomainException.class, () -> service().generateTransactions("x"));
    }

    @Test
    void non200() {
        status = 500;
        assertThrows(DomainException.class, () -> service().generateTransactions("x"));
    }

    @Test
    void malformedBody() {
        body = "bukan json";
        assertThrows(DomainException.class, () -> service().generateTransactions("x"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"[]", "{}", "{\"choices\":[]}", "{\"choices\":[1]}", "{\"choices\":[{}]}",
            "{\"choices\":[{\"message\":{}}]}"})
    void unknownFormat(String json) {
        body = json;
        assertThrows(DomainException.class, () -> service().generateTransactions("x"));
    }

    @Test
    void connectionError() {
        OpenAiFinanceService s = new OpenAiFinanceService("http://127.0.0.1:1", "k", "m");
        assertThrows(DomainException.class, () -> s.generateTransactions("x"));
    }

    @Test
    void interrupted() {
        body = completion("[]");
        Thread.currentThread().interrupt();
        try {
            assertThrows(DomainException.class, () -> service().generateTransactions("x"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void jsonParse() throws Exception {
        Object o = Json.parse(" { \"a\" : [ 1 , 2.5, true, false, null, \"q\\n\\t\\r\\\"\\\\\\u0041\" ], \"b\" : { }, \"c\" : [ ] } ");
        Map<String, Object> m = (Map<String, Object>) o;
        List<Object> a = (List<Object>) m.get("a");
        assertEquals(1.0, a.get(0));
        assertEquals(2.5, a.get(1));
        assertEquals(Boolean.TRUE, a.get(2));
        assertEquals(Boolean.FALSE, a.get(3));
        assertNull(a.get(4));
        assertEquals("q\n\t\r\"\\A", a.get(5));
        assertTrue(((Map<?, ?>) m.get("b")).isEmpty());
        assertTrue(((List<?>) m.get("c")).isEmpty());
        assertEquals("a/b", Json.parse("\"a\\/b\""));
        assertEquals(7.0, Json.parse("7"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "[1,", "\"abc", "\"a\\", "\"\\u12", "\"\\uZZZZ\"", "-", "{\"a\" 1}", "[] x", "tru"})
    void jsonInvalid(String text) {
        assertThrows(DomainException.class, () -> Json.parse(text));
    }

    @Test
    void jsonQuote() {
        assertEquals("\"a\\\"b\\\\c\\nd\\re\\tf\\u0001\"", Json.quote("a\"b\\c\nd\re\tf" + (char) 1));
    }
}