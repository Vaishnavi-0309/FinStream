package com.example.PayLedger.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyService {
    private static final String PREFIX="idempotency";
    private static final long EXPIRY_HOURS= 24;

    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    public String getCache(String idempotencyKey){
        return redisTemplate.opsForValue().get(PREFIX+idempotencyKey);
    }

    public void saveCache(String idempotencyKey,String response){
        redisTemplate.opsForValue().set(PREFIX+idempotencyKey,response,EXPIRY_HOURS,java.util.concurrent.TimeUnit.HOURS);
    }
}
