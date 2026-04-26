package com.re.ss15b5;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/promotion")
public class VoucherController {
    @Autowired
    private VoucherService voucherService;

    @PostMapping("/apply")
    public String applyVoucher(@RequestParam String code, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        try {
            voucherService.claimVoucher(userId, code);
            model.addAttribute("successMsg", "Chúc mừng! Bạn đã áp dụng mã thành công.");
        } catch (Exception e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "cart-page";
        }

        return "cart-page";
    }
}
