package org.delcom.ifs25021springbootcashflow.domain;

import org.delcom.ifs25021springbootcashflow.domain.entity.*;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 1, 10, 0);

    private static Transaction tx(int id, String d, long amount, TransactionType type, LocalDateTime at) {
        return new Transaction(id, 1, d, amount, type, null, at);
    }

    @Test
    void transactionAksesorDanNilaiBertanda() {
        Transaction t = tx(1, "Gaji", 100, TransactionType.INCOME, T0);
        assertEquals(1, t.getId());
        assertEquals(1, t.getUserId());
        assertEquals("Gaji", t.getDescription());
        assertEquals(100L, t.getAmount());
        assertEquals(TransactionType.INCOME, t.getType());
        assertEquals(T0, t.getCreatedAt());
        assertEquals(100L, t.signedAmount());
        t.setType(TransactionType.EXPENSE);
        assertEquals(-100L, t.signedAmount());
        t.setId(9);
        t.setDescription("Baru");
        t.setAmount(7);
        assertEquals(9, t.getId());
        assertEquals("Baru", t.getDescription());
        assertEquals(7L, t.getAmount());
        assertEquals(TransactionType.EXPENSE, t.getType());
    }

    @Test
    void transactionBukti() {
        Transaction t = tx(1, "x", 1, TransactionType.INCOME, T0);
        assertFalse(t.hasProof());
        t.setProofPath("  ");
        assertFalse(t.hasProof());
        t.setProofPath("a.png");
        assertTrue(t.hasProof());
        assertEquals("a.png", t.getProofPath());
    }

    @Test
    void userAksesor() {
        User u = new User(1, "bud", "h", "Budi", Role.USER, null);
        assertFalse(u.isAdmin());
        assertEquals(1, u.getId());
        assertEquals("bud", u.getUsername());
        assertEquals("h", u.getPasswordHash());
        assertEquals("Budi", u.getFullName());
        assertEquals(Role.USER, u.getRole());
        assertNull(u.getPhotoPath());
        u.setId(2);
        u.setPasswordHash("h2");
        u.setFullName("Budi S");
        u.setPhotoPath("p.png");
        assertEquals(2, u.getId());
        assertEquals("h2", u.getPasswordHash());
        assertEquals("Budi S", u.getFullName());
        assertEquals("p.png", u.getPhotoPath());
        assertTrue(new User(3, "a", "h", "A", Role.ADMIN, null).isAdmin());
    }

    @Test
    void sortOptionMengurutkan() {
        Transaction a = tx(1, "beta", 300, TransactionType.INCOME, T0);
        Transaction b = tx(2, "Alfa", 100, TransactionType.EXPENSE, T0.plusHours(1));
        Transaction c = tx(3, "gamma", 200, TransactionType.EXPENSE, T0.plusHours(1));
        assertEquals(List.of(c, b, a), sorted(SortOption.NEWEST_FIRST, a, b, c));
        assertEquals(List.of(a, b, c), sorted(SortOption.OLDEST_FIRST, c, b, a));
        assertEquals(List.of(a, c, b), sorted(SortOption.AMOUNT_HIGHEST, b, c, a));
        assertEquals(List.of(b, c, a), sorted(SortOption.AMOUNT_LOWEST, a, c, b));
        assertEquals(List.of(b, a, c), sorted(SortOption.DESCRIPTION_AZ, c, a, b));
        assertEquals("Terbaru", SortOption.NEWEST_FIRST.label());
        assertEquals(5, SortOption.values().length);
        assertEquals(SortOption.NEWEST_FIRST, SortOption.valueOf("NEWEST_FIRST"));
    }

    private static List<Transaction> sorted(SortOption o, Transaction... items) {
        List<Transaction> l = new ArrayList<>(List.of(items));
        l.sort(o.comparator());
        return l;
    }

    @Test
    void filterTipe() {
        Transaction in = tx(1, "a", 1, TransactionType.INCOME, T0);
        Transaction out = tx(2, "b", 1, TransactionType.EXPENSE, T0);
        assertTrue(TransactionTypeFilter.ALL.matches(in) && TransactionTypeFilter.ALL.matches(out));
        assertTrue(TransactionTypeFilter.INCOME.matches(in));
        assertFalse(TransactionTypeFilter.INCOME.matches(out));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(out));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(in));
        assertEquals("Semua", TransactionTypeFilter.ALL.label());
        assertEquals(3, TransactionTypeFilter.values().length);
        assertEquals(TransactionTypeFilter.ALL, TransactionTypeFilter.valueOf("ALL"));
    }

    @Test
    void enumDanRecord() {
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
        assertEquals(TransactionType.INCOME, TransactionType.valueOf("INCOME"));
        assertEquals(2, TransactionType.values().length);
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(2, Role.values().length);
        AiGeneratedTransaction ai = new AiGeneratedTransaction("x", 5, TransactionType.INCOME);
        assertEquals("x", ai.description());
        assertEquals(5L, ai.amount());
        assertEquals(TransactionType.INCOME, ai.type());
    }

    @Test
    void exception() {
        Throwable cause = new RuntimeException("c");
        DomainException d = new DomainException("m", cause);
        assertEquals("m", d.getMessage());
        assertSame(cause, d.getCause());
        assertEquals("User dengan ID 5 tidak ditemukan", new EntityNotFoundException("User", 5).getMessage());
        assertEquals("v", new ValidationException("v").getMessage());
    }

    @Test
    void passwordHasher() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", PasswordHasher.hash("abc"));
        assertTrue(PasswordHasher.matches("abc", PasswordHasher.hash("abc")));
        assertFalse(PasswordHasher.matches("abd", PasswordHasher.hash("abc")));
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> PasswordHasher.hash("abc", "TIDAK-ADA"));
        assertEquals("TIDAK-ADA tidak tersedia", e.getMessage());
    }
}
