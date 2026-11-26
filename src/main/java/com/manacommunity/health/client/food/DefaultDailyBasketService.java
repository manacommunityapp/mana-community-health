package com.manacommunity.health.client.food;

import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class DefaultDailyBasketService implements DailyBasketService {
    @Override
    public int generateDailyOrders(LocalDate targetDate) {
        return 0;
    }
}
