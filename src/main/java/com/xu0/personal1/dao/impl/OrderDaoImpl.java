package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.AbstractHibernateDao;
import com.xu0.personal1.dao.OrderDao;
import com.xu0.personal1.domain.Order;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;

@Repository
public class OrderDaoImpl extends AbstractHibernateDao<Order> implements OrderDao {

    public OrderDaoImpl() {
        setClazz(Order.class);
    }

    @Override
    public List<Order> findAllByUserId(Long userId) {
        Session session = getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Order> cq = cb.createQuery(Order.class);
        Root<Order> orderRoot = cq.from(Order.class);

        Predicate userPredicate = cb.equal(orderRoot.get("user").get("userId"), userId);

        cq.select(orderRoot)
                .where(userPredicate)
                .orderBy(cb.desc(orderRoot.get("datePlaced")));

        return session.createQuery(cq).getResultList();
    }

    @Override
    public Order findByOrderIdAndUserId(Long orderId, Long userId) {

        Session session = getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Order> cq = cb.createQuery(Order.class);
        Root<Order> orderRoot = cq.from(Order.class);

        Predicate p1 = cb.equal(orderRoot.get("orderId"), orderId);
        Predicate p2 = cb.equal(orderRoot.get("user").get("userId"), userId);

        cq.select(orderRoot).where(cb.and(p1, p2));

        List<Order> list = session.createQuery(cq).getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public void update(Order order) {

        getCurrentSession().merge(order);
    }

    @Override
    public Long save(Order order) {

        return (Long) getCurrentSession().save(order);
    }

    @Override
    public List<Order> findAll() {

        Session session = getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Order> cq = cb.createQuery(Order.class);
        Root<Order> orderRoot = cq.from(Order.class);

        cq.select(orderRoot).orderBy(cb.desc(orderRoot.get("datePlaced")));

        return session.createQuery(cq).getResultList();
    }

    @Override
    public Order findByOrderId(Long orderId) {

        Session session = getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Order> cq = cb.createQuery(Order.class);
        Root<Order> orderRoot = cq.from(Order.class);

        cq.select(orderRoot).where(cb.equal(orderRoot.get("orderId"), orderId));

        List<Order> list = session.createQuery(cq).getResultList();
        return list.isEmpty() ? null : list.get(0);
    }
}
