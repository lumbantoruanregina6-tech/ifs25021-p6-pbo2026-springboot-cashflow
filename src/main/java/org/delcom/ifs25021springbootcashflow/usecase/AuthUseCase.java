package org.delcom.ifs25021springbootcashflow.usecase;

import org.delcom.ifs25021springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25021springbootcashflow.domain.entity.Role;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;

import java.util.Objects;

/** Registrasi, login, dan seed admin. Tanpa komponen UI. */
public class AuthUseCase {
    private final IUserRepository users;
    private final String rootUsername;
    private final String rootPassword;

    public AuthUseCase(IUserRepository users, String rootUsername, String rootPassword) {
        this.users = users;
        this.rootUsername = rootUsername;
        this.rootPassword = rootPassword;
    }

    public User register(String username, String password, String fullName) throws DomainException {
        String u = clean(username);
        String name = clean(fullName);
        if (u.length() < 3) throw new ValidationException("Username minimal 3 karakter");
        if (name.isEmpty()) throw new ValidationException("Nama lengkap wajib diisi");
        if (clean(password).length() < 4) throw new ValidationException("Password minimal 4 karakter");
        if (users.findByUsername(u).isPresent()) throw new ValidationException("Username sudah digunakan");
        return users.save(new User(0, u, PasswordHasher.hash(password), name, Role.USER, null));
    }

    public User login(String username, String password) throws DomainException {
        var found = users.findByUsername(clean(username));
        if (found.isEmpty() || !PasswordHasher.matches(Objects.toString(password, ""), found.get().getPasswordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return found.get();
    }

    /** Membuat akun ADMIN dari ROOT_USERNAME / ROOT_PASSWORD bila belum ada. */
    public void ensureRootAdmin() throws DomainException {
        if (users.findByUsername(rootUsername).isEmpty()) {
            users.save(new User(0, rootUsername, PasswordHasher.hash(rootPassword), "Administrator", Role.ADMIN, null));
        }
    }

    private static String clean(String s) {
        return Objects.toString(s, "").trim();
    }
}
