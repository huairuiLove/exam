package com.teach.javafx.controller.base;

import com.teach.javafx.AppStore;
import com.teach.javafx.MainApplication;
import com.teach.javafx.request.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    public void initialize() {
        // 不再预填账号密码
    }

    @FXML
    protected void onLoginButtonClick() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        // 全部留空时默认以管理员身份登录
        if (username.isEmpty() && password.isEmpty()) {
            usernameField.setText("admin");
            passwordField.setText("123456");
        } else if (!validateForm()) {
            return;
        }
        doLogin();
    }

    @FXML
    protected void onTeacherLoginButtonClick() {
        usernameField.setText("T003");
        passwordField.setText("123456");
    }

    @FXML
    protected void onStudentLoginButtonClick() {
        usernameField.setText("S20220001");
        passwordField.setText("123456");
    }

    private boolean validateForm() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty()) {
            showError("请输入用户名！");
            usernameField.requestFocus();
            return false;
        }
        if (password.isEmpty()) {
            showError("请输入密码！");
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

        AppStore.clearCredentials();
        showSuccess("登录成功！正在进入系统...");
        navigateToMainFrame();
    }

    private void navigateToMainFrame() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/main-frame.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
            try {
                String css = getClass().getResource("/com/teach/javafx/css/exam-styles.css").toExternalForm();
                if (css != null) scene.getStylesheets().add(css);
            } catch (Exception e) {
                System.err.println("CSS加载失败: " + e.getMessage());
            }
            AppStore.setMainFrameController((MainFrameController) fxmlLoader.getController());
            MainApplication.resetStage("考试管理系统", scene);
        } catch (Exception e) {
            e.printStackTrace();
            showError("系统错误：" + e.getMessage());
        }
    }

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
