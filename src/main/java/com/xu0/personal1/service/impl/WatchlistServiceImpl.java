package com.xu0.personal1.service.impl;

import com.xu0.personal1.dao.ProductDao;
import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.dao.WatchlistDao;
import com.xu0.personal1.domain.Product;
import com.xu0.personal1.domain.User;
import com.xu0.personal1.domain.Watchlist;
import com.xu0.personal1.domain.WatchlistId;
import com.xu0.personal1.dto.WatchlistProductResponse;
import com.xu0.personal1.exception.ResourceNotFoundException;
import com.xu0.personal1.service.WatchlistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class WatchlistServiceImpl implements WatchlistService {

    private final WatchlistDao watchlistDao;
    private final UserDao userDao;
    private final ProductDao productDao;

    public WatchlistServiceImpl(WatchlistDao watchlistDao, UserDao userDao, ProductDao productDao) {
        this.watchlistDao = watchlistDao;
        this.userDao = userDao;
        this.productDao = productDao;
    }

    @Override
    public List<WatchlistProductResponse> getAllWatchlistProducts(Long userId) {
        return watchlistDao.findAllByUserId(userId).stream()
                .map(w -> {
                    Product p = w.getProduct();
                    WatchlistProductResponse r = new WatchlistProductResponse();
                    r.setProductId(p.getProductId());
                    r.setName(p.getName());
                    r.setDescription(p.getDescription());
                    r.setRetailPrice(p.getRetailPrice());
                    return r;
                })
                .toList();
    }

    @Override
    @Transactional
    public void addToWatchlist(Long userId, Long productId) {


        User user = userDao.findById(userId);
        if (user == null) throw new ResourceNotFoundException("User not found: " + userId);

        Product product = productDao.findById(productId);
        if (product == null) throw new ResourceNotFoundException("Product not found: " + productId);

        WatchlistId id = new WatchlistId(userId, productId);

        if (watchlistDao.existsById(id)) {
            return;
        }

        Watchlist w = new Watchlist();
        w.setId(id);
        w.setUser(user);
        w.setProduct(product);

        watchlistDao.save(w);
    }

    @Override
    @Transactional
    public void removeFromWatchlist(Long userId, Long productId) {
        WatchlistId id = new WatchlistId(userId, productId);


        watchlistDao.deleteById(id);
    }
}
