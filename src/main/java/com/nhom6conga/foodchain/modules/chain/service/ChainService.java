package com.nhom6conga.foodchain.modules.chain.service;

import com.nhom6conga.foodchain.modules.chain.repository.ChainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ChainService {

    private final ChainRepository repository;

    public ChainService(ChainRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> getDashboardSummary(Date from, Date to) {
        return repository.getDashboardSummary(from, to);
    }

    public List<Map<String, Object>> getRows(String page, Date from, Date to, String keyword) {
        return switch (page) {
            case "revenue" -> repository.getRevenue(from, to);
            case "profit" -> repository.getProfit(from, to);
            case "orders" -> repository.getOrders(from, to, keyword);
            case "inventory" -> repository.getInventory(keyword);
            case "transfers" -> repository.getTransfers();
            case "prices" -> repository.getPrices(keyword);
            case "promotions" -> repository.getPromotions();
            case "purchase-requests" -> repository.getPurchaseRequests();
            case "operations" -> repository.getOperations();
            default -> List.of();
        };
    }
}
