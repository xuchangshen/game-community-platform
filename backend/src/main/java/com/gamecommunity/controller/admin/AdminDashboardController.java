package com.gamecommunity.controller.admin;

import com.gamecommunity.common.Result;
import com.gamecommunity.service.AdminDashboardService;
import com.gamecommunity.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping
    public Result<DashboardVO> dashboard() {
        return Result.ok(adminDashboardService.dashboard());
    }
}
