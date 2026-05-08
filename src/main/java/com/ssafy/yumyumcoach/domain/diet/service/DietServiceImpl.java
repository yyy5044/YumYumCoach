package com.ssafy.yumyumcoach.domain.diet.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.ssafy.yumyumcoach.domain.diet.dao.DietDao;
import com.ssafy.yumyumcoach.domain.diet.dao.DietDaoImpl;
import com.ssafy.yumyumcoach.domain.diet.dto.DietDto;
import com.ssafy.yumyumcoach.domain.diet.dto.DietItemDto;


public class DietServiceImpl implements DietService {
    // 1. 싱글톤 패턴 적용
    private static DietService instance = new DietServiceImpl();
    private DietDao dietDao = DietDaoImpl.getInstance(); // Dao 연결

    private DietServiceImpl() {}

    public static DietService getInstance() {
        return instance;
    }

    @Override
    public void addDiet(String userId, List<DietItemDto> items) {
        // 비즈니스 로직: 세션의 아이템들을 DietDto로 포장
        DietDto diet = new DietDto();
        diet.setUserId(userId);
        diet.setItems(items);
        
        // 현재 시간을 "yyyy-MM-dd HH:mm" 형식으로 저장
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        diet.setRegDate(now);

        // DAO에 저장 요청
        dietDao.insert(diet);
    }

    @Override
    public List<DietDto> getDietList(String userId) {
        return dietDao.selectAllByUserId(userId);
    }

    @Override
    public DietDto getDiet(int dietId) {
        return dietDao.selectByDietId(dietId);
    }

    @Override
    public void modifyDiet(DietDto diet) {
        dietDao.update(diet);
    }

    @Override
    public void removeDiet(int dietId) {
        dietDao.delete(dietId);
    }
}