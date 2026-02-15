package com.example.spring_seatreservation.controller;

import com.example.spring_seatreservation.Bean.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试Controller - 用于验证Redis等组件是否正常工作
 */
@Api(tags = "测试接口")
@RestController
@RequestMapping("/test")
public class TestController {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 测试Redis连接
     */
    @ApiOperation(value = "测试Redis连接", notes = "测试Redis读写功能是否正常")
    @GetMapping("/redis")
    public R testRedis() {
        try {
            // 测试写入
            redisTemplate.opsForValue().set("test_key", "Hello Redis!");
            redisTemplate.opsForValue().set("test_key_with_expire", "This will expire in 10 seconds", 10,
                    java.util.concurrent.TimeUnit.SECONDS);

            // 测试读取
            Object value1 = redisTemplate.opsForValue().get("test_key");
            Object value2 = redisTemplate.opsForValue().get("test_key_with_expire");

            // 测试是否存在
            Boolean exists = redisTemplate.hasKey("test_key");

            Map<String, Object> data = new HashMap<>();
            data.put("test_key", value1);
            data.put("test_key_with_expire", value2);
            data.put("exists", exists);

            return R.ok()
                    .msg("Redis连接成功！")
                    .data("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error()
                    .msg("Redis连接失败：" + e.getMessage());
        }
    }

    /**
     * 测试WebSocket（仅返回提示信息）
     */
    @ApiOperation(value = "测试WebSocket", notes = "返回WebSocket连接信息")
    @GetMapping("/websocket")
    public R testWebSocket() {
        return R.ok()
                .data("message", "WebSocket配置已就绪")
                .data("endpoint", "/websocket/seat/{areaId}")
                .data("note", "请在前端使用WebSocket客户端连接测试");
    }
}