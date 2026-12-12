package com.ai_agent.service.tools;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class StoreToolExecutor {

    private final JdbcTemplate jdbcTemplate;

    public StoreToolExecutor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> readOrder(long orderId) {
        try {
            return jdbcTemplate.queryForMap(
                    """
                    SELECT id AS orderId, customer_id AS customerId, status,
                           shipping_carrier AS shippingCarrier,
                           total_amount AS totalAmount, currency
                    FROM store_orders
                    WHERE id = ?
                    """,
                    orderId
            );
        } catch (EmptyResultDataAccessException ex) {
            return Map.of("found", false, "message", "No order with this ID exists in the store database.");
        }
    }

    public Map<String, Object> readCustomer(long customerId) {
        try {
            return jdbcTemplate.queryForMap(
                    """
                    SELECT id AS customerId, name, email, city
                    FROM store_customers
                    WHERE id = ?
                    """,
                    customerId
            );
        } catch (EmptyResultDataAccessException ex) {
            return Map.of("found", false, "message", "No customer with this ID exists in the store database.");
        }
    }
}
