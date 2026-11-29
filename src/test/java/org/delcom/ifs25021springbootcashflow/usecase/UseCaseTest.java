package org.delcom.ifs25021springbootcashflow.usecase;

import org.delcom.ifs25021springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25021springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25021springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25021springbootcashflow.domain.entity.*;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IFinanceAiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UseCaseTest {
    private UserRepository users;
    private TransactionRepository txs;
    private AuthUseCase auth;
    private UserUseCase userUc;
    private FinanceUseCase finance;
    private FinanceAiUseCase ai;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        txs = new TransactionRepository();
        auth = new AuthUseCase(users, "admin", "rahasia");
        userUc = new UserUseCase(users);
        finance = new FinanceUseCase(txs);
        ai = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
    }

    private static void invalid(String msg, org.junit.jupiter.api.function.Executable e) {
        ValidationException ex = assertThrows(ValidationException.class, e);
        assertTrue(ex.getMessage().contains(msg), ex.getMessage());
    }

    // ---- Auth ----
    @Test
    void registerDanLogin() throws Exception {
        User u = auth.register("  budi ", "pass1", " Budi S ");
        assertTrue(u.getId() > 0);
        assertEquals("budi", u.getUsername());
        assertEquals("Budi S", u.getFullName());
        assertEquals(Role.USER, u.getRole());
        assertEquals(PasswordHasher.hash("pass1"), u.getPasswordHash());
        assertEquals(u.getId(), auth.login("budi", "pass1").getId());
    }

    @Test
    void registerValidasi() throws Exception {
        invalid("Username minimal", () -> auth.register("ab", "pass1", "A"));
        invalid("Username minimal", () -> auth.register(null, "pass1", "A"));
        invalid("Nama lengkap", () -> auth.register("abc", "pass1", " "));
        invalid("Password minimal", () -> auth.register("abc", "123", "A"));
        invalid("Password minimal", () -> auth.register("abc", null, "A"));
        auth.register("abc", "pass1", "A");
        invalid("sudah digunakan", () -> auth.register("abc", "pass1", "B"));
    }

    @Test
    void loginGagal() throws Exception {
        auth.register("abc", "pass1", "A");
        invalid("salah", () -> auth.login("abc", "salah"));
        invalid("salah", () -> auth.login("abc", null));
        invalid("salah", () -> auth.login("zzz", "pass1"));
        invalid("salah", () -> auth.login(null, "pass1"));
    }

    @Test
    void seedAdminHanyaSekali() throws Exception {
        auth.ensureRootAdmin();
        auth.ensureRootAdmin();
        assertEquals(1, users.findAll().size());
        User admin = auth.login("admin", "rahasia");
        assertTrue(admin.isAdmin());
    }

    // ---- User ----
    @Test
    void userUseCase() throws Exception {
        User u = auth.register("abc", "pass1", "A");
        assertEquals(1, userUc.listUsers().size());
        assertEquals("A", userUc.getUser(u.getId()).getFullName());
        assertThrows(EntityNotFoundException.class, () -> userUc.getUser(99));

        User same = userUc.updateProfile(u.getId(), " Nama Baru ", "  ");
        assertEquals("Nama Baru", same.getFullName());
        assertEquals(PasswordHasher.hash("pass1"), same.getPasswordHash());
        User changed = userUc.updateProfile(u.getId(), "Nama Baru", "baru123");
        assertEquals(PasswordHasher.hash("baru123"), changed.getPasswordHash());
        invalid("Nama lengkap", () -> userUc.updateProfile(u.getId(), " ", null));
        invalid("Password minimal", () -> userUc.updateProfile(u.getId(), "A", "123"));
        assertThrows(EntityNotFoundException.class, () -> userUc.updateProfile(99, "A", null));

        assertEquals("f.png", userUc.updatePhoto(u.getId(), "f.png").getPhotoPath());
        assertThrows(EntityNotFoundException.class, () -> userUc.updatePhoto(99, "f.png"));
    }

    // ---- Finance ----
    @Test
    void parseAmount() throws Exception {
        assertEquals(1500L, FinanceUseCase.parseAmount(" 1500 "));
        invalid("angka", () -> FinanceUseCase.parseAmount("abc"));
        invalid("angka", () -> FinanceUseCase.parseAmount("-5"));
        invalid("angka", () -> FinanceUseCase.parseAmount("1,000"));
        invalid("angka", () -> FinanceUseCase.parseAmount(null));
        invalid("angka", () -> FinanceUseCase.parseAmount(""));
    }

    @Test
    void tambahTransaksi() throws Exception {
        Transaction t = finance.addTransaction(1, " Gaji ", "5000000", TransactionType.INCOME, " ");
        assertEquals("Gaji", t.getDescription());
        assertEquals(5_000_000L, t.getAmount());
        assertNull(t.getProofPath());
        Transaction p = finance.addTransaction(1, "Beli", 100L, TransactionType.EXPENSE, "b.png");
        assertEquals("b.png", p.getProofPath());
        Transaction q = finance.addTransaction(1, "Beli", 100L, TransactionType.EXPENSE, null);
        assertNull(q.getProofPath());
    }

    @Test
    void tambahTransaksiValidasi() {
        invalid("ID tidak valid", () -> finance.addTransaction(0, "x", 1L, TransactionType.INCOME, null));
        invalid("Keterangan", () -> finance.addTransaction(1, " ", 1L, TransactionType.INCOME, null));
        invalid("Keterangan", () -> finance.addTransaction(1, null, 1L, TransactionType.INCOME, null));
        invalid("lebih dari 0", () -> finance.addTransaction(1, "x", 0L, TransactionType.INCOME, null));
        invalid("lebih dari 0", () -> finance.addTransaction(1, "x", "0", TransactionType.INCOME, null));
        invalid("Tipe", () -> finance.addTransaction(1, "x", 1L, null, null));
        invalid("angka", () -> finance.addTransaction(1, "x", "abc", TransactionType.INCOME, null));
    }

    @Test
    void daftarFilterUrutDanRingkasan() throws Exception {
        Transaction a = finance.addTransaction(1, "Gaji bulan ini", 1000L, TransactionType.INCOME, null);
        Transaction b = finance.addTransaction(1, "Makan", 200L, TransactionType.EXPENSE, null);
        Transaction c = finance.addTransaction(1, "Bonus", 500L, TransactionType.INCOME, null);
        finance.addTransaction(2, "Milik orang lain", 999L, TransactionType.INCOME, null);

        assertEquals(List.of(c, b, a), finance.listTransactions(1, null, null, null));
        assertEquals(List.of(c, a), finance.listTransactions(1, "", TransactionTypeFilter.INCOME, SortOption.NEWEST_FIRST));
        assertEquals(List.of(b), finance.listTransactions(1, " MAKAN ", TransactionTypeFilter.ALL, null));
        assertEquals(List.of(a, c), finance.listTransactions(1, null, TransactionTypeFilter.INCOME, SortOption.AMOUNT_HIGHEST));
        invalid("ID tidak valid", () -> finance.listTransactions(0, null, null, null));

        FinanceUseCase.Summary s = finance.getSummary(1);
        assertEquals(3, s.count());
        assertEquals(1500L, s.income());
        assertEquals(200L, s.expense());
        assertEquals(1300L, s.balance());
        assertEquals(1300L, finance.getBalance(1));
        assertEquals(0L, finance.getBalance(77));
        invalid("ID tidak valid", () -> finance.getSummary(-1));
    }

    @Test
    void ambilHapusDanBukti() throws Exception {
        Transaction a = finance.addTransaction(1, "A", 10L, TransactionType.INCOME, null);
        assertSame(a, finance.getTransaction(1, a.getId()));
        invalid("bukan milik", () -> finance.getTransaction(2, a.getId()));
        invalid("ID tidak valid", () -> finance.getTransaction(0, a.getId()));
        invalid("ID tidak valid", () -> finance.getTransaction(1, 0));
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(1, 99));

        assertEquals("x.png", finance.updateProof(1, a.getId(), "x.png").getProofPath());
        invalid("bukan milik", () -> finance.updateProof(2, a.getId(), "y.png"));

        invalid("bukan milik", () -> finance.deleteTransaction(2, a.getId()));
        finance.deleteTransaction(1, a.getId());
        assertEquals(0, finance.listTransactions(1, null, null, null).size());
        assertThrows(EntityNotFoundException.class, () -> finance.deleteTransaction(1, a.getId()));
    }

    // ---- AI ----
    @Test
    void generateDanSimpan() throws Exception {
        List<AiGeneratedTransaction> items = ai.generateTransactions("  gaji 5 juta  ");
        assertEquals(2, items.size());
        invalid("Prompt wajib", () -> ai.generateTransactions("  "));
        invalid("Prompt wajib", () -> ai.generateTransactions(null));

        List<Transaction> saved = ai.saveGeneratedTransactions(1, items);
        assertEquals(2, saved.size());
        assertEquals(2, finance.listTransactions(1, null, null, null).size());
        invalid("Tidak ada transaksi", () -> ai.saveGeneratedTransactions(1, List.of()));
        invalid("Tidak ada transaksi", () -> ai.saveGeneratedTransactions(1, null));
        invalid("lebih dari 0", () -> ai.saveGeneratedTransactions(1,
                List.of(new AiGeneratedTransaction("x", 0, TransactionType.INCOME))));
    }

    @Test
    void kegagalanPortAiDiteruskan() {
        IFinanceAiService broken = p -> { throw new DomainException("AI mati"); };
        FinanceAiUseCase uc = new FinanceAiUseCase(broken, finance);
        DomainException e = assertThrows(DomainException.class, () -> uc.generateTransactions("halo"));
        assertEquals("AI mati", e.getMessage());
    }
}
