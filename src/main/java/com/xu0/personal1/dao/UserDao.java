package com.xu0.personal1.dao;

import com.xu0.personal1.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDao {

    @PersistenceContext
    private EntityManager em;

    public User findByUsername(String username) {
        String hql = "FROM User u WHERE u.username = :username";
        List<User> list = em.createQuery(hql, User.class)
                .setParameter("username", username)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean existsByUsername(String username) {
        String hql = "SELECT COUNT(u.userId) FROM User u WHERE u.username = :username";
        Long count = em.createQuery(hql, Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count != null && count > 0;
    }

    public void save(User user) {
        em.persist(user);
    }

    public User findById(Long userId) {
        return em.find(User.class, userId);
    }

    public boolean existsByEmail(String email) {
        String hql = "SELECT COUNT(u.userId) FROM User u WHERE u.email = :email";
        Long count = em.createQuery(hql, Long.class)
                .setParameter("email", email)
                .getSingleResult();
        return count != null && count > 0;
    }

    public User findByEmail(String email) {
        String hql = "FROM User u WHERE u.email = :email";
        List<User> list = em.createQuery(hql, User.class)
                .setParameter("email", email)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }
}
