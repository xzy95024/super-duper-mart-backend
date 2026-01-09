package com.xu0.personal1.service;

import com.xu0.personal1.dto.WatchlistProductResponse;

import java.util.List;

public interface WatchlistService {
    List<WatchlistProductResponse> getAllWatchlistProducts(Long userId);
    void addToWatchlist(Long userId, Long productId);
    void removeFromWatchlist(Long userId, Long productId);
}
