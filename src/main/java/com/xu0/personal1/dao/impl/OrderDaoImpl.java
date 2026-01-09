package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.OrderDao;
import com.xu0.personal1.domain.Order;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDaoImpl implements OrderDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Order> findAllByUserId(Long userId) {

        CriteriaBuilder cb = em.getCriteriaBuilder();


        CriteriaQuery<Order> cq = cb.createQuery(Order.class);


        Root<Order> order = cq.from(Order.class);


        Predicate userPredicate =
                cb.equal(order.get("user").get("userId"), userId);

        cq.select(order)
                .where(userPredicate)
                .orderBy(cb.desc(order.get("datePlaced")));

        return em.createQuery(cq).getResultList();
    }

    @Override
    public Order findByOrderIdAndUserId(Long orderId, Long userId) {
        List<Order> list = em.createQuery(
                        "SELECT o " +
                                "FROM Order o " +
                                "WHERE o.orderId = :orderId AND o.user.userId = :userId",
                        Order.class
                ).setParameter("orderId", orderId)
                .setParameter("userId", userId)
                .getResultList();

        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void update(Order order) {
        em.merge(order);
    }

    @Override
    public Long save(Order order) {
        em.persist(order);
        return order.getOrderId();
    }

    @Override
    public List<Order> findAll() {
        return em.createQuery(
                "SELECT o FROM Order o ORDER BY o.datePlaced DESC",
                Order.class
        ).getResultList();
    }

    @Override
    public Order findByOrderId(Long orderId) {
        List<Order> list = em.createQuery(
                        "SELECT o FROM Order o WHERE o.orderId = :orderId",
                        Order.class
                ).setParameter("orderId", orderId)
                .getResultList();

        return list.isEmpty() ? null : list.get(0);
    }
}
