package com.xu0.personal1.service;

import com.xu0.personal1.dto.ProductCreateRequest;
import com.xu0.personal1.dto.ProductUpdateRequest;
import com.xu0.personal1.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    List<ProductResponse> getProducts(boolean isAdmin);
    ProductResponse getProductById(Long id, boolean isAdmin);

    Long createProduct(ProductCreateRequest request);
    void updateProduct(Long id, ProductUpdateRequest request);
}
