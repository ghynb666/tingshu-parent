package com.atguigu.tingshu.order.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.order.OrderInfo;
import com.atguigu.tingshu.order.service.OrderInfoService;
import com.atguigu.tingshu.vo.order.OrderInfoVo;
import com.atguigu.tingshu.vo.order.TradeVo;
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
	public Result<OrderInfo> getOrderInfo(@PathVariable("orderNo") String orderNo) {
		OrderInfo orderInfo = orderInfoService.getOrderInfo(orderNo);
		return Result.ok(orderInfo);
	}


}

