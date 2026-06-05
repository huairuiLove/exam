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
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 学生管理控制器
 * 
 * 功能说明：
 * 1. 学生信息管理（CRUD）
 * 2. 学生照片上传
 * 3. 多条件查询
 * 4. Excel导入导出
 * 
 * 数据流程：
 * - 查询：支持按学号、姓名、电话多条件查询
 * - 新增：清空表单，填写后保存
 * - 修改：选择记录，修改后保存
 * - 删除：选择记录，确认后删除
 * - 导入：选择Excel文件批量导入
 * - 导出：将数据导出为Excel文件
 * 
 * @author 山东大学 软件学院 第二组
 * @version 2.0
 */
public class StudentController extends AsyncController {
    
    // ==================== UI组件定义 ====================
    
    // 表格相关
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> studentIdColumn;
    @FXML private TableColumn<Map, String> studentNumColumn;
    @FXML private TableColumn<Map, String> nameColumn;
    @FXML private TableColumn<Map, String> genderColumn;
    @FXML private TableColumn<Map, String> phoneColumn;
    @FXML private TableColumn<Map, String> classNameColumn;
    @FXML private TableColumn<Map, String>politicsStatusColumn;
    @FXML private TableColumn<Map, String>birthdayColumn;
    
    // 查询条件
    @FXML private TextField searchNumField;
    @FXML private TextField searchNameField;
    @FXML private TextField searchPhoneField;
    
    // 表单字段
    @FXML private TextField studentNumField;
    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private ComboBox<OptionItem> genderComboBox;
    @FXML private ComboBox<OptionItem> classComboBox;
    @FXML private ComboBox<OptionItem> politicsComboBox;
    @FXML private DatePicker birthdayPicker;
    @FXML private TextArea remarkArea;

    // 家庭成员
    @FXML private TableView<Map> familyTableView;
    @FXML private TableColumn<Map, String> familyRelationColumn, familyNameColumn, familyGenderColumn, familyAgeColumn, familyUnitColumn;
    @FXML private TextField familyRelationField, familyNameField, familyGenderField, familyAgeField, familyUnitField;
    
    // ==================== 数据成员 ====================
    private Integer studentId = null;
    private Integer familyMemberId = null;
    private ArrayList<Map> dataList = new ArrayList<>();
    private ArrayList<Map> familyDataList = new ArrayList<>();
    private ObservableList<Map> familyObservableList = FXCollections.observableArrayList();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> classList = new ArrayList<>();
    private List<OptionItem> genderList = new ArrayList<>();
    private List<OptionItem> politicsList = new ArrayList<>();
    
    // ==================== 正则表达式 ====================
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    private static final Pattern STUDENT_NUM_PATTERN = Pattern.compile("^\\d{6,20}$");
    
    // ==================== 初始化 ====================
    
    /**
     * 控制器初始化
     */
    public void initialize() {
        try {
            initTableColumns();
            initComboBoxes();
            onQueryButtonClick();
            logInfo("StudentController 初始化完成");
        } catch (Exception e) {
            logError("StudentController 初始化失败: " + e.getMessage());
            showError("初始化失败");
        }
    }
    
    /**
     * 初始化表格列
     */
    private void initTableColumns() {
        studentIdColumn.setCellValueFactory(new MapValueFactory<>("personId"));
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("num"));
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        genderColumn.setCellValueFactory(new MapValueFactory<>("genderName"));
        phoneColumn.setCellValueFactory(new MapValueFactory<>("phone"));
        classNameColumn.setCellValueFactory(new MapValueFactory<>("className"));
        politicsStatusColumn.setCellValueFactory(new MapValueFactory<>("politicsStatusName"));
        birthdayColumn.setCellValueFactory(new MapValueFactory<>("birthday"));
        
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onTableSelect);

        familyRelationColumn.setCellValueFactory(new MapValueFactory<>("relation"));
        familyNameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        familyGenderColumn.setCellValueFactory(new MapValueFactory<>("gender"));
        familyAgeColumn.setCellValueFactory(new MapValueFactory<>("age"));
        familyUnitColumn.setCellValueFactory(new MapValueFactory<>("unit"));
        familyTableView.getSelectionModel().getSelectedIndices().addListener(this::onFamilySelect);
    }
    
    /**
     * 初始化下拉框
     */
    private void initComboBoxes() {
        // 性别选项
        genderList.add(new OptionItem(1, "1", "男"));
        genderList.add(new OptionItem(2, "2", "女"));
        genderComboBox.getItems().addAll(genderList);
        
        // 政治面貌选项
        politicsList.add(new OptionItem(1, "1", "群众"));
        politicsList.add(new OptionItem(2, "2", "共青团员"));
        politicsList.add(new OptionItem(3, "3", "中共党员"));
        politicsList.add(new OptionItem(4, "4", "民主党派"));
        politicsComboBox.getItems().addAll(politicsList);
        
        // 班级选项
        try {
            DataRequest req = new DataRequest();
            classList = HttpRequestUtil.requestOptionItemList("/api/student/getClassOptionItemList", req);
            if (classList == null) classList = new ArrayList<>();
            classComboBox.getItems().addAll(classList);
        } catch (Exception e) {
            logError("加载班级列表失败: " + e.getMessage());
        }
    }
    
    // ==================== 表格操作 ====================
    
    /**
     * 刷新表格数据
     */
    private void setTableViewData() {
        observableList.clear();
        observableList.addAll(dataList);
        dataTableView.setItems(observableList);
    }
    
    // ==================== 行选择处理 ====================
    
    /**
     * 表格行选择事件
     */
    public void onTableSelect(ListChangeListener.Change<? extends Integer> change) {
        try {
            Map<String, Object> form = dataTableView.getSelectionModel().getSelectedItem();
            if (form == null) {
                clearPanel();
                return;
            }
            
            studentId = CommonMethod.getInteger(form, "personId");
            if (studentId == null) studentId = CommonMethod.getInteger(form, "studentId");
            CommonMethod.selectComboBoxItem(classComboBox, classList, CommonMethod.getString(form, "className"));
            CommonMethod.selectComboBoxItem(genderComboBox, genderList, CommonMethod.getString(form, "gender"));
            CommonMethod.selectComboBoxItem(politicsComboBox, politicsList, CommonMethod.getString(form, "politicsStatus"));
            
            String num = CommonMethod.getString(form, "num");
            if (num == null || num.isEmpty()) num = CommonMethod.getString(form, "studentNum");
            studentNumField.setText(num);
            nameField.setText(CommonMethod.getString(form, "name"));
            phoneField.setText(CommonMethod.getString(form, "phone"));
            emailField.setText(CommonMethod.getString(form, "email"));
            addressField.setText(CommonMethod.getString(form, "address"));
            String remark = CommonMethod.getString(form, "remark");
            if (remark == null || remark.isEmpty()) remark = CommonMethod.getString(form, "introduce");
            remarkArea.setText(remark);
            
            // 处理生日
            String birthday = CommonMethod.getString(form, "birthday");
            if (birthday != null && !birthday.isEmpty()) {
                birthdayPicker.setValue(java.time.LocalDate.parse(birthday));
            } else {
                birthdayPicker.setValue(null);
            }

            loadFamilyMembers();
            
            logInfo("选中学生: " + nameField.getText());
        } catch (Exception e) {
            logError("选择记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 清空表单
     */
    private void clearPanel() {
        studentId = null;
        studentNumField.setText("");
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        remarkArea.setText("");
        classComboBox.getSelectionModel().select(-1);
        genderComboBox.getSelectionModel().select(-1);
        politicsComboBox.getSelectionModel().select(-1);
        birthdayPicker.setValue(null);
        clearFamilyPanel();
        familyDataList.clear();
        familyObservableList.clear();
        familyTableView.setItems(familyObservableList);
    }

    private void clearFamilyPanel() {
        familyMemberId = null;
        familyRelationField.setText("");
        familyNameField.setText("");
        familyGenderField.setText("");
        familyAgeField.setText("");
        familyUnitField.setText("");
    }

    private void loadFamilyMembers() {
        if (studentId == null) return;
        try {
            DataRequest req = new DataRequest();
            req.add("personId", studentId);
            DataResponse res = HttpRequestUtil.request("/api/student/getFamilyMemberList", req);
            if (res != null && res.getCode() == 0) {
                familyDataList = (ArrayList<Map>) res.getData();
                familyObservableList.clear();
                familyObservableList.addAll(familyDataList);
                familyTableView.setItems(familyObservableList);
            }
        } catch (Exception e) {
            logError("加载家庭成员失败: " + e.getMessage());
        }
    }

    public void onFamilySelect(ListChangeListener.Change<? extends Integer> change) {
        Map form = familyTableView.getSelectionModel().getSelectedItem();
        if (form == null) { clearFamilyPanel(); return; }
        familyMemberId = CommonMethod.getInteger(form, "memberId");
        familyRelationField.setText(CommonMethod.getString(form, "relation"));
        familyNameField.setText(CommonMethod.getString(form, "name"));
        familyGenderField.setText(CommonMethod.getString(form, "gender"));
        familyAgeField.setText(CommonMethod.getString(form, "age"));
        familyUnitField.setText(CommonMethod.getString(form, "unit"));
    }

    @FXML protected void onFamilyAddClick() { clearFamilyPanel(); }

    @FXML protected void onFamilySaveClick() {
        if (studentId == null) { MessageDialog.showDialog("请先选择学生"); return; }
        if (familyNameField.getText().isEmpty()) { MessageDialog.showDialog("成员姓名不能为空"); return; }
        Map<String, Object> form = new HashMap<>();
        form.put("personId", studentId);
        form.put("memberId", familyMemberId);
        form.put("relation", familyRelationField.getText());
        form.put("name", familyNameField.getText());
        form.put("gender", familyGenderField.getText());
        form.put("age", familyAgeField.getText());
        form.put("unit", familyUnitField.getText());
        DataRequest req = new DataRequest();
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/student/familyMemberSave", req);
        if (res != null && res.getCode() == 0) {
            MessageDialog.showDialog("保存成功");
            loadFamilyMembers();
            clearFamilyPanel();
        } else MessageDialog.showDialog(res != null ? res.getMsg() : "保存失败");
    }

    @FXML protected void onFamilyDeleteClick() {
        if (familyMemberId == null) { MessageDialog.showDialog("请先选择家庭成员"); return; }
        if (MessageDialog.choiceDialog("确认删除该成员?") != MessageDialog.CHOICE_YES) return;
        DataRequest req = new DataRequest();
        req.add("memberId", familyMemberId);
        DataResponse res = HttpRequestUtil.request("/api/student/familyMemberDelete", req);
        if (res != null && res.getCode() == 0) {
            MessageDialog.showDialog("删除成功");
            loadFamilyMembers();
            clearFamilyPanel();
        }
    }
    
    // ==================== 按钮事件 ====================
    
    /**
     * 查询按钮
     * 支持学号、姓名、电话多条件查询
     */
    @FXML protected void onQueryButtonClick() {
        try {
            DataRequest req = new DataRequest();
            String search = searchNumField.getText();
            if (search.isEmpty()) search = searchNameField.getText();
            if (search.isEmpty()) search = searchPhoneField.getText();
            req.add("numName", search);
            
            DataResponse res = HttpRequestUtil.request("/api/student/getStudentList", req);
            
            if (res != null && res.getCode() == 0) {
                dataList = (ArrayList<Map>) res.getData();
                setTableViewData();
                logInfo("查询成功，共 " + dataList.size() + " 条记录");
            } else {
                String msg = res != null ? res.getMsg() : "查询失败";
                MessageDialog.showDialog(msg);
            }
        } catch (Exception e) {
            logError("查询失败: " + e.getMessage());
            showError("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 新增按钮
     */
    @FXML protected void onAddButtonClick() {
        clearPanel();
        logInfo("准备新增学生");
    }
    
    /**
     * 保存按钮
     */
    @FXML protected void onSaveButtonClick() {
        try {
            // 输入验证
            String errorMsg = validateInput();
            if (errorMsg != null) {
                MessageDialog.showDialog(errorMsg);
                return;
            }
            
            // 构建表单数据
            Map<String, Object> form = new HashMap<>();
            form.put("num", studentNumField.getText().trim());
            form.put("name", nameField.getText().trim());
            form.put("phone", phoneField.getText().trim());
            form.put("email", emailField.getText().trim());
            form.put("address", addressField.getText().trim());
            
            if (classComboBox.getSelectionModel().getSelectedItem() != null) {
                form.put("className", classComboBox.getSelectionModel().getSelectedItem().getTitle());
            }
            if (politicsComboBox.getSelectionModel().getSelectedItem() != null) {
                form.put("politicsStatus", politicsComboBox.getSelectionModel().getSelectedItem().getValue());
            }
            if (genderComboBox.getSelectionModel().getSelectedItem() != null) {
                form.put("gender", genderComboBox.getSelectionModel().getSelectedItem().getValue());
            }
            if (birthdayPicker.getValue() != null) {
                form.put("birthday", birthdayPicker.getValue().toString());
            }
            
            // 发送请求
            DataRequest req = new DataRequest();
            req.add("personId", studentId);
            req.add("form", form);
            
            DataResponse res = HttpRequestUtil.request("/api/student/studentEditSave", req);
            
            if (res != null && res.getCode() == 0) {
                studentId = CommonMethod.getIntegerFromObject(res.getData());
                MessageDialog.showDialog("保存成功");
                onQueryButtonClick();
                logInfo("保存学生成功: " + studentId);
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
     * 删除按钮
     */
    @FXML protected void onDeleteButtonClick() {
        try {
            Map<String, Object> form = dataTableView.getSelectionModel().getSelectedItem();
            if (form == null) {
                MessageDialog.showDialog("请先选择要删除的学生");
                return;
            }
            
            String name = CommonMethod.getString(form, "name");
            if (!confirm("确认删除", "确定要删除学生 [" + name + "] 吗？")) {
                return;
            }
            
            DataRequest req = new DataRequest();
            Integer personId = CommonMethod.getInteger(form, "personId");
            if (personId == null) personId = CommonMethod.getInteger(form, "studentId");
            req.add("personId", personId);
            
            DataResponse res = HttpRequestUtil.request("/api/student/studentDelete", req);
            
            if (res != null && res.getCode() == 0) {
                MessageDialog.showDialog("删除成功");
                clearPanel();
                onQueryButtonClick();
                logInfo("删除学生成功");
            } else {
                String msg = res != null ? res.getMsg() : "删除失败";
                MessageDialog.showDialog(msg);
            }
        } catch (Exception e) {
            logError("删除失败: " + e.getMessage());
            showError("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 输入验证
     */
    private String validateInput() {
        // 学号验证
        String studentNum = studentNumField.getText();
        if (studentNum == null || studentNum.trim().isEmpty()) {
            return "学号不能为空";
        }
        // 新增学生时才校验学号格式，编辑已有学生时允许原有非纯数字学号
        if (studentId == null && !STUDENT_NUM_PATTERN.matcher(studentNum).matches()) {
            return "学号格式错误（6-20位数字）";
        }
        
        // 姓名验证
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            return "姓名不能为空";
        }
        if (name.length() > 20) {
            return "姓名不能超过20个字符";
        }
        
        // 班级验证
        if (classComboBox.getSelectionModel().getSelectedItem() == null) {
            return "请选择班级";
        }
        
        // 性别验证
        if (genderComboBox.getSelectionModel().getSelectedItem() == null) {
            return "请选择性别";
        }
        
        // 手机号验证
        String phone = phoneField.getText();
        if (phone != null && !phone.trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(phone).matches()) {
                return "手机号格式错误";
            }
        }
        
        // 邮箱验证
        String email = emailField.getText();
        if (email != null && !email.trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                return "邮箱格式错误";
            }
        }
        
        return null;
    }
    
    /**
     * 导入按钮
     */
    @FXML protected void onImportButtonClick() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("选择导入文件");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel文件", "*.xlsx", "*.xls"),
                new FileChooser.ExtensionFilter("所有文件", "*.*")
            );
            
            Stage stage = (Stage) dataTableView.getScene().getWindow();
            File file = fileChooser.showOpenDialog(stage);
            
            if (file != null) {
                if (!confirm("确认导入", "确定要导入文件 [" + file.getName() + "] 吗？")) {
                    return;
                }
                
                DataResponse res = HttpRequestUtil.importData("/api/student/studentImport", file.getAbsolutePath(), null);
                
                if (res != null && res.getCode() == 0) {
                    Integer count = CommonMethod.getIntegerFromObject(res.getData());
                    MessageDialog.showDialog("导入成功，共导入 " + count + " 条记录");
                    onQueryButtonClick();
                    logInfo("导入学生成功: " + count + "条");
                } else {
                    String msg = res != null ? res.getMsg() : "导入失败";
                    MessageDialog.showDialog(msg);
                }
            }
        } catch (Exception e) {
            logError("导入失败: " + e.getMessage());
            showError("导入失败: " + e.getMessage());
        }
    }
    
    /**
     * 导出按钮
     */
    @FXML protected void onExportButtonClick() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("保存导出文件");
            fileChooser.setInitialFileName("students.xlsx");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel文件", "*.xlsx")
            );
            
            Stage stage = (Stage) dataTableView.getScene().getWindow();
            File file = fileChooser.showSaveDialog(stage);
            
            if (file != null) {
                DataRequest req = new DataRequest();
                String search = searchNumField.getText();
                if (search.isEmpty()) search = searchNameField.getText();
                if (search.isEmpty()) search = searchPhoneField.getText();
                req.add("numName", search);
                byte[] bytes = HttpRequestUtil.requestByteData("/api/student/getStudentListExcl", req);
                if (bytes != null && bytes.length > 0) {
                    try (FileOutputStream out = new FileOutputStream(file)) {
                        out.write(bytes);
                    }
                    MessageDialog.showDialog("导出成功");
                    logInfo("导出学生成功");
                } else {
                    MessageDialog.showDialog("导出失败，未获取到数据");
                }
            }
        } catch (Exception e) {
            logError("导出失败: " + e.getMessage());
            showError("导出失败: " + e.getMessage());
        }
    }
    
    // ==================== 基类方法 ====================
    
    @Override
    public void doNew() {
        onAddButtonClick();
    }
    
    @Override
    public void doSave() {
        onSaveButtonClick();
    }
    
    @Override
    public void doDelete() {
        onDeleteButtonClick();
    }
    
    @Override
    public void doImport() {
        onImportButtonClick();
    }
    
    @Override
    public void doExport() {
        onExportButtonClick();
    }
}

