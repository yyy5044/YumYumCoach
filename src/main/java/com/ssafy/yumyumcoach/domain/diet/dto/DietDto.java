package com.ssafy.yumyumcoach.domain.diet.dto;

import java.util.Collections;
import java.util.List;

public class DietDto {
    private int dietId;
    private String userId;
    private List<DietItemDto> items;
    private String regDate;

    public DietDto() {}

    public DietDto(int dietId, String userId, List<DietItemDto> items, String regDate) {
        this.dietId = dietId;
        this.userId = userId;
        this.items = items;
        this.regDate = regDate;
    }

    public int getDietId() { return dietId; }
    public void setDietId(int dietId) { this.dietId = dietId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<DietItemDto> getItems() { return items; }
    public void setItems(List<DietItemDto> items) { this.items = items; }

    public String getRegDate() { return regDate; }
    public void setRegDate(String regDate) { this.regDate = regDate; }

    private List<DietItemDto> safeItems() {
        return items != null ? items : Collections.emptyList();
    }

    // F105: JSP에서 ${diet.totalKcal} 형태로 사용
    public double getTotalKcal() {
        return safeItems().stream().mapToDouble(DietItemDto::getTotalKcal).sum();
    }

    public double getTotalProtein() {
        return safeItems().stream().mapToDouble(item -> item.getFood().getProtein() * item.getAmount()).sum();
    }

    public double getTotalFat() {
        return safeItems().stream().mapToDouble(item -> item.getFood().getFat() * item.getAmount()).sum();
    }

    public double getTotalCarbo() {
        return safeItems().stream().mapToDouble(item -> item.getFood().getCarbo() * item.getAmount()).sum();
    }

    @Override
    public String toString() {
        return "DietDto [dietId=" + dietId + ", userId=" + userId + ", items=" + items + ", regDate=" + regDate + "]";
    }
}
