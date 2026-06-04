package com.teach.javafx.controller;

import com.teach.javafx.AppStore;
import com.teach.javafx.util.CommonMethod;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WelcomeController - 欢迎页面控制器
 * 
 * 功能说明：
 * 1. 首页统计数据的展示
 * 2. 快捷功能入口
 * 3. 最新动态显示
 * 4. 系统信息展示
 * 
 * @author 山东大学 软件学院 第二组
 */
public class WelcomeController extends ToolController {
    
    // ==================== 统计卡片 ====================
    @FXML
    private Label studentCount;
    
    @FXML
    private Label subjectCount;
    
    @FXML
    private Label examCount;
    
    @FXML
    private Label registrationCount;
    
    @FXML
    private Label welcomeMessage;
    
    // ==================== 动态列表 ====================
    @FXML
    private ListView<Map> activityListView;
    
    // ==================== 数据列表 ====================
    private ArrayList<Map> activityList = new ArrayList<>();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    
    /**
     * 页面初始化方法
     * 
     * 功能说明：
     * 1. 显示欢迎信息
     * 2. 加载统计数据
     * 3. 加载最新动态
     */
    @FXML
    public void initialize() {
        // 设置欢迎信息
        setWelcomeMessage();
        
        // 加载统计数据
        loadStatistics();
        
        // 加载最新动态
        loadActivities();
        
        // 设置动态列表
        activityListView.setItems(observableList);
        activityListView.setCellFactory(param -> new ActivityListCell());
    }
    
    /**
     * 设置欢迎信息
     */
    private void setWelcomeMessage() {
        // 获取当前用户信息
        String username = "用户";
        String role = "管理员";
        
        if (AppStore.getJwt() != null) {
            username = AppStore.getJwt().getUsername();
            role = AppStore.getJwt().getRole();
        }
        
        // 根据角色显示不同欢迎语
        String roleName = getRoleName(role);
        LocalDate today = LocalDate.now();
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
        
        welcomeMessage.setText("您好，" + roleName + " " + username + "！今天是 " + dateStr + "。");
    }
    
    /**
     * 将角色代码转换为中文名称
     */
    private String getRoleName(String role) {
        if (role == null) return "用户";
        switch (role.toUpperCase()) {
            case "ADMIN": return "管理员";
            case "TEACHER": return "教师";
            case "STUDENT": return "学生";
            default: return "用户";
        }
    }
    
    /**
     * 加载统计数据
     * 
     * 从后端获取各项统计数据并显示
     */
    private void loadStatistics() {
        try {
            // 获取学生总数
            DataRequest studentReq = new DataRequest();
            DataResponse studentRes = HttpRequestUtil.request("/api/student/getStudentCount", studentReq);
            if (studentRes != null && studentRes.getCode() == 0) {
                studentCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(studentRes.getData())));
            }
            
            // 获取科目总数
            DataRequest subjectReq = new DataRequest();
            DataResponse subjectRes = HttpRequestUtil.request("/api/subject/getSubjectCount", subjectReq);
            if (subjectRes != null && subjectRes.getCode() == 0) {
                subjectCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(subjectRes.getData())));
            }
            
            // 获取进行中考试数量
            DataRequest examReq = new DataRequest();
            DataResponse examRes = HttpRequestUtil.request("/api/exam/getActiveExamCount", examReq);
            if (examRes != null && examRes.getCode() == 0) {
                examCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(examRes.getData())));
            }
            
            // 获取今日报名数量
            DataRequest regReq = new DataRequest();
            DataResponse regRes = HttpRequestUtil.request("/api/examRegistration/getTodayCount", regReq);
            if (regRes != null && regRes.getCode() == 0) {
                registrationCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(regRes.getData())));
            }
            
        } catch (Exception e) {
            // 如果请求失败，显示默认值
            studentCount.setText("--");
            subjectCount.setText("--");
            examCount.setText("--");
            registrationCount.setText("--");
            System.out.println("加载统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载最新动态
     */
    private void loadActivities() {
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/system/getRecentActivities", req);
            
            if (res != null && res.getCode() == 0) {
                activityList = (ArrayList<Map>) res.getData();
            }
        } catch (Exception e) {
            System.out.println("加载动态失败: " + e.getMessage());
        }
        if (activityList == null) activityList = new ArrayList<>();
        
        // 更新列表
        observableList.clear();
        observableList.addAll(activityList);
    }
    
    // ==================== 快捷功能点击事件 ====================
    
    /**
     * 点击成绩录入快捷入口
     */
    @FXML
    protected void onScoreEntryClick(MouseEvent event) {
        // 调用主窗口切换到成绩录入页面
        if (AppStore.getMainFrameController() != null) {
            AppStore.getMainFrameController().changeContent("exam-score-panel", "📝 成绩管理");
        }
    }
    
    /**
     * 点击考试安排快捷入口
     */
    @FXML
    protected void onExamScheduleClick(MouseEvent event) {
        if (AppStore.getMainFrameController() != null) {
            AppStore.getMainFrameController().changeContent("exam-registration-panel", "📋 考试安排");
        }
    }
    
    /**
     * 点击学生管理快捷入口
     */
    @FXML
    protected void onStudentManageClick(MouseEvent event) {
        if (AppStore.getMainFrameController() != null) {
            AppStore.getMainFrameController().changeContent("student-panel", "👥 学生管理");
        }
    }
    
    /**
     * 点击统计分析快捷入口
     */
    @FXML
    protected void onStatisticsClick(MouseEvent event) {
        if (AppStore.getMainFrameController() != null) {
            AppStore.getMainFrameController().changeContent("system-summary-panel", "📊 数据统计");
        }
    }
    
    // ==================== ToolController 方法重写 ====================
    
    @Override
    public void doRefresh() {
        // 刷新页面数据
        loadStatistics();
        loadActivities();
    }
    
    @Override
    public void doNew() {
        // 欢迎页面不支持新建操作
    }
    
    @Override
    public void doSave() {
        // 欢迎页面不支持保存操作
    }
    
    @Override
    public void doDelete() {
        // 欢迎页面不支持删除操作
    }
    
    @Override
    public void doExport() {
        // 欢迎页面不支持导出操作
    }
    
    @Override
    public void doImport() {
        // 欢迎页面不支持导入操作
    }
    
    @Override
    public void doPrint() {
        // 欢迎页面不支持打印操作
    }
    
    // ==================== 内部类：动态列表单元格 ====================
    
    /**
     * 动态列表单元格渲染器
     */
    static class ActivityListCell extends ListCell<Map> {
        @Override
        protected void updateItem(Map item, boolean empty) {
            super.updateItem(item, empty);
            
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            
            // 创建动态项布局
            VBox container = new VBox();
            container.setSpacing(5);
            container.setStyle("-fx-padding: 10; -fx-background-color: #f8f9fa; -fx-background-radius: 5;");
            
            // 标题行
            HBox titleBox = new HBox();
            titleBox.setSpacing(10);
            titleBox.setAlignment(Pos.CENTER_LEFT);
            
            Label iconLabel = new Label((String) item.get("icon"));
            iconLabel.setStyle("-fx-font-size: 20;");
            
            Label titleLabel = new Label((String) item.get("title"));
            titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2d3748;");
            
            Label timeLabel = new Label((String) item.get("time"));
            timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #718096;");
            
            HBox.setHgrow(timeLabel, Priority.ALWAYS);
            timeLabel.setAlignment(Pos.CENTER_RIGHT);
            
            titleBox.getChildren().addAll(iconLabel, titleLabel, timeLabel);
            
            // 内容行
            Label contentLabel = new Label((String) item.get("content"));
            contentLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #4a5568; -fx-padding: 0 0 0 30;");
            
            container.getChildren().addAll(titleBox, contentLabel);
            setGraphic(container);
        }
    }
}

