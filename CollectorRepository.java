package scrap.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // Collector dashboard page
    @GetMapping("/collector/dashboard")
    public String collectorDashboard() {
        return "collector/dashboard"; // templates/collector/dashboard.html
    }

    // Pending scrap collection list
    @GetMapping("/collector/pending-list")
    public String pendingList() {
        return "collector/pending-list"; // templates/collector/pending-list.html
    }

    // Collector history page
    @GetMapping("/collector/history")
    public String collectorHistory() {
        return "collector/history"; // templates/collector/history.html
    }

    // Collector rewards page
    @GetMapping("/collector/rewards")
    public String collectorRewards() {
        return "collector/rewards"; // templates/collector/rewards.html
    }
}
