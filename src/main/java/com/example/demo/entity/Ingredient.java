package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@Table(name = "ingredients")
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название ингредиента обязательно")
    @Column(nullable = false, unique = true)
    private String name;

    @NotNull(message = "Единица измерения обязательна")
    @Column(name = "unit", nullable = false)
    private String unit; // штуки, граммы, миллилитры

    @Min(value = 0, message = "Цена не может быть отрицательной")
    @Column(name = "price", nullable = false)
    private double price; // Цена за единицу измерения

    @Column(name = "current_stock")
    private double currentStock;

    @Column(name = "min_stock")
    private double minStock;

    // Конструкторы
    public Ingredient() {}

    public Ingredient(String name, String unit, double price, double currentStock, double minStock) {
        this.name = name;
        this.unit = unit;
        this.price = price;
        this.currentStock = currentStock;
        this.minStock = minStock;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getCurrentStock() { return currentStock; }
    public void setCurrentStock(double currentStock) { this.currentStock = currentStock; }

    public double getMinStock() { return minStock; }
    public void setMinStock(double minStock) { this.minStock = minStock; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ingredient that = (Ingredient) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Ingredient{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", unit='" + unit + '\'' +
                ", price=" + price +
                ", currentStock=" + currentStock +
                ", minStock=" + minStock +
                '}';
    }
}