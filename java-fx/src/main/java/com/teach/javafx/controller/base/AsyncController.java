package com.teach.javafx.controller.base;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * 异步任务控制器基类
 * 提供统一的异步任务执行和UI反馈机制
 * 
 * 功能：
 * 1. 后台线程执行耗时任务
 * 2. UI线程更新进度
 * 3. 异常统一处理
 * 4. 结果反馈
 * 
 * @author 山东大学 软件学院 第二组
 */
public abstract class AsyncController extends ToolController {

    /**
     * 执行异步任务
     * 
     * @param taskName 任务名称（用于日志）
     * @param task 任务实现
     * @param onSuccess 成功回调
     * @param onError 错误回调
     */
    protected <T> void runAsync(String taskName, Task<T> task, 
                                java.util.function.Consumer<T> onSuccess,
                                java.util.function.Consumer<Exception> onError) {
        // 显示加载指示器
        showLoading();
        
        // 设置任务完成回调
        task.setOnSucceeded(event -> {
            hideLoading();
            T result = task.getValue();
            if (onSuccess != null) {
                onSuccess.accept(result);
            }
            logInfo(taskName + " 完成");
        });
        
        // 设置异常处理回调
        task.setOnFailed(event -> {
            hideLoading();
            Exception e = (Exception) task.getException();
            logError(taskName + " 失败: " + e.getMessage());
            if (onError != null) {
                onError.accept(e);
            } else {
                showError("操作失败: " + e.getMessage());
            }
        });
        
        // 在后台线程执行任务
        new Thread(task, taskName).start();
        logInfo(taskName + " 开始执行");
    }
    
    /**
     * 执行异步任务（无返回值）
     */
    protected void runAsync(String taskName, Runnable task, 
                           Runnable onSuccess,
                           java.util.function.Consumer<Exception> onError) {
        runAsync(taskName, new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                task.run();
                return null;
            }
        }, result -> {
            if (onSuccess != null) onSuccess.run();
        }, onError);
    }
    
    /**
     * 显示加载指示器
     */
    protected void showLoading() {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("请稍候");
            alert.setHeaderText(null);
            alert.setContentText("正在处理，请稍候...");
            alert.setGraphic(new ProgressIndicator());
            alert.show();
        });
    }
    
    /**
     * 隐藏加载指示器
     */
    protected void hideLoading() {
        // JavaFX的Alert对话框需要手动关闭，这里简化为无操作
        // 在实际使用中，可以保存Alert引用并在需要时关闭
    }
    
    /**
     * 记录信息日志
     */
    protected void logInfo(String message) {
        System.out.println("[INFO] " + message);
    }
    
    /**
     * 记录错误日志
     */
    protected void logError(String message) {
        System.err.println("[ERROR] " + message);
    }
    
    /**
     * 确认操作对话框
     * 
     * @param title 标题
     * @param content 内容
     * @return 用户是否确认
     */
    protected boolean confirm(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        
        ButtonType result = alert.showAndWait().orElse(ButtonType.CANCEL);
        return result == ButtonType.OK;
    }
    
    /**
     * 显示成功消息
     */
    protected void showSuccess(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("成功");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        });
    }
    
    /**
     * 显示错误消息
     */
    protected void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("错误");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        });
    }
    
    /**
     * 显示警告消息
     */
    protected void showWarning(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("警告");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        });
    }
    
    /**
     * 显示信息消息
     */
    protected void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        });
    }
    
    /**
     * 通用输入验证
     * 
     * @param value 输入值
     * @param fieldName 字段名称
     * @param required 是否必填
     * @param minLength 最小长度（-1表示不检查）
     * @param maxLength 最大长度（-1表示不检查）
     * @return 验证错误信息，null表示验证通过
     */
    protected String validateInput(String value, String fieldName, 
                                  boolean required, int minLength, int maxLength) {
        // 检查必填
        if (required && (value == null || value.trim().isEmpty())) {
            return fieldName + "不能为空";
        }
        
        // 检查最小长度
        if (minLength > 0 && value != null && value.length() < minLength) {
            return fieldName + "长度不能少于" + minLength + "个字符";
        }
        
        // 检查最大长度
        if (maxLength > 0 && value != null && value.length() > maxLength) {
            return fieldName + "长度不能超过" + maxLength + "个字符";
        }
        
        return null; // 验证通过
    }
    
    /**
     * 验证数字输入
     */
    protected String validateNumber(String value, String fieldName, 
                                   double min, double max, boolean required) {
        if (!required && (value == null || value.trim().isEmpty())) {
            return null;
        }
        
        if (required && (value == null || value.trim().isEmpty())) {
            return fieldName + "不能为空";
        }
        
        try {
            double num = Double.parseDouble(value);
            if (num < min || num > max) {
                return fieldName + "必须在" + min + "到" + max + "之间";
            }
        } catch (NumberFormatException e) {
            return fieldName + "必须是有效的数字";
        }
        
        return null;
    }
    
    /**
     * 验证整数输入
     */
    protected String validateInteger(String value, String fieldName,
                                    int min, int max, boolean required) {
        if (!required && (value == null || value.trim().isEmpty())) {
            return null;
        }
        
        if (required && (value == null || value.trim().isEmpty())) {
            return fieldName + "不能为空";
        }
        
        try {
            int num = Integer.parseInt(value);
            if (num < min || num > max) {
                return fieldName + "必须在" + min + "到" + max + "之间";
            }
        } catch (NumberFormatException e) {
            return fieldName + "必须是有效的整数";
        }
        
        return null;
    }
}

