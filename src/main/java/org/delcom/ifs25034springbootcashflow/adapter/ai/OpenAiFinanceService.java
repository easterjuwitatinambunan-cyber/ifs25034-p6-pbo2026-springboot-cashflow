package org.delcom.ifs25034springbootcashflow.adapter.ai;

import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IFinanceAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Adapter HTTP ke API OpenAI-compatible (POST {endpoint}/chat/completions). */
public class OpenAiFinanceService implements IFinanceAiService {

    static final String SYSTEM_PROMPT = "Kamu adalah asisten pencatat keuangan pribadi. "
            + "Ubah catatan pengguna menjadi array JSON transaksi. "
            + "Balas HANYA dengan array JSON tanpa teks lain dan tanpa markdown. "
            + "Setiap elemen berbentuk {\"description\": string, \"amount\": bilangan bulat positif dalam rupiah, "
            + "\"type\": \"INCOME\" untuk pemasukan atau \"EXPENSE\" untuk pengeluaran}.";

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient client;

    public OpenAiFinanceService(String endpoint, String apiKey, String model) {
        this.endpoint = Objects.toString(endpoint, "").trim().replaceAll("/+$", "");
        this.apiKey = Objects.toString(apiKey, "").trim();
        this.model = Objects.toString(model, "").trim();
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (endpoint.isEmpty() || apiKey.isEmpty() || model.isEmpty()) {
            throw new DomainException("OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL belum diisi di .env");
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint + "/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(buildBody(model, prompt)))
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi layanan AI", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan ke layanan AI dibatalkan", e);
        }
        if (response.statusCode() / 100 != 2) {
            throw new DomainException("Layanan AI mengembalikan status " + response.statusCode());
        }
        try {
            return parseResponse(response.body());
        } catch (RuntimeException e) {
            throw new DomainException("Respons layanan AI tidak dapat dibaca", e);
        }
    }

    static String buildBody(String model, String prompt) {
        return "{\"model\":" + MiniJson.quote(model)
                + ",\"messages\":[{\"role\":\"system\",\"content\":" + MiniJson.quote(SYSTEM_PROMPT)
                + "},{\"role\":\"user\",\"content\":" + MiniJson.quote(prompt) + "}]}";
    }

    @SuppressWarnings("unchecked")
    static List<AiGeneratedTransaction> parseResponse(String body) {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(body);
        List<Object> choices = (List<Object>) root.get("choices");
        Map<String, Object> message = (Map<String, Object>) ((Map<String, Object>) choices.get(0)).get("message");
        String content = (String) message.get("content");
        int start = content.indexOf('[');
        int end = content.lastIndexOf(']');
        List<Object> items = (List<Object>) MiniJson.parse(content.substring(start, end + 1));
        return items.stream().map(item -> toTransaction((Map<String, Object>) item)).toList();
    }

    private static AiGeneratedTransaction toTransaction(Map<String, Object> item) {
        String description = String.valueOf(item.get("description")).trim();
        long amount = Math.abs(((Number) item.get("amount")).longValue());
        TransactionType type = TransactionType.valueOf(String.valueOf(item.get("type")).trim().toUpperCase(Locale.ROOT));
        return new AiGeneratedTransaction(description, amount, type);
    }
}
