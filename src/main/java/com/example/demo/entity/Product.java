package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название товара обязательно")
    @Column(nullable = false)
    private String name;

    @Min(value = 0, message = "Количество не может быть отрицательным")
    @Column(nullable = false)
    private int quantity;

    @NotNull(message = "Цена обязательна")
    @Min(value = 0, message = "Цена не может быть отрицательной")
    @Column(nullable = false)
    private double price;

    @JsonIgnore
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductIngredient> ingredients = new ArrayList<>();

    // Конструкторы
    public Product() {}

    public Product(Long id) {
        this.id = id;
    }

    public Product(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public List<ProductIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<ProductIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    // Вспомогательные методы для управления ингредиентами
    public void addIngredient(ProductIngredient ingredient) {
        ingredients.add(ingredient);
        ingredient.setProduct(this);
    }

    public void removeIngredient(ProductIngredient ingredient) {
        ingredients.remove(ingredient);
        ingredient.setProduct(null);
    }

    // Метод для расчета себестоимости продукта
    public double calculateCost() {
        if (ingredients == null || ingredients.isEmpty()) {
            return 0.0;
        }

        return ingredients.stream()
                .mapToDouble(pi -> pi.getIngredient().getPrice() * pi.getQuantityRequired())
                .sum();
    }

    // Метод для проверки доступности ингредиентов
    public boolean hasEnoughIngredients(int quantity) {
        if (ingredients == null) {
            return false;
        }

        return ingredients.stream()
                .allMatch(pi -> pi.getIngredient().getCurrentStock() >=
                        pi.getQuantityRequired() * quantity);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", ingredientsCount=" + (ingredients != null ? ingredients.size() : 0) +
                '}';
    }
}