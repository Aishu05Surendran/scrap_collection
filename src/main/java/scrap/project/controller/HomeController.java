package scrap.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Landing page
    @GetMapping("/")
    public String index() {
        return "EcoBinFrontend/index"; // templates/EcoBinFrontend/index.html
    }

    // Customer login page
    @GetMapping("/customer-login")
    public String customerLogin() {
        return "EcoBinFrontend/customer-login"; // templates/EcoBinFrontend/customer-login.html
    }

    // Collector login page
    @GetMapping("/collector-login")
    public String collectorLogin() {
        return "EcoBinFrontend/collector-login"; // templates/EcoBinFrontend/collector-login.html
    }

    // Optional customer pages
    @GetMapping("/customer/dashboard")
    public String customerDashboard() {
        return "customer/dashboard";
    }

    @GetMapping("/customer/submit-scrap")
    public String submitScrap() {
        return "customer/submit-scrap";
    }

    @GetMapping("/customer/order-success")
    public String orderSuccess() {
        return "customer/order-success";
    }

    @GetMapping("/customer/rewards")
    public String rewards() {
        return "customer/rewards";
    }

    @GetMapping("/customer/history")
    public String customerHistory() {
        return "customer/history";
    }

    @GetMapping("/customer/leaderboard")
    public String leaderboard() {
        return "customer/leaderboard";
    }
}
