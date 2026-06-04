package com.teach.javafx;

import com.teach.javafx.controller.base.MainFrameController;
import com.teach.javafx.request.JwtResponse;

import java.io.*;
import java.util.Properties;

/**
 * 前端应用全程数据类
 * 
 * 功能说明：
 * 1. 存储用户登录信息
 * 2. 存储主窗口控制器引用
 * 3. 保存和加载用户凭证
 * 4. 应用级别的数据共享
 * 
 * @author 山东大学 软件学院 第二组
 * @version 1.0
 */
public class AppStore {
    
    // ==================== 用户会话数据 ====================
    
    /** 客户登录信息 */
    private static JwtResponse jwt;
    
    /** 主窗口控制器引用 */
    private static MainFrameController mainFrameController;
    
    // ==================== 配置存储路径 ====================
    
    /** 配置文件路径 */
    private static final String CONFIG_FILE = "user_config.properties";
    
    // ==================== 构造函数 ====================
    
    private AppStore() {
        // 私有构造函数，防止实例化
    }
    
    // ==================== JWT相关方法 ====================
    
    /**
     * 获取登录信息
     */
    public static JwtResponse getJwt() {
        return jwt;
    }
    
    /**
     * 设置登录信息
     */
    public static void setJwt(JwtResponse jwt) {
        AppStore.jwt = jwt;
    }
    
    /**
     * 检查用户是否已登录
     */
    public static boolean isLoggedIn() {
        return jwt != null && jwt.getToken() != null && !jwt.getToken().isEmpty();
    }
    
    /**
     * 获取当前用户名
     */
    public static String getCurrentUsername() {
        if (jwt != null) {
            return jwt.getUsername();
        }
        return null;
    }
    
    /**
     * 获取当前用户角色
     */
    public static String getCurrentUserRole() {
        if (jwt != null) {
            return jwt.getRole();
        }
        return null;
    }
    
    // ==================== 主窗口控制器方法 ====================
    
    /**
     * 获取主窗口控制器
     */
    public static MainFrameController getMainFrameController() {
        return mainFrameController;
    }
    
    /**
     * 设置主窗口控制器
     */
    public static void setMainFrameController(MainFrameController mainFrameController) {
        AppStore.mainFrameController = mainFrameController;
    }
    
    // ==================== 凭证保存方法 ====================
    
    /**
     * 保存用户凭证
     * 
     * @param username 用户名
     * @param password 密码（已加密）
     */
    public static void saveCredentials(String username, String password) {
        try {
            Properties props = new Properties();
            props.setProperty("remember.username", username);
            props.setProperty("remember.password", password);
            props.setProperty("remember.enabled", "true");
            
            FileOutputStream fos = new FileOutputStream(CONFIG_FILE);
            props.store(fos, "User Credentials");
            fos.close();
            
        } catch (IOException e) {
            System.err.println("保存用户凭证失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取保存的用户名
     */
    public static String getRememberedUsername() {
        try {
            File file = new File(CONFIG_FILE);
            if (!file.exists()) {
                return null;
            }
            
            Properties props = new Properties();
            FileInputStream fis = new FileInputStream(file);
            props.load(fis);
            fis.close();
            
            if ("true".equals(props.getProperty("remember.enabled"))) {
                return props.getProperty("remember.username");
            }
            
        } catch (IOException e) {
            System.err.println("读取用户凭证失败: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * 获取保存的密码
     */
    public static String getRememberedPassword() {
        try {
            File file = new File(CONFIG_FILE);
            if (!file.exists()) {
                return null;
            }
            
            Properties props = new Properties();
            FileInputStream fis = new FileInputStream(file);
            props.load(fis);
            fis.close();
            
            if ("true".equals(props.getProperty("remember.enabled"))) {
                return props.getProperty("remember.password");
            }
            
        } catch (IOException e) {
            System.err.println("读取用户凭证失败: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * 清除保存的凭证
     */
    public static void clearCredentials() {
        try {
            File file = new File(CONFIG_FILE);
            if (file.exists()) {
                Properties props = new Properties();
                props.setProperty("remember.enabled", "false");
                
                FileOutputStream fos = new FileOutputStream(file);
                props.store(fos, "User Credentials");
                fos.close();
            }
        } catch (IOException e) {
            System.err.println("清除用户凭证失败: " + e.getMessage());
        }
    }
    
    // ==================== 会话清理方法 ====================
    
    /**
     * 清除所有会话数据
     * 用于退出登录
     */
    public static void clear() {
        jwt = null;
        mainFrameController = null;
    }
    
    /**
     * 重置应用状态
     */
    public static void reset() {
        clear();
    }
}

