package com.mysite.sbb.user;

import com.mysite.sbb.DataNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.Map;

@RequiredArgsConstructor
@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    @GetMapping("/signup")
    public String signup(UserCreateForm userCreateForm) {
        return "signup_form";
    }

    @PostMapping("/signup")
    public String signup(@Valid UserCreateForm userCreateForm, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "signup_form";
        }

        if (!userCreateForm.getPassword1().equals(userCreateForm.getPassword2())) {
            bindingResult.rejectValue("password2", "passwordInCorrect",
                    "2개의 패스워드가 일치하지 않습니다.");
            return "signup_form";
        }

        try {
            userService.create(userCreateForm.getUsername(),
                    userCreateForm.getEmail(), userCreateForm.getPassword1());
        }catch(DataIntegrityViolationException e) {
            e.printStackTrace();
            bindingResult.reject("signupFailed", "이미 등록된 사용자입니다.");
            return "signup_form";
        }catch(Exception e) {
            e.printStackTrace();
            bindingResult.reject("signupFailed", e.getMessage());
            return "signup_form";
        }

        return "redirect:/";
    }

    @GetMapping("/login")
    public String login() {
        return "login_form";
    }

    // 비밀번호 찾기
    @GetMapping("/find-password")
    public String findPassword() {
        return "find_password_form";
    }

    @PostMapping("/find-password")
    public String findPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
            userService.sendTempPassword(email);
            redirectAttributes.addFlashAttribute("msg", "임시 비밀번호가 이메일로 발송되었습니다.");
        } catch (DataNotFoundException e) {
            redirectAttributes.addFlashAttribute("msg", "등록되지 않은 이메일입니다.");
        }
        return "redirect:/user/find-password";
    }

    // 비밀번호 변경
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/change-password")
    public String changePassword() {
        return "change_password_form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 Principal principal, RedirectAttributes redirectAttributes,
                                 HttpServletRequest request, HttpServletResponse response) {
        try {
            SiteUser user = userService.getUser(principal.getName());
            userService.changePassword(user, currentPassword, newPassword);
            // 세션 무효화 후 로그아웃
            new SecurityContextLogoutHandler().logout(request, response,
                    SecurityContextHolder.getContext().getAuthentication());
            redirectAttributes.addFlashAttribute("msg", "비밀번호가 변경되었습니다. 다시 로그인해주세요.");
            return "redirect:/user/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("msg", "현재 비밀번호가 일치하지 않습니다.");
            return "redirect:/user/change-password";
        }
    }

    //@PreAuthorize("isAuthenticated()")
    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        System.out.println("########## principal: " + principal);
        System.out.println("########## getName: " + principal.getName());
        Map<String, Object> profile = userService.getProfile(principal.getName());
        model.addAllAttributes(profile);
        return "profile";
    }
}
