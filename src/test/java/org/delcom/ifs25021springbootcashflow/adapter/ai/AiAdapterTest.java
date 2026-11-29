package org.delcom.ifs25021springbootcashflow.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25021springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiAdapterTest {
    /** Isi balasan model (teks JSON array, dibungkus code fence seperti yang sering dilakukan LLM). */
    private static final String INNER = "```json\n[{\"description\":\"Gaji \\\"Utama\\\"\",\"amount\":5000000,\"type\":\"INCOME\"},"
            + "{\"description\":\"Makan\\nsiang \\u0041\",\"amount\":\"25000.0\",\"type\":\"pengeluaran\"},"
            + "{\"description\":\"Nol\",\"amount\":0,\"type\":\"INCOME\"},"
            + "{\"description\":\"Tipe aneh\",\"amount\":5,\"type\":\"LAIN\"},"
            + "{\"description\":\" \",\"amount\":5,\"type\":\"INCOME\"},"
            + "{\"description\":\"Tanpa tipe\",\"amount\":5},"
            + "{\"amount\":7,\"type\":\"INCOME\"},"
            + "{\"description\":\"Tanpa jumlah\",\"type\":\"INCOME\"}]\n```";

    /** Bungkus teks model menjadi respons chat completions. */
    private static String response(String inner) {
        return "{\"id\":\"x\",\"choices\":[{\"index\":0,\"message\":{\"role\":\"assistant\",\"content\":\""
                + OpenAiFinanceService.escape(inner) + "\"}}]}";
    }

    private static OpenAiFinanceService service(OpenAiFinanceService.HttpSender sender) {
        return new OpenAiFinanceService("https://x.test/api/v1/", " kunci ", " model-1 ", sender);
    }

    @Test
    void mengirimRequestDanMemparseResponse() throws Exception {
        List<String> captured = new ArrayList<>();
        OpenAiFinanceService svc = service((url, key, body) -> {
            captured.add(url);
            captured.add(key);
            captured.add(body);
            return response(INNER);
        });
        List<AiGeneratedTransaction> out = svc.generateTransactions("gaji \"5 juta\"\n\tmakan\r siang \u0001 a\\b");
        assertEquals("https://x.test/api/v1/chat/completions", captured.get(0));
        assertEquals("kunci", captured.get(1));
        String body = captured.get(2);
        assertTrue(body.contains("\"model\":\"model-1\""));
        assertTrue(body.contains("gaji \\\"5 juta\\\"\\n\\tmakan\\r siang \\u0001 a\\\\b"));

        assertEquals(2, out.size());
        assertEquals("Gaji \"Utama\"", out.get(0).description());
        assertEquals(5_000_000L, out.get(0).amount());
        assertEquals(TransactionType.INCOME, out.get(0).type());
        assertEquals("Makan\nsiang A", out.get(1).description());
        assertEquals(25_000L, out.get(1).amount());
        assertEquals(TransactionType.EXPENSE, out.get(1).type());
    }

    @Test
    void responsTidakValid() {
        assertEquals("Respons AI tidak valid",
                assertThrows(DomainException.class, () -> service((u, k, b) -> "{}").generateTransactions("x")).getMessage());
        assertEquals("Respons AI tidak valid",
                assertThrows(DomainException.class, () -> service((u, k, b) -> null).generateTransactions("x")).getMessage());
        assertTrue(assertThrows(DomainException.class,
                () -> service((u, k, b) -> response("tidak ada array")).generateTransactions("x"))
                .getMessage().contains("daftar transaksi"));
        assertTrue(assertThrows(DomainException.class,
                () -> service((u, k, b) -> response("] terbalik [")).generateTransactions("x"))
                .getMessage().contains("daftar transaksi"));
        assertTrue(assertThrows(DomainException.class,
                () -> service((u, k, b) -> response("[]")).generateTransactions("x"))
                .getMessage().contains("tidak menghasilkan"));
    }

    @Test
    void unescapeKasusTepi() throws Exception {
        // escape tak valid / terpotong (ZZZZ, 12) serta \t, \r, \/ pada nilai description
        String inner = "[{\"description\":\"a\\uZZZZb \\u12 \\t\\r\\/\",\"amount\":1,\"type\":\"INCOME\"}]";
        List<AiGeneratedTransaction> out = service((u, k, b) -> response(inner)).generateTransactions("x");
        assertEquals("auZZZZb u12 \t\r/", out.get(0).description());
    }

    @Test
    void unescapeLangsung() {
        assertEquals("abc\\", OpenAiFinanceService.unescape("abc\\"));
        assertEquals("xu12", OpenAiFinanceService.unescape("x\\u12"));
        assertEquals("A", OpenAiFinanceService.unescape("\\u0041"));
        assertEquals("a\nb\tc\rd\"e", OpenAiFinanceService.unescape("a\\nb\\tc\\rd\\\"e"));
        assertEquals("a\\b\u0001", OpenAiFinanceService.escape("a\\b\u0001").replace("\\\\", "\\").replace("\\u0001", "\u0001"));
    }

    @Test
    void konfigurasiTidakLengkap() {
        OpenAiFinanceService.HttpSender never = (u, k, b) -> { throw new AssertionError("tidak boleh dipanggil"); };
        assertThrows(DomainException.class, () -> new OpenAiFinanceService(null, "k", "m", never).generateTransactions("x"));
        assertThrows(DomainException.class, () -> new OpenAiFinanceService("e", " ", "m", never).generateTransactions("x"));
        DomainException e = assertThrows(DomainException.class,
                () -> new OpenAiFinanceService("e", "k", "", never).generateTransactions("x"));
        assertTrue(e.getMessage().contains("OPENAI_ENDPOINT"));
    }

    @Test
    void kegagalanJaringan() {
        DomainException io = assertThrows(DomainException.class,
                () -> service((u, k, b) -> { throw new IOException("putus"); }).generateTransactions("x"));
        assertTrue(io.getMessage().contains("putus"));

        DomainException interrupted = assertThrows(DomainException.class,
                () -> service((u, k, b) -> { throw new InterruptedException("stop"); }).generateTransactions("x"));
        assertTrue(interrupted.getMessage().contains("dibatalkan"));
        assertTrue(Thread.interrupted()); // bendera interrupt dipulihkan oleh adapter; bersihkan di sini
    }

    @Test
    void konstruktorDefaultMemakaiHttpClient() {
        assertThrows(DomainException.class, () -> new OpenAiFinanceService("", "", "").generateTransactions("x"));
    }

    @Test
    void parseType() {
        assertEquals(TransactionType.INCOME, OpenAiFinanceService.parseType(" income "));
        assertEquals(TransactionType.INCOME, OpenAiFinanceService.parseType("Pemasukan"));
        assertEquals(TransactionType.EXPENSE, OpenAiFinanceService.parseType("EXPENSE"));
        assertEquals(TransactionType.EXPENSE, OpenAiFinanceService.parseType("pengeluaran"));
        assertNull(OpenAiFinanceService.parseType("lain"));
    }

    @Test
    void httpClientSenderTerhadapServerLokal() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        List<String> seen = new ArrayList<>();
        server.createContext("/ok", ex -> {
            seen.add(ex.getRequestHeaders().getFirst("Authorization"));
            seen.add(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = "{\"hasil\":1}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
            ex.close();
        });
        server.createContext("/gagal", ex -> {
            ex.sendResponseHeaders(500, -1);
            ex.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            HttpClientSender sender = new HttpClientSender();
            assertEquals("{\"hasil\":1}", sender.post(base + "/ok", "kunci", "{\"a\":1}"));
            assertEquals("Bearer kunci", seen.get(0));
            assertEquals("{\"a\":1}", seen.get(1));
            IOException e = assertThrows(IOException.class, () -> sender.post(base + "/gagal", "kunci", "{}"));
            assertEquals("HTTP 500", e.getMessage());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void stubAiDeterministik() throws Exception {
        InMemoryFinanceAiService stub = new InMemoryFinanceAiService();
        assertEquals(2, stub.generateTransactions("apa saja").size());
        assertThrows(ValidationException.class, () -> stub.generateTransactions(" "));
        assertThrows(ValidationException.class, () -> stub.generateTransactions(null));
    }
}
