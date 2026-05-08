package com.ssafy.yumyumcoach.domain.diet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.ssafy.yumyumcoach.domain.common.util.DBUtil;
import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;

public class FoodDaoImpl implements FoodDao {
    private static final FoodDao instance = new FoodDaoImpl();

    private FoodDaoImpl() {}

    public static FoodDao getInstance() {
        return instance;
    }

    
    @Override
    public List<FoodDto> selectAll() {
        return null;
    }

    @Override
    public FoodDto selectByCode(String code) {
    	PreparedStatement pstmt = null;
    	ResultSet rs = null;
    	Connection conn = null;
    	FoodDto food = new FoodDto();
    	
    	try {
        	// 1. 연결 얻기
        	conn = DBUtil.getConnection();
        	
        	// 2. Statement 생성
        	String sql = 	"SELECT food_code, food_name, category, energy_kcal, protein_g, fat_g, carbohydrate_g, sugar_g, sodium_mg " +
        					"FROM food_nutrition " +
        					"WHERE food_code = ? ";
        	
        	pstmt = conn.prepareStatement(sql);
        	
        	pstmt.setString(1, code);
        	
        	// 3. SQL 실행
        	rs = pstmt.executeQuery();
        	
        	// 4. 결과 집합 처리
        	if (rs.next()) {
        		food.setCode(rs.getString("food_code"));
        		food.setName(rs.getString("food_name"));
        		food.setCategory(rs.getString("category"));
        		food.setKcal(rs.getDouble("energy_kcal"));
        		food.setProtein(rs.getDouble("protein_g"));
        		food.setFat(rs.getDouble("fat_g"));
        		food.setCarbo(rs.getDouble("carbohydrate_g"));
        		food.setSugar(rs.getDouble("sugar_g"));
        		food.setSodium(rs.getDouble("sodium_mg"));
        		
        		return food;
        	}
    	} 
    	catch(SQLException e) {
    		e.printStackTrace();
    	}
    	finally {
    		DBUtil.close(rs, pstmt, conn);
    	}
    	
        return null;
    }

    @Override
    public List<FoodDto> searchByName(String name) {
    	List<FoodDto> list = new ArrayList<>();
    	
    	PreparedStatement pstmt = null;
    	ResultSet rs = null;
    	Connection conn = null;
    	
    	try {
        	// 1. 연결 얻기
        	conn = DBUtil.getConnection();
        	
        	// 2. Statement 생성
        	String sql = 	"SELECT food_code, food_name, category, energy_kcal, protein_g, fat_g, carbohydrate_g, sugar_g, sodium_mg " +
        					"FROM food_nutrition " +
        					"WHERE food_name LIKE ? ";
        	
        	pstmt = conn.prepareStatement(sql);
        	
        	pstmt.setString(1, "%"+name+"%");
        	
        	// 3. SQL 실행
        	rs = pstmt.executeQuery();
        	
        	// 4. 결과 집합 처리
        	while (rs.next()) {
        		FoodDto food = new FoodDto();
        		food.setCode(rs.getString("food_code"));
        		food.setName(rs.getString("food_name"));
        		food.setCategory(rs.getString("category"));
        		food.setKcal(rs.getDouble("energy_kcal"));
        		food.setProtein(rs.getDouble("protein_g"));
        		food.setFat(rs.getDouble("fat_g"));
        		food.setCarbo(rs.getDouble("carbohydrate_g"));
        		food.setSugar(rs.getDouble("sugar_g"));
        		food.setSodium(rs.getDouble("sodium_mg"));
        		
        		list.add(food);
        	}
    	} 
    	catch(SQLException e) {
    		e.printStackTrace();
    	}
    	finally {
    		DBUtil.close(rs, pstmt, conn);
    	}
    	
        return list;
    }

    @Override
    public List<FoodDto> searchByCategory(String category) {
    	return null;
    }

    @Override
    public void insert(FoodDto food) {
    }
}
