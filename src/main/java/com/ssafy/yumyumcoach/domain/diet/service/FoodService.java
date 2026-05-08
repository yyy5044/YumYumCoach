package com.ssafy.yumyumcoach.domain.diet.service;

import java.util.List;

import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;

public interface FoodService {
    List<FoodDto> getFoodList(String name); // 검색 로직
    FoodDto getFoodDetail(String code);     // 상세 조회
}
