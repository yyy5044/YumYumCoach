package com.ssafy.yumyumcoach.domain.diet.service;

import java.util.List;

import com.ssafy.yumyumcoach.domain.diet.dao.FoodDao;
import com.ssafy.yumyumcoach.domain.diet.dao.FoodDaoImpl;
import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;

public class FoodServiceImpl implements FoodService {
    private static final FoodService instance = new FoodServiceImpl();
    private final FoodDao foodDao = FoodDaoImpl.getInstance();

    private FoodServiceImpl() {}
    public static FoodService getInstance() { return instance; }

    @Override
    public List<FoodDto> getFoodList(String name) {
        return foodDao.searchByName(name);
    }

    @Override
    public FoodDto getFoodDetail(String code) {
        return foodDao.selectByCode(code);
    }
}
