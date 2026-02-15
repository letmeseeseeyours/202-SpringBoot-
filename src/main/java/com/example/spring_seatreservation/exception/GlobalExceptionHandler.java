package com.example.spring_seatreservation.exception;

import com.example.spring_seatreservation.Bean.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;

/**
 * 全局异常处理：将业务异常和校验异常转为统一 R 响应，便于前端展示错误信息
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：按 code 返回 HTTP 状态，body 为 R（含 msg）
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<R> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {} {}", request.getRequestURI(), e.getMessage());
        int code = e.getCode() != null ? e.getCode() : 500;
        R body = R.error().code(code).msg(e.getMessage());
        HttpStatus status = code == 401 ? HttpStatus.UNAUTHORIZED
                : code == 403 ? HttpStatus.FORBIDDEN
                : code == 404 ? HttpStatus.NOT_FOUND
                : code >= 400 && code < 500 ? HttpStatus.BAD_REQUEST
                : HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status).body(body);
    }

    /**
     * 参数校验异常（@Valid）：返回 400 + 校验消息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R> handleValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {} {}", request.getRequestURI(), msg);
        R body = R.error().code(400).msg(msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<R> handleBindException(BindException e, HttpServletRequest request) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("参数绑定失败: {} {}", request.getRequestURI(), msg);
        R body = R.error().code(400).msg(msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * 参数类型/格式错误（如时间格式应为 yyyy-MM-dd HH:mm:ss）：返回 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<R> handleTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.warn("参数类型不匹配: {} {} {}", request.getRequestURI(), e.getName(), e.getMessage());
        String msg = "参数格式错误，请检查时间等参数格式";
        R body = R.error().code(400).msg(msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * 其他未捕获异常：返回 500 + 通用提示（不向前端暴露堆栈）
     */
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<R> handleOther(Throwable e, HttpServletRequest request) {
        log.error("未处理异常: {} {}", request.getRequestURI(), e.getMessage(), e);
        R body = R.error().code(500).msg("服务器内部错误，请稍后重试");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
