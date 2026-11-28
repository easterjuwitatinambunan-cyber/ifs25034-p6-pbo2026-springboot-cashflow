package org.delcom.ifs25034springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Memakai HttpServer lokal sebagai mock: tidak pernah memanggil server AI nyata. */
class OpenAiFinanceServiceTest {

    private HttpServer server;
    private String base;
    private volatile int status;
    private volatile String responseBody;
    private final AtomicReference<String> lastAuth = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();

    @BeforeEach
    void start() throws Exception {
        status = 200;
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/chat/completions", exchange -> {
            lastAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            lastBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        base = "http://localhost:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private static String completion(String content) {
        return "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":" + MiniJson.quote(content) + "}}]}";
    }

    @Test
    void parsesTransactionsFromFencedJson() throws Exception {
        responseBody = completion("```json\n[{\"description\":\"Gaji\",\"amount\":5000000,\"type\":\"income\"},"
                + "{\"description\":\" Makan \",\"amount\":-25000,\"type\":\"EXPENSE\"}]\n```");
        OpenAiFinanceService service = new OpenAiFinanceService(base + "/", "kunci", "model-x");
        List<AiGeneratedTransaction> result = service.generateTransactions("gajian 5 juta, makan 25 ribu");
        assertEquals(2, result.size());
        assertEquals(new AiGeneratedTransaction("Gaji", 5000000, TransactionType.INCOME), result.get(0));
        assertEquals(new AiGeneratedTransaction("Makan", 25000, TransactionType.EXPENSE), result.get(1));
        assertEquals("Bearer kunci", lastAuth.get());
        assertTrue(lastBody.get().contains("\"model\":\"model-x\""));
        assertTrue(lastBody.get().contains("gajian 5 juta"));
    }

    @Test
    void failsWhenNotConfigured() {
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(null, "k", "m").generateTransactions("x"));
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(base, "", "m").generateTransactions("x"));
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(base, "k", " ").generateTransactions("x"));
    }

    @Test
    void failsOnHttpErrorStatus() {
        status = 500;
        responseBody = "{}";
        DomainException e = assertThrows(DomainException.class,
                () -> new OpenAiFinanceService(base, "k", "m").generateTransactions("x"));
        assertTrue(e.getMessage().contains("500"));
    }

    @Test
    void failsOnUnreadableResponses() {
        OpenAiFinanceService service = new OpenAiFinanceService(base, "k", "m");
        for (String body : new String[]{"bukan json", completion("tidak ada array di sini"),
                completion("[{\"description\":\"A\",\"type\":\"INCOME\"}]"), "{\"choices\":[]}"}) {
            responseBody = body;
            DomainException e = assertThrows(DomainException.class, () -> service.generateTransactions("x"));
            assertEquals("Respons layanan AI tidak dapat dibaca", e.getMessage());
        }
    }

    @Test
    void failsWhenServerUnreachable() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        OpenAiFinanceService service = new OpenAiFinanceService("http://localhost:" + port, "k", "m");
        DomainException e = assertThrows(DomainException.class, () -> service.generateTransactions("x"));
        assertEquals("Gagal menghubungi layanan AI", e.getMessage());
    }

    @Test
    void failsWhenInterrupted() {
        responseBody = completion("[]");
        OpenAiFinanceService service = new OpenAiFinanceService(base, "k", "m");
        Thread.currentThread().interrupt();
        try {
            DomainException e = assertThrows(DomainException.class, () -> service.generateTransactions("x"));
            assertEquals("Permintaan ke layanan AI dibatalkan", e.getMessage());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
