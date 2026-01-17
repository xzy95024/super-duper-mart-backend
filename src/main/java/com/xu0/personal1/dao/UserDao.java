package com.xu0.personal1.dao;

import com.xu0.personal1.domain.User;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDao extends AbstractHibernateDao<User> {

    public UserDao() {
        setClazz(User.class);
    }

    public User findByUsername(String username) {
        Session session = getCurrentSession();
        List<User> list = session.createQuery(
                        "FROM User u WHERE u.username = :username",
                        User.class
                ).setParameter("username", username)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean existsByUsername(String username) {
        Session session = getCurrentSession();
        Long count = session.createQuery(
                        "SELECT COUNT(u.userId) FROM User u WHERE u.username = :username",
                        Long.class
                ).setParameter("username", username)
                .getSingleResult();
        return count != null && count > 0;
    }

    public void save(User user) {
        getCurrentSession().save(user); // 或 persist
    }

    public User findById(Long userId) {
        return getCurrentSession().get(User.class, userId);
    }

    public boolean existsByEmail(String email) {
        Session session = getCurrentSession();
        Long count = session.createQuery(
                        "SELECT COUNT(u.userId) FROM User u WHERE u.email = :email",
                        Long.class
                ).setParameter("email", email)
                .getSingleResult();
        return count != null && count > 0;
    }

    public User findByEmail(String email) {
        Session session = getCurrentSession();
        List<User> list = session.createQuery(
                        "FROM User u WHERE u.email = :email",
                        User.class
                ).setParameter("email", email)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }
}
