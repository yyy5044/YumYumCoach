package com.ssafy.yumyumcoach.domain.common;

import com.ssafy.yumyumcoach.domain.common.util.DBUtil;
import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;
import com.ssafy.yumyumcoach.domain.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.Statement;

/**
 * 애플리케이션 시작 시 스키마 생성 + 더미 데이터를 삽입한다.
 * DB URL에 createDatabaseIfNotExist=true 옵션으로 DB 자동 생성.
 * 비밀번호는 PBKDF2 해시가 필요하므로 MemberService.signup()을 통해 삽입.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final MemberService memberService;
    private final DBUtil dbUtil;
    
    @Override
    public void run(ApplicationArguments args) throws Exception {
        initSchema();
        seedData();
    }

    private static final String CREATE_MEMBER_TABLE =
        "CREATE TABLE IF NOT EXISTS member (" +
        "    login_id      VARCHAR(50)  NOT NULL PRIMARY KEY," +
        "    password_hash VARCHAR(255) NOT NULL," +
        "    password_salt VARCHAR(255) NOT NULL," +
        "    name          VARCHAR(100) NOT NULL," +
        "    height        DOUBLE," +
        "    weight        DOUBLE," +
        "    disease       VARCHAR(500)," +
        "    status        VARCHAR(10)  NOT NULL DEFAULT 'ACTIVE'," +
        "    CONSTRAINT chk_member_status CHECK (status IN ('ACTIVE', 'INACTIVE'))" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

    private static final String CREATE_FOOD_NUTRITION_TABLE =
        "CREATE TABLE IF NOT EXISTS food_nutrition (" +
        "    food_code       VARCHAR(50)   NOT NULL," +
        "    food_name       VARCHAR(200)  NOT NULL," +
        "    category        VARCHAR(100)  NULL," +
        "    weight          VARCHAR(50)   NULL," +
        "    energy_kcal     DECIMAL(10,2) NULL," +
        "    protein_g       DECIMAL(10,2) NULL," +
        "    fat_g           DECIMAL(10,2) NULL," +
        "    carbohydrate_g  DECIMAL(10,2) NULL," +
        "    sugar_g         DECIMAL(10,2) NULL," +
        "    sodium_mg       DECIMAL(10,2) NULL," +
        "    cholesterol_mg  DECIMAL(10,2) NULL," +
        "    saturated_fat_g DECIMAL(10,2) NULL," +
        "    trans_fat_g     DECIMAL(10,2) NULL," +
        "    caffeine_mg     DECIMAL(10,2) NULL," +
        "    PRIMARY KEY (food_code)," +
        "    FULLTEXT KEY idx_ft_food_name (food_name)" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

    private static final String CREATE_DIET_LOGS_TABLE =
        "CREATE TABLE IF NOT EXISTS diet_logs (" +
        "    diet_log_id INT AUTO_INCREMENT PRIMARY KEY," +
        "    user_id     VARCHAR(50) NOT NULL," +
        "    log_date    DATETIME    NOT NULL," +
        "    CONSTRAINT fk_diet_logs_user_id" +
        "        FOREIGN KEY (user_id) REFERENCES member (login_id)" +
        "        ON DELETE CASCADE ON UPDATE CASCADE" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

    private static final String CREATE_DIET_LOG_ITEMS_TABLE =
        "CREATE TABLE IF NOT EXISTS diet_log_items (" +
        "    diet_log_item_id INT AUTO_INCREMENT PRIMARY KEY," +
        "    diet_log_id      INT         NOT NULL," +
        "    food_code        VARCHAR(50) NOT NULL," +
        "    serving_size     INT         NOT NULL DEFAULT 1," +
        "    CONSTRAINT fk_diet_log_items_diet_log_id" +
        "        FOREIGN KEY (diet_log_id) REFERENCES diet_logs (diet_log_id)" +
        "        ON DELETE CASCADE ON UPDATE CASCADE," +
        "    CONSTRAINT fk_diet_log_items_food_code" +
        "        FOREIGN KEY (food_code) REFERENCES food_nutrition (food_code)" +
        "        ON DELETE RESTRICT ON UPDATE CASCADE" +
        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";


    private void initSchema() {
        try (Connection conn = dbUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(CREATE_MEMBER_TABLE);
            System.out.println("[DataInitializer] member 테이블 준비 완료");
            stmt.executeUpdate(CREATE_FOOD_NUTRITION_TABLE);
            System.out.println("[DataInitializer] food_nutrition 테이블 준비 완료");
            stmt.executeUpdate(CREATE_DIET_LOGS_TABLE);
            System.out.println("[DataInitializer] diet_logs 테이블 준비 완료");
            stmt.executeUpdate(CREATE_DIET_LOG_ITEMS_TABLE);
            System.out.println("[DataInitializer] diet_log_items 테이블 준비 완료");
        } catch (Exception e) {
            System.err.println("[DataInitializer] 스키마 초기화 실패: " + e.getMessage());
            throw new RuntimeException("스키마 초기화 실패", e);
        }
    }

    private void seedData() {
        seed(memberService, "admin", "1234", "관리자", null,  null,  null);
        seed(memberService, "hong",  "1234", "홍길동", 175.0, 70.0,  null);
        seed(memberService, "kim",   "1234", "김영희", 163.0, 55.0,  "당뇨");
        seed(memberService, "lee",   "1234", "이철수", 180.0, 82.0,  null);
        seed(memberService, "park",  "1234", "박지수", 168.0, 60.0,  "고혈압");
    }

    private void seed(MemberService service, String loginId, String password,
                      String name, Double height, Double weight, String disease) {
        try {
            MemberDto dto = new MemberDto();
            dto.setLoginId(loginId);
            dto.setName(name);
            dto.setHeight(height);
            dto.setWeight(weight);
            dto.setDisease(disease);
            service.signup(dto, password);
            System.out.println("[DataInitializer] 계정 삽입: " + loginId);
        } catch (IllegalStateException e) {
            // 이미 존재하는 계정 — 정상 케이스, 건너뜀
        } catch (Exception e) {
            System.err.println("[DataInitializer] 계정 삽입 실패 (" + loginId + "): " + e.getMessage());
        }
    }
}
