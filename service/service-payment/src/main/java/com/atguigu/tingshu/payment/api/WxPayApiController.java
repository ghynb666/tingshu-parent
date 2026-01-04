package com.atguigu.tingshu.payment.api;

import com.atguigu.tingshu.common.annotation.GuiguLogin;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.payment.service.WxPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "微信支付接口")
@RestController
@RequestMapping("api/payment")
@Slf4j
public class WxPayApiController {

    @Autowired
    private WxPayService wxPayService;

    @PostMapping("/wxPay/createJsapi/{paymentType}/{orderNo}")
    @Operation(summary = "微信下单")
    @GuiguLogin
    public Result<Map<String,String>> createJsapi(@PathVariable("paymentType") String paymentType,
                                                  @PathVariable("orderNo") String orderNo){
        Map<String,String> map = wxPayService.createJsapi(paymentType,orderNo);
        return Result.ok(map);
    }

    @GetMapping("/wxPay/queryPayStatus/{orderNo}")
    @Operation(summary = "支付状态查询")
    @GuiguLogin
    public Result<Boolean> queryPayStatus(@PathVariable("orderNo") String orderNo){
        boolean payStatus = wxPayService.queryPayStatus(orderNo);
        return Result.ok(payStatus);
    }

}
