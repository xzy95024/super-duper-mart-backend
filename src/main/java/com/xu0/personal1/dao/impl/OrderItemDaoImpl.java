package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.OrderItemDao;
import com.xu0.personal1.domain.OrderItem;
import com.xu0.personal1.domain.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderItemDaoImpl implements OrderItemDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<OrderItem> findAllByOrderId(Long orderId) {
        return em.createQuery(
                        "SELECT oi " +
                                "FROM OrderItem oi " +
                                "JOIN FETCH oi.product p " +
                                "WHERE oi.order.orderId = :orderId",
                        OrderItem.class
                ).setParameter("orderId", orderId)
                .getResultList();
    }

    @Override
    public List<Product> findTopFrequentlyPurchasedProducts(Long userId, int topN) {

        return em.createQuery(
                        "SELECT oi.product " +
                                "FROM OrderItem oi " +
                                "JOIN oi.order o " +
                                "WHERE o.user.userId = :userId " +
                                "AND LOWER(o.orderStatus) <> 'canceled' " +
                                "GROUP BY oi.product " +
                                "ORDER BY SUM(oi.quantity) DESC",
                        Product.class
                ).setParameter("userId", userId)
                .setMaxResults(topN)
                .getResultList();
    }

    @Override
    public List<Product> findTopRecentlyPurchasedProducts(Long userId, int topN) {

        return em.createQuery(
                        "SELECT oi.product " +
                                "FROM OrderItem oi " +
                                "JOIN oi.order o " +
                                "WHERE o.user.userId = :userId " +
                                "AND LOWER(o.orderStatus) <> 'canceled' " +
                                "GROUP BY oi.product " +
                                "ORDER BY MAX(o.datePlaced) DESC",
                        Product.class
                ).setParameter("userId", userId)
                .setMaxResults(topN)
                .getResultList();
    }

    @Override
    public List<Product> findTopMostProfitableProducts(int topN) {
        return em.createQuery(
                        "SELECT oi.product " +
                                "FROM OrderItem oi " +
                                "JOIN oi.order o " +
                                "WHERE LOWER(o.orderStatus) <> 'canceled' " +
                                "GROUP BY oi.product " +
                                "ORDER BY SUM((oi.purchasedPrice - oi.wholesalePrice) * oi.quantity) DESC",
                        Product.class
                ).setMaxResults(topN)
                .getResultList();
    }

    @Override
    public List<Product> findTopMostPopularProducts(int topN) {
        return em.createQuery(
                        "SELECT oi.product " +
                                "FROM OrderItem oi " +
                                "JOIN oi.order o " +
                                "WHERE LOWER(o.orderStatus) <> 'canceled' " +
                                "GROUP BY oi.product " +
                                "ORDER BY SUM(oi.quantity) DESC",
                        Product.class
                ).setMaxResults(topN)
                .getResultList();
    }
}
