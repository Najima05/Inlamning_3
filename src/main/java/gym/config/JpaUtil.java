package gym.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {

    private static final HikariDataSource dataSource =
            createDataSource();

    private static final EntityManagerFactory entityManagerFactory =
            createEntityManagerFactory();

    private static HikariDataSource createDataSource() {

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(System.getenv("DB_URL"));
        config.setUsername(System.getenv("DB_USER"));
        config.setPassword(System.getenv("DB_PASSWORD"));

        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setPoolName("GymHikariPool");

        return new HikariDataSource(config);
    }

    private static EntityManagerFactory createEntityManagerFactory() {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "jakarta.persistence.nonJtaDataSource",
                dataSource
        );

        return Persistence.createEntityManagerFactory(
                "gym-pu",
                properties
        );
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static void shutdown() {

        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }

        if (!dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
