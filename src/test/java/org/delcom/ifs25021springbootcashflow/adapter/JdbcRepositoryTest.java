package org.delcom.ifs25021springbootcashflow.adapter;

import org.delcom.ifs25021springbootcashflow.TestDataSource;
import org.delcom.ifs25021springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25021springbootcashflow.domain.entity.Role;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tes JDBC memakai H2 in-memory (mode PostgreSQL). */
class JdbcRepositoryTest {
    private DataSource ds;
    private JdbcUserRepository users;
    private JdbcTransactionRepository txs;

    @BeforeEach
    void setUp() throws Exception {
        ds = TestDataSource.h2();
        new SchemaInitializer(ds).initialize();
        new SchemaInitializer(ds).initialize(); // idempotent (IF NOT EXISTS)
        users = new JdbcUserRepository(ds);
        txs = new JdbcTransactionRepository(ds);
    }

    private User newUser(String username) throws Exception {
        return users.save(new User(0, username, "hash", "Nama " + username, Role.USER, null));
    }

    @Test
    void userCrud() throws Exception {
        User u = newUser("budi");
        assertTrue(u.getId() > 0);
        assertEquals("budi", users.findById(u.getId()).orElseThrow().getUsername());
        assertEquals(Role.USER, users.findByUsername("budi").orElseThrow().getRole());
        assertTrue(users.findByUsername("zzz").isEmpty());
        assertTrue(users.findById(999).isEmpty());

        newUser("ani");
        assertEquals(2, users.findAll().size());
        assertEquals(1, users.findBy(x -> x.getUsername().startsWith("a")).size());

        u.setFullName("Budi Baru");
        u.setPhotoPath("p.png");
        users.save(u); // update
        assertEquals("Budi Baru", users.findById(u.getId()).orElseThrow().getFullName());
        assertEquals("p.png", users.findById(u.getId()).orElseThrow().getPhotoPath());
        assertThrows(EntityNotFoundException.class,
                () -> users.save(new User(999, "x", "h", "X", Role.USER, null)));

        assertEquals("N2", users.updateProfile(u.getId(), "N2", "h2").getFullName());
        assertEquals("h2", users.findById(u.getId()).orElseThrow().getPasswordHash());
        assertEquals("q.png", users.updatePhoto(u.getId(), "q.png").getPhotoPath());
        assertThrows(EntityNotFoundException.class, () -> users.updateProfile(999, "x", "y"));
        assertThrows(EntityNotFoundException.class, () -> users.updatePhoto(999, "x"));

        users.deleteById(u.getId());
        assertTrue(users.findById(u.getId()).isEmpty());
        assertThrows(EntityNotFoundException.class, () -> users.deleteById(u.getId()));
    }

    @Test
    void usernameGandaDitolakDatabase() throws Exception {
        newUser("budi");
        assertThrows(DomainException.class, () -> newUser("budi"));
    }

    @Test
    void transactionCrudDanUrutanTerbaru() throws Exception {
        User u = newUser("budi");
        Transaction a = txs.save(u.getId(), "Pertama", 1000L, TransactionType.INCOME, null);
        Transaction b = txs.save(u.getId(), "Kedua", 250L, TransactionType.EXPENSE, "b.png");
        assertTrue(a.getId() > 0 && b.getId() > a.getId());

        List<Transaction> mine = txs.findByUserId(u.getId());
        assertEquals(2, mine.size());
        assertEquals("Kedua", mine.get(0).getDescription()); // terbaru di atas
        assertEquals(TransactionType.EXPENSE, mine.get(0).getType());
        assertEquals("b.png", mine.get(0).getProofPath());
        assertNull(mine.get(1).getProofPath());
        assertEquals(0, txs.findByUserId(999).size());

        assertEquals(2, txs.findAll().size());
        assertEquals(1, txs.findBy(t -> t.getAmount() > 500).size());
        assertEquals("Pertama", txs.findById(a.getId()).orElseThrow().getDescription());
        assertTrue(txs.findById(999).isEmpty());

        a.setDescription("Diubah");
        a.setAmount(77);
        a.setType(TransactionType.EXPENSE);
        a.setProofPath("x.png");
        txs.save(a);
        Transaction reloaded = txs.findById(a.getId()).orElseThrow();
        assertEquals("Diubah", reloaded.getDescription());
        assertEquals(77L, reloaded.getAmount());
        assertEquals("x.png", reloaded.getProofPath());

        Transaction fresh = new Transaction(0, u.getId(), "Baru", 5, TransactionType.INCOME, null, LocalDateTime.now());
        txs.save(fresh);
        assertTrue(fresh.getId() > 0);
        assertThrows(EntityNotFoundException.class,
                () -> txs.save(new Transaction(999, u.getId(), "x", 1, TransactionType.INCOME, null, LocalDateTime.now())));

        txs.deleteById(a.getId());
        assertTrue(txs.findById(a.getId()).isEmpty());
        assertThrows(EntityNotFoundException.class, () -> txs.deleteById(a.getId()));
    }

    @Test
    void transaksiDenganUserTidakAdaDitolakForeignKey() {
        assertThrows(DomainException.class,
                () -> txs.save(999, "x", 1L, TransactionType.INCOME, null));
    }

    @Test
    void kegagalanKoneksiDibungkusDomainException() {
        DataSource broken = TestDataSource.broken();
        DomainException e = assertThrows(DomainException.class, () -> new SchemaInitializer(broken).initialize());
        assertTrue(e.getMessage().startsWith("Gagal membuat skema database"));
        JdbcUserRepository u = new JdbcUserRepository(broken);
        JdbcTransactionRepository t = new JdbcTransactionRepository(broken);
        assertTrue(assertThrows(DomainException.class, u::findAll).getMessage().startsWith("Kesalahan database"));
        assertThrows(DomainException.class, () -> u.findByUsername("x"));
        assertThrows(DomainException.class, () -> t.findByUserId(1));
        // insert (kunci hasil) dan update juga harus dibungkus
        assertThrows(DomainException.class, () -> u.save(new User(0, "x", "h", "X", Role.USER, null)));
        assertThrows(DomainException.class, () -> t.save(1, "x", 1L, TransactionType.INCOME, null));
    }
}
