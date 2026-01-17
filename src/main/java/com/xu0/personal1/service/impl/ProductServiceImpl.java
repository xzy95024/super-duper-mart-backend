package com.xu0.personal1.service.impl;

import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.domain.Product;
import com.xu0.personal1.dto.ProductCreateRequest;
import com.xu0.personal1.dto.ProductUpdateRequest;
import com.xu0.personal1.dto.ProductResponse;
import com.xu0.personal1.exception.ResourceNotFoundException;
import com.xu0.personal1.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;

    public ProductServiceImpl(ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public List<ProductResponse> getProducts(boolean isAdmin) {

        List<Product> list = isAdmin
                ? productDao.findAll()
                : productDao.findAllInStock();

        return list.stream().map(p -> toResponse(p, isAdmin)).toList();
    }

    @Override
    public ProductResponse getProductById(Long id, boolean isAdmin) {


        Product p = productDao.findById(id);
        if (p == null) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }


        if (!isAdmin && p.getQuantity() != null && p.getQuantity() <= 0) {
            throw new ResourceNotFoundException("Product not available.");
        }

        return toResponse(p, isAdmin);
    }

    private ProductResponse toResponse(Product p, boolean isAdmin) {
        ProductResponse r = new ProductResponse();
        r.setProductId(p.getProductId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setRetailPrice(p.getRetailPrice());

        if (isAdmin) {
            r.setQuantity(p.getQuantity());
            r.setWholesalePrice(p.getWholesalePrice());
        } else {
            r.setQuantity(null);
            r.setWholesalePrice(null);
        }
        return r;
    }

    @Override
    @Transactional
    public Long createProduct(ProductCreateRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setQuantity(request.getQuantity());
        product.setRetailPrice(request.getRetailPrice());
        product.setWholesalePrice(request.getWholesalePrice());

        return productDao.create(product);
    }
    @Override
    @Transactional

    public void updateProduct(Long id, ProductUpdateRequest request) {
        Product product = productDao.findById(id);
        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getQuantity() != null) {
            product.setQuantity(request.getQuantity());
        }
        if (request.getRetailPrice() != null) {
            product.setRetailPrice(request.getRetailPrice());
        }
        if (request.getWholesalePrice() != null) {
            product.setWholesalePrice(request.getWholesalePrice());
        }

        productDao.update(product);
    }

}
