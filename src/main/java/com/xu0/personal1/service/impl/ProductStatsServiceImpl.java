package com.xu0.personal1.service.impl;

import com.xu0.personal1.dao.OrderItemDao;
import com.xu0.personal1.domain.Product;
import com.xu0.personal1.dto.ProductResponse;
import com.xu0.personal1.service.ProductStatsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductStatsServiceImpl implements ProductStatsService {

    private final OrderItemDao orderItemDao;

    public ProductStatsServiceImpl(OrderItemDao orderItemDao) {
        this.orderItemDao = orderItemDao;
    }

    @Override
    public List<ProductResponse> getTopFrequentlyPurchased(Long userId, int topN) {
        List<Product> products = orderItemDao.findTopFrequentlyPurchasedProducts(userId, topN);
        return products.stream().map(this::toUserProductResponse).toList();
    }

    @Override
    public List<ProductResponse> getTopRecentlyPurchased(Long userId, int topN) {
        List<Product> products = orderItemDao.findTopRecentlyPurchasedProducts(userId, topN);
        return products.stream().map(this::toUserProductResponse).toList();
    }

    private ProductResponse toUserProductResponse(Product p) {
        ProductResponse r = new ProductResponse();
        r.setProductId(p.getProductId());
        r.setName(p.getName());
        r.setDescription(p.getDescription());
        r.setRetailPrice(p.getRetailPrice());
        r.setQuantity(null);
        r.setWholesalePrice(null);
        return r;
    }

    @Override
    public List<ProductResponse> getTopMostProfitable(int topN) {
        List<Product> products = orderItemDao.findTopMostProfitableProducts(topN);
        return products.stream().map(p -> toProductResponse(p, true)).toList(); // admin=true
    }

    @Override
    public List<ProductResponse> getTopMostPopular(int topN) {
        List<Product> products = orderItemDao.findTopMostPopularProducts(topN);
        return products.stream().map(p -> toProductResponse(p, true)).toList(); // admin=true
    }

    private ProductResponse toProductResponse(Product p, boolean isAdmin) {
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

}
