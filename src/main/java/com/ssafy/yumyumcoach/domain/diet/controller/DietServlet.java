package com.ssafy.yumyumcoach.domain.diet.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


import com.ssafy.yumyumcoach.domain.common.util.ControllerHelper;
import com.ssafy.yumyumcoach.domain.diet.dto.DietDto;
import com.ssafy.yumyumcoach.domain.diet.dto.DietItemDto;
import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;
import com.ssafy.yumyumcoach.domain.diet.service.DietService;
import com.ssafy.yumyumcoach.domain.diet.service.DietServiceImpl;
import com.ssafy.yumyumcoach.domain.diet.service.FoodService;
import com.ssafy.yumyumcoach.domain.diet.service.FoodServiceImpl;
import com.ssafy.yumyumcoach.domain.user.controller.MemberServlet;


@WebServlet("/diet")
public class DietServlet extends HttpServlet implements ControllerHelper {
    private static final long serialVersionUID = 1L;

    private final FoodService foodService = FoodServiceImpl.getInstance();
    private final DietService dietService = DietServiceImpl.getInstance();

    // F105: 성인 1일 권장 섭취량 (한국인 영양소 섭취기준 평균치)
    private static final double REC_KCAL = 2000.0;
    private static final double REC_CARBO = 324.0;   // 2000kcal × 65% ÷ 4
    private static final double REC_PROTEIN = 55.0;
    private static final double REC_FAT = 55.0;      // 2000kcal × 25% ÷ 9
    // 영양소별 에너지 환산 계수 (Atwater 공식)
    private static final double KCAL_PER_G_CARBO = 4.0;
    private static final double KCAL_PER_G_PROTEIN = 4.0;
    private static final double KCAL_PER_G_FAT = 9.0;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        process(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        process(request, response);
    }

    private void process(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = getAction(request);

        // home 액션 외에는 모두 로그인 필요
        if (!"home".equals(action) && currentUserId(request) == null) {
            response.sendRedirect("member?action=loginForm");
            return;
        }

        switch (action) {
            case "home":
                doHome(request, response);
                break;
            case "main":
                doMain(request, response);
                break;
            case "searchFood":
                doSearchFood(request, response);
                break;
            case "addDiet":
                doAddDiet(request, response);
                break;
            case "saveDiet":
                doSaveDiet(request, response);
                break;
            case "list":
                doList(request, response);
                break;
            case "detail":
                doDetail(request, response);
                break;
            case "editForm":
                doEditForm(request, response);
                break;
            case "updateDiet":
                doUpdateDiet(request, response);
                break;
            case "deleteDiet":
                doDeleteDiet(request, response);
                break;
            case "analyze":
                doAnalyze(request, response);
                break;
            default:
                doMain(request, response);
                break;
        }
    }

    private void doHome(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        forward(request, response, "/index.jsp");
    }

    private void doMain(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        forward(request, response, "/diet/dietMain.jsp");
    }

    private void doSearchFood(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = request.getParameter("name");
        List<FoodDto> list = foodService.getFoodList(name != null ? name : "");
        request.setAttribute("foods", list);
        forward(request, response, "/diet/searchFood.jsp");
    }

    private void doAddDiet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String code = request.getParameter("code");
        String amountStr = request.getParameter("amount");
        String name = request.getParameter("name");

        if (code != null && amountStr != null) {
            try {
                int amount = Integer.parseInt(amountStr);
                FoodDto food = foodService.getFoodDetail(code);
                if (food != null) {
                    HttpSession session = request.getSession();
                    @SuppressWarnings("unchecked")
                    List<DietItemDto> cart = (List<DietItemDto>) session.getAttribute("cart");
                    if (cart == null) {
                        cart = new ArrayList<>();
                        session.setAttribute("cart", cart);
                    }
                    cart.add(new DietItemDto(food, amount));
                }
            } catch (NumberFormatException e) {
                // amount가 숫자가 아니면 담지 않고 그냥 검색 페이지로 돌아감
            }
        }

        String encodedName = URLEncoder.encode(name != null ? name : "", "UTF-8");
        response.sendRedirect("diet?action=searchFood&name=" + encodedName);
    }

    private void doSaveDiet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        List<DietItemDto> cart = (List<DietItemDto>) session.getAttribute("cart");

        if (cart != null && !cart.isEmpty()) {
            dietService.addDiet(currentUserId(request), cart);
            session.removeAttribute("cart");
        }

        response.sendRedirect("diet?action=list");
    }

    private void doList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userId = currentUserId(request);
        List<DietDto> list = dietService.getDietList(userId);
        request.setAttribute("dietList", list);
        forward(request, response, "/diet/dietList.jsp");
    }

    // F102: 식단 상세 조회
    private void doDetail(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int dietId = Integer.parseInt(request.getParameter("dietId"));
        DietDto diet = dietService.getDiet(dietId);
        request.setAttribute("diet", diet);
        forward(request, response, "/diet/dietDetail.jsp");
    }

    // F103: 식단 수정 폼
    private void doEditForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int dietId = Integer.parseInt(request.getParameter("dietId"));
        DietDto diet = dietService.getDiet(dietId);
        request.setAttribute("diet", diet);
        forward(request, response, "/diet/dietEdit.jsp");
    }

    // F103: 식단 수정 처리 (각 아이템의 수량(인분) 변경)
    private void doUpdateDiet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int dietId = Integer.parseInt(request.getParameter("dietId"));
        String[] amounts = request.getParameterValues("amount");

        DietDto diet = dietService.getDiet(dietId);
        if (diet != null && amounts != null) {
            List<DietItemDto> oldItems = diet.getItems();
            List<DietItemDto> newItems = new ArrayList<>();
            for (int i = 0; i < oldItems.size(); i++) {
                int newAmount;
                try {
                    newAmount = Integer.parseInt(amounts[i]);
                } catch (NumberFormatException e) {
                    newAmount = oldItems.get(i).getAmount();
                }
                if (newAmount < 1) newAmount = 1;
                newItems.add(new DietItemDto(oldItems.get(i).getFood(), newAmount));
            }
            diet.setItems(newItems);
            dietService.modifyDiet(diet);
        }

        response.sendRedirect("diet?action=detail&dietId=" + dietId);
    }

    // F104: 식단 삭제
    private void doDeleteDiet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int dietId = Integer.parseInt(request.getParameter("dietId"));
        dietService.removeDiet(dietId);
        response.sendRedirect("diet?action=list");
    }

    // F105: 공식 기반 영양 분석 (Atwater 공식 + 한국인 영양소 섭취기준 비교)
    private void doAnalyze(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String userId = currentUserId(request);
        String today = LocalDate.now().toString(); // yyyy-MM-dd

        List<DietDto> all = dietService.getDietList(userId);
        List<DietDto> todayDiets = new ArrayList<>();
        double totalKcal = 0, totalProtein = 0, totalFat = 0, totalCarbo = 0;

        for (DietDto d : all) {
            if (d.getRegDate() != null && d.getRegDate().startsWith(today)) {
                todayDiets.add(d);
                totalKcal += d.getTotalKcal();
                totalProtein += d.getTotalProtein();
                totalFat += d.getTotalFat();
                totalCarbo += d.getTotalCarbo();
            }
        }

        // 공식 1. Atwater 공식으로 영양소별 칼로리 환산 (탄·단 4kcal/g, 지 9kcal/g)
        double kcalFromCarbo = totalCarbo * KCAL_PER_G_CARBO;
        double kcalFromProtein = totalProtein * KCAL_PER_G_PROTEIN;
        double kcalFromFat = totalFat * KCAL_PER_G_FAT;
        double kcalFromMacros = kcalFromCarbo + kcalFromProtein + kcalFromFat;

        // 공식 2. 탄단지 에너지 비율 (%) — 권장 비율: 탄 55~65 / 단 7~20 / 지 15~30
        double ratioCarbo = kcalFromMacros > 0 ? (kcalFromCarbo / kcalFromMacros) * 100 : 0;
        double ratioProtein = kcalFromMacros > 0 ? (kcalFromProtein / kcalFromMacros) * 100 : 0;
        double ratioFat = kcalFromMacros > 0 ? (kcalFromFat / kcalFromMacros) * 100 : 0;

        // 공식 3. 권장 섭취량 대비 비율 (%)
        double pctKcal = (totalKcal / REC_KCAL) * 100;
        double pctCarbo = (totalCarbo / REC_CARBO) * 100;
        double pctProtein = (totalProtein / REC_PROTEIN) * 100;
        double pctFat = (totalFat / REC_FAT) * 100;

        request.setAttribute("date", today);
        request.setAttribute("todayDiets", todayDiets);

        request.setAttribute("totalKcal", totalKcal);
        request.setAttribute("totalProtein", totalProtein);
        request.setAttribute("totalFat", totalFat);
        request.setAttribute("totalCarbo", totalCarbo);

        request.setAttribute("kcalFromCarbo", kcalFromCarbo);
        request.setAttribute("kcalFromProtein", kcalFromProtein);
        request.setAttribute("kcalFromFat", kcalFromFat);

        request.setAttribute("ratioCarbo", ratioCarbo);
        request.setAttribute("ratioProtein", ratioProtein);
        request.setAttribute("ratioFat", ratioFat);

        request.setAttribute("recKcal", REC_KCAL);
        request.setAttribute("recCarbo", REC_CARBO);
        request.setAttribute("recProtein", REC_PROTEIN);
        request.setAttribute("recFat", REC_FAT);

        request.setAttribute("pctKcal", pctKcal);
        request.setAttribute("pctCarbo", pctCarbo);
        request.setAttribute("pctProtein", pctProtein);
        request.setAttribute("pctFat", pctFat);

        forward(request, response, "/diet/analyze.jsp");
    }

    /** 세션에서 로그인 사용자의 loginId를 반환 (없으면 null) */
    private String currentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute(MemberServlet.SESSION_LOGIN_ID);
    }
}
