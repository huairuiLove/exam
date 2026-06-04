package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.*;
import com.teach.javafx.util.CommonMethod;
import com.teach.javafx.controller.base.MessageDialog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;

import java.util.*;

/**
 * SystemSummaryController - 系统统计控制器
 * 
 * 功能说明：
 * 1. 系统数据概览统计
 * 2. 成绩分布图表展示
 * 3. 各班级成绩对比
 * 4. 考试数据分析
 * 
 * @author 山东大学 软件学院 第二组
 */
public class SystemSummaryController extends ToolController {
    
    // ==================== 统计卡片 ====================
    @FXML private Label totalStudentsLabel;
    @FXML private Label totalSubjectsLabel;
    @FXML private Label totalExamsLabel;
    @FXML private Label totalScoresLabel;
    @FXML private Label avgScoreLabel;
    @FXML private Label passRateLabel;
    
    // ==================== 图表区域 ====================
    @FXML private PieChart scorePieChart;
    @FXML private BarChart<String, Number> classBarChart;
    @FXML private LineChart<String, Number> trendLineChart;
    
    // ==================== 表格区域 ====================
    @FXML private TableView<Map> statisticsTableView;
    @FXML private TableColumn<Map, String> classColumn;
    @FXML private TableColumn<Map, String> totalColumn;
    @FXML private TableColumn<Map, String> avgScoreColumn;
    @FXML private TableColumn<Map, String> passRateColumn;
    @FXML private TableColumn<Map, String> maxScoreColumn;
    @FXML private TableColumn<Map, String> minScoreColumn;
    
    // ==================== 查询条件 ====================
    @FXML private ComboBox<String> examSelectComboBox;
    @FXML private ComboBox<String> classSelectComboBox;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    
    // ==================== 数据列表 ====================
    private ObservableList<Map> statisticsData = FXCollections.observableArrayList();
    
    /**
     * 页面初始化
     */
    @FXML
    public void initialize() {
        // 初始化统计卡片
        initStatisticsCards();
        
        // 初始化图表
        initCharts();
        
        // 初始化表格
        initTable();
        
        // 加载数据
        loadStatisticsData();
        loadChartData();
        loadTableData();
    }
    
    /**
     * 初始化统计卡片
     */
    private void initStatisticsCards() {
        // 设置初始值
        totalStudentsLabel.setText("--");
        totalSubjectsLabel.setText("--");
        totalExamsLabel.setText("--");
        totalScoresLabel.setText("--");
        avgScoreLabel.setText("--");
        passRateLabel.setText("--");
    }
    
    /**
     * 初始化图表
     */
    private void initCharts() {
        // 初始化饼图
        if (scorePieChart != null) {
            scorePieChart.setTitle("成绩分布");
            scorePieChart.setClockwise(true);
            scorePieChart.setLabelLineLength(20);
            scorePieChart.setLabelsVisible(true);
        }
        
        // 初始化柱状图
        if (classBarChart != null) {
            classBarChart.setTitle("各班级平均成绩对比");
            classBarChart.setCategoryGap(30);
        }
        
        // 初始化折线图
        if (trendLineChart != null) {
            trendLineChart.setTitle("成绩趋势分析");
            trendLineChart.setCreateSymbols(true);
        }
    }
    
    /**
     * 初始化表格
     */
    private void initTable() {
        classColumn.setCellValueFactory(new MapValueFactory<>("className"));
        totalColumn.setCellValueFactory(new MapValueFactory<>("total"));
        avgScoreColumn.setCellValueFactory(new MapValueFactory<>("avgScore"));
        passRateColumn.setCellValueFactory(new MapValueFactory<>("passRate"));
        maxScoreColumn.setCellValueFactory(new MapValueFactory<>("maxScore"));
        minScoreColumn.setCellValueFactory(new MapValueFactory<>("minScore"));
        
        statisticsTableView.setItems(statisticsData);
    }
    
    /**
     * 加载统计数据
     */
    private void loadStatisticsData() {
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/statistics/getSystemSummary", req);
            
            if (res != null && res.getCode() == 0) {
                Map<String, Object> data = (Map<String, Object>) res.getData();
                
                // 更新统计卡片
                totalStudentsLabel.setText(String.valueOf(data.getOrDefault("totalStudents", 0)));
                totalSubjectsLabel.setText(String.valueOf(data.getOrDefault("totalSubjects", 0)));
                totalExamsLabel.setText(String.valueOf(data.getOrDefault("totalExams", 0)));
                totalScoresLabel.setText(String.valueOf(data.getOrDefault("totalScores", 0)));
                
                // 格式化平均值和及格率
                Object avgScore = data.get("avgScore");
                Object passRate = data.get("passRate");
                
                if (avgScore != null) {
                    avgScoreLabel.setText(String.format("%.1f", Double.parseDouble(avgScore.toString())));
                }
                if (passRate != null) {
                    passRateLabel.setText(String.format("%.1f%%", Double.parseDouble(passRate.toString())));
                }
            }
        } catch (Exception e) {
            MessageDialog.showDialog("加载统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载图表数据
     */
    private void loadChartData() {
        // 加载饼图数据
        loadPieChartData();
        
        // 加载柱状图数据
        loadBarChartData();
        
        // 加载折线图数据
        loadLineChartData();
    }
    
    /**
     * 加载饼图数据（成绩分布）
     */
    private void loadPieChartData() {
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/statistics/getScoreDistribution", req);
            
            if (res != null && res.getCode() == 0) {
                List<Map> data = (List<Map>) res.getData();
                
                ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
                for (Map<String, Object> item : data) {
                    String name = (String) item.get("name");
                    Number value = (Number) item.get("value");
                    pieChartData.add(new PieChart.Data(name, value.doubleValue()));
                }
                
                scorePieChart.setData(pieChartData);
            }
        } catch (Exception e) {
            MessageDialog.showDialog("加载成绩分布失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载柱状图数据（班级成绩对比）
     */
    private void loadBarChartData() {
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/statistics/getClassAvgScores", req);
            
            if (res != null && res.getCode() == 0) {
                List<Map> data = (List<Map>) res.getData();
                
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("平均成绩");
                
                for (Map<String, Object> item : data) {
                    String className = (String) item.get("className");
                    Number avgScore = (Number) item.get("avgScore");
                    series.getData().add(new XYChart.Data<>(className, avgScore));
                }
                
                classBarChart.getData().clear();
                classBarChart.getData().add(series);
            }
        } catch (Exception e) {
            MessageDialog.showDialog("加载班级成绩对比失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载折线图数据（成绩趋势）
     */
    private void loadLineChartData() {
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/statistics/getScoreTrend", req);
            
            if (res != null && res.getCode() == 0) {
                List<Map> data = (List<Map>) res.getData();
                
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("平均成绩趋势");
                
                for (Map<String, Object> item : data) {
                    String month = (String) item.get("month");
                    Number avgScore = (Number) item.get("avgScore");
                    series.getData().add(new XYChart.Data<>(month, avgScore));
                }
                
                trendLineChart.getData().clear();
                trendLineChart.getData().add(series);
            }
        } catch (Exception e) {
            MessageDialog.showDialog("加载成绩趋势失败: " + e.getMessage());
        }
    }
    
    /**
     * 加载表格数据
     */
    private void loadTableData() {
        try {
            DataRequest req = new DataRequest();
            DataResponse res = HttpRequestUtil.request("/api/statistics/getClassStatistics", req);
            
            if (res != null && res.getCode() == 0) {
                List<Map> data = (List<Map>) res.getData();
                statisticsData.clear();
                statisticsData.addAll(data);
            }
        } catch (Exception e) {
            MessageDialog.showDialog("加载班级统计失败: " + e.getMessage());
        }
    }
    
    // ==================== 查询和刷新方法 ====================
    
    /**
     * 查询按钮点击事件
     */
    @FXML
    protected void onQueryButtonClick() {
        loadStatisticsData();
        loadChartData();
        loadTableData();
    }
    
    /**
     * 刷新按钮点击事件
     */
    @FXML
    protected void onRefreshButtonClick() {
        doRefresh();
        MessageDialog.showDialog("数据已刷新！");
    }
    
    /**
     * 导出报表按钮点击事件
     */
    @FXML
    protected void onExportButtonClick() {
        MessageDialog.showDialog("统计报表导出功能开发中...");
    }
    
    // ==================== ToolController方法重写 ====================
    
    @Override
    public void doRefresh() {
        loadStatisticsData();
        loadChartData();
        loadTableData();
    }
    
    @Override
    public void doNew() {
        // 不支持新建
    }
    
    @Override
    public void doSave() {
        // 不支持保存
    }
    
    @Override
    public void doDelete() {
        // 不支持删除
    }
    
    @Override
    public void doExport() {
        onExportButtonClick();
    }
    
    @Override
    public void doImport() {
        // 不支持导入
    }
    
    @Override
    public void doPrint() {
        MessageDialog.showDialog("正在准备打印...");
    }
}

