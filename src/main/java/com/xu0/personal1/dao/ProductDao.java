package com.xu0.personal1.dao;

import com.xu0.personal1.domain.Product;

import java.util.List;

public interface ProductDao {


    List<Product> findAll();


    List<Product> findAllInStock();


    Product findById(Long id);


    Long create(Product product);


    void update(Product product);
}
