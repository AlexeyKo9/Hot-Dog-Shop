package com.example.demo.controller;

import com.example.demo.dto.ProductIngredientResponse;
import com.example.demo.entity.*;
import com.example.demo.repository.IngredientRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductIngredientRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Разрешаем запросы с любого origin
public class ApiController {
    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);
    private final OrderService orderService;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductIngredientRepository productIngredientRepository;

    // Обновленный конструктор со всеми зависимостями
    public ApiController(OrderService orderService,
                         ProductRepository productRepository,
                         OrderRepository orderRepository,
                         IngredientRepository ingredientRepository,
                         ProductIngredientRepository productIngredientRepository) {
        this.orderService = orderService;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.ingredientRepository = ingredientRepository;
        this.productIngredientRepository = productIngredientRepository;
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

            // Выручка
            Double revenue = orderRepository.getTotalRevenue();
            response.put("revenue", revenue != null ? revenue : 0.0);

            // Продукты
            List<Product> products = productRepository.findAll();
            List<Map<String, Object>> simpleProducts = new ArrayList<>();
            for (Product product : products) {
                Map<String, Object> productMap = new HashMap<>();
                productMap.put("id", product.getId());
                productMap.put("name", product.getName());
                productMap.put("quantity", product.getQuantity());
                productMap.put("price", product.getPrice());
                simpleProducts.add(productMap);
            }
            response.put("products", simpleProducts);

            // Ингредиенты - ВАЖНО: загружаем из репозитория ингредиентов
            List<Ingredient> ingredients = ingredientRepository.findAll();
            List<Map<String, Object>> simpleIngredients = new ArrayList<>();
            for (Ingredient ingredient : ingredients) {
                Map<String, Object> ingredientMap = new HashMap<>();
                ingredientMap.put("id", ingredient.getId());
                ingredientMap.put("name", ingredient.getName());
                ingredientMap.put("unit", ingredient.getUnit());
                ingredientMap.put("currentStock", ingredient.getCurrentStock());
                ingredientMap.put("minStock", ingredient.getMinStock());
                ingredientMap.put("price", ingredient.getPrice());
                simpleIngredients.add(ingredientMap);
            }
            response.put("ingredients", simpleIngredients);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Ошибка в getStats(): ", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/ingredients")
    public ResponseEntity<List<Ingredient>> getIngredients() {
        try {
            List<Ingredient> ingredients = ingredientRepository.findAll();
            return ResponseEntity.ok(ingredients);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/products/{id}/ingredients")
    public ResponseEntity<List<ProductIngredientResponse>> getProductIngredients(@PathVariable Long id) {
        try {
            List<ProductIngredient> productIngredients = productIngredientRepository.findByProductId(id);

            if (productIngredients.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }

            List<ProductIngredientResponse> response = new ArrayList<>();
            for (ProductIngredient pi : productIngredients) {
                ProductIngredientResponse dto = new ProductIngredientResponse(
                        pi.getIngredient().getId(),
                        pi.getIngredient().getName(),
                        pi.getIngredient().getUnit(),
                        pi.getQuantityRequired(),
                        pi.getIngredient().getPrice()
                );
                response.add(dto);
            }

            logger.debug("Успешно загружено {} ингредиентов для продукта ID: {}", response.size(), id);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Ошибка получения ингредиентов для продукта {}: {}", id, e.getMessage(), e);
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