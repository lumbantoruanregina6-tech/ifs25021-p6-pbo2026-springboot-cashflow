package org.delcom.ifs25021springbootcashflow.adapter.repository;

import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;

import java.util.Optional;

/** Repository user in-memory. */
public class UserRepository extends InMemoryRepository<User> implements IUserRepository {
    public UserRepository() {
        super("User");
    }

    @Override
    protected int idOf(User entity) {
        return entity.getId();
    }

    @Override
    protected void assignId(User entity, int id) {
        entity.setId(id);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findBy(u -> u.getUsername().equals(username)).stream().findFirst();
    }

    @Override
    public User updateProfile(int id, String fullName, String passwordHash) throws EntityNotFoundException {
        User u = require(id);
        u.setFullName(fullName);
        u.setPasswordHash(passwordHash);
        return u;
    }

    @Override
    public User updatePhoto(int id, String photoPath) throws EntityNotFoundException {
        User u = require(id);
        u.setPhotoPath(photoPath);
        return u;
    }

    private User require(int id) throws EntityNotFoundException {
        return findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }
}
