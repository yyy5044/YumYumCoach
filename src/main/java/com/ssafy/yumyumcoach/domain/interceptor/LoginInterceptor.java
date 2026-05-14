package com.ssafy.yumyumcoach.domain.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		String loginId = (String) request.getSession().getAttribute("loginId");
		if (loginId == null) {
			response.sendRedirect(request.getContextPath() + "/member?action=loginForm");
			return false;
		}
		
		return true;

	}
}
