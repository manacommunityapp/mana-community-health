package com.manacommunity.health.client.food;

import java.time.LocalDate;

public interface DailyBasketService {
    int generateDailyOrders(LocalDate targetDate);
}
