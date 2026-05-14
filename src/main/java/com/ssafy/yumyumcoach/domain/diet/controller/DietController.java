package com.ssafy.yumyumcoach.domain.diet.controller;

import jakarta.servlet.http.HttpSession;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ssafy.yumyumcoach.domain.common.util.ControllerHelper;
import com.ssafy.yumyumcoach.domain.diet.dto.DietDto;
import com.ssafy.yumyumcoach.domain.diet.dto.DietItemDto;
import com.ssafy.yumyumcoach.domain.diet.dto.FoodDto;
import com.ssafy.yumyumcoach.domain.diet.service.DietService;
import com.ssafy.yumyumcoach.domain.diet.service.FoodService;
import com.ssafy.yumyumcoach.domain.user.controller.MemberController;

@Controller
@RequestMapping("/diet")
public class DietController implements ControllerHelper {
    private final FoodService foodService;
    private final DietService dietService;
    
    public DietController (FoodService foodService, DietService dietService) {
    	this.foodService = foodService;
    	this.dietService = dietService;
    }

    // F105: 성인 1일 권장 섭취량 (한국인 영양소 섭취기준 평균치)
    private static final double REC_KCAL = 2000.0;
    private static final double REC_CARBO = 324.0;   // 2000kcal × 65% ÷ 4
    private static final double REC_PROTEIN = 55.0;
    private static final double REC_FAT = 55.0;      // 2000kcal × 25% ÷ 9
    // 영양소별 에너지 환산 계수 (Atwater 공식)
    private static final double KCAL_PER_G_CARBO = 4.0;
    private static final double KCAL_PER_G_PROTEIN = 4.0;
    private static final double KCAL_PER_G_FAT = 9.0;
    
    @GetMapping("/home")
    public String doHome() {
    	return "index";
    }
    
    @GetMapping("/main")
    public String doMain() {
    	return "diet/dietMain";
    }
    
    @GetMapping("/searchFood")
    public String doSeachFood(@RequestParam(defaultValue = "") String name, Model model) {
    	List<FoodDto> foods = foodService.getFoodList(name);
    	model.addAttribute("foods", foods);
    	return "diet/searchFood";
    }

    
    @PostMapping("/addDiet")
    public String doAddDiet(@RequestParam String code,
    						@RequestParam int amount,
    						@RequestParam(defaultValue = "") String name,
    						HttpSession session) throws UnsupportedEncodingException {
        
    	FoodDto food = foodService.getFoodDetail(code);
        if (food != null) {
            @SuppressWarnings("unchecked")
            List<DietItemDto> cart = (List<DietItemDto>) session.getAttribute("cart");
            if (cart == null) {
                cart = new ArrayList<>();
                session.setAttribute("cart", cart);
            }
            cart.add(new DietItemDto(food, amount));
        }
        
        return "redirect:/diet/searchFood?name=" + URLEncoder.encode(name, "UTF-8");
    }
    
    @PostMapping("/saveDiet")
    public String doSaveDiet(HttpSession session) {
    	String userId = (String) session.getAttribute(MemberController.SESSION_LOGIN_ID);
    	
        @SuppressWarnings("unchecked")
        List<DietItemDto> cart = (List<DietItemDto>) session.getAttribute("cart");
        
        if (cart != null && !cart.isEmpty()) {
            dietService.addDiet(userId, cart);
            session.removeAttribute("cart");
        }
        
    	return "redirect:/diet/list";
    }
    
    @GetMapping("/list")
    public String doList(HttpSession session, Model model) {
    	String userId = (String) session.getAttribute(MemberController.SESSION_LOGIN_ID);
    	List<DietDto> list = dietService.getDietList(userId);
        model.addAttribute("dietList", list);
    	
    	return "diet/dietList";
    }
    
    @GetMapping("/detail")
    public String doDetail(@RequestParam int dietId, Model model) {
        DietDto diet = dietService.getDiet(dietId);
        model.addAttribute("diet", diet);
    	
    	return "diet/dietDetail";
    }

    
    @GetMapping("/editForm")
    public String doEditForm(@RequestParam int dietId, Model model) {
        DietDto diet = dietService.getDiet(dietId);
        model.addAttribute("diet", diet);
        return "diet/dietEdit";
    }

    @PostMapping("/updateDiet")
    public String doUpdateDiet(@RequestParam int dietId,
                               @RequestParam String[] amounts) {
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
        return "redirect:/diet/detail?dietId=" + dietId;
    }

    @PostMapping("/deleteDiet")
    public String doDeleteDiet(@RequestParam int dietId) {
        dietService.removeDiet(dietId);
        return "redirect:/diet/list";
    }

    @GetMapping("/analyze")
    public String doAnalyze(HttpSession session, Model model) {
        String userId = (String) session.getAttribute(MemberController.SESSION_LOGIN_ID);
        String today = LocalDate.now().toString();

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

        double kcalFromCarbo = totalCarbo * KCAL_PER_G_CARBO;
        double kcalFromProtein = totalProtein * KCAL_PER_G_PROTEIN;
        double kcalFromFat = totalFat * KCAL_PER_G_FAT;
        double kcalFromMacros = kcalFromCarbo + kcalFromProtein + kcalFromFat;

        double ratioCarbo = kcalFromMacros > 0 ? (kcalFromCarbo / kcalFromMacros) * 100 : 0;
        double ratioProtein = kcalFromMacros > 0 ? (kcalFromProtein / kcalFromMacros) * 100 : 0;
        double ratioFat = kcalFromMacros > 0 ? (kcalFromFat / kcalFromMacros) * 100 : 0;

        double pctKcal = (totalKcal / REC_KCAL) * 100;
        double pctCarbo = (totalCarbo / REC_CARBO) * 100;
        double pctProtein = (totalProtein / REC_PROTEIN) * 100;
        double pctFat = (totalFat / REC_FAT) * 100;

        model.addAttribute("date", today);
        model.addAttribute("todayDiets", todayDiets);
        model.addAttribute("totalKcal", totalKcal);
        model.addAttribute("totalProtein", totalProtein);
        model.addAttribute("totalFat", totalFat);
        model.addAttribute("totalCarbo", totalCarbo);
        model.addAttribute("kcalFromCarbo", kcalFromCarbo);
        model.addAttribute("kcalFromProtein", kcalFromProtein);
        model.addAttribute("kcalFromFat", kcalFromFat);
        model.addAttribute("ratioCarbo", ratioCarbo);
        model.addAttribute("ratioProtein", ratioProtein);
        model.addAttribute("ratioFat", ratioFat);
        model.addAttribute("recKcal", REC_KCAL);
        model.addAttribute("recCarbo", REC_CARBO);
        model.addAttribute("recProtein", REC_PROTEIN);
        model.addAttribute("recFat", REC_FAT);
        model.addAttribute("pctKcal", pctKcal);
        model.addAttribute("pctCarbo", pctCarbo);
        model.addAttribute("pctProtein", pctProtein);
        model.addAttribute("pctFat", pctFat);

        return "diet/analyze";
    }

}
