package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Разрешаем запросы с любого origin
public class ApiController {
    private final OrderService orderService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ApiController(OrderService orderService,
                         ProductRepository productRepository,
                         OrderRepository orderRepository) {
        this.orderService = orderService;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // Добавьте CORS заголовки для всех методов
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts() {
        try {
            List<Product> products = productRepository.findByOrderByNameAsc();
            return ResponseEntity.ok()
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
                    .body(products);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody List<OrderItem> items) {
        try {
            Order createdOrder = orderService.createOrder(items);
            return ResponseEntity.ok()
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
                    .body(createdOrder);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .header("Access-Control-Allow-Origin", "*")
                    .body(Map.of("error", "Неверные данные", "message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .header("Access-Control-Allow-Origin", "*")
                    .body(Map.of("error", "Ошибка создания заказа", "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .header("Access-Control-Allow-Origin", "*")
                    .body(Map.of("error", "Внутренняя ошибка сервера", "message", e.getMessage()));
        }
    }

    // Добавьте обработчик для OPTIONS запросов (важно для CORS)
    @RequestMapping(value = "/orders", method = RequestMethod.OPTIONS)
    public ResponseEntity<?> optionsOrders() {
        return ResponseEntity.ok()
                .header("Access-Control-Allow-Origin", "*")
                .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
                .header("Access-Control-Allow-Headers", "Content-Type")
                .build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        try {
            Map<String, Object> response = new HashMap<>();

            Double revenue = orderRepository.getTotalRevenue();
            response.put("revenue", revenue != null ? revenue : 0.0);

            List<Product> products = productRepository.findByOrderByNameAsc();
            response.put("products", products);

            List<Product> lowStockProducts = productRepository.findLowStockProducts(5);
            response.put("lowStockCount", lowStockProducts.size());

            return ResponseEntity.ok()
                    .header("Access-Control-Allow-Origin", "*")
                    .body(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok()
                .header("Access-Control-Allow-Origin", "*")
                .body(Map.of("status", "OK", "message", "Сервер работает"));
    }
}