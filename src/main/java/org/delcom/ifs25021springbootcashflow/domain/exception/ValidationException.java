package org.delcom.ifs25021springbootcashflow.domain.exception;

/** Validasi input bisnis gagal (keterangan kosong, jumlah <= 0, dst). */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }
}
