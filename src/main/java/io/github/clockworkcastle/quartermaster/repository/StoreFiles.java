package io.github.clockworkcastle.quartermaster.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DelegatingDataSource;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionTemplate;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.clockworkcastle.quartermaster.AppInfo;
import io.github.clockworkcastle.quartermaster.debug.ApiCalls;

/**
 * Opening a database file for {@link Store}: created if it's new, backed up before an update, and brought up to date
 * (an app's old AppSchema, then the template's Flyway migrations, then the app's).
 */
final class StoreFiles {

    private static final Logger log = LoggerFactory.getLogger(Store.class);   // logged as Store, as before

    private StoreFiles() {
    }

    /**
     * Opens (or creates) a database file, or one in memory (null), and brings its tables up to date: the app's old
     * AppSchema (if it has one), then the template's migrations, then the app's. One connection, kept open (a
     * database in memory lives as long as its connection).
     */
    static HikariDataSource open(Path file, AppSchema schema, String appMigrations) {
        try {
            if (file != null && file.toAbsolutePath().getParent() != null) {
                Files.createDirectories(file.toAbsolutePath().getParent());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't make the folder for " + file + ": " + e.getMessage(), e);
        }
        HikariConfig c = new HikariConfig();
        c.setJdbcUrl(file == null ? "jdbc:sqlite::memory:" : "jdbc:sqlite:" + file);
        c.setPoolName("local-app-database");
        c.setMaximumPoolSize(1);              // SQLite: one writer; whoever has the connection finishes first
        c.setMinimumIdle(1);
        c.setMaxLifetime(0);                  // kept open (in memory: closing it would lose the data)
        c.setIdleTimeout(0);
        c.setKeepaliveTime(0);
        c.setConnectionTimeout(300_000);      // waits its turn (a long refresh can hold it a while)
        c.setConnectionInitSql("PRAGMA busy_timeout=5000");
        HikariDataSource pool;
        try {
            pool = new HikariDataSource(c);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Couldn't open the database " + (file == null ? "in memory" : file) + ": "
                    + e.getMessage(), e);
        }
        try (Connection db = pool.getConnection()) {
            try (Statement s = db.createStatement()) {
                s.executeQuery("PRAGMA journal_mode=WAL").close();   // readers don't block the writer
                legacy(db, s, file, schema);
            }
            migrate(db, file, appMigrations);
        } catch (SQLException | RuntimeException e) {
            pool.close();   // (not left open: the file stays free for another try)
            throw new IllegalStateException("Couldn't open the database " + (file == null ? "in memory" : file) + ": "
                    + e.getMessage(), e);
        }
        return pool;
    }

    /** The template's migrations, then the app's (Flyway), with a copy of the file first if there's anything to change. */
    static void migrate(Connection db, Path file, String appMigrations) throws SQLException {
        // Flyway on this connection (the pool's only one: a database in memory has no other)
        SingleConnectionDataSource one = new SingleConnectionDataSource(db, true);
        Flyway template = flyway(one, Store.TEMPLATE_MIGRATIONS, Store.TEMPLATE_HISTORY);
        Flyway app = appMigrations == null ? null : flyway(one, appMigrations, Store.APP_HISTORY);
        int pending = template.info().pending().length + (app == null ? 0 : app.info().pending().length);
        boolean hadData;
        try (Statement s = db.createStatement()) {
            hadData = hasTable(s, "settings");
            if (pending > 0 && hadData && file != null) {
                backupBefore(s, file, "update");
            }
        }
        template.migrate();
        if (app != null) {
            app.migrate();
        }
    }

    static Flyway flyway(DataSource ds, String location, String history) {
        return Flyway.configure()
                .dataSource(ds)
                .locations(location)
                .table(history)
                .baselineOnMigrate(true)          // a database from before Flyway: its tables are there already
                .baselineVersion("0")             // (so every migration still runs: each is written to be harmless twice)
                .placeholderReplacement(false)    // (SQL as written: no ${...} replaced)
                .load();
    }

    /** An app's AppSchema from before Flyway: its version-1 tables and migrations (SQLite's user_version). */
    static void legacy(Connection db, Statement s, Path file, AppSchema schema) throws SQLException {
        if (schema == null || schema.tables().isBlank() && schema.migrations().isEmpty()) {
            return;
        }
        List<AppSchema.Migration> migrations = schema.migrations();
        int version = version(s);
        boolean hadData = version >= 1 || hasTable(s, "settings");
        if (version == 0 && (!hadData && !schema.newDatabases() || hasTable(s, Store.APP_HISTORY))) {
            return;   // made by Flyway (or new, with the app's tables in Flyway files): the old way doesn't apply
        }
        if (hadData && file != null && version < 1 + migrations.size()) {
            backupBefore(s, file, "schema-" + (Math.max(version, 1) + 1));
        }
        if (version <= 1) {   // version 1: the app's tables (made, or brought up to date: each step is harmless twice)
            run(s, schema.tables());
            for (String sql : schema.newColumns()) {
                try {
                    s.execute(sql);
                } catch (SQLException alreadyThere) {
                    // a database made after the column was added already has it
                }
            }
            run(s, schema.cleanup());
            if (version == 0) {
                setVersion(s, 1);
                version = 1;
            }
        }
        int latest = 1 + migrations.size();
        if (version > latest) {
            throw new SQLException("This database is from a newer version of the app (schema " + version + ").");
        }
        for (int v = version + 1; v <= latest; v++) {
            AppSchema.Migration m = migrations.get(v - 2);
            boolean auto = db.getAutoCommit();
            db.setAutoCommit(false);
            try {
                run(s, m.sql());
                m.after(s);
                setVersion(s, v);
                db.commit();
            } catch (SQLException | RuntimeException e) {
                db.rollback();
                throw new SQLException("Couldn't update the database to schema " + v + ": " + e.getMessage(), e);
            } finally {
                db.setAutoCommit(auto);
            }
            log.info("Database updated to schema {}", v);
        }
    }

    /** Runs each statement of a script, skipping pieces that are only comments (a ';' in a comment splits it too). */
    static void run(Statement s, String script) throws SQLException {
        for (String sql : script.split(";")) {
            String code = sql.lines().filter(l -> !l.strip().startsWith("--")).reduce("", (a, b) -> a + b + "\n");
            if (!code.isBlank()) {
                s.execute(sql);
            }
        }
    }

    static boolean hasTable(Statement s, String name) throws SQLException {
        try (ResultSet rs = s.executeQuery("SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = '" + name + "'")) {
            return rs.next();
        }
    }

    static int version(Statement s) throws SQLException {
        try (ResultSet rs = s.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    static void setVersion(Statement s, int version) throws SQLException {
        s.execute("PRAGMA user_version = " + version);
    }

    /**
     * Before changing a database file's tables: a copy of it as it was, next to it ("…/my-app.before-update.db").
     * Kept if there already is one (a first attempt's copy is the one worth keeping).
     */
    static Path backupBefore(Statement s, Path file, String what) throws SQLException {
        if (file == null) {
            return null;
        }
        String name = file.getFileName().toString().replaceFirst("\\.db$", "");
        Path copy = file.resolveSibling(name + ".before-" + what + ".db");
        if (!Files.exists(copy)) {
            // its own statement: VACUUM can't run while another statement on the connection is still open
            try (Statement vacuum = s.getConnection().createStatement()) {
                vacuum.execute("VACUUM INTO '" + copy.toString().replace("'", "''") + "'");
            }
            log.info("Backed up the database to {} before updating it", copy);
        }
        return copy;
    }
}
