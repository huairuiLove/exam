package com.teach.javafx.controller;

import com.teach.javafx.controller.base.AsyncController;
import com.teach.javafx.request.*;
import com.teach.javafx.util.CommonMethod;
import com.teach.javafx.controller.base.MessageDialog;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 考试管理控制器
 * 
 * 功能说明：
 * 1. 考试信息管理（CRUD）
 * 2. 考试状态管理（草稿→待审核→已发布→进行中→已结束）
 * 3. 考试查询和筛选
 * 
 * 数据流程：
 * - 查询：从后端获取考试列表
 * - 新增：清空表单，保存时创建新记录
 * - 修改：选择记录，修改后保存更新
 * - 删除：选择记录，确认后删除
 * - 状态流转：提交审核→发布→开始→结束
 * 
 * @author 山东大学 软件学院 第二组
 * @version 2.0
 */
public class ExamController extends AsyncController {
    
    // ==================== UI组件定义 ====================
    @FXML private TableView<Map> dataTableView;                    // 数据表格
    @FXML private TableColumn<Map, String> examIdColumn;          // 考试ID列
    @FXML private TableColumn<Map, String> subjectNameColumn;     // 科目名称列
    @FXML private TableColumn<Map, String> nameColumn;             // 考试名称列
    @FXML private TableColumn<Map, String> examDateColumn;         // 考试日期列
    @FXML private TableColumn<Map, String> startTimeColumn;       // 开始时间列
    @FXML private TableColumn<Map, String> endTimeColumn;         // 结束时间列
    @FXML private TableColumn<Map, String> totalScoreColumn;      // 总分列
    @FXML private TableColumn<Map, String> passScoreColumn;        // 及格分列
    @FXML private TableColumn<Map, String> durationColumn;        // 时长列
    @FXML private TableColumn<Map, String> stateColumn;           // 状态列
    
    @FXML private ComboBox<OptionItem> subjectComboBox;           // 科目选择框
    @FXML private ComboBox<OptionItem> stateComboBox;            // 状态选择框
    
    @FXML private TextField searchTextField;                      // 搜索框
    @FXML private TextField nameField;                           // 考试名称
    @FXML private TextField examDateField;                       // 考试日期
    @FXML private TextField startTimeField;                      // 开始时间
    @FXML private TextField endTimeField;                        // 结束时间
    @FXML private TextField totalScoreField;                    // 总分
    @FXML private TextField passScoreField;                      // 及格分
    @FXML private TextField durationField;                       // 考试时长
    @FXML private TextField descriptionField;                    // 描述
    
    // ==================== 数据成员 ====================
    private Integer examId = null;                               // 当前考试ID
    private ArrayList<Map> dataList = new ArrayList<>();         // 数据列表
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> subjectList = new ArrayList<>();    // 科目列表
    private List<OptionItem> stateList = new ArrayList<>();      // 状态列表
    
    // ==================== 正则表达式 ====================
    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]?[0-9]|2[0-3]):[0-5][0-9]$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern SCORE_PATTERN = Pattern.compile("^\\d+$");
    
    // ==================== 初始化 ====================
    
    /**
     * 控制器初始化
     * 设置表格列、加载下拉选项、查询数据
     */
    public void initialize() {
        try {
            // 初始化表格列
            initTableColumns();
            
            // 初始化下拉选项
            initComboBoxes();
            
            // 查询初始数据
            onQueryButtonClick();
            
            logInfo("ExamController 初始化完成");
        } catch (Exception e) {
            logError("ExamController 初始化失败: " + e.getMessage());
            showError("初始化失败: " + e.getMessage());
        }
    }
    
    /**
     * 初始化表格列映射
     */
    private void initTableColumns() {
        examIdColumn.setCellValueFactory(new MapValueFactory<>("examId"));
        subjectNameColumn.setCellValueFactory(new MapValueFactory<>("subjectName"));
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        examDateColumn.setCellValueFactory(new MapValueFactory<>("examDate"));
        startTimeColumn.setCellValueFactory(new MapValueFactory<>("startTime"));
        endTimeColumn.setCellValueFactory(new MapValueFactory<>("endTime"));
        totalScoreColumn.setCellValueFactory(new MapValueFactory<>("totalScore"));
        passScoreColumn.setCellValueFactory(new MapValueFactory<>("passScore"));
        durationColumn.setCellValueFactory(new MapValueFactory<>("duration"));
        stateColumn.setCellValueFactory(new MapValueFactory<>("stateName"));
        
        // 添加选择监听
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
    }
    
    /**
     * 初始化下拉选择框
     */
    private void initComboBoxes() {
        // 从服务器加载科目列表
        try {
            List<OptionItem> list = HttpRequestUtil.requestOptionItemList("/api/subject/getSubjectOptionItemList", new DataRequest());
            if (list != null) {
                subjectList = list;
                subjectComboBox.getItems().addAll(subjectList);
                logInfo("科目下拉框加载成功，共 " + subjectList.size() + " 个科目");
            } else {
                logError("科目下拉框加载失败，使用空列表");
                subjectList = new ArrayList<>();
            }
        } catch (Exception e) {
            logError("科目下拉框加载异常: " + e.getMessage());
            subjectList = new ArrayList<>();
        }

        // 初始化状态列表
        stateList = new ArrayList<>();
        stateList.add(new OptionItem(0, "0", "草稿"));
        stateList.add(new OptionItem(1, "1", "待审核"));
        stateList.add(new OptionItem(2, "2", "已发布"));
        stateList.add(new OptionItem(3, "3", "进行中"));
        stateList.add(new OptionItem(4, "4", "已结束"));
        stateComboBox.getItems().addAll(stateList);
    }
    
    // ==================== 表格数据操作 ====================
    
    /**
     * 刷新表格数据
     */
    private void setTableViewData() {
        observableList.clear();
        for (Map m : dataList) {
            observableList.add(m);
        }
        dataTableView.setItems(observableList);
    }
    
    // ==================== 行选择处理 ====================
    
    /**
     * 处理表格行选择
     */
    public void onSelect(ListChangeListener.Change<? extends Integer> change) {
        try {
            Map<String, Object> form = dataTableView.getSelectionModel().getSelectedItem();
            if (form == null) {
                clearPanel();
                return;
            }
            
            // 填充表单
            examId = CommonMethod.getInteger(form, "examId");
            CommonMethod.selectComboBoxItem(subjectComboBox, subjectList, CommonMethod.getString(form, "subjectId"));
            CommonMethod.selectComboBoxItem(stateComboBox, stateList, CommonMethod.getString(form, "state"));
            
            nameField.setText(CommonMethod.getString(form, "name"));
            examDateField.setText(CommonMethod.getString(form, "examDate"));
            startTimeField.setText(CommonMethod.getString(form, "startTime"));
            endTimeField.setText(CommonMethod.getString(form, "endTime"));
            totalScoreField.setText(CommonMethod.getString(form, "totalScore"));
            passScoreField.setText(CommonMethod.getString(form, "passScore"));
            durationField.setText(CommonMethod.getString(form, "duration"));
            descriptionField.setText(CommonMethod.getString(form, "description"));
            
            logInfo("选中考试ID: " + examId);
        } catch (Exception e) {
            logError("选中记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 清空表单
     */
    private void clearPanel() {
        examId = null;
        subjectComboBox.getSelectionModel().select(-1);
        stateComboBox.getSelectionModel().select(-1);
        nameField.setText("");
        examDateField.setText("");
        startTimeField.setText("");
        endTimeField.setText("");
        totalScoreField.setText("");
        passScoreField.setText("");
        durationField.setText("");
        descriptionField.setText("");
    }
    
    // ==================== 按钮事件处理 ====================
    
    /**
     * 查询按钮点击
     * 根据搜索条件和状态筛选考试列表
     */
    @FXML protected void onQueryButtonClick() {
        try {
            DataRequest req = new DataRequest();
            req.add("numName", searchTextField.getText());
            
            if (stateComboBox.getSelectionModel().getSelectedItem() != null) {
                req.add("state", stateComboBox.getSelectionModel().getSelectedItem().getValue());
            }
            
            DataResponse res = HttpRequestUtil.request("/api/exam/getExamList", req);
            if (res != null && res.getCode() == 0) {
                dataList = (ArrayList<Map>) res.getData();
                setTableViewData();
                logInfo("查询成功，共 " + dataList.size() + " 条记录");
            } else {
                String msg = res != null ? res.getMsg() : "查询失败";
                MessageDialog.showDialog(msg);
                logError(msg);
            }
        } catch (Exception e) {
            logError("查询失败: " + e.getMessage());
            showError("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 新增按钮点击
     * 清空表单准备新增
     */
    @FXML protected void onAddButtonClick() {
        clearPanel();
        logInfo("准备新增考试");
    }
    
    /**
     * 删除按钮点击
     * 删除选中的考试
     */
    @FXML protected void onDeleteButtonClick() {
        try {
            Map<String, Object> form = dataTableView.getSelectionModel().getSelectedItem();
            if (form == null) {
                MessageDialog.showDialog("请先选择要删除的考试记录");
                return;
            }
            
            // 确认删除
            if (MessageDialog.choiceDialog("确认删除？\n删除后会同时删除试卷和考场安排！") 
                != MessageDialog.CHOICE_YES) {
                return;
            }
            
            DataRequest req = new DataRequest();
            req.add("examId", CommonMethod.getInteger(form, "examId"));
            
            DataResponse res = HttpRequestUtil.request("/api/exam/examDelete", req);
            if (res != null && res.getCode() == 0) {
                MessageDialog.showDialog("删除成功");
                onQueryButtonClick();
                logInfo("删除考试成功");
            } else {
                String msg = res != null ? res.getMsg() : "删除失败";
                MessageDialog.showDialog(msg);
                logError("删除失败: " + msg);
            }
        } catch (Exception e) {
            logError("删除失败: " + e.getMessage());
            showError("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 保存按钮点击
     * 新增或更新考试信息
     */
    @FXML protected void onSaveButtonClick() {
        try {
            // 1. 输入验证
            String errorMsg = validateInput();
            if (errorMsg != null) {
                MessageDialog.showDialog(errorMsg);
                return;
            }
            
            // 2. 构建请求数据
            Map<String, Object> form = new HashMap<>();
            if (subjectComboBox.getSelectionModel().getSelectedItem() != null) {
                form.put("subjectId", subjectComboBox.getSelectionModel().getSelectedItem().getValue());
            }
            form.put("name", nameField.getText().trim());
            form.put("examDate", examDateField.getText().trim());
            form.put("startTime", startTimeField.getText().trim());
            form.put("endTime", endTimeField.getText().trim());
            form.put("totalScore", totalScoreField.getText().trim());
            form.put("passScore", passScoreField.getText().trim());
            form.put("duration", durationField.getText().trim());
            form.put("description", descriptionField.getText().trim());
            
            // 3. 发送保存请求
            DataRequest req = new DataRequest();
            req.add("examId", examId);
            req.add("form", form);
            
            DataResponse res = HttpRequestUtil.request("/api/exam/examSave", req);
            
            // 4. 处理响应
            if (res != null && res.getCode() == 0) {
                examId = CommonMethod.getIntegerFromObject(res.getData());
                MessageDialog.showDialog("保存成功");
                stateComboBox.getSelectionModel().select(-1);
                searchTextField.setText("");
                onQueryButtonClick();
                logInfo("保存考试成功，ID: " + examId);
            } else {
                String msg = res != null ? res.getMsg() : "保存失败";
                MessageDialog.showDialog(msg);
                logError("保存失败: " + msg);
            }
        } catch (Exception e) {
            logError("保存失败: " + e.getMessage());
            showError("保存失败: " + e.getMessage());
        }
    }
    
    /**
     * 输入验证
     * @return 错误信息，null表示验证通过
     */
    private String validateInput() {
        // 验证考试名称
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            return "考试名称不能为空";
        }
        if (name.length() > 50) {
            return "考试名称不能超过50个字符";
        }
        
        // 验证科目
        if (subjectComboBox.getSelectionModel().getSelectedItem() == null) {
            return "请选择考试科目";
        }
        
        // 验证考试日期
        String examDate = examDateField.getText();
        if (examDate == null || examDate.trim().isEmpty()) {
            return "考试日期不能为空";
        }
        if (!DATE_PATTERN.matcher(examDate).matches()) {
            return "考试日期格式错误，请使用YYYY-MM-DD格式";
        }
        
        // 验证开始时间
        String startTime = startTimeField.getText();
        if (startTime == null || startTime.trim().isEmpty()) {
            return "开始时间不能为空";
        }
        if (!TIME_PATTERN.matcher(startTime).matches()) {
            return "开始时间格式错误，请使用HH:mm格式";
        }
        
        // 验证结束时间
        String endTime = endTimeField.getText();
        if (endTime == null || endTime.trim().isEmpty()) {
            return "结束时间不能为空";
        }
        if (!TIME_PATTERN.matcher(endTime).matches()) {
            return "结束时间格式错误，请使用HH:mm格式";
        }
        
        // 验证总分
        String totalScore = totalScoreField.getText();
        if (totalScore == null || totalScore.trim().isEmpty()) {
            return "总分不能为空";
        }
        if (!SCORE_PATTERN.matcher(totalScore).matches()) {
            return "总分必须是正整数";
        }
        int total = Integer.parseInt(totalScore);
        if (total <= 0 || total > 1000) {
            return "总分必须在1-1000之间";
        }
        
        // 验证及格分
        String passScore = passScoreField.getText();
        if (passScore == null || passScore.trim().isEmpty()) {
            return "及格分数不能为空";
        }
        if (!SCORE_PATTERN.matcher(passScore).matches()) {
            return "及格分数必须是正整数";
        }
        int pass = Integer.parseInt(passScore);
        if (pass > total) {
            return "及格分数不能大于总分";
        }
        
        // 验证考试时长
        String duration = durationField.getText();
        if (duration == null || duration.trim().isEmpty()) {
            return "考试时长不能为空";
        }
        if (!SCORE_PATTERN.matcher(duration).matches()) {
            return "考试时长必须是正整数（分钟）";
        }
        int dur = Integer.parseInt(duration);
        if (dur <= 0 || dur > 600) {
            return "考试时长必须在1-600分钟之间";
        }
        
        return null; // 验证通过
    }
    
    /**
     * 提交审核按钮点击
     */
    @FXML protected void onSubmitReviewButtonClick() {
        try {
            if (examId == null) {
                MessageDialog.showDialog("请先选择要提交的考试");
                return;
            }
            
            if (!confirm("确认提交", "确定要提交此考试进行审核吗？")) {
                return;
            }
            
            DataRequest req = new DataRequest();
            req.add("examId", examId);
            
            DataResponse res = HttpRequestUtil.request("/api/exam/examSubmitReview", req);
            if (res != null && res.getCode() == 0) {
                MessageDialog.showDialog("已提交审核");
                onQueryButtonClick();
                logInfo("考试提交审核成功");
            } else {
                String msg = res != null ? res.getMsg() : "操作失败";
                MessageDialog.showDialog(msg);
            }
        } catch (Exception e) {
            logError("提交审核失败: " + e.getMessage());
            showError("操作失败: " + e.getMessage());
        }
    }
    
    /**
     * 发布按钮点击
     */
    @FXML protected void onPublishButtonClick() {
        try {
            if (examId == null) {
                MessageDialog.showDialog("请先选择要发布的考试");
                return;
            }
            
            if (!confirm("确认发布", "确定要发布此考试吗？发布后学生可以开始报名。")) {
                return;
            }
            
            DataRequest req = new DataRequest();
            req.add("examId", examId);
            
            DataResponse res = HttpRequestUtil.request("/api/exam/examPublish", req);
            if (res != null && res.getCode() == 0) {
                MessageDialog.showDialog("发布成功");
                onQueryButtonClick();
                logInfo("考试发布成功");
            } else {
                String msg = res != null ? res.getMsg() : "操作失败";
                MessageDialog.showDialog(msg);
            }
        } catch (Exception e) {
            logError("发布失败: " + e.getMessage());
            showError("操作失败: " + e.getMessage());
        }
    }
    
    /**
     * 开始考试按钮点击
     */
    @FXML protected void onStartButtonClick() {
        try {
            if (examId == null) {
                MessageDialog.showDialog("请先选择要开始的考试");
                return;
            }
            
            if (!confirm("确认开始", "确定要开始此考试吗？开始后将不能修改考试信息。")) {
                return;
            }
            
            DataRequest req = new DataRequest();
            req.add("examId", examId);
            
            DataResponse res = HttpRequestUtil.request("/api/exam/examStart", req);
            if (res != null && res.getCode() == 0) {
                MessageDialog.showDialog("考试已开始");
                onQueryButtonClick();
                logInfo("考试开始");
            } else {
                String msg = res != null ? res.getMsg() : "操作失败";
                MessageDialog.showDialog(msg);
            }
        } catch (Exception e) {
            logError("开始考试失败: " + e.getMessage());
            showError("操作失败: " + e.getMessage());
        }
    }
    
    /**
     * 结束考试按钮点击
     */
    @FXML protected void onEndButtonClick() {
        try {
            if (examId == null) {
                MessageDialog.showDialog("请先选择要结束的考试");
                return;
            }
            
            if (!confirm("确认结束", "确定要结束此考试吗？结束后将生成成绩。")) {
                return;
            }
            
            DataRequest req = new DataRequest();
            req.add("examId", examId);
            
            DataResponse res = HttpRequestUtil.request("/api/exam/examEnd", req);
            if (res != null && res.getCode() == 0) {
                MessageDialog.showDialog("考试已结束");
                onQueryButtonClick();
                logInfo("考试结束");
            } else {
                String msg = res != null ? res.getMsg() : "操作失败";
                MessageDialog.showDialog(msg);
            }
        } catch (Exception e) {
            logError("结束考试失败: " + e.getMessage());
            showError("操作失败: " + e.getMessage());
        }
    }
    
    // ==================== 基类方法实现 ====================
    
    @Override
    public void doNew() {
        clearPanel();
    }
    
    @Override
    public void doSave() {
        onSaveButtonClick();
    }
    
    @Override
    public void doDelete() {
        onDeleteButtonClick();
    }
}

