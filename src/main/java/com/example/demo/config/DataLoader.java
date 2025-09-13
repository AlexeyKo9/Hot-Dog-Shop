package com.example.demo.config;

import com.example.demo.entity.Ingredient;
import com.example.demo.entity.Product;
import com.example.demo.entity.ProductIngredient;
import com.example.demo.repository.IngredientRepository;
import com.example.demo.repository.ProductIngredientRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner initData(ProductRepository productRepository,
                                      IngredientRepository ingredientRepository,
                                      ProductIngredientRepository productIngredientRepository) {
        return args -> {
            // Очищаем данные
            productRepository.deleteAll();
            ingredientRepository.deleteAll();
            productIngredientRepository.deleteAll();

            // Создаем ингредиенты с ценами
            Ingredient bun = new Ingredient("Булочка для хот-дога", "шт", 25.0, 100, 20);
            Ingredient sausage = new Ingredient("Сосиска", "шт", 50.0, 80, 15);
            Ingredient bacon = new Ingredient("Бекон", "г", 0.5, 5000, 1000); // 0.5 руб/грамм
            Ingredient cheese = new Ingredient("Сыр", "г", 0.8, 3000, 500); // 0.8 руб/грамм
            Ingredient ketchup = new Ingredient("Кетчуп", "мл", 0.2, 5000, 1000); // 0.2 руб/мл
            Ingredient mustard = new Ingredient("Горчица", "мл", 0.3, 3000, 500); // 0.3 руб/мл

            ingredientRepository.saveAll(Arrays.asList(bun, sausage, bacon, cheese, ketchup, mustard));

            // Создаем продукты
            Product classic = new Product("Классический хот-дог", 100, 150.0);
            Product cheesedog = new Product("Чиздог", 100, 180.0);
            Product baconDog = new Product("Хот-дог с беконом", 100, 200.0);

            productRepository.saveAll(Arrays.asList(classic, cheesedog, baconDog));

            // Связываем продукты с ингредиентами
            ProductIngredient pi1 = new ProductIngredient(classic, bun, 1);
            ProductIngredient pi2 = new ProductIngredient(classic, sausage, 1);
            ProductIngredient pi3 = new ProductIngredient(classic, ketchup, 20);
            ProductIngredient pi4 = new ProductIngredient(classic, mustard, 10);

            ProductIngredient pi5 = new ProductIngredient(cheesedog, bun, 1);
            ProductIngredient pi6 = new ProductIngredient(cheesedog, sausage, 1);
            ProductIngredient pi7 = new ProductIngredient(cheesedog, cheese, 30);
            ProductIngredient pi8 = new ProductIngredient(cheesedog, ketchup, 15);

            ProductIngredient pi9 = new ProductIngredient(baconDog, bun, 1);
            ProductIngredient pi10 = new ProductIngredient(baconDog, sausage, 1);
            ProductIngredient pi11 = new ProductIngredient(baconDog, bacon, 50);
            ProductIngredient pi12 = new ProductIngredient(baconDog, ketchup, 15);

            productIngredientRepository.saveAll(Arrays.asList(pi1, pi2, pi3, pi4, pi5, pi6, pi7, pi8, pi9, pi10, pi11, pi12));

            System.out.println("Тестовые данные загружены!");
        };
    }
}