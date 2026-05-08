package com.ssafy.yumyumcoach.domain.diet.dto;

public class DietItemDto {
    private FoodDto food; // 선택한 음식 정보
    private int amount;   // 수량 (인분)

    public DietItemDto(FoodDto food, int amount) {
        this.food = food;
        this.amount = amount;
    }
    
    public FoodDto getFood() { return food; }
    public int getAmount() { return amount; }
    
    public double getTotalKcal() {
        return food.getKcal() * amount;
    }
}