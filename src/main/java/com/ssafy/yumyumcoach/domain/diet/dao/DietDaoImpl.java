package com.ssafy.yumyumcoach.domain.diet.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.ssafy.yumyumcoach.domain.common.util.DBUtil;
import com.ssafy.yumyumcoach.domain.diet.dto.DietDto;
import com.ssafy.yumyumcoach.domain.diet.dto.DietItemDto;
import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;

public class DietDaoImpl implements DietDao {

    private static final DietDao instance = new DietDaoImpl();
    private DietDaoImpl() {}
    public static DietDao getInstance() { return instance; }

    @Override
    public void insert(DietDto diet) {
    	PreparedStatement pstmt = null;
    	Connection conn = null;
    	
    	try {
        	// 1. 연결 얻기
        	conn = DBUtil.getConnection();
        	
        	conn.setAutoCommit(false); // 자동 커밋 끄기
        	
        	// 2. Statement 생성
        	String insert_diet_log_sql =	"INSERT INTO diet_logs (user_id, log_date) " +
											"VALUES (?, ?) ";
        	
        	pstmt = conn.prepareStatement(insert_diet_log_sql, Statement.RETURN_GENERATED_KEYS);
        	
        	pstmt.setString(1, diet.getUserId());
        	pstmt.setString(2, diet.getRegDate());
        	
        	// 3. SQL 실행
        	pstmt.executeUpdate();
        	
        	// 4. 키 받아두기
        	ResultSet generatedKeys = pstmt.getGeneratedKeys();
        	int dietLogId = 0;
        	if (generatedKeys.next()) {
        		dietLogId = generatedKeys.getInt(1);
        	}
        	
        	List<DietItemDto> items = diet.getItems();
        	
        	String insert_diet_items_sql = 	"INSERT INTO diet_log_items (diet_log_id, food_code, serving_size) " +
											"VALUES (?, ?, ?)";
        	pstmt = conn.prepareStatement(insert_diet_items_sql);
        	
        	for (int i = 0; i < items.size(); i++) {
        		pstmt.setInt(1, dietLogId);
        		pstmt.setString(2, items.get(i).getFood().getCode());
        		pstmt.setInt(3, items.get(i).getAmount());
        		
        		pstmt.executeUpdate();
        	}
        	
        	conn.commit(); // 여기까지 오면 성공 -> 커밋
    	} 
    	catch(SQLException e) {
    		e.printStackTrace();
    		
    		// 실패시 롤백
    		try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); } 
    	}
    	finally {
    		DBUtil.close(pstmt, conn);
    	}
    	
    }

    @Override
    public List<DietDto> selectAllByUserId(String userId) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Connection conn = null;
        List<DietDto> list = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();

            String sql = "SELECT l.diet_log_id, l.user_id, l.log_date, " +
                         "       i.food_code, i.serving_size, " +
                         "       f.food_name, f.category, f.energy_kcal, f.protein_g, f.fat_g, f.carbohydrate_g, f.sugar_g, f.sodium_mg " +
                         "FROM diet_logs l " +
                         "LEFT JOIN diet_log_items i ON l.diet_log_id = i.diet_log_id " +
                         "LEFT JOIN food_nutrition f ON i.food_code = f.food_code " +
                         "WHERE l.user_id = ? " +
                         "ORDER BY l.diet_log_id";

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userId);
            rs = pstmt.executeQuery();

            int currentId = -1;
            DietDto current = null;

            while (rs.next()) {
                int dietLogId = rs.getInt("diet_log_id");

                if (dietLogId != currentId) {
                    current = new DietDto();
                    current.setDietId(dietLogId);
                    current.setUserId(rs.getString("user_id"));
                    current.setRegDate(rs.getString("log_date"));
                    current.setItems(new ArrayList<>());
                    list.add(current);
                    currentId = dietLogId;
                }

                String foodCode = rs.getString("food_code");
                if (foodCode != null) {
                    FoodDto food = new FoodDto();
                    food.setCode(foodCode);
                    food.setName(rs.getString("food_name"));
                    food.setCategory(rs.getString("category"));
                    food.setKcal(rs.getDouble("energy_kcal"));
                    food.setProtein(rs.getDouble("protein_g"));
                    food.setFat(rs.getDouble("fat_g"));
                    food.setCarbo(rs.getDouble("carbohydrate_g"));
                    food.setSugar(rs.getDouble("sugar_g"));
                    food.setSodium(rs.getDouble("sodium_mg"));
                    current.getItems().add(new DietItemDto(food, rs.getInt("serving_size")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }

        return list;
    }

    @Override
    public DietDto selectByDietId(int dietId) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Connection conn = null;
        DietDto diet = null;

        try {
            conn = DBUtil.getConnection();

            String sql = "SELECT l.diet_log_id, l.user_id, l.log_date, " +
                         "       i.food_code, i.serving_size, " +
                         "       f.food_name, f.category, f.energy_kcal, f.protein_g, f.fat_g, f.carbohydrate_g, f.sugar_g, f.sodium_mg " +
                         "FROM diet_logs l " +
                         "LEFT JOIN diet_log_items i ON l.diet_log_id = i.diet_log_id " +
                         "LEFT JOIN food_nutrition f ON i.food_code = f.food_code " +
                         "WHERE l.diet_log_id = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, dietId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                if (diet == null) {
                    diet = new DietDto();
                    diet.setDietId(rs.getInt("diet_log_id"));
                    diet.setUserId(rs.getString("user_id"));
                    diet.setRegDate(rs.getString("log_date"));
                    diet.setItems(new ArrayList<>());
                }

                String foodCode = rs.getString("food_code");
                if (foodCode != null) {
                    FoodDto food = new FoodDto();
                    food.setCode(foodCode);
                    food.setName(rs.getString("food_name"));
                    food.setCategory(rs.getString("category"));
                    food.setKcal(rs.getDouble("energy_kcal"));
                    food.setProtein(rs.getDouble("protein_g"));
                    food.setFat(rs.getDouble("fat_g"));
                    food.setCarbo(rs.getDouble("carbohydrate_g"));
                    food.setSugar(rs.getDouble("sugar_g"));
                    food.setSodium(rs.getDouble("sodium_mg"));
                    diet.getItems().add(new DietItemDto(food, rs.getInt("serving_size")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(rs, pstmt, conn);
        }

        return diet;
    }

    @Override
    public void update(DietDto diet) {
        PreparedStatement pstmt = null;
        Connection conn = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            String deleteSql = "DELETE FROM diet_log_items WHERE diet_log_id = ?";
            pstmt = conn.prepareStatement(deleteSql);
            pstmt.setInt(1, diet.getDietId());
            pstmt.executeUpdate();

            String insertSql = "INSERT INTO diet_log_items (diet_log_id, food_code, serving_size) VALUES (?, ?, ?)";
            pstmt = conn.prepareStatement(insertSql);

            for (DietItemDto item : diet.getItems()) {
                pstmt.setInt(1, diet.getDietId());
                pstmt.setString(2, item.getFood().getCode());
                pstmt.setInt(3, item.getAmount());
                pstmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }

    @Override
    public void delete(int dietId) {
        PreparedStatement pstmt = null;
        Connection conn = null;

        try {
            conn = DBUtil.getConnection();

            String sql = "DELETE FROM diet_logs WHERE diet_log_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, dietId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(pstmt, conn);
        }
    }
}
