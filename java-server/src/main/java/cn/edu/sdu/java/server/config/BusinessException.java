package cn.edu.sdu.java.server.config;

/**
 * 自定义业务异常
 * 
 * 用于业务逻辑中的校验失败、状态不正确等业务错误
 * 
 * @author 山东大学 软件学院 第七组
 * @version 2.0
 */
public class BusinessException extends RuntimeException {
    private int code = 1;
    
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
    
    public int getCode() {
        return code;
    }
}
