package com.atguigu.tingshu.account.api;

import com.atguigu.tingshu.account.service.UserAccountService;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.vo.account.AccountDeductVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Tag(name = "用户账户管理")
@RestController
@RequestMapping("api/account")
@SuppressWarnings({"all"})
public class UserAccountApiController {

	@Autowired
	private UserAccountService userAccountService;

	@GetMapping("/userAccount/getAvailableAmount")
	@Operation(summary = "获取账户可用余额")
	@GuiguLogin
	public Result<BigDecimal> getAvailableAmount() {
		Long userId = AuthContextHolder.getUserId();
		BigDecimal availableAmount = userAccountService.getAvailableAmount(userId);
		return Result.ok(availableAmount);
	}

	@PostMapping("/userAccount/checkAndDeduct")
	@Operation(summary = "检查余额及扣减余额")
	@GuiguLogin
	public Result checkAndDeduct(@RequestBody AccountDeductVo accountDeductVo){
		userAccountService.checkAndDeduct(accountDeductVo);
		return Result.ok();
	}

}

