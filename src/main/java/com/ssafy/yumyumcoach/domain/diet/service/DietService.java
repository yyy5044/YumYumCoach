package com.ssafy.yumyumcoach.domain.diet.service;

import java.util.List;

import com.ssafy.yumyumcoach.domain.diet.dto.DietDto;
import com.ssafy.yumyumcoach.domain.diet.dto.DietItemDto;

public interface DietService {
    // F101: 식단 작성 (세션의 장바구니 데이터를 실제 데이터로 변환하여 저장)
    void addDiet(String userId, List<DietItemDto> items);

    // F102: 식단 목록 조회 (특정 사용자의 전체 기록)
    List<DietDto> getDietList(String userId);

    // F102: 식단 상세 조회 (특정 기록 하나)
    DietDto getDiet(int dietId);

    // F103: 식단 수정
    void modifyDiet(DietDto diet);

    // F104: 식단 삭제
    void removeDiet(int dietId);
}