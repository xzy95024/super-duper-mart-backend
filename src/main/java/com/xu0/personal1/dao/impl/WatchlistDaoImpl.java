package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.AbstractHibernateDao;
import com.xu0.personal1.dao.WatchlistDao;
import com.xu0.personal1.domain.Watchlist;
import com.xu0.personal1.domain.WatchlistId;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WatchlistDaoImpl extends AbstractHibernateDao<Watchlist> implements WatchlistDao {

    public WatchlistDaoImpl() {
        setClazz(Watchlist.class);
    }

    @Override
    public List<Watchlist> findAllByUserId(Long userId) {
        Session session = getCurrentSession();


        return session.createQuery(
                        "SELECT w FROM Watchlist w " +
                                "JOIN FETCH w.product p " +
                                "WHERE w.id.userId = :userId",
                        Watchlist.class
                ).setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public boolean existsById(WatchlistId id) {

        Watchlist found = getCurrentSession().get(Watchlist.class, id);
        return found != null;
    }

    @Override
    public void save(Watchlist watchlist) {

        getCurrentSession().save(watchlist);
    }

    @Override
    public int deleteById(WatchlistId id) {
        Session session = getCurrentSession();


        return session.createQuery(
                        "DELETE FROM Watchlist w " +
                                "WHERE w.id.userId = :userId AND w.id.productId = :productId"
                ).setParameter("userId", id.getUserId())
                .setParameter("productId", id.getProductId())
                .executeUpdate();
    }
}
