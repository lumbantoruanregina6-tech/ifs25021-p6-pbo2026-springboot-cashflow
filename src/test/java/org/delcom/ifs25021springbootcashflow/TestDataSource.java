package org.delcom.ifs25021springbootcashflow;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.UUID;
import java.util.logging.Logger;

/** DataSource sederhana untuk tes: H2 in-memory (mode PostgreSQL) atau sumber yang selalu gagal. */
public class TestDataSource implements DataSource {
    private final String url;

    private TestDataSource(String url) {
        this.url = url;
    }

    public static TestDataSource h2() {
        return new TestDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
    }

    /** Selalu melempar SQLException saat getConnection. */
    public static DataSource broken() {
        return new TestDataSource("jdbc:nonexistent:broken");
    }

    @Override public Connection getConnection() throws SQLException { return DriverManager.getConnection(url); }
    @Override public Connection getConnection(String u, String p) throws SQLException { return getConnection(); }
    @Override public PrintWriter getLogWriter() { return null; }
    @Override public void setLogWriter(PrintWriter out) { }
    @Override public void setLoginTimeout(int seconds) { }
    @Override public int getLoginTimeout() { return 0; }
    @Override public Logger getParentLogger() throws SQLFeatureNotSupportedException { throw new SQLFeatureNotSupportedException(); }
    @Override public <T> T unwrap(Class<T> iface) throws SQLException { throw new SQLException("unsupported"); }
    @Override public boolean isWrapperFor(Class<?> iface) { return false; }
}
