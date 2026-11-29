package org.delcom.ifs25021springbootcashflow.adapter;

import org.delcom.ifs25021springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25021springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25021springbootcashflow.domain.entity.Role;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest {
    @Test
    void crudGenerikLewatTransactionRepository() throws Exception {
        TransactionRepository repo = new TransactionRepository();
        Transaction a = repo.save(1, "A", 10L, TransactionType.INCOME, null);
        Transaction b = repo.save(2, "B", 20L, TransactionType.EXPENSE, "b.png");
        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
        assertEquals(2, repo.findAll().size());
        assertSame(a, repo.findById(1).orElseThrow());
        assertTrue(repo.findById(9).isEmpty());
        assertEquals(1, repo.findByUserId(2).size());
        assertEquals(1, repo.findBy(t -> t.getAmount() > 15).size());

        a.setDescription("A2");
        repo.save(a); // update, id tetap
        assertEquals(2, repo.findAll().size());
        assertEquals("A2", repo.findById(1).orElseThrow().getDescription());

        Transaction explicit = new Transaction(10, 1, "X", 5, TransactionType.INCOME, null, java.time.LocalDateTime.now());
        repo.save(explicit);
        assertEquals(11, repo.save(1, "Y", 1L, TransactionType.INCOME, null).getId());

        repo.deleteById(1);
        assertTrue(repo.findById(1).isEmpty());
        EntityNotFoundException e = assertThrows(EntityNotFoundException.class, () -> repo.deleteById(1));
        assertEquals("Transaksi dengan ID 1 tidak ditemukan", e.getMessage());
    }

    @Test
    void userRepository() throws Exception {
        UserRepository repo = new UserRepository();
        User u = repo.save(new User(0, "budi", "h", "Budi", Role.USER, null));
        assertEquals(1, u.getId());
        assertTrue(repo.findByUsername("budi").isPresent());
        assertTrue(repo.findByUsername("zzz").isEmpty());
        assertEquals("Baru", repo.updateProfile(1, "Baru", "h2").getFullName());
        assertEquals("h2", repo.findById(1).orElseThrow().getPasswordHash());
        assertEquals("p.png", repo.updatePhoto(1, "p.png").getPhotoPath());
        assertThrows(EntityNotFoundException.class, () -> repo.updateProfile(5, "x", "y"));
        assertThrows(EntityNotFoundException.class, () -> repo.updatePhoto(5, "x"));
        repo.deleteById(1);
        assertThrows(EntityNotFoundException.class, () -> repo.deleteById(1));
    }
}
