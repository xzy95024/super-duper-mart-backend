package com.xu0.personal1.service;

import com.xu0.personal1.dto.ProductResponse;
import java.util.List;

public interface ProductStatsService {
    List<ProductResponse> getTopFrequentlyPurchased(Long userId, int topN);
    List<ProductResponse> getTopRecentlyPurchased(Long userId, int topN);

    List<ProductResponse> getTopMostProfitable(int topN);
    List<ProductResponse> getTopMostPopular(int topN);
}
