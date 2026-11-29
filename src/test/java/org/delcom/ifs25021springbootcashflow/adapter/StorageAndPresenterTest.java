package org.delcom.ifs25021springbootcashflow.adapter;

import org.delcom.ifs25021springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StorageAndPresenterTest {
    @Test
    void fileStorageMenyimpanFileValid() throws Exception {
        Path dir = Files.createTempDirectory("uploads").resolve("sub");
        FileStorage storage = new FileStorage(dir.toString());
        assertTrue(Files.isDirectory(storage.getUploadDir()));
        String name = storage.store("Foto.PNG", new byte[]{1, 2, 3});
        assertTrue(name.endsWith(".png"));
        assertEquals(3L, Files.size(storage.getUploadDir().resolve(name)));
        assertEquals("/uploads/" + name, storage.urlOf(name));
    }

    @Test
    void fileStorageDelete() throws Exception {
        FileStorage storage = new FileStorage(Files.createTempDirectory("uploads").toString());
        String name = storage.store("a.png", new byte[]{1});
        assertTrue(storage.delete("../../" + name)); // path traversal dinetralkan ke nama file saja
        assertFalse(storage.delete(name));            // sudah tidak ada
        Path sub = storage.getUploadDir().resolve("folder");
        Files.createDirectories(sub);
        Files.write(sub.resolve("isi.txt"), new byte[]{1});
        assertFalse(storage.delete("folder"));        // folder tidak kosong -> IOException -> false
    }

    @Test
    void fileStorageValidasi() throws Exception {
        FileStorage storage = new FileStorage(Files.createTempDirectory("uploads").toString());
        assertThrows(ValidationException.class, () -> storage.store("a.exe", new byte[]{1}));
        assertThrows(ValidationException.class, () -> storage.store("tanpa-ekstensi", new byte[]{1}));
        assertThrows(ValidationException.class, () -> storage.store(null, new byte[]{1}));
        assertThrows(ValidationException.class, () -> storage.store("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> storage.store("a.png", null));
        assertThrows(ValidationException.class,
                () -> storage.store("a.png", new byte[(int) FileStorage.MAX_BYTES + 1]));
    }

    @Test
    void fileStorageKegagalanIo() throws Exception {
        Path file = Files.createTempFile("bukanfolder", ".txt");
        assertThrows(DomainException.class, () -> new FileStorage(file.toString()));

        Path dir = Files.createTempDirectory("uploads");
        FileStorage storage = new FileStorage(dir.toString());
        Files.delete(dir);
        assertThrows(DomainException.class, () -> storage.store("a.png", new byte[]{1}));
    }

    @Test
    void presenterFormat() {
        FinancePresenter p = new FinancePresenter();
        assertEquals("Rp 1,000,000.00", p.formatMoney(1_000_000));
        assertEquals("Rp 0.00", p.formatMoney(0));
        assertEquals("-Rp 2,500.00", p.formatMoney(-2500));
        assertEquals("Saldo: Rp 4,975,000.00", p.formatBalance(4_975_000));
        Transaction t = new Transaction(3, 1, "Gaji", 1_000_000, TransactionType.INCOME, null,
                LocalDateTime.of(2026, 11, 27, 9, 5));
        assertEquals("[3] Gaji | Rp 1,000,000.00 | [Pemasukan]", p.formatTransaction(t));
        assertEquals("27-11-2026 09:05", p.formatDate(t.getCreatedAt()));
        assertEquals("Transaksi ditambahkan: [3] Gaji | Rp 1,000,000.00 | [Pemasukan]", p.addedMessage(t));
        assertEquals("Transaksi 3 dihapus", p.deletedMessage(3));
        assertEquals("2 transaksi dari AI berhasil disimpan", p.generatedMessage(2));
    }
}
