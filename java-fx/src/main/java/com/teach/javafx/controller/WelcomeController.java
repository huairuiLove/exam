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
import javafx.scene.layout.HBox;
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

    /** 统计卡片容器 */
    @FXML
    private HBox statsCardContainer;

    /** 快捷入口容器 */
    @FXML
    private HBox quickEntryContainer;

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

        // 根据角色显示不同的统计和快捷入口
        personalizeWelcomeForRole();

        // 加载统计数据
        loadStatistics();

        // 加载最新动态（仅管理员）
        loadActivities();

        // 设置动态列表
        activityListView.setItems(observableList);
        activityListView.setCellFactory(param -> new ActivityListCell());
    }

    private void personalizeWelcomeForRole() {
        String role = AppStore.getJwt().getRole();
        boolean isAdmin = "ROLE_ADMIN".equals(role) || "ADMIN".equalsIgnoreCase(role);
        boolean isTeacher = "ROLE_TEACHER".equals(role) || "TEACHER".equalsIgnoreCase(role);

        // 清空快捷入口，重新按角色添加
        if (quickEntryContainer != null) {
            quickEntryContainer.getChildren().clear();
            if (isAdmin) {
                quickEntryContainer.getChildren().add(createQuickEntry("📝", "成绩录入", "快速录入学生考试成绩", this::onScoreEntryClick));
                quickEntryContainer.getChildren().add(createQuickEntry("📋", "考试安排", "管理考试时间和地点", this::onExamScheduleClick));
                quickEntryContainer.getChildren().add(createQuickEntry("👥", "学生管理", "管理学生基本信息", this::onStudentManageClick));
                quickEntryContainer.getChildren().add(createQuickEntry("📊", "统计分析", "查看成绩统计报表", this::onStatisticsClick));
            } else if (isTeacher) {
                quickEntryContainer.getChildren().add(createQuickEntry("📝", "成绩录入", "录入学生考试成绩", this::onScoreEntryClick));
                quickEntryContainer.getChildren().add(createQuickEntry("📋", "考场安排", "查看监考安排", this::onExamScheduleClick));
            } else {
                // 学生
                quickEntryContainer.getChildren().add(createQuickEntry("📖", "选课管理", "查看和选择课程", e -> {
                    if (AppStore.getMainFrameController() != null)
                        AppStore.getMainFrameController().changeContent("course-selection-panel", "📖 选课管理");
                }));
                quickEntryContainer.getChildren().add(createQuickEntry("📋", "我的成绩", "查看考试成绩", e -> {
                    if (AppStore.getMainFrameController() != null)
                        AppStore.getMainFrameController().changeContent("exam-score-panel", "📋 我的成绩");
                }));
                quickEntryContainer.getChildren().add(createQuickEntry("📝", "请假申请", "在线申请请假", e -> {
                    if (AppStore.getMainFrameController() != null)
                        AppStore.getMainFrameController().changeContent("student-leave-panel", "📝 请假申请");
                }));
            }
        }
    }

    private VBox createQuickEntry(String icon, String title, String desc, javafx.event.EventHandler<? super MouseEvent> handler) {
        VBox card = new VBox();
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("quick-entry-card");
        card.setOnMouseClicked(handler);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("quick-entry-icon");
        iconLabel.setFont(javafx.scene.text.Font.font(32));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("quick-entry-title");

        Label descLabel = new Label(desc);
        descLabel.getStyleClass().add("quick-entry-desc");

        card.getChildren().addAll(iconLabel, titleLabel, descLabel);
        return card;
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
     * 根据角色加载不同的统计信息
     */
    private void loadStatistics() {
        String role = AppStore.getJwt().getRole();
        boolean isAdmin = "ROLE_ADMIN".equals(role) || "ADMIN".equalsIgnoreCase(role);

        try {
            if (isAdmin) {
                // 管理员：加载全局统计数据
                loadAdminStats();
            } else {
                // 学生/教师：加载个人相关数据
                loadPersonalStats();
            }
        } catch (Exception e) {
            studentCount.setText("--");
            subjectCount.setText("--");
            examCount.setText("--");
            registrationCount.setText("--");
            System.out.println("加载统计数据失败: " + e.getMessage());
        }
    }

    private void loadAdminStats() {
        try {
            DataResponse studentRes = HttpRequestUtil.request("/api/student/getStudentCount", new DataRequest());
            if (studentRes != null && studentRes.getCode() == 0)
                studentCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(studentRes.getData())));
        } catch (Exception e) { studentCount.setText("--"); }
        try {
            DataResponse subjectRes = HttpRequestUtil.request("/api/subject/getSubjectCount", new DataRequest());
            if (subjectRes != null && subjectRes.getCode() == 0)
                subjectCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(subjectRes.getData())));
        } catch (Exception e) { subjectCount.setText("--"); }
        try {
            DataResponse examRes = HttpRequestUtil.request("/api/exam/getActiveExamCount", new DataRequest());
            if (examRes != null && examRes.getCode() == 0)
                examCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(examRes.getData())));
        } catch (Exception e) { examCount.setText("--"); }
        try {
            DataResponse regRes = HttpRequestUtil.request("/api/examRegistration/getTodayCount", new DataRequest());
            if (regRes != null && regRes.getCode() == 0)
                registrationCount.setText(String.valueOf(CommonMethod.getIntegerFromObject(regRes.getData())));
        } catch (Exception e) { registrationCount.setText("--"); }
    }

    private void loadPersonalStats() {
        // 学生/教师：显示个人相关统计（我的课程数、我的考试数等）
        studentCount.setText("--");
        subjectCount.setText("--");
        examCount.setText("--");
        registrationCount.setText("--");
        // 不加载管理员专属数据，保持欢迎页简洁
    }

    /**
     * 加载最新动态（仅管理员可见）
     */
    private void loadActivities() {
        String role = AppStore.getJwt().getRole();
        boolean isAdmin = "ROLE_ADMIN".equals(role) || "ADMIN".equalsIgnoreCase(role);

        if (!isAdmin) {
            activityList = new ArrayList<>();
            observableList.clear();
            return;
        }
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

