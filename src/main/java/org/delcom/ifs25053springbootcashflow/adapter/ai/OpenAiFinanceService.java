package org.delcom.ifs25053springbootcashflow.adapter.ai;

import org.delcom.ifs25053springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IFinanceAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class OpenAiFinanceService implements IFinanceAiService {
    private static final String SYSTEM = "Kamu adalah asisten pencatat keuangan pribadi. Ubah teks pengguna "
            + "menjadi JSON array berisi objek {\"description\": string, \"amount\": bilangan bulat rupiah positif, "
            + "\"type\": \"INCOME\" atau \"EXPENSE\"}. Balas HANYA dengan JSON array tanpa penjelasan lain.";

    private final HttpClient client = HttpClient.newHttpClient();
    private final String endpoint;
    private final String key;
    private final String model;

    public OpenAiFinanceService(String endpoint, String key, String model) {
        this.endpoint = endpoint;
        this.key = key;
        this.model = model;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        String body = "{\"model\":" + Json.quote(model) + ",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":" + Json.quote(SYSTEM) + "},"
                + "{\"role\":\"user\",\"content\":" + Json.quote(prompt) + "}]}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint.replaceAll("/+$", "") + "/chat/completions"))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + key)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new DomainException("Gagal menghubungi layanan AI: " + e.getMessage());
        }
        if (response.statusCode() != 200) {
            throw new DomainException("Layanan AI mengembalikan status " + response.statusCode());
        }
        String content = content(Json.parse(response.body()));
        int from = content.indexOf('[');
        int to = content.lastIndexOf(']');
        if (from < 0 || to < from) throw new DomainException("Respons AI tidak berisi daftar transaksi");
        List<?> items = (List<?>) Json.parse(content.substring(from, to + 1));
        List<AiGeneratedTransaction> result = new ArrayList<>();
        for (Object o : items) toItem(o).ifPresent(result::add);
        if (result.isEmpty()) throw new DomainException("AI tidak menghasilkan transaksi yang valid");
        return result;
    }

    private static String content(Object root) throws DomainException {
        if (root instanceof Map<?, ?> r && r.get("choices") instanceof List<?> choices && !choices.isEmpty()
                && choices.get(0) instanceof Map<?, ?> choice && choice.get("message") instanceof Map<?, ?> msg
                && msg.get("content") instanceof String text) {
            return text;
        }
        throw new DomainException("Format respons AI tidak dikenali");
    }

    private static Optional<AiGeneratedTransaction> toItem(Object o) {
        if (!(o instanceof Map<?, ?> m)) return Optional.empty();
        String desc = m.get("description") instanceof String d ? d.trim() : "";
        long amount = m.get("amount") instanceof Number n ? Math.round(n.doubleValue()) : 0;
        String type = String.valueOf(m.get("type")).trim().toUpperCase(Locale.ROOT);
        if (desc.isEmpty() || amount <= 0 || !(type.equals("INCOME") || type.equals("EXPENSE"))) {
            return Optional.empty();
        }
        return Optional.of(new AiGeneratedTransaction(desc, amount, TransactionType.valueOf(type)));
    }
}