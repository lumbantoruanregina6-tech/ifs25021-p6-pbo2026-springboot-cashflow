package org.delcom.ifs25021springbootcashflow.adapter.repository;

import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Helper JDBC: satu tempat untuk membuka koneksi dan menerjemahkan SQLException. */
final class JdbcSupport {
    @FunctionalInterface
    interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private JdbcSupport() {}

    static <T> List<T> query(DataSource ds, String sql, Binder binder, RowMapper<T> mapper) throws DomainException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> out = new ArrayList<>();
                while (rs.next()) out.add(mapper.map(rs));
                return out;
            }
        } catch (SQLException e) {
            throw fail(e);
        }
    }

    static int update(DataSource ds, String sql, Binder binder) throws DomainException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw fail(e);
        }
    }

    /** INSERT dan kembalikan kolom id yang dibuat database. */
    static int insert(DataSource ds, String sql, Binder binder) throws DomainException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, new String[]{"id"})) {
            binder.bind(ps);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw fail(e);
        }
    }

    private static DomainException fail(SQLException e) {
        return new DomainException("Kesalahan database: " + e.getMessage(), e);
    }
}
