package com.ssafy.yumyumcoach.domain.diet.dao;

import java.util.List;

import com.ssafy.yumyumcoach.domain.diet.dto.DietDto;

public interface DietDao {
    // 식단 저장
    void insert(DietDto diet);
    
    // 특정 사용자의 모든 식단 조회
    List<DietDto> selectAllByUserId(String userId);
    
    // 특정 식단 ID로 상세 조회
    DietDto selectByDietId(int dietId);
    
    // 식단 수정
    void update(DietDto diet);
    
    // 식단 삭제
    void delete(int dietId);
}