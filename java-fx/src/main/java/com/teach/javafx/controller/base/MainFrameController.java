package com.teach.javafx.controller.base;

import com.teach.javafx.AppStore;
import com.teach.javafx.MainApplication;
import com.teach.javafx.request.HttpRequestUtil;
import com.teach.javafx.request.MyTreeNode;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import com.teach.javafx.request.DataRequest;
import com.teach.javafx.request.DataResponse;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * MainFrameController - 主框架控制器
 * 
 * 功能说明：
 * 1. 系统主界面布局管理
 * 2. 动态菜单加载和导航
 * 3. Tab页面切换管理
 * 4. 用户会话管理
 * 5. 状态栏信息显示
 * 
 * @author 山东大学 软件学院 第二组
 * @version 1.0
 */
public class MainFrameController {
    
    /** Tab页面映射表 - 用于复用已打开的页面 */
    private Map<String, Tab> tabMap = new HashMap<>();
    
    /** 场景缓存映射 - 存储已加载的FXML场景 */
    private Map<String, Scene> sceneMap = new HashMap<>();
    
    /** 控制器映射 - 存储各页面对应的控制器 */
    private Map<String, ToolController> controlMap = new HashMap<>();
    
    /** 事件处理器 - 用于菜单点击事件 */
    private ChangePanelHandler handler = null;
    
    /** 面板切换事件处理器 */
    class ChangePanelHandler implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent actionEvent) {
            changeContent(actionEvent);
        }
    }
    
    // ==================== FXML注入控件 ====================
    
    /** 菜单栏控件 */
    @FXML
    private MenuBar menuBar;

    /** 功能菜单树形控件 */
    @FXML
    private TreeView<MyTreeNode> menuTree;

    /** 主内容区Tab面板 */
    @FXML
    protected TabPane contentTabPane;

    /** 底部状态提示标签 */
    @FXML
    private Label systemPrompt;

    /** 当前用户名标签 */
    @FXML
    private Label currentUserLabel;

    /** 当前角色标签 */
    @FXML
    private Label currentRoleLabel;

    /** 当前时间标签 */
    @FXML
    private Label currentTimeLabel;

    /** 快捷操作栏 */
    @FXML
    private HBox quickActionsBar;
    
    // ==================== 初始化方法 ====================
    
    /**
     * 页面加载完成后的初始化方法
     * 
     * 功能说明：
     * 1. 初始化事件处理器
     * 2. 显示服务器和数据库连接信息
     * 3. 加载动态菜单数据
     * 4. 初始化时间显示
     * 5. 显示欢迎页面
     */
    @FXML
    public void initialize() {
        // 1. 初始化事件处理器
        handler = new ChangePanelHandler();
        
        // 2. 获取并显示服务器信息（加空保护，避免后端未启动时崩溃）
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/base/getDataBaseUserName", req);
            if (res != null && res.getData() != null) {
                String userName = (String) res.getData();
                systemPrompt.setText("服务器：" + HttpRequestUtil.serverUrl + " | 数据库：" + userName);
            } else {
                systemPrompt.setText("服务器：" + HttpRequestUtil.serverUrl + " | 数据库：未连接");
            }
        } catch (Exception e) {
            e.printStackTrace();
            systemPrompt.setText("服务器：" + HttpRequestUtil.serverUrl + " | 数据库：连接失败");
        }
        
        // 3. 加载菜单数据（加空保护）
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/base/getMenuList", req);
            if (res != null && res.getCode() == 0 && res.getData() != null) {
                List<Map> mList = (List<Map>) res.getData();
                initMenuBar(mList);    // 初始化顶部菜单栏
                initMenuTree(mList);   // 初始化左侧菜单树
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("加载菜单失败: " + e.getMessage());
        }
        
        // 4. 设置Tab关闭策略
        contentTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        
        // 5. 显示当前用户信息
        displayCurrentUserInfo();
        
        // 6. 启动时间更新定时器
        startTimeUpdater();
        
        // 7. 显示欢迎页面
        showWelcome();

        // 8. 根据角色个性化界面
        personalizeUIForRole();
    }

    /**
     * 根据当前用户角色个性化界面
     * - 隐藏非角色对应的菜单和快捷操作
     */
    private void personalizeUIForRole() {
        String role = AppStore.getJwt().getRole();
        boolean isAdmin = "ROLE_ADMIN".equals(role) || "ADMIN".equalsIgnoreCase(role);
        boolean isTeacher = "ROLE_TEACHER".equals(role) || "TEACHER".equalsIgnoreCase(role);

        // 隐藏 FXML 中硬编码的 "统计" 和 "系统" 菜单（非管理员不可见）
        java.util.List<Menu> menusToRemove = new java.util.ArrayList<>();
        for (Menu menu : menuBar.getMenus()) {
            String text = menu.getText();
            if (text != null) {
                if (text.contains("统计") && !isAdmin) {
                    menusToRemove.add(menu);
                } else if (text.contains("系统") && !isAdmin) {
                    menusToRemove.add(menu);
                } else if (text.contains("用户管理") && !isAdmin) {
                    menusToRemove.add(menu);
                } else if (text.contains("权限设置") && !isAdmin) {
                    menusToRemove.add(menu);
                }
            }
        }
        menuBar.getMenus().removeAll(menusToRemove);

        // 快捷操作栏：仅管理员显示管理类快捷操作，教师显示成绩录入，学生显示选课和成绩
        quickActionsBar.getChildren().clear();
        if (isAdmin) {
            addQuickButton("📝 快速录入成绩", () -> quickScoreEntry());
            addQuickButton("📋 查看考试安排", () -> quickExamSchedule());
            addQuickButton("📊 导出统计报表", () -> exportReport());
            addQuickButton("👥 学生管理", () -> showStudentManagement());
        } else if (isTeacher) {
            addQuickButton("📝 成绩录入", () -> quickScoreEntry());
            addQuickButton("📋 考场安排", () -> quickExamSchedule());
        } else {
            // 学生快捷操作
            addQuickButton("📖 选课管理", () -> changeContent("course-selection-panel", "📖 选课管理"));
            addQuickButton("📋 我的成绩", () -> changeContent("exam-score-panel", "📋 我的成绩"));
            addQuickButton("📝 请假申请", () -> changeContent("student-leave-panel", "📝 请假申请"));
        }
    }

    private void addQuickButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("quick-action-btn");
        btn.setOnAction(e -> action.run());
        quickActionsBar.getChildren().add(btn);
    }

    @FXML
    public void showStudentManagement() {
        changeContent("student-panel", "👥 学生管理");
    }

    /**
     * 检查当前用户是否为管理员
     */
    private boolean isAdmin() {
        String role = AppStore.getJwt().getRole();
        return "ROLE_ADMIN".equals(role) || "ADMIN".equalsIgnoreCase(role);
    }

    /**
     * 检查当前用户是否为教师
     */
    private boolean isTeacher() {
        String role = AppStore.getJwt().getRole();
        return "ROLE_TEACHER".equals(role) || "TEACHER".equalsIgnoreCase(role);
    }

    /**
     * 检查当前用户是否为学生
     */
    private boolean isStudent() {
        String role = AppStore.getJwt().getRole();
        return "ROLE_STUDENT".equals(role) || "STUDENT".equalsIgnoreCase(role);
    }
    
    /**
     * 显示当前登录用户信息
     */
    private void displayCurrentUserInfo() {
        // 获取JWT令牌中的用户信息
        if (AppStore.getJwt() != null) {
            String username = AppStore.getJwt().getUsername();
            String role = AppStore.getJwt().getRole();
            
            // 设置用户名
            if (username != null) {
                currentUserLabel.setText(username);
            }
            
            // 设置角色显示
            String roleDisplayName = getRoleDisplayName(role);
            currentRoleLabel.setText(roleDisplayName);
        }
    }
    
    /**
     * 将角色代码转换为显示名称
     */
    private String getRoleDisplayName(String role) {
        if (role == null) return "未知角色";
        
        switch (role.toUpperCase()) {
            case "ADMIN":
                return "系统管理员";
            case "TEACHER":
                return "教师";
            case "STUDENT":
                return "学生";
            default:
                return role;
        }
    }
    
    /**
     * 启动时间更新定时器
     * 每秒更新时间显示
     */
    private void startTimeUpdater() {
        // 格式化时间显示
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        // 创建定时器，每秒更新一次
        Timeline timeline = new Timeline(new KeyFrame(
            javafx.util.Duration.seconds(1),
            event -> {
                LocalDateTime now = LocalDateTime.now();
                currentTimeLabel.setText(now.format(formatter));
            }
        ));
        
        // 设置循环播放
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        
        // 立即更新一次
        LocalDateTime now = LocalDateTime.now();
        currentTimeLabel.setText(now.format(formatter));
    }
    
    // ==================== 菜单初始化方法 ====================
    
    /**
     * 初始化顶部菜单栏
     * 
     * @param mList 菜单数据列表
     */
    void addMenuItems(Menu parent, List<Map> mList) {
        String name, title;
        List sList;
        Map ms;
        Menu menu;
        MenuItem item;
        for (Map m : mList) {
            sList = (List<Map>) m.get("sList");
            name = (String) m.get("name");
            title = (String) m.get("title");
            if (sList == null || sList.size() == 0) {
                // 没有子菜单，创建菜单项
                item = new MenuItem();
                item.setId(name);
                item.setText(title);
                item.setOnAction(this::changeContent);
                parent.getItems().add(item);
            } else {
                // 有子菜单，递归创建子菜单
                menu = new Menu();
                menu.setText(title);
                addMenuItems(menu, sList);
                parent.getItems().add(menu);
            }
        }
    }
    
    /**
     * 添加单个菜单项
     * 
     * @param menu 父菜单
     * @param name 菜单名称（对应FXML文件）
     * @param title 菜单显示标题
     */
    public void addMenuItem(Menu menu, String name, String title) {
        MenuItem item;
        item = new MenuItem();
        item.setText(title);
        item.setId(name);
        item.setOnAction(this::changeContent);
        menu.getItems().add(item);
    }
    
    /**
     * 初始化顶部菜单栏
     * 
     * @param mList 菜单数据列表
     */
    public void initMenuBar(List<Map> mList) {
        Menu menu;
        Map m;
        int i;
        List<Map> sList;
        for (i = 0; i < mList.size(); i++) {
            m = mList.get(i);
            sList = (List<Map>) m.get("sList");
            menu = new Menu();
            menu.setText((String) m.get("title"));
            if (sList != null && sList.size() > 0) {
                addMenuItems(menu, sList);
            }
            menuBar.getMenus().add(menu);
        }
    }
    
    /**
     * 添加菜单项到树形菜单（递归）
     */
    void addMenuItems(TreeItem<MyTreeNode> parent, List<Map> mList) {
        List sList;
        TreeItem<MyTreeNode> menu;
        for (Map m : mList) {
            sList = (List<Map>) m.get("sList");
            menu = new TreeItem<>(new MyTreeNode(null, (String) m.get("name"), (String) m.get("title"), 0));
            parent.getChildren().add(menu);
            if (sList != null && sList.size() > 0) {
                addMenuItems(menu, sList);
            }
        }
    }
    
    /**
     * 初始化左侧菜单树
     * 
     * @param mList 菜单数据列表
     */
    public void initMenuTree(List<Map> mList) {
        // 获取当前用户角色
        String role = AppStore.getJwt().getRole();
        
        // 创建根节点
        MyTreeNode node = new MyTreeNode(null, null, "菜单", 0);
        TreeItem<MyTreeNode> root = new TreeItem<>(node);
        
        TreeItem<MyTreeNode> menu;
        int i, j;
        Map m;
        List<Map> sList;
        
        // 遍历菜单数据
        for (i = 0; i < mList.size(); i++) {
            m = mList.get(i);
            sList = (List<Map>) m.get("sList");
            menu = new TreeItem<>(new MyTreeNode(null, (String) m.get("name"), (String) m.get("title"), (Integer) m.get("isLeft")));
            if (sList != null && sList.size() > 0) {
                addMenuItems(menu, sList);
            }
            root.getChildren().add(menu);
        }
        
        // 设置树形菜单属性
        menuTree.setRoot(root);
        menuTree.setShowRoot(false);
        
        // 添加鼠标点击事件监听
        menuTree.addEventFilter(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            public void handle(MouseEvent event) {
                // 获取点击的节点
                Node node = event.getPickResult().getIntersectedNode();
                TreeItem<MyTreeNode> treeItem = menuTree.getSelectionModel().getSelectedItem();
                
                if (treeItem == null)
                    return;
                    
                MyTreeNode menuNode = treeItem.getValue();
                if (menuNode == null)
                    return;
                    
                String name = menuNode.getValue();
                if (name == null || name.length() == 0)
                    return;
                
                // 处理特殊菜单项
                if ("logout".equals(name)) {
                    logout();
                } else if (name.endsWith("Command")) {
                    // 处理命令菜单
                    try {
                        Method commandMethod = this.getClass().getMethod(name);
                        commandMethod.invoke(this);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    // 切换内容面板
                    changeContent(name, menuNode.getLabel());
                }
            }
        });
    }
    
    // ==================== 内容切换方法 ====================
    
    /**
     * 显示欢迎页面
     */
    @FXML
    public void showWelcome() {
        changeContent("welcome-panel", "🏠 系统首页");
    }
    
    /**
     * 刷新当前页面
     */
    @FXML
    public void doRefresh() {
        ToolController c = getCurrentToolController();
        if (c != null) {
            c.doRefresh();
        }
    }
    
    /**
     * 显示个人中心页面
     */
    @FXML
    public void showProfile() {
        changeContent("profile-panel", "👤 个人中心");
    }
    
    /**
     * 显示统计数据页面
     */
    @FXML
    public void showStatistics() {
        if (!isAdmin()) {
            MessageDialog.showDialog("权限不足，仅管理员可访问");
            return;
        }
        changeContent("system-summary-panel", "📊 数据概览");
    }

    /**
     * 显示成绩分析页面
     */
    @FXML
    public void showScoreAnalysis() {
        if (!isAdmin()) {
            MessageDialog.showDialog("权限不足，仅管理员可访问");
            return;
        }
        changeContent("score-analysis-panel", "📈 成绩分析");
    }

    /**
     * 显示用户管理页面
     */
    @FXML
    public void showUserManagement() {
        if (!isAdmin()) {
            MessageDialog.showDialog("权限不足，仅管理员可访问");
            return;
        }
        changeContent("user-management-panel", "👥 用户管理");
    }

    /**
     * 显示权限设置页面
     */
    @FXML
    public void showPermissionManagement() {
        if (!isAdmin()) {
            MessageDialog.showDialog("权限不足，仅管理员可访问");
            return;
        }
        changeContent("permission-panel", "🔑 权限设置");
    }
    
    /**
     * 显示关于系统页面
     */
    @FXML
    public void showAbout() {
        MessageDialog.showDialog("考试管理系统 v1.0\n\n" +
                "开发单位：山东大学 软件学院\n" +
                "开发团队：第二组\n" +
                "开发时间：2024年春季学期\n\n" +
                "技术栈：\n" +
                "- 前端：JavaFX\n" +
                "- 后端：Spring Boot\n" +
                "- 数据库：MySQL\n\n" +
                "© 2024 山东大学 软件学院 版权所有");
    }
    
    /**
     * 显示帮助页面
     */
    @FXML
    public void showHelp() {
        MessageDialog.showDialog("使用手册\n\n" +
                "1. 登录系统\n" +
                "2. 使用左侧菜单或顶部菜单导航功能\n" +
                "3. 在工作区进行数据操作\n" +
                "4. 使用工具栏的快捷操作\n\n" +
                "如有疑问，请联系管理员。");
    }
    
    /**
     * 显示常见问题页面
     */
    @FXML
    public void showFAQ() {
        MessageDialog.showDialog("常见问题\n\n" +
                "Q1: 如何添加新学生？\n" +
                "A1: 在学生管理模块点击'新建'按钮，填写信息后保存。\n\n" +
                "Q2: 如何录入成绩？\n" +
                "A2: 在成绩管理模块选择考试，勾选学生后输入成绩。\n\n" +
                "Q3: 如何导出数据？\n" +
                "A3: 在相应模块点击'导出'按钮，选择保存位置。");
    }
    
    /**
     * 快速录入成绩
     */
    @FXML
    public void quickScoreEntry() {
        changeContent("exam-score-panel", "📝 快速录入成绩");
    }
    
    /**
     * 快速查看考试安排
     */
    @FXML
    public void quickExamSchedule() {
        changeContent("exam-registration-panel", "📋 考试安排");
    }
    
    /**
     * 导出统计报表
     */
    @FXML
    public void exportReport() {
        changeContent("report-export-panel", "📤 导出报表");
    }
    
    /**
     * 显示通知消息
     */
    @FXML
    public void showNotifications() {
        // 可以在这里实现通知功能
        MessageDialog.showDialog("暂无新通知");
    }
    
    /**
     * 点击菜单栏中的"退出"菜单
     * 加载登录页面，切换回登录界面
     */
    @FXML
    public void onLogoutMenuClick(ActionEvent event) {
        logout();
    }
    
    /**
     * 退出登录
     * 
     * 功能说明：
     * 1. 清空用户会话信息
     * 2. 返回登录页面
     */
    public void logout() {
        // 清空会话信息
        AppStore.clear();
        
        // 加载登录页面
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("base/login-view.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), 400, 300);
            MainApplication.loginStage("考试管理系统 - 登录", scene);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * 从ActionEvent中提取菜单名称并切换内容
     */
    public void changeContent(ActionEvent ae) {
        Object obj = ae.getSource();
        String name = null, title = null;
        if (obj instanceof MenuItem) {
            MenuItem item = (MenuItem) obj;
            name = item.getId();
            title = item.getText();
        }
        if (name == null)
            return;
        changeContent(name, title);
    }
    
    /**
     * 点击菜单栏中的菜单 执行changeContent
     * 在主框架工作区增加和显示一个工作面板
     * 
     * @param name  菜单名（name.fxml 对应面板的配置文件）
     * @param title 菜单标题（工作区中的TabPane的标题）
     */
    public void changeContent(String name, String title) {
        if (name == null || name.length() == 0)
            return;
        
        // 检查是否已打开该页面
        Tab tab = tabMap.get(name);
        Scene scene;
        Object c;
        
        if (tab == null) {
            // 页面未打开，加载新页面
            scene = sceneMap.get(name);
            if (scene == null) {
                // 尝试加载FXML文件
                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource(name + ".fxml"));
                    scene = new Scene(fxmlLoader.load(), 1024, 768);
                    // 加载样式表，失败不影响页面
                    try {
                        String css = getClass().getResource("/com/teach/javafx/css/exam-styles.css").toExternalForm();
                        if (css != null) scene.getStylesheets().add(css);
                    } catch (Exception ex) {
                        System.err.println("面板CSS加载失败: " + ex.getMessage());
                    }
                    sceneMap.put(name, scene);
                    
                    // 获取控制器实例
                    c = fxmlLoader.getController();
                    if (c instanceof ToolController) {
                        controlMap.put(name, (ToolController) c);
                    }
                } catch (IOException e) {
                    System.out.println("页面不存在: " + name + " (" + e.getMessage() + ")");
                    if (e.getCause() != null) {
                        e.getCause().printStackTrace();
                    }
                    MessageDialog.showDialog("该功能页面正在开发中: " + name);
                    return;
                }
            }
            
            // 创建新Tab页
            tab = new Tab(title);
            tab.setId(name);
            tab.setOnSelectionChanged(this::tabSelectedChanged);
            tab.setOnClosed(this::tabOnClosed);
            tab.setContent(scene.getRoot());
            
            // 添加到Tab面板
            contentTabPane.getTabs().add(tab);
            tabMap.put(name, tab);
        }
        
        // 选中新打开的Tab页
        contentTabPane.getSelectionModel().select(tab);
    }
    
    /**
     * Tab页切换事件处理
     * 当切换到某个Tab页时，刷新该页面的数据
     */
    public void tabSelectedChanged(Event e) {
        Tab tab = (Tab) e.getSource();
        String name = tab.getId();
        ToolController c = controlMap.get(name);
        if (c != null) {
            c.doRefresh();
        }
    }
    
    /**
     * Tab页关闭事件处理
     * 关闭Tab页时，清理相关资源
     */
    public void tabOnClosed(Event e) {
        Tab tab = (Tab) e.getSource();
        String name = tab.getId();
        contentTabPane.getTabs().remove(tab);
        tabMap.remove(name);
    }
    
    // ==================== 工具栏命令处理 ====================
    
    /**
     * 获取当前显示的面板的控制对象
     * 如果面板响应编辑菜单中的编辑命令，交互控制需要继承ToolController
     */
    public ToolController getCurrentToolController() {
        Iterator<String> iterator = controlMap.keySet().iterator();
        String name;
        Tab tab;
        while (iterator.hasNext()) {
            name = iterator.next();
            tab = tabMap.get(name);
            if (tab != null && tab.isSelected()) {
                return controlMap.get(name);
            }
        }
        return null;
    }
    
    /**
     * 点击编辑菜单中的"新建"菜单
     * 执行当前显示的面板对应的控制类中的doNew()方法
     */
    @FXML
    public void doNewCommand() {
        ToolController c = getCurrentToolController();
        if (c == null)
            return;
        c.doNew();
    }
    
    /**
     * 点击编辑菜单中的"保存"菜单
     * 执行当前显示的面板对应的控制类中的doSave()方法
     */
    @FXML
    public void doSaveCommand() {
        ToolController c = getCurrentToolController();
        if (c == null)
            return;
        c.doSave();
    }
    
    /**
     * 点击编辑菜单中的"删除"菜单
     * 执行当前显示的面板对应的控制类中的doDelete()方法
     */
    @FXML
    public void doDeleteCommand() {
        ToolController c = getCurrentToolController();
        if (c == null)
            return;
        c.doDelete();
    }
    
    /**
     * 点击编辑菜单中的"打印"菜单
     */
    @FXML
    protected void doPrintCommand() {
        ToolController c = getCurrentToolController();
        if (c == null)
            return;
        c.doPrint();
    }
    
    /**
     * 点击编辑菜单中的"导出"菜单
     */
    @FXML
    protected void doExportCommand() {
        ToolController c = getCurrentToolController();
        if (c == null)
            return;
        c.doExport();
    }
    
    /**
     * 点击编辑菜单中的"导入"菜单
     */
    @FXML
    protected void doImportCommand() {
        ToolController c = getCurrentToolController();
        if (c == null)
            return;
        c.doImport();
    }
    
    /**
     * 获取指定名称的工具控制器
     */
    public ToolController getToolController(String name) {
        return controlMap.get(name);
    }
}

