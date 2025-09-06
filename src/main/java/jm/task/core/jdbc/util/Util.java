package jm.task.core.jdbc.util;

import org.hibernate.cfg.Configuration;
import jm.task.core.jdbc.model.User;

import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class Util {
    private static final String URL = "jdbc:mysql://localhost:3306/kata";
    private static final String USER = "root";
    private static final String PASSWORD = "root";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private final SessionFactory sessionFactory;

    static {
        try {
            Class.forName(DRIVER);
            System.out.println("✅ Драйвер MySQL успешно загружен");

        } catch (ClassNotFoundException e) {
            throw new RuntimeException("❌ Не удалось загрузить драйвер MySQL: " + e.getMessage(), e);
        }
    }
        public Util() {
            this.sessionFactory = buildSessionFactory();
        }
        public Connection getConnection () throws SQLException {
            try {
                Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
                connection.setAutoCommit(false);
                System.out.println("✅ Соединение с MySQL установлено успешно!");
                return connection;

            } catch (SQLException e) {
                System.err.println("❌ Ошибка подключения к MySQL: " + e.getMessage());
                throw e;
            }
        }
        private SessionFactory buildSessionFactory () {
            try {
                Configuration configuration = new Configuration();

                // Настройки Hibernate
                configuration.setProperty("hibernate.connection.driver_class", DRIVER);
                configuration.setProperty("hibernate.connection.url", URL);
                configuration.setProperty("hibernate.connection.username", USER);
                configuration.setProperty("hibernate.connection.password", PASSWORD);
                configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
                configuration.setProperty("hibernate.current_session_context_class", "thread");
                configuration.setProperty("hibernate.show_sql", "true");
                configuration.setProperty("hibernate.format_sql", "true");
                configuration.setProperty("hibernate.hbm2ddl.auto", "update");
                configuration.setProperty("hibernate.connection.pool_size", "10");
                configuration.addAnnotatedClass(User.class);

                // Построение SessionFactory
                StandardServiceRegistryBuilder registryBuilder = new StandardServiceRegistryBuilder()
                        .applySettings(configuration.getProperties());

                SessionFactory sessionFactory = configuration.buildSessionFactory(registryBuilder.build());
                System.out.println("✅ Hibernate SessionFactory успешно создана!");

                return sessionFactory;

            } catch (Exception e) {
                System.err.println("❌ Ошибка создания SessionFactory: " + e.getMessage());
                e.printStackTrace();
                throw new ExceptionInInitializerError(e);
            }
        }
        public SessionFactory getSessionFactory () {
            return sessionFactory;
        }

        // Закрытие SessionFactory
        public void shutdown () {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
                System.out.println("✅ Hibernate SessionFactory закрыта");
            }
        }
    }