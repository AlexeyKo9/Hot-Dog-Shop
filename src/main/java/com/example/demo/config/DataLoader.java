package com.example.demo.config;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner initData(ProductRepository productRepository) {
        return args -> {
            // Очищаем существующие данные
            productRepository.deleteAll();

            // Добавляем тестовые товары
            Product product1 = new Product("Классический хот-дог", 50, 150.0);
            Product product2 = new Product("Чиздог", 30, 180.0);
            Product product3 = new Product("Хот-дог с беконом", 25, 200.0);
            Product product4 = new Product("Веганский хот-дог", 20, 170.0);
            Product product5 = new Product("Двойной хот-дог", 15, 250.0);

            productRepository.saveAll(Arrays.asList(product1, product2, product3, product4, product5));

            System.out.println("Тестовые данные загружены!");
        };
    }
}