package com.fastcooking.dishes.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import io.github.cdimascio.dotenv.Dotenv;


public final class Database {

    private Database() {
    }

    public static DataSource create() {

        // Real environment variables win over the .env file; the file is optional
        // so the app can also run where variables are set by the system (CI, server).
        Dotenv env = Dotenv.configure().ignoreIfMissing().load();

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(require(env, "DB_URL"));
        cfg.setUsername(require(env, "DB_USER"));
        cfg.setPassword(require(env, "DB_PASSWORD"));

        HikariDataSource ds = new HikariDataSource(cfg);
        runSchema(ds);
        return ds;
    }

    private static String require(Dotenv env, String key) {
        String value = env.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing configuration: " + key + " (set it in .env or as an environment variable)");
        }
        return value;
    }

    /** Runs schema.sql from the classpath. It only uses CREATE ... IF NOT EXISTS, so it is safe on every start. */
    private static void runSchema(DataSource ds) {
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("schema.sql not found on the classpath");
            }
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);

            try (Connection c = ds.getConnection();
                 Statement st = c.createStatement()) {
                st.execute(sql);
            }
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Could not initialize the database schema", e);
        }
    }
}
