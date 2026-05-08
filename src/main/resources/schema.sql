-- ============================================================
-- YumYumCoach DB 초기화 스크립트
-- 실행 순서: MySQL Workbench 또는 CLI에서 전체 실행
-- ============================================================

CREATE DATABASE IF NOT EXISTS yumyumcoach
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE yumyumcoach;

-- member 테이블 (user 도메인)
CREATE TABLE IF NOT EXISTS member (
    login_id      VARCHAR(50)  NOT NULL PRIMARY KEY   COMMENT '로그인 아이디',
    password_hash VARCHAR(255) NOT NULL               COMMENT 'PBKDF2 해시',
    password_salt VARCHAR(255) NOT NULL               COMMENT 'Base64 인코딩 salt',
    name          VARCHAR(100) NOT NULL               COMMENT '이름',
    height        DOUBLE                              COMMENT '키(cm)',
    weight        DOUBLE                              COMMENT '몸무게(kg)',
    disease       VARCHAR(500)                        COMMENT '질병/알레르기',
    status        VARCHAR(10)  NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE | INACTIVE',
    CONSTRAINT chk_member_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='회원 정보';
