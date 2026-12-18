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
 * Everything the app saves, in one SQLite file (where: chosen in Setup / Settings; in memory until then), the Spring
 * way: a {@link DataSource} (the app's {@code JdbcClient} and transactions use it), with the tables made and updated
 * by Flyway migrations: the template's in {@code db/local-app}, an app's in {@code db/migration} (numbered SQL files:
 * V1__tables.sql, V2__..., each with its own history table, so their numbers don't clash).
 * <p>
 * Its file can change while the app runs (Settings → Storage), so the DataSource is one that switches to the new
 * file. SQLite has one writer at a time: there's one connection, and whatever has it (a transaction, a repository
 * call) keeps it until done; the rest wait their turn. An app's own SQL goes in its @Repository classes (JdbcClient);
 * the helpers here (update, query, transaction) are the older way, still there for the apps that use them.
 * <p>
 * Apps from before Flyway may still have an {@link AppSchema} bean: its tables and migrations (SQLite's user_version)
 * run first, then Flyway carries on from there.
 */
@Component("localAppStore")
public class Store implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(Store.class);

    /** Where the template's migrations are, and the app's (Flyway's usual place), each with its own history table. */
    static final String TEMPLATE_MIGRATIONS = "classpath:db/local-app";
    static final String APP_MIGRATIONS = "classpath:db/migration";
    static final String TEMPLATE_HISTORY = "flyway_local_app_history";
    static final String APP_HISTORY = "flyway_app_history";

    /** What Clear Data always keeps: the settings (API keys too), Steward's allowances and what actions' runs cost, and the migrations' history. */
    // steward_fetch isn't kept: cleared with the data it says was fetched, so those calls are due again
    static final List<String> KEPT_ON_CLEAR = List.of("settings", "setting_values", "steward_allowance", "steward_run", "steward_share", "steward_period", TEMPLATE_HISTORY, APP_HISTORY);

    private final AppSchema schema;
    private final String appMigrations;
    private final Switching dataSource = new Switching();
    private final JdbcTemplate jdbc = new JdbcTemplate(dataSource);
    private final TransactionTemplate transactions;
    private final TransactionTemplate connected;   // no transaction: just the connection kept for the work's own calls

    private Path file;
    private HikariDataSource pool;

    /**
     * {@code file}: the database file. Blank (the app): the location chosen in Setup / Settings; with none chosen
     * yet, everything is kept in memory (no file at all) until it's saved where you choose.
     */
    @Autowired
    public Store(AppInfo app, ObjectProvider<AppSchema> schema,
            @Value("${store.file:}") String file) {
        this(file == null || file.isBlank() ? chosen(app) : Path.of(file), schema.getIfAvailable(() -> AppSchema.NONE));
    }

    /** {@code file}: the database file, or null to keep everything in memory (until switchTo a file); no app tables. */
    public Store(Path file) {
        this(file, AppSchema.NONE);
    }

    /** {@code file}: the database file, or null for one in memory; {@code schema}: an app's tables from before Flyway. */
    public Store(Path file, AppSchema schema) {
        this(file, schema, APP_MIGRATIONS);
    }

    /** Tests: the app's migrations from another place (e.g. "classpath:db/test-app"), or none (null: its AppSchema only). */
    public Store(Path file, AppSchema schema, String appMigrations) {
        this.schema = schema;
        this.appMigrations = appMigrations;
        DataSourceTransactionManager tm = new DataSourceTransactionManager(dataSource);
        this.transactions = new TransactionTemplate(tm);
        this.connected = new TransactionTemplate(tm);
        this.connected.setPropagationBehavior(TransactionDefinition.PROPAGATION_SUPPORTS);
        this.file = file;
        this.pool = StoreFiles.open(file, schema, appMigrations);
        dataSource.setTargetDataSource(pool);
    }

    private static Path chosen(AppInfo app) {
        String s = StorageLocation.forUser(app).saved();
        return s == null ? null : Path.of(s);
    }

    /** The database, for the app's JdbcClient, repositories and transactions (it follows Settings → Storage). */
    public DataSource dataSource() {
        return dataSource;
    }

    /** The app's schema version from before Flyway (AppSchema): 1 + its migrations. */
    public int currentVersion() {
        return 1 + schema.migrations().size();
    }

    // ---------------------------------------------------------------- opening a file (StoreFiles)

    /** A DataSource whose database can be swapped for another (Settings → Storage) while the app runs. */
    static final class Switching extends DelegatingDataSource {
        @Override
        public void setTargetDataSource(DataSource target) {
            super.setTargetDataSource(target);
        }
    }

    // ---------------------------------------------------------------- Clear Data, switching, deleting

    /** What Clear Data keeps: the template's KEPT_ON_CLEAR and the app's (AppSchema.keptOnClear). */
    public List<String> keptOnClear() {
        List<String> kept = new ArrayList<>(KEPT_ON_CLEAR);
        kept.addAll(schema.keptOnClear());
        return kept;
    }

    /**
     * Clear Data: every table but keptOnClear() is emptied, at once (no backup copy: it's the user's choice). Whatever
     * keeps data in memory hears of it (DataCleared, from StorageService) and forgets it.
     */
    public synchronized void clearData() {
        if (file == null) {
            throw new IllegalStateException("Nothing is saved to a file yet.");
        }
        List<String> kept = keptOnClear();
        List<String> tables = query("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'",
                rs -> rs.getString(1));
        transaction(() -> {
            schema.beforeClear(this, tables);
            for (String t : tables) {
                if (!kept.contains(t)) {
                    update("DELETE FROM \"" + t.replace("\"", "\"\"") + "\"");
                }
            }
        });
        log.info("Cleared the data (kept: {})", kept);
    }

    /** Published once Clear Data has emptied the tables: whatever keeps data in memory forgets it. */
    public record DataCleared(Path backup) {
    }

    /** A consistent copy of the database as it is now, into a new file (Settings → Storage, before switching to it). */
    public void copyTo(Path target) {
        connected(() -> {
            jdbc.execute("VACUUM INTO '" + target.toString().replace("'", "''") + "'");
            return null;
        });
    }

    /**
     * Carries on in another database file (the Storage card copies the data there first, or it is an existing one):
     * the new file is opened before the old one is closed, so a failure leaves things as they were.
     */
    public synchronized void switchTo(Path newFile) {
        HikariDataSource next = StoreFiles.open(newFile, schema, appMigrations);
        HikariDataSource old = pool;
        pool = next;
        file = newFile;
        dataSource.setTargetDataSource(next);
        closeWhenFree(old);
        log.info("Now using the database {}", newFile.toAbsolutePath());
    }

    /**
     * Deletes everything: the database file (and its -wal / -shm files) is removed, and the app carries on with an
     * empty database in memory, as a new install does until a location is chosen. Can't be undone.
     */
    public synchronized void wipe() {
        if (file == null) {
            throw new IllegalStateException("Nothing is saved to a file yet.");
        }
        HikariDataSource memory = StoreFiles.open(null, schema, appMigrations);   // in memory, like a new install
        HikariDataSource old = pool;
        dataSource.setTargetDataSource(memory);
        pool = memory;
        closeWhenFree(old);
        Path gone = file;
        file = null;
        try {
            for (String end : new String[] {"", "-wal", "-shm", "-journal"}) {
                Files.deleteIfExists(Path.of(gone + end));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't delete " + gone + ": " + e.getMessage(), e);
        }
        log.info("Deleted all data: {} is gone", gone.toAbsolutePath());
    }

    /** Closes a database no longer in use, once whatever's using it has finished (it waits for the connection). */
    private static void closeWhenFree(HikariDataSource old) {
        try (Connection waited = old.getConnection()) {
            // (had it: nothing else is in the middle of using it)
        } catch (SQLException e) {
            log.warn("Couldn't wait for the old database: {}", e.getMessage());
        }
        old.close();
    }

    /** The database file, or null while everything is in memory (no location chosen yet). */
    public synchronized Path file() {
        return file;
    }

    // ---------------------------------------------------------------- SQL for Store's own tables (internal since 0.2.0:
    // apps run their SQL in repositories with JdbcClient)

    /**
     * INSERT / UPDATE / DELETE with ? parameters; returns the rows changed.
     */
    int update(String sql, Object... args) {
        long t0 = System.nanoTime();
        try {
            return connected(() -> jdbc.update(sql, Sql.values(args)));
        } finally {
            ApiCalls.db(sql, true, System.nanoTime() - t0);   // the trace: which tables, how long (names only: Tracing)
        }
    }

    /**
     * SELECT with ? parameters.
     */
    <T> List<T> query(String sql, Sql.Row<T> row, Object... args) {
        long t0 = System.nanoTime();
        try {
            return connected(() -> jdbc.query(sql, Sql.map(row), Sql.values(args)));
        } finally {
            ApiCalls.db(sql, false, System.nanoTime() - t0);   // the trace: which tables, how long (names only: Tracing)
        }
    }

    /**
     * The first row of a SELECT, if any (a null value counts as none).
     */
    <T> Optional<T> first(String sql, Sql.Row<T> row, Object... args) {
        return Sql.first(query(sql, row, args));
    }

    /** Runs {@code work} as one transaction: all of it is saved, or none of it if it fails. Can be nested. */
    public void transaction(Runnable work) {
        try {
            transactions.executeWithoutResult(status -> work.run());
        } catch (TransactionException e) {
            throw failed(e);
        }
    }

    /**
     * Runs {@code work} with the database's connection kept for it (its own calls, and any repository it calls, use
     * the same one: no waiting on itself), in the transaction there is, if any. The repositories run in this.
     */
    public <T> T connected(Callable<T> work) {
        Object[] thrown = new Object[1];
        T out;
        try {
            out = connected.execute(status -> {
                try {
                    return work.call();
                } catch (RuntimeException e) {
                    throw e;
                } catch (Exception e) {
                    thrown[0] = e;
                    return null;
                }
            });
        } catch (DataAccessException | TransactionException e) {
            throw failed(e);
        }
        if (thrown[0] != null) {
            Exception e = (Exception) thrown[0];
            throw e instanceof SQLException q ? failed(q) : new IllegalStateException(e.getMessage(), e);
        }
        return out;
    }

    /** A column as a whole number, or null. */
    public static Long longOrNull(ResultSet rs, String column) throws SQLException {
        long v = rs.getLong(column);
        return rs.wasNull() ? null : v;
    }

    /** A column as a decimal number, or null. */
    public static Double doubleOrNull(ResultSet rs, String column) throws SQLException {
        double v = rs.getDouble(column);
        return rs.wasNull() ? null : v;
    }

    // ---------------------------------------------------------------- refresh times and calls left

    /** Records when something finished. */
    public void markRefreshed(String name, Instant when) {
        update("INSERT INTO refreshes (name, finished_at) VALUES (?, ?) "
                + "ON CONFLICT(name) DO UPDATE SET finished_at = excluded.finished_at", name, when);
    }

    /** A time column's value: ISO-8601 text (or epoch milliseconds, from a database before schema 7). */
    public static Instant instant(String v) {
        if (v == null || v.isBlank()) {
            return null;
        }
        return v.chars().allMatch(Character::isDigit) ? Instant.ofEpochMilli(Long.parseLong(v)) : Instant.parse(v);
    }

    public Optional<Instant> refreshedAt(String name) {
        return first("SELECT finished_at FROM refreshes WHERE name = ?", rs -> instant(rs.getString(1)), name);
    }

    private static String text(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    // ---------------------------------------------------------------- housekeeping

    /**
     * Gives back unused space once the app has started (SQLite keeps freed space inside the file),
     * when more than a quarter of the file is unused.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void compact() {
        long free = first("PRAGMA freelist_count", rs -> rs.getLong(1)).orElse(0L);
        long total = first("PRAGMA page_count", rs -> rs.getLong(1)).orElse(0L);
        if (total > 0 && free * 4 > total) {
            try {
                connected(() -> {
                    jdbc.execute("VACUUM");
                    jdbc.execute("PRAGMA wal_checkpoint(TRUNCATE)");
                    return null;
                });
                log.info("Compacted {}: {} of {} pages were unused", file, free, total);
            } catch (RuntimeException e) {
                log.warn("Couldn't compact {}: {}", file, e.getMessage());
            }
        }
    }

    @Override
    public synchronized void close() {
        pool.close();
    }

    private IllegalStateException failed(Exception e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return new IllegalStateException("Database error (" + file + "): " + cause.getMessage(), e);
    }
}
