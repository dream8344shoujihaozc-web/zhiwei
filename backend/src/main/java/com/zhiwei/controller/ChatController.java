package com.zhiwei.controller;

import com.zhiwei.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 智能客服 - 基础关键词回复
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @PostMapping("/reply")
    public Result<Map<String, String>> reply(@RequestBody Map<String, String> body) {
        String msg = body != null ? body.get("content") : null;
        if (msg == null || msg.isBlank()) {
            return Result.ok(Map.of("reply", "您好，请问有什么可以帮您？"));
        }
        String reply = getReply(msg.trim().toLowerCase());
        return Result.ok(Map.of("reply", reply));
    }

    private String getReply(String msg) {
        if (msg.contains("价格") || msg.contains("多少钱")) return "您可以在商品详情页查看具体价格，不同配置价格不同。";
        if (msg.contains("发货") || msg.contains("物流")) return "订单支付后我们会尽快发货，您可在「我的订单」中查看物流信息。";
        if (msg.contains("退货") || msg.contains("退款")) return "如需退款，请在订单详情中申请，我们会尽快处理。";
        if (msg.contains("客服") || msg.contains("人工")) return "您好，我是智维智能客服。常见问题我可直接解答，复杂问题请留言，我们会尽快回复。";
        if (msg.contains("diy") || msg.contains("装机")) return "DIY装机功能在导航栏「DIY装机」中，您可按配件类型选择并查看总价。";
        if (msg.contains("支付") || msg.contains("付款")) return "我们支持支付宝、微信支付。下单后选择支付方式即可完成付款。";
        if (msg.contains("库存") || msg.contains("有货")) return "商品库存以详情页显示为准，库存为0时暂不可购买。";
        if (msg.contains("你好") || msg.contains("您好") || msg.contains("hi")) return "您好！欢迎咨询智维电脑商城，请问有什么可以帮您？";
        return "感谢您的咨询。如需进一步帮助，请描述您的问题，或联系人工客服。";
    }
}
