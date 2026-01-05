package com.atguigu.tingshu.order.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.order.service.OrderInfoService;
import com.atguigu.tingshu.vo.order.OrderInfoVo;
import com.atguigu.tingshu.vo.order.TradeVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "订单管理")
@RestController
@RequestMapping("api/order")
@SuppressWarnings({"all"})
public class OrderInfoApiController {

	@Autowired
	private OrderInfoService orderInfoService;


	@PostMapping("/orderInfo/trade")
	@Operation(summary = "订单确认(数据汇总)")
	@GuiguLogin
	public Result<OrderInfoVo> trade(@RequestBody TradeVo tradeVo) {
		Long userId = AuthContextHolder.getUserId();
	    OrderInfoVo orderInfoVo	= orderInfoService.trade(tradeVo,userId);
		return Result.ok(orderInfoVo);
	}

	@PostMapping("/orderInfo/submitOrder")
	@Operation(summary = "提交订单")
	@GuiguLogin
	public Result<Map<String,String>> submitOrder(@RequestBody OrderInfoVo orderInfoVo) {
		Long userId = AuthContextHolder.getUserId();
		Map<String,String> map = orderInfoService.submitOrder(userId,orderInfoVo);
		return Result.ok(map);
	}

	@GetMapping("/orderInfo/getOrderInfo/{orderNo}")
	@Operation(summary = "根据订单号获取订单相关信息")
	@GuiguLogin
	public Result<OrderInfo> getOrderInfo(@PathVariable("orderNo") String orderNo) {
		OrderInfo orderInfo = orderInfoService.getOrderInfo(orderNo);
		return Result.ok(orderInfo);
	}

	@GuiguLogin
	@GetMapping("/orderInfo/findUserPage/{page}/{limit}")
	@Operation(summary = "查询当前用户订单列表（包含订单商品明细）")
	public Result<Page<OrderInfo>> findUserPage(@PathVariable("page") Integer page,
												@PathVariable("limit") Integer limit) {
		Long userId = AuthContextHolder.getUserId();
		Page<OrderInfo> pageInfo = new Page<>(page,limit);
		pageInfo = orderInfoService.findUserPage(pageInfo,userId);
		return Result.ok(pageInfo);
	}

	@GetMapping("/orderInfo/orderPaySuccess/{orderNo}")
	@Operation(summary = "在线付款成功后-更新订单支付状态（新增购买记录）")
	public Result orderPaySuccess(@PathVariable("orderNo") String orderNo) {
		orderInfoService.orderPaySuccess(orderNo);
		return Result.ok();
	}


}

