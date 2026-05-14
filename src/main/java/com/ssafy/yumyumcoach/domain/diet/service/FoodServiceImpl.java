package com.ssafy.yumyumcoach.domain.diet.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ssafy.yumyumcoach.domain.diet.dao.FoodDao;
import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;

@Service
public class FoodServiceImpl implements FoodService {
    private final FoodDao foodDao;
    
    public FoodServiceImpl (FoodDao foodDao) {
    	this.foodDao = foodDao;
    }

    @Override
    public List<FoodDto> getFoodList(String name) {
        return foodDao.searchByName(name);
    }

    @Override
    public FoodDto getFoodDetail(String code) {
        return foodDao.selectByCode(code);
    }
}
