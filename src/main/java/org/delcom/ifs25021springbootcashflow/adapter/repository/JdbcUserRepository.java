package org.delcom.ifs25021springbootcashflow.adapter.repository;

import org.delcom.ifs25021springbootcashflow.domain.entity.Role;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Repository user berbasis JDBC (PostgreSQL saat runtime, H2 saat tes). */
public class JdbcUserRepository implements IUserRepository {
    private static final String SELECT =
            "SELECT id, username, password_hash, full_name, role, photo_path FROM users";

    private final DataSource ds;

    public JdbcUserRepository(DataSource ds) {
        this.ds = ds;
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), Role.valueOf(rs.getString("role")), rs.getString("photo_path"));
    }

    @Override
    public User save(User u) throws DomainException {
        if (u.getId() <= 0) {
            int id = JdbcSupport.insert(ds,
                    "INSERT INTO users (username, password_hash, full_name, role, photo_path) VALUES (?,?,?,?,?)",
                    ps -> {
                        ps.setString(1, u.getUsername());
                        ps.setString(2, u.getPasswordHash());
                        ps.setString(3, u.getFullName());
                        ps.setString(4, u.getRole().name());
                        ps.setString(5, u.getPhotoPath());
                    });
            u.setId(id);
            return u;
        }
        require(u.getId());
        JdbcSupport.update(ds,
                "UPDATE users SET username=?, password_hash=?, full_name=?, role=?, photo_path=? WHERE id=?",
                ps -> {
                    ps.setString(1, u.getUsername());
                    ps.setString(2, u.getPasswordHash());
                    ps.setString(3, u.getFullName());
                    ps.setString(4, u.getRole().name());
                    ps.setString(5, u.getPhotoPath());
                    ps.setInt(6, u.getId());
                });
        return u;
    }

    @Override
    public Optional<User> findById(Integer id) throws DomainException {
        return JdbcSupport.query(ds, SELECT + " WHERE id=?", ps -> ps.setInt(1, id), JdbcUserRepository::map)
                .stream().findFirst();
    }

    @Override
    public List<User> findAll() throws DomainException {
        return JdbcSupport.query(ds, SELECT + " ORDER BY id", ps -> { }, JdbcUserRepository::map);
    }

    @Override
    public List<User> findBy(Predicate<User> predicate) throws DomainException {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public void deleteById(Integer id) throws DomainException {
        require(id);
        JdbcSupport.update(ds, "DELETE FROM users WHERE id=?", ps -> ps.setInt(1, id));
    }

    @Override
    public Optional<User> findByUsername(String username) throws DomainException {
        return JdbcSupport.query(ds, SELECT + " WHERE username=?", ps -> ps.setString(1, username),
                JdbcUserRepository::map).stream().findFirst();
    }

    @Override
    public User updateProfile(int id, String fullName, String passwordHash) throws DomainException {
        User u = require(id);
        JdbcSupport.update(ds, "UPDATE users SET full_name=?, password_hash=? WHERE id=?", ps -> {
            ps.setString(1, fullName);
            ps.setString(2, passwordHash);
            ps.setInt(3, id);
        });
        u.setFullName(fullName);
        u.setPasswordHash(passwordHash);
        return u;
    }

    @Override
    public User updatePhoto(int id, String photoPath) throws DomainException {
        User u = require(id);
        JdbcSupport.update(ds, "UPDATE users SET photo_path=? WHERE id=?", ps -> {
            ps.setString(1, photoPath);
            ps.setInt(2, id);
        });
        u.setPhotoPath(photoPath);
        return u;
    }

    private User require(int id) throws DomainException {
        List<User> found = JdbcSupport.query(ds, SELECT + " WHERE id=?", ps -> ps.setInt(1, id),
                JdbcUserRepository::map);
        if (found.isEmpty()) throw new EntityNotFoundException("User", id);
        return found.get(0);
    }
}
