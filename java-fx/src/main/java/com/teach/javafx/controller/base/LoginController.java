package com.teach.javafx.controller.base;

import com.teach.javafx.AppStore;
import com.teach.javafx.MainApplication;
import com.teach.javafx.request.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;

/**
 * LoginController - 登录控制器
 * 
 * 功能说明：
 * 1. 用户身份验证
 * 2. 登录表单验证
 * 3. 记住密码功能
 * 
 * @author 山东大学 软件学院 第二组
 * @version 1.1
 */
public class LoginController {
    
    // ==================== FXML控件注入 ====================
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private CheckBox rememberMeCheckBox;
    
    @FXML
    private VBox vbox;
    
    // ==================== 初始化方法 ====================
    
    @FXML
    public void initialize() {
        loadSavedCredentials();
    }
    
    private void loadSavedCredentials() {
        String savedUsername = AppStore.getRememberedUsername();
        String savedPassword = AppStore.getRememberedPassword();
        
        if (savedUsername != null && !savedUsername.isEmpty()) {
            usernameField.setText(savedUsername);
            rememberMeCheckBox.setSelected(true);
        }
        
        if (savedPassword != null && !savedPassword.isEmpty()) {
            passwordField.setText(savedPassword);
        }
    }
    
    // ==================== 事件处理方法 ====================
    
    @FXML
    protected void onLoginButtonClick() {
        if (!validateForm()) {
            return;
        }
        doLogin();
    }
    
    @FXML
    protected void onAdminLoginButtonClick() {
        onLoginButtonClick();
    }
    
    @FXML
    protected void onTeacherLoginButtonClick() {
        onLoginButtonClick();
    }
    
    @FXML
    protected void onStudentLoginButtonClick() {
        onLoginButtonClick();
    }
    
    // ==================== 业务逻辑方法 ====================
    
    private boolean validateForm() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        
        if (username.isEmpty()) {
            showError("请输入用户名！");
            usernameField.requestFocus();
            return false;
        }
        
        if (username.length() < 3 || username.length() > 20) {
            showError("用户名长度必须在3-20个字符之间！");
            usernameField.requestFocus();
            return false;
        }
        
        if (password.isEmpty()) {
            showError("请输入密码！");
            passwordField.requestFocus();
            return false;
        }
        
        if (password.length() < 6) {
            showError("密码长度不能少于6个字符！");
            passwordField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        
        LoginRequest loginRequest = new LoginRequest(username, password);
        String msg = HttpRequestUtil.login(loginRequest);
        
        if (msg != null) {
            showError("登录失败：" + msg);
            return;
        }
        
        if (rememberMeCheckBox.isSelected()) {
            AppStore.saveCredentials(username, password);
        } else {
            AppStore.clearCredentials();
        }
        
        showSuccess("登录成功！正在进入系统...");
        navigateToMainFrame();
    }
    
    private void navigateToMainFrame() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/main-frame.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            
            // 尝试加载CSS，失败不影响主页面
            try {
                String css = getClass().getResource("/com/teach/javafx/css/exam-styles.css").toExternalForm();
                if (css != null) scene.getStylesheets().add(css);
            } catch (Exception e) {
                System.err.println("CSS加载失败，使用默认样式: " + e.getMessage());
            }
            
            AppStore.setMainFrameController((MainFrameController) fxmlLoader.getController());
            
            MainApplication.resetStage("考试管理系统", scene);
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("系统错误：无法加载主界面！" + e.getMessage());
        }
    }
    
    // ==================== 提示信息方法 ====================
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("登录提示");
        alert.setHeaderText("登录失败");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("登录提示");
        alert.setHeaderText("登录成功");
        alert.setContentText(message);
        alert.showAndWait();
    }
}

