package com.ssafy.yumyumcoach.domain.user.dto;

/**
 * 회원 정보 DTO.
 * loginId를 사용자 식별자로 사용한다.
 */
public class MemberDto {
    private String loginId;
    private String passwordHash;
    private String passwordSalt;
    private String name;
    private Double height;
    private Double weight;
    private String disease;
    private String status;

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
