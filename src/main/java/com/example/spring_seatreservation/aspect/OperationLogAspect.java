package com.example.spring_seatreservation.aspect;

import com.alibaba.fastjson.JSON;
import com.example.spring_seatreservation.annotation.OperationLog;
import com.example.spring_seatreservation.util.RequestUtil;
import com.example.studyroom.service.OperationLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 * 自动记录带有@OperationLog注解的方法的操作日志
 */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 定义切点：所有带有@OperationLog注解的方法
     */
    @Pointcut("@annotation(com.example.spring_seatreservation.annotation.OperationLog)")
    public void operationLogPointcut() {
    }

    /**
     * 环绕通知：记录操作日志
     */
    @Around("operationLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取请求对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        // 获取方法签名和注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog operationLogAnnotation = method.getAnnotation(OperationLog.class);

        // 获取操作员信息
        Long operatorId = RequestUtil.getUserId(request);
        String operatorName = RequestUtil.getUsername(request);

        // 获取请求信息
        String requestMethod = request != null ? request.getMethod() : null;
        String requestUrl = request != null ? request.getRequestURI() : null;
        String ipAddress = getIpAddress(request);

        // 获取请求参数
        String requestParams = getRequestParams(joinPoint, request);

        // 操作状态：1-成功，0-失败
        Integer operationStatus = 1;
        String errorMsg = null;

        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
        } catch (Exception e) {
            // 操作失败
            operationStatus = 0;
            errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 1000) {
                errorMsg = errorMsg.substring(0, 1000);
            }
            throw e; // 重新抛出异常
        } finally {
            // 记录操作日志（异步记录，避免影响主流程）
            try {
                operationLogService.recordOperation(
                        operatorId,
                        operatorName,
                        operationLogAnnotation.operationType(),
                        operationLogAnnotation.operationDesc(),
                        operationLogAnnotation.module(),
                        requestMethod,
                        requestUrl,
                        requestParams,
                        ipAddress,
                        operationStatus,
                        errorMsg
                );
            } catch (Exception e) {
                // 记录日志失败不影响主流程，只打印错误信息
                System.err.println("记录操作日志失败: " + e.getMessage());
            }
        }

        return result;
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        try {
            Map<String, Object> params = new HashMap<>();

            // 获取方法参数名和值
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();

            for (int i = 0; i < paramNames.length; i++) {
                String paramName = paramNames[i];
                Object paramValue = args[i];

                // 过滤敏感信息（密码等）
                if (paramName != null && (paramName.toLowerCase().contains("password") ||
                        paramName.toLowerCase().contains("pwd"))) {
                    params.put(paramName, "******");
                } else {
                    params.put(paramName, paramValue);
                }
            }

            // 获取URL参数
            if (request != null) {
                Map<String, String[]> parameterMap = request.getParameterMap();
                for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                    String key = entry.getKey();
                    String[] values = entry.getValue();
                    if (key != null && (key.toLowerCase().contains("password") ||
                            key.toLowerCase().contains("pwd"))) {
                        params.put(key, "******");
                    } else {
                        params.put(key, values.length == 1 ? values[0] : values);
                    }
                }
            }

            return JSON.toJSONString(params);
        } catch (Exception e) {
            return "获取参数失败: " + e.getMessage();
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 处理多个IP的情况，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }
}

