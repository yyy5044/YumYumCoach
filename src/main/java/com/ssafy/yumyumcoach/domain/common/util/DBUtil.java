package com.ssafy.yumyumcoach.domain.common.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DBUtil {

    private final String URL;
    private final String USERNAME;
    private final String PASSWORD;
    
    public DBUtil(@Value("${db.url}") String URL, @Value("${db.username}") String USERNAME, @Value("${db.password}") String PASSWORD) {
    	this.URL = URL;
    	this.USERNAME = USERNAME;
    	this.PASSWORD = PASSWORD;
    }
    
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public void close(AutoCloseable... resources) {
        for (AutoCloseable res : resources) {
            if (res != null) {
                try { res.close(); } catch (Exception ignored) {}
            }
        }
    }
}
