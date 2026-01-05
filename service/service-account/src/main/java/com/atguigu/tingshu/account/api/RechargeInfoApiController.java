package com.atguigu.tingshu.account.api;

import com.atguigu.tingshu.account.service.RechargeInfoService;
import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.account.RechargeInfo;
import com.atguigu.tingshu.model.account.UserAccountDetail;
import com.atguigu.tingshu.vo.account.RechargeInfoVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "充值管理")
@RestController
@RequestMapping("api/account")
@SuppressWarnings({"all"})
public class RechargeInfoApiController {

	@Autowired
	private RechargeInfoService rechargeInfoService;

	@GetMapping("/rechargeInfo/getRechargeInfo/{orderNo}")
	@Operation(summary = "根据订单号获取充值信息")
	@GuiguLogin
	public Result<RechargeInfo> rechargeInfo(@PathVariable("orderNo") String orderNo) {
	    RechargeInfo rechargeInfo = rechargeInfoService.getRechargeInfo(orderNo);
		return Result.ok(rechargeInfo);
	}

	@PostMapping("/rechargeInfo/submitRecharge")
	@Operation(summary = "充值余额")
	@GuiguLogin
	public Result<Map<String,String>> submitRecharge(@RequestBody RechargeInfoVo rechargeInfoVo) {
		Long userId = AuthContextHolder.getUserId();
		Map<String,String> map = rechargeInfoService.submitRecharge(rechargeInfoVo,userId);
	   return Result.ok(map);
	}

	@GetMapping("/rechargeInfo/rechargePaySuccess/{orderNo}")
	@Operation(summary = "在线付款成功后-更新充值状态&账户余额及新增账户变动日志")
	@GuiguLogin
	public Result rechargePaySuccess(@PathVariable("orderNo") String orderNo) {
		  rechargeInfoService.rechargePaySuccess(orderNo);
		  return Result.ok();
	}

	@GetMapping("/userAccount/findUserRechargePage/{page}/{limit}")
	@Operation(summary = "查询用户充值记录")
	@GuiguLogin
	public Result<Page<UserAccountDetail>> findUserRechargePage(@PathVariable("page") int page,
																@PathVariable("limit") int limit) {
		Page pageInfo = new Page(page, limit);
		Long userId = AuthContextHolder.getUserId();
		rechargeInfoService.getUserAccountDetailPage(userId,pageInfo, SystemConstant.ACCOUNT_TRADE_TYPE_DEPOSIT);
		return Result.ok(pageInfo);
	}

	/**
	 * 查询用户消费记录
	 *
	 * @param page
	 * @param limit
	 * @return
	 */
	@GuiguLogin
	@Operation(summary = "查询用户消费记录")
	@GetMapping("/userAccount/findUserConsumePage/{page}/{limit}")
	public Result<Page<UserAccountDetail>> getUserConsumePage(@PathVariable int page, @PathVariable int limit) {
		Long userId = AuthContextHolder.getUserId();
		Page<UserAccountDetail> pageInfo = new Page<>(page, limit);
		rechargeInfoService.getUserAccountDetailPage(userId, pageInfo,SystemConstant.ACCOUNT_TRADE_TYPE_MINUS);
		return Result.ok(pageInfo);
	}
 
}

