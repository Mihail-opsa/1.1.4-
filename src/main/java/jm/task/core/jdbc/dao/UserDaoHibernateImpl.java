package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.query.Query;

public class UserDaoHibernateImpl implements UserDao {
    private final Util util;

    public UserDaoHibernateImpl() {
        this.util = new Util();
    }


    @Override
    public void createUsersTable() {
        Transaction transaction = null;
        try (Session session = util.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // Явно создаем таблицу через native SQL
            session.createNativeQuery("""
                        CREATE TABLE IF NOT EXISTS users (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            name VARCHAR(255) NOT NULL,
                            last_name VARCHAR(255) NOT NULL,
                            age TINYINT NOT NULL
                        )
                    """).executeUpdate();

            transaction.commit();
            System.out.println("✅ Таблица users создана или уже существует");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Ошибка при создании таблицы: " + e.getMessage());
        }
    }

    @Override
    public void dropUsersTable() {
        Transaction transaction = null;
        try (Session session = util.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.createNativeQuery("DROP TABLE IF EXISTS users").executeUpdate();


            transaction.commit();
            System.out.println("✅ Таблица users удалена");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Ошибка при удалении таблицы: " + e.getMessage());
        }
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        Transaction transaction = null;
        try (Session session = util.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            User user = new User(name, lastName, age);
            session.persist(user);// Используем persist вместо save!!!!!!!!!!

            transaction.commit();
            System.out.println("✅ User с именем – " + name + " добавлен в базу данных. ID: " + user.getId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Ошибка при сохранении пользователя: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void removeUserById(long id) {
        Transaction transaction = null;
        try (Session session = util.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
                System.out.println("✅ User с ID " + id + " удален");
            } else {
                System.out.println("⚠️ User с ID " + id + " не найден");
            }
            transaction.commit();

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Ошибка при удалении пользователя: " + e.getMessage());
        }

    }


    @Override
    public List<User> getAllUsers() {
        try (Session session = util.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User", User.class);
            List<User> users = query.getResultList();
            System.out.println("✅ Получено " + users.size() + " пользователей");
            return users;
        } catch (Exception e) {
            System.err.println("❌ Ошибка при получении пользователей: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public void cleanUsersTable() {

        Transaction transaction = null;
        try (Session session = util.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Query<?> query = session.createQuery("DELETE FROM User");
            int deletedCount = query.executeUpdate();

            transaction.commit();
            System.out.println("✅ Таблица users очищена. Удалено записей: " + deletedCount);
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("❌ Ошибка при очистке таблицы: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Метод для закрытия SessionFactory
    public void close() {
        util.shutdown();
    }
}