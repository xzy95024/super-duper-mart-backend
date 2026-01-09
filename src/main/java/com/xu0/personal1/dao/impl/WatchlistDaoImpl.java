package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.WatchlistDao;
import com.xu0.personal1.domain.Watchlist;
import com.xu0.personal1.domain.WatchlistId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WatchlistDaoImpl implements WatchlistDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Watchlist> findAllByUserId(Long userId) {
        return em.createQuery(
                        "SELECT w FROM Watchlist w " +
                                "JOIN FETCH w.product p " +
                                "WHERE w.id.userId = :userId",
                        Watchlist.class
                ).setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public boolean existsById(WatchlistId id) {
        Watchlist found = em.find(Watchlist.class, id);
        return found != null;
    }

    @Override
    public void save(Watchlist watchlist) {
        em.persist(watchlist);
    }

    @Override
    public int deleteById(WatchlistId id) {

        return em.createQuery(
                        "DELETE FROM Watchlist w WHERE w.id.userId = :userId AND w.id.productId = :productId"
                ).setParameter("userId", id.getUserId())
                .setParameter("productId", id.getProductId())
                .executeUpdate();
    }
}
