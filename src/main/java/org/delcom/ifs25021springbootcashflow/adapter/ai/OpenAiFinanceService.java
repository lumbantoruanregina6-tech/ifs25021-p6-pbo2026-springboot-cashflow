package org.delcom.ifs25021springbootcashflow.adapter.ai;

import org.delcom.ifs25021springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IFinanceAiService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Adapter HTTP ke API OpenAI-compatible (OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL). */
public class OpenAiFinanceService implements IFinanceAiService {

    /** Port kecil agar HTTP bisa diganti saat tes. */
    @FunctionalInterface
    public interface HttpSender {
        String post(String url, String apiKey, String jsonBody) throws IOException, InterruptedException;
    }

    static final String SYSTEM_PROMPT = "Kamu asisten pencatat keuangan. Ubah teks pengguna menjadi daftar transaksi. "
            + "Balas HANYA dengan JSON array, tanpa teks lain. Setiap elemen: "
            + "{\"description\": string, \"amount\": bilangan bulat positif dalam rupiah, "
            + "\"type\": \"INCOME\" atau \"EXPENSE\"}.";

    private static final String STR = "\"((?:\\\\.|[^\"\\\\])*)\"";
    private static final Pattern CONTENT = Pattern.compile("\"content\"\\s*:\\s*" + STR, Pattern.DOTALL);
    private static final Pattern OBJECT = Pattern.compile("\\{[^{}]*\\}");
    private static final Pattern DESCRIPTION = Pattern.compile("\"description\"\\s*:\\s*" + STR, Pattern.DOTALL);
    private static final Pattern AMOUNT = Pattern.compile("\"amount\"\\s*:\\s*\"?(\\d{1,15})(?:\\.\\d+)?\"?");
    private static final Pattern TYPE = Pattern.compile("\"type\"\\s*:\\s*\"([^\"]*)\"");

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpSender sender;

    public OpenAiFinanceService(String endpoint, String apiKey, String model) {
        this(endpoint, apiKey, model, new HttpClientSender());
    }

    public OpenAiFinanceService(String endpoint, String apiKey, String model, HttpSender sender) {
        this.endpoint = Objects.toString(endpoint, "").trim();
        this.apiKey = Objects.toString(apiKey, "").trim();
        this.model = Objects.toString(model, "").trim();
        this.sender = sender;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (endpoint.isEmpty() || apiKey.isEmpty() || model.isEmpty()) {
            throw new DomainException("Konfigurasi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL belum lengkap");
        }
        String url = endpoint.replaceAll("/+$", "") + "/chat/completions";
        String body = "{\"model\":\"" + escape(model) + "\",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + escape(SYSTEM_PROMPT) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + escape(prompt) + "\"}]}";
        String response;
        try {
            response = sender.post(url, apiKey, body);
        } catch (IOException e) {
            throw new DomainException("Gagal menghubungi layanan AI: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan", e);
        }
        return parseTransactions(response);
    }

    /** Ambil choices[0].message.content lalu ubah JSON array di dalamnya menjadi transaksi. */
    static List<AiGeneratedTransaction> parseTransactions(String response) throws DomainException {
        Matcher content = CONTENT.matcher(Objects.toString(response, ""));
        if (!content.find()) throw new DomainException("Respons AI tidak valid");
        String text = unescape(content.group(1));
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start < 0 || end < start) throw new DomainException("Respons AI tidak berisi daftar transaksi");
        List<AiGeneratedTransaction> result = new ArrayList<>();
        Matcher objects = OBJECT.matcher(text.substring(start, end + 1));
        while (objects.find()) {
            String obj = objects.group();
            Matcher d = DESCRIPTION.matcher(obj);
            Matcher a = AMOUNT.matcher(obj);
            Matcher t = TYPE.matcher(obj);
            if (!(d.find() && a.find() && t.find())) continue;
            String description = unescape(d.group(1)).trim();
            long amount = Long.parseLong(a.group(1));
            TransactionType type = parseType(t.group(1));
            if (description.isEmpty() || amount <= 0 || type == null) continue;
            result.add(new AiGeneratedTransaction(description, amount, type));
        }
        if (result.isEmpty()) throw new DomainException("AI tidak menghasilkan transaksi yang valid");
        return result;
    }

    static TransactionType parseType(String raw) {
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "INCOME", "PEMASUKAN" -> TransactionType.INCOME;
            case "EXPENSE", "PENGELUARAN" -> TransactionType.EXPENSE;
            default -> null;
        };
    }

    static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : Objects.toString(s, "").toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.toString();
    }

    static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                sb.append(c);
                continue;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'u' -> {
                    if (i + 4 < s.length() && s.substring(i + 1, i + 5).matches("[0-9a-fA-F]{4}")) {
                        sb.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16));
                        i += 4;
                    } else {
                        sb.append('u');
                    }
                }
                default -> sb.append(n);
            }
        }
        return sb.toString();
    }
}
