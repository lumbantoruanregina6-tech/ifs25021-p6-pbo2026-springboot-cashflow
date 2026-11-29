package org.delcom.ifs25021springbootcashflow.domain.repository;

import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Port generik CRUD: dipakai ulang untuk entity apa pun. */
public interface IRepository<T, ID> {
    /** Insert jika baru, update jika sudah ada. */
    T save(T entity) throws DomainException;

    Optional<T> findById(ID id) throws DomainException;

    List<T> findAll() throws DomainException;

    List<T> findBy(Predicate<T> predicate) throws DomainException;

    void deleteById(ID id) throws EntityNotFoundException, DomainException;
}
