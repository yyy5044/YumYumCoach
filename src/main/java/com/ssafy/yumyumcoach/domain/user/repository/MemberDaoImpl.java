package com.ssafy.yumyumcoach.domain.user.repository;

import com.ssafy.yumyumcoach.domain.common.util.DBUtil;
import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDaoImpl implements MemberDao {

    private static final MemberDao instance = new MemberDaoImpl();
    private MemberDaoImpl() {}
    public static MemberDao getInstance() { return instance; }

    @Override
    public void insert(MemberDto member) {
        String sql = "INSERT INTO member (login_id, password_hash, password_salt, name, height, weight, disease, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getLoginId());
            pstmt.setString(2, member.getPasswordHash());
            pstmt.setString(3, member.getPasswordSalt());
            pstmt.setString(4, member.getName());
            setNullableDouble(pstmt, 5, member.getHeight());
            setNullableDouble(pstmt, 6, member.getWeight());
            pstmt.setString(7, member.getDisease());
            pstmt.setString(8, member.getStatus());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("회원 등록 실패: " + e.getMessage(), e);
        }
    }

    @Override
    public MemberDto selectByLoginId(String loginId) {
        if (loginId == null) return null;
        String sql = "SELECT * FROM member WHERE login_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("회원 조회 실패: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<MemberDto> selectAll() {
        String sql = "SELECT * FROM member";
        List<MemberDto> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("회원 전체 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(MemberDto member) {
        String sql = "UPDATE member SET name=?, height=?, weight=?, disease=? WHERE login_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, member.getName());
            setNullableDouble(pstmt, 2, member.getHeight());
            setNullableDouble(pstmt, 3, member.getWeight());
            pstmt.setString(4, member.getDisease());
            pstmt.setString(5, member.getLoginId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("회원 수정 실패: " + e.getMessage(), e);
        }
    }

    @Override
    public void deactivate(String loginId) {
        String sql = "UPDATE member SET status='INACTIVE' WHERE login_id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("회원 탈퇴 처리 실패: " + e.getMessage(), e);
        }
    }

    private MemberDto mapRow(ResultSet rs) throws SQLException {
        MemberDto m = new MemberDto();
        m.setLoginId(rs.getString("login_id"));
        m.setPasswordHash(rs.getString("password_hash"));
        m.setPasswordSalt(rs.getString("password_salt"));
        m.setName(rs.getString("name"));
        double height = rs.getDouble("height");
        m.setHeight(rs.wasNull() ? null : height);
        double weight = rs.getDouble("weight");
        m.setWeight(rs.wasNull() ? null : weight);
        m.setDisease(rs.getString("disease"));
        m.setStatus(rs.getString("status"));
        return m;
    }

    private void setNullableDouble(PreparedStatement pstmt, int index, Double value) throws SQLException {
        if (value != null) pstmt.setDouble(index, value);
        else pstmt.setNull(index, Types.DOUBLE);
    }
}
