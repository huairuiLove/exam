package cn.edu.sdu.java.server.config;

import cn.edu.sdu.java.server.payload.response.DataResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 
 * 功能：
 * 1. 统一处理所有控制器抛出的异常
 * 2. 提供友好的错误信息
 * 3. 记录异常日志
 * 
 * @author 山东大学 软件学院 第七组
 * @version 2.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理无权限访问
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<DataResponse> handleAccessDeniedException(AccessDeniedException e) {
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("无权限");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(res);
    }

    /**
     * 处理登录认证失败
     */
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<DataResponse> handleAuthenticationException(Exception e) {
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("用户名或密码错误");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
    }

    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<DataResponse> handleAllException(Exception e, HttpServletRequest request) {
        String uri = request.getRequestURI();
        String method = request.getMethod();
        
        // 打印完整异常堆栈
        e.printStackTrace();
        
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("服务器内部错误: " + e.getMessage());
        
        System.err.println("[" + method + "] " + uri + " - 异常: " + e.getClass().getSimpleName());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<DataResponse> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("参数校验失败: " + errors);
        res.setData(errors);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    /**
     * 处理IllegalArgumentException
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<DataResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("参数错误: " + e.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    /**
     * 处理NullPointerException
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<DataResponse> handleNullPointerException(NullPointerException e, HttpServletRequest request) {
        String uri = request.getRequestURI();
        
        // 打印异常堆栈
        e.printStackTrace();
        
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("空指针异常，请联系管理员。URI: " + uri);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
    }

    /**
     * 处理NumberFormatException
     */
    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<DataResponse> handleNumberFormatException(NumberFormatException e) {
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg("数字格式错误: " + e.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
    }

    /**
     * 处理自定义业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<DataResponse> handleBusinessException(BusinessException e) {
        DataResponse res = new DataResponse();
        res.setCode(e.getCode());
        res.setMsg(e.getMessage());
        
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    /**
     * 处理资源不存在异常
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<DataResponse> handleResourceNotFoundException(ResourceNotFoundException e) {
        DataResponse res = new DataResponse();
        res.setCode(1);
        res.setMsg(e.getMessage());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
    }
}
