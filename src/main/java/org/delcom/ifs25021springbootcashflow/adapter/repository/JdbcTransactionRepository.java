package org.delcom.ifs25021springbootcashflow.adapter.repository;

import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.repository.ITransactionRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Repository transaksi berbasis JDBC. Urutan default: terbaru di atas. */
public class JdbcTransactionRepository implements ITransactionRepository {
    private static final String SELECT =
            "SELECT id, user_id, description, amount, type, proof_path, created_at FROM transactions";
    private static final String ORDER = " ORDER BY created_at DESC, id DESC";

    private final DataSource ds;

    public JdbcTransactionRepository(DataSource ds) {
        this.ds = ds;
    }

    private static Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(rs.getInt("id"), rs.getInt("user_id"), rs.getString("description"),
                rs.getLong("amount"), TransactionType.valueOf(rs.getString("type")),
                rs.getString("proof_path"), rs.getTimestamp("created_at").toLocalDateTime());
    }

    @Override
    public Transaction save(int userId, String description, long amount, TransactionType type, String proofPath)
            throws DomainException {
        LocalDateTime now = LocalDateTime.now();
        int id = JdbcSupport.insert(ds,
                "INSERT INTO transactions (user_id, description, amount, type, proof_path, created_at) VALUES (?,?,?,?,?,?)",
                ps -> {
                    ps.setInt(1, userId);
                    ps.setString(2, description);
                    ps.setLong(3, amount);
                    ps.setString(4, type.name());
                    ps.setString(5, proofPath);
                    ps.setTimestamp(6, Timestamp.valueOf(now));
                });
        return new Transaction(id, userId, description, amount, type, proofPath, now);
    }

    @Override
    public Transaction save(Transaction t) throws DomainException {
        if (t.getId() <= 0) {
            Transaction created = save(t.getUserId(), t.getDescription(), t.getAmount(), t.getType(), t.getProofPath());
            t.setId(created.getId());
            return t;
        }
        require(t.getId());
        JdbcSupport.update(ds,
                "UPDATE transactions SET description=?, amount=?, type=?, proof_path=? WHERE id=?", ps -> {
                    ps.setString(1, t.getDescription());
                    ps.setLong(2, t.getAmount());
                    ps.setString(3, t.getType().name());
                    ps.setString(4, t.getProofPath());
                    ps.setInt(5, t.getId());
                });
        return t;
    }

    @Override
    public Optional<Transaction> findById(Integer id) throws DomainException {
        return JdbcSupport.query(ds, SELECT + " WHERE id=?", ps -> ps.setInt(1, id),
                JdbcTransactionRepository::map).stream().findFirst();
    }

    @Override
    public List<Transaction> findAll() throws DomainException {
        return JdbcSupport.query(ds, SELECT + ORDER, ps -> { }, JdbcTransactionRepository::map);
    }

    @Override
    public List<Transaction> findBy(Predicate<Transaction> predicate) throws DomainException {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public List<Transaction> findByUserId(int userId) throws DomainException {
        return JdbcSupport.query(ds, SELECT + " WHERE user_id=?" + ORDER, ps -> ps.setInt(1, userId),
                JdbcTransactionRepository::map);
    }

    @Override
    public void deleteById(Integer id) throws DomainException {
        require(id);
        JdbcSupport.update(ds, "DELETE FROM transactions WHERE id=?", ps -> ps.setInt(1, id));
    }

    private Transaction require(int id) throws DomainException {
        List<Transaction> found = JdbcSupport.query(ds, SELECT + " WHERE id=?", ps -> ps.setInt(1, id),
                JdbcTransactionRepository::map);
        if (found.isEmpty()) throw new EntityNotFoundException("Transaksi", id);
        return found.get(0);
    }
}
