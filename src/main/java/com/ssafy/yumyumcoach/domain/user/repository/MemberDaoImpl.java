package com.ssafy.yumyumcoach.domain.user.repository;

import com.ssafy.yumyumcoach.domain.common.util.DBUtil;
import com.ssafy.yumyumcoach.domain.user.dto.MemberDto;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class MemberDaoImpl implements MemberDao {
	
	private final DBUtil dbUtil;

    @Override
    public void insert(MemberDto member) {
        String sql = "INSERT INTO member (login_id, password_hash, password_salt, name, height, weight, disease, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbUtil.getConnection();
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
        if (loginId == null) {
            return null;
        }

        String sql = "SELECT * FROM member WHERE login_id = ?";
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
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
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("회원 전체 조회 실패: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(MemberDto member) {
        String sql = "UPDATE member SET name=?, height=?, weight=?, disease=? WHERE login_id=?";
        try (Connection conn = dbUtil.getConnection();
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
        try (Connection conn = dbUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loginId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("회원 탈퇴 처리 실패: " + e.getMessage(), e);
        }
    }

    private MemberDto mapRow(ResultSet rs) throws SQLException {
        MemberDto member = new MemberDto();
        member.setLoginId(rs.getString("login_id"));
        member.setPasswordHash(rs.getString("password_hash"));
        member.setPasswordSalt(rs.getString("password_salt"));
        member.setName(rs.getString("name"));

        double height = rs.getDouble("height");
        member.setHeight(rs.wasNull() ? null : height);

        double weight = rs.getDouble("weight");
        member.setWeight(rs.wasNull() ? null : weight);

        member.setDisease(rs.getString("disease"));
        member.setStatus(rs.getString("status"));
        return member;
    }

    private void setNullableDouble(PreparedStatement pstmt, int index, Double value) throws SQLException {
        if (value != null) {
            pstmt.setDouble(index, value);
        } else {
            pstmt.setNull(index, Types.DOUBLE);
        }
    }
}
