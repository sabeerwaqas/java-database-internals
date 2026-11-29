package com.sabeer.database.hibernate;

import io.github.cdimascio.dotenv.Dotenv;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateConfig {
    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private HibernateConfig() {}

    public static SessionFactory createSessionFactory() {
        Configuration configuration = new Configuration()
                .addAnnotatedClass(Booking.class)
                .setProperty("hibernate.connection.driver_class", "org.mariadb.jdbc.Driver")
                .setProperty("hibernate.connection.url", value("DB_HOST", "localhost") + ":" + value("DB_PORT", "4000"))
                .setProperty("hibernate.connection.username", required("MARIADB_USER"))
                .setProperty("hibernate.connection.password", required("MARIADB_PASSWORD"))
                .setProperty("hibernate.dialect", "org.hibernate.dialect.MariaDBDialect")
                .setProperty("hibernate.hbm2ddl.auto", "validate")
                .setProperty("hibernate.show_sql", "true")
                .setProperty("hibernate.format_sql", "true");

        String host = value("DB_HOST", "localhost");
        String port = value("DB_PORT", "4000");
        String database = required("MARIADB_DATABASE");
        configuration.setProperty("hibernate.connection.url", "jdbc:mariadb://" + host + ":" + port + "/" + database);

        return configuration.buildSessionFactory();
    }

    private static String required(String key) {
        String result = value(key, null);
        if (result == null || result.isBlank()) {
            throw new IllegalStateException("Missing config: " + key + " (root .env or environment)");
        }
        return result;
    }

    private static String value(String key, String fallback) {
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) return env;
        String dotenv = DOTENV.get(key);
        return dotenv == null || dotenv.isBlank() ? fallback : dotenv;
    }
}