package org.delcom.ifs25021springbootcashflow.domain.repository;

import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;

import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username) throws DomainException;

    User updateProfile(int id, String fullName, String passwordHash) throws DomainException;

    User updatePhoto(int id, String photoPath) throws DomainException;
}
