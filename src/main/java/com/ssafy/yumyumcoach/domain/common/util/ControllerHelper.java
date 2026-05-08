package com.ssafy.yumyumcoach.domain.common.util;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface ControllerHelper {

    // action 파라미터를 안전하게 가져오는 default 메서드
    default String getAction(HttpServletRequest request) {
        String action = request.getParameter("action");
        return (action == null) ? "main" : action;
    }

    // 포워딩 처리를 한 줄로 줄여주는 default 메서드
    default void forward(HttpServletRequest request, HttpServletResponse response, String path) 
            throws ServletException, IOException {
        request.getRequestDispatcher(path).forward(request, response);
    }
}