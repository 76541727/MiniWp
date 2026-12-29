package com.miniwp.controller.admin;

import com.miniwp.common.R;
import com.miniwp.service.DashboardService;
import com.miniwp.vo.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/stats")
    public R<StatsVO> stats() {
        return R.ok(dashboardService.stats());
    }
}
