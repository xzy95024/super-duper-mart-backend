package com.xu0.personal1.dao;

import com.xu0.personal1.domain.Watchlist;
import com.xu0.personal1.domain.WatchlistId;

import java.util.List;

public interface WatchlistDao {

    List<Watchlist> findAllByUserId(Long userId);

    boolean existsById(WatchlistId id);

    void save(Watchlist watchlist);

    int deleteById(WatchlistId id);
}
