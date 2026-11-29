package org.delcom.ifs25021springbootcashflow.adapter.repository;

import org.delcom.ifs25021springbootcashflow.TestDataSource;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcSupportTest {
    @Test
    void semuaOperasiMembungkusKegagalanKoneksi() {
        DataSource broken = TestDataSource.broken();
        assertTrue(assertThrows(DomainException.class,
                () -> JdbcSupport.query(broken, "SELECT 1", ps -> { }, rs -> 1)).getMessage().startsWith("Kesalahan database"));
        assertTrue(assertThrows(DomainException.class,
                () -> JdbcSupport.update(broken, "UPDATE x SET y=1", ps -> { })).getMessage().startsWith("Kesalahan database"));
        assertTrue(assertThrows(DomainException.class,
                () -> JdbcSupport.insert(broken, "INSERT INTO x VALUES (1)", ps -> { })).getMessage().startsWith("Kesalahan database"));
    }
}
