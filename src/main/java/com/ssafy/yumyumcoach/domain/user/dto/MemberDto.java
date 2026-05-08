package com.ssafy.yumyumcoach.domain.user.dto;

/**
 * 회원 정보 DTO
 * - 식단 도메인의 userId(String)와 호환되도록 loginId를 식별자로 사용
 * - status: ACTIVE / INACTIVE
 */
public class MemberDto {
    private String loginId;        // 로그인 아이디 (식별자)
    private String passwordHash;   // 해시된 비밀번호
    private String passwordSalt;   // 해시 salt
    private String name;           // 이름
    private Double height;         // 키(cm)
    private Double weight;         // 몸무게(kg)
    private String disease;        // 질병/알레르기
    private String status;         // ACTIVE / INACTIVE

    public MemberDto() {}

    public MemberDto(String loginId, String passwordHash, String passwordSalt,
                     String name, Double height, Double weight, String disease, String status) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.disease = disease;
        this.status = status;
    }

    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getDisease() { return disease; }
    public void setDisease(String disease) { this.disease = disease; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "MemberDto [loginId=" + loginId + ", name=" + name + ", status=" + status + "]";
    }
}
