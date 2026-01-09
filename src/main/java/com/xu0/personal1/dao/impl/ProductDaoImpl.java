package com.xu0.personal1.dao.impl;

import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.domain.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductDaoImpl implements ProductDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Product> findAll() {
        return em.createQuery(
                "FROM Product",
                Product.class
        ).getResultList();
    }

    @Override
    public List<Product> findAllInStock() {
        return em.createQuery(
                "FROM Product p WHERE p.quantity > 0",
                Product.class
        ).getResultList();
    }

    @Override
    public Product findById(Long id) {
        return em.find(Product.class, id);
    }

    @Override
    public Long create(Product product) {
        em.persist(product);
        return product.getProductId();
    }

    @Override
    public void update(Product product) {
        em.merge(product);
    }
}
