package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.AbstractHibernateDao;
import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.domain.Product;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

@Repository
public class ProductDaoImpl extends AbstractHibernateDao<Product> implements ProductDao {

    public ProductDaoImpl() {
        setClazz(Product.class);
    }

    @Override
    public List<Product> findAll() {
        // 等价于：FROM Product
        return getAll();
    }

    @Override
    public List<Product> findAllInStock() {
        Session session = getCurrentSession();

        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);

        cq.select(root).where(cb.gt(root.get("quantity"), 0));

        return session.createQuery(cq).getResultList();
    }

    @Override
    public Product findById(Long id) {

        return super.findById(id);
    }

    @Override
    public Long create(Product product) {

        return (Long) getCurrentSession().save(product);
    }

    @Override
    public void update(Product product) {

        getCurrentSession().merge(product);
    }
}
