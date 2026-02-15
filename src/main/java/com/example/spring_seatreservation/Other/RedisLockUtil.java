package com.example.spring_seatreservation.Other;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁工具类
 */
@Component
public class RedisLockUtil {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String LOCK_SCRIPT =
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                    "return redis.call('del', KEYS[1]) " +
                    "else return 0 end";

    /**
     * 尝试获取锁
     * @param key 锁的key
     * @param value 锁的值（通常使用UUID）
     * @param expireTime 过期时间（秒）
     * @return 是否获取成功
     */
    public boolean tryLock(String key, String value, long expireTime) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, expireTime, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(result);
    }

    /**
     * 释放锁
     * @param key 锁的key
     * @param value 锁的值
     * @return 是否释放成功
     */
    public boolean releaseLock(String key, String value) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(LOCK_SCRIPT);
        script.setResultType(Long.class);
        Long result = redisTemplate.execute(script, Collections.singletonList(key), value);
        return result != null && result > 0;
    }

    /**
     * 获取座位预约锁
     * @param seatId 座位ID
     * @param userId 用户ID
     * @param expireTime 过期时间（秒），默认10秒
     * @return 是否获取成功
     */
    public boolean trySeatLock(Long seatId, Long userId, long expireTime) {
        String key = RedisUtil.getSeatLockKey(seatId);
        String value = userId + "_" + System.currentTimeMillis();
        return tryLock(key, value, expireTime);
    }

    /**
     * 释放座位预约锁
     * @param seatId 座位ID
     * @param userId 用户ID
     * @return 是否释放成功
     */
    public boolean releaseSeatLock(Long seatId, Long userId) {
        String key = RedisUtil.getSeatLockKey(seatId);
        // 这里简化处理，实际应该保存value用于释放
        return redisTemplate.delete(key);
    }
}

