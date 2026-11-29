package org.delcom.ifs25021springbootcashflow.usecase;

import org.delcom.ifs25021springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;

import java.util.List;
import java.util.Objects;

/** Daftar user, ubah profil, ubah foto. */
public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public List<User> listUsers() throws DomainException {
        return users.findAll();
    }

    public User getUser(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    /** newPassword kosong = password tidak diubah. */
    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User existing = getUser(id);
        String name = Objects.toString(fullName, "").trim();
        if (name.isEmpty()) throw new ValidationException("Nama lengkap wajib diisi");
        String hash = existing.getPasswordHash();
        String pw = Objects.toString(newPassword, "");
        if (!pw.isBlank()) {
            if (pw.trim().length() < 4) throw new ValidationException("Password minimal 4 karakter");
            hash = PasswordHasher.hash(pw);
        }
        return users.updateProfile(id, name, hash);
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        getUser(id);
        return users.updatePhoto(id, photoPath);
    }
}
