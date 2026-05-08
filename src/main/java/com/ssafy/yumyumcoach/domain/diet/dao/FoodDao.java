package com.ssafy.yumyumcoach.domain.diet.dao;

import java.util.List;

import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;

/**
 * 식품 정보 관리를 위한 데이터 액세스 인터페이스
 * (파일, DB 등 데이터 소스에 상관없이 동일한 기능을 제공하도록 규격화)
 */
public interface FoodDao {

    /**
     * 새로운 식품 정보를 추가합니다.
     * @param food 추가할 식품 정보 객체
     */
    void insert(FoodDto food);

    /**
     * 식품 코드를 이용해 특정 식품 정보를 조회합니다.
     * @param code 조회할 식품의 고유 코드
     * @return 해당 코드의 식품 정보 (없으면 null)
     */
    FoodDto selectByCode(String code);

    /**
     * 저장된 모든 식품 정보 목록을 반환합니다.
     * @return 전체 식품 리스트
     */
    List<FoodDto> selectAll();

    /**
     * 식품 명칭에 특정 키워드가 포함된 식품들을 검색합니다.
     * (요구사항 F101: 섭취한 음식을 선택하기 위한 검색 기능)
     * @param name 검색할 식품명 키워드
     * @return 키워드가 포함된 식품 리스트
     */
    List<FoodDto> searchByName(String name);

    /**
     * 특정 카테고리(식품대분류)에 속하는 식품들을 조회합니다.
     * @param category 식품 대분류명 (예: '곡류 및 그 제품')
     * @return 해당 카테고리의 식품 리스트
     */
    List<FoodDto> searchByCategory(String category);
    
}