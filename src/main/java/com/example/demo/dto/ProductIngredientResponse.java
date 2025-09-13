package com.example.demo.dto;

public class ProductIngredientResponse {
    private Long ingredientId;
    private String ingredientName;
    private String unit;
    private double quantityRequired;
    private double ingredientPrice;

    public ProductIngredientResponse() {}

    public ProductIngredientResponse(Long ingredientId, String ingredientName, String unit,
                                     double quantityRequired, double ingredientPrice) {
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.unit = unit;
        this.quantityRequired = quantityRequired;
        this.ingredientPrice = ingredientPrice;
    }

    // Геттеры и сеттеры
    public Long getIngredientId() { return ingredientId; }
    public void setIngredientId(Long ingredientId) { this.ingredientId = ingredientId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getQuantityRequired() { return quantityRequired; }
    public void setQuantityRequired(double quantityRequired) { this.quantityRequired = quantityRequired; }

    public double getIngredientPrice() { return ingredientPrice; }
    public void setIngredientPrice(double ingredientPrice) { this.ingredientPrice = ingredientPrice; }
}