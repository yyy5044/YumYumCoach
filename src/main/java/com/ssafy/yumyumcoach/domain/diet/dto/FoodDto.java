package com.ssafy.yumyumcoach.domain.diet.dto;

public class FoodDto {
	private String code;      // 식품코드
    private String name;      // 식품명
    private String category;  // 식품대분류명
    private double kcal;      // 에너지(kcal)
    private double protein;   // 단백질(g)
    private double fat;       // 지방(g)
    private double carbo;     // 탄수화물(g)
    private double sugar;     // 당류(g)
    private double sodium;    // 나트륨(mg)
    
    public FoodDto() {
    }
    
	public FoodDto(String code, String name, String category, double kcal, double protein, double fat, double carbo,
			double sugar, double sodium) {
		super();
		this.code = code;
		this.name = name;
		this.category = category;
		this.kcal = kcal;
		this.protein = protein;
		this.fat = fat;
		this.carbo = carbo;
		this.sugar = sugar;
		this.sodium = sodium;
	}

	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public double getKcal() {
		return kcal;
	}
	public void setKcal(double kcal) {
		this.kcal = kcal;
	}
	public double getProtein() {
		return protein;
	}
	public void setProtein(double protein) {
		this.protein = protein;
	}
	public double getFat() {
		return fat;
	}
	public void setFat(double fat) {
		this.fat = fat;
	}
	public double getCarbo() {
		return carbo;
	}
	public void setCarbo(double carbo) {
		this.carbo = carbo;
	}
	public double getSugar() {
		return sugar;
	}
	public void setSugar(double sugar) {
		this.sugar = sugar;
	}
	public double getSodium() {
		return sodium;
	}
	public void setSodium(double sodium) {
		this.sodium = sodium;
	}
    
	@Override
    public String toString() {
        return "FoodDto [name=" + name + ", kcal=" + kcal + ", carbo=" + carbo + ", protein=" + protein + ", fat=" + fat + "]";
    }
	
}
