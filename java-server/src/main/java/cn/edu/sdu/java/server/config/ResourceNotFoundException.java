package cn.edu.sdu.java.server.config;

/**
 * 资源不存在异常
 * 
 * 用于查询数据库时资源不存在的场景
 * 
 * @author 山东大学 软件学院 第七组
 * @version 2.0
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resource, Integer id) {
        super(resource + "不存在，ID: " + id);
    }
}
