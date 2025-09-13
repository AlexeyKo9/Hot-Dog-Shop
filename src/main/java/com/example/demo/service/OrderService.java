package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.IngredientRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductIngredientRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductIngredientRepository productIngredientRepository;

    public OrderService(ProductRepository productRepository,
                        OrderRepository orderRepository,
                        IngredientRepository ingredientRepository,
                        ProductIngredientRepository productIngredientRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.ingredientRepository = ingredientRepository;
        this.productIngredientRepository = productIngredientRepository;
    }

    @Transactional
    public Order createOrder(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Список товаров не может быть пустым");
        }

        Order order = new Order();
        List<OrderItem> validItems = new ArrayList<>();
        double total = 0.0;

        for (OrderItem item : items) {
            if (item.getProduct() == null || item.getProduct().getId() == null) {
                throw new IllegalArgumentException("ID товара обязательно");
            }

            if (item.getQuantity() <= 0) {
                continue; // Пропускаем товары с количеством 0
            }

            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Товар не найден: " + item.getProduct().getId()));

            if (product.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Недостаточно товара: " + product.getName() +
                        ". Доступно: " + product.getQuantity() + ", запрошено: " + item.getQuantity());
            }

            // Обновляем количество товара
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            // Создаем новый OrderItem с актуальным продуктом
            OrderItem validItem = new OrderItem();
            validItem.setProduct(product);
            validItem.setQuantity(item.getQuantity());
            validItem.setOrder(order);

            validItems.add(validItem);
            total += product.getPrice() * item.getQuantity();

            checkIngredientsAvailability(product, item.getQuantity());
            updateIngredientsStock(product, item.getQuantity());
        }

        if (validItems.isEmpty()) {
            throw new IllegalArgumentException("Нет действительных товаров для заказа");
        }

        order.setTotalPrice(total);
        order.setItems(validItems);

        return orderRepository.save(order);
    }

    private void checkIngredientsAvailability(Product product, int quantity) {
        List<ProductIngredient> productIngredients = productIngredientRepository.findByProductId(product.getId());

        for (ProductIngredient pi : productIngredients) {
            double required = pi.getQuantityRequired() * quantity;
            if (pi.getIngredient().getCurrentStock() < required) {
                throw new RuntimeException("Недостаточно ингредиента: " + pi.getIngredient().getName() +
                        ". Доступно: " + pi.getIngredient().getCurrentStock() +
                        ", требуется: " + required);
            }
        }
    }

    private void updateIngredientsStock(Product product, int quantity) {
        List<ProductIngredient> productIngredients = productIngredientRepository.findByProductId(product.getId());

        for (ProductIngredient pi : productIngredients) {
            Ingredient ingredient = pi.getIngredient();
            double used = pi.getQuantityRequired() * quantity;
            ingredient.setCurrentStock(ingredient.getCurrentStock() - used);
            ingredientRepository.save(ingredient);
        }
    }

    public List<Order> getAllOrders() {
        return orderRepository.findByOrderByOrderDateDesc();
    }
}