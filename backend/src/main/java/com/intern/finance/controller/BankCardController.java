package com.intern.finance.controller;

import com.intern.finance.common.ApiResponse;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.BankCardQueryRequest;
import com.intern.finance.dto.BankCardSaveRequest;
import com.intern.finance.service.BankCardService;
import com.intern.finance.service.PermissionService;
import com.intern.finance.vo.BankCardOptionVO;
import com.intern.finance.vo.BankCardBalanceTrendVO;
import com.intern.finance.vo.BankCardExpenseRankVO;
import com.intern.finance.vo.BankCardStatisticsVO;
import com.intern.finance.vo.BankCardVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/finance/bank-cards")
@RequiredArgsConstructor
public class BankCardController {

    private final BankCardService bankCardService;
    private final PermissionService permissionService;

    @GetMapping
    public ApiResponse<PageResponse<BankCardVO>> page(BankCardQueryRequest request) {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.page(request));
    }

    @GetMapping("/options")
    public ApiResponse<List<BankCardOptionVO>> options() {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.options());
    }

    @GetMapping("/{id}")
    public ApiResponse<BankCardVO> detail(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.getById(id));
    }

    @GetMapping("/{id}/statistics")
    public ApiResponse<BankCardStatisticsVO> statistics(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.statistics(id));
    }

    @GetMapping("/{id}/balance-trend")
    public ApiResponse<List<BankCardBalanceTrendVO>> balanceTrend(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.balanceTrend(id));
    }

    @GetMapping("/expense-rank")
    public ApiResponse<List<BankCardExpenseRankVO>> expenseRank() {
        permissionService.requirePermission("bank-card:view");
        return ApiResponse.success(bankCardService.expenseRank());
    }

    @PostMapping
    public ApiResponse<BankCardVO> create(@Valid @RequestBody BankCardSaveRequest request) {
        permissionService.requirePermission("bank-card:create");
        return ApiResponse.success(bankCardService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<BankCardVO> update(@PathVariable Long id, @Valid @RequestBody BankCardSaveRequest request) {
        permissionService.requirePermission("bank-card:edit");
        return ApiResponse.success(bankCardService.update(id, request));
    }

    @PutMapping("/{id}/unbind")
    public ApiResponse<Void> unbind(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:unbind");
        bankCardService.unbind(id);
        return ApiResponse.success("success", null);
    }

    @PutMapping("/{id}/default")
    public ApiResponse<BankCardVO> setDefault(@PathVariable Long id) {
        permissionService.requirePermission("bank-card:default");
        return ApiResponse.success(bankCardService.setDefault(id));
    }
}
