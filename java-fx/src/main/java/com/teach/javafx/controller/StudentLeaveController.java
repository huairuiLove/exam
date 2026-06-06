package com.teach.javafx.controller;

import com.teach.javafx.AppStore;
import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.*;
import com.teach.javafx.util.CommonMethod;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;

import java.util.*;

public class StudentLeaveController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> studentNumColumn, studentNameColumn, startDateColumn, endDateColumn, stateColumn, applyTimeColumn;
    @FXML private ComboBox<OptionItem> stateComboBox;
    @FXML private TextField searchTextField, startDateField, endDateField;
    @FXML private TextArea reasonArea;
    @FXML private Button applyButton, approveButton, rejectButton, deleteButton, saveButton;

    private ArrayList<Map> dataList = new ArrayList<>();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> stateList = new ArrayList<>();
    private String currentRole = "";
    private boolean isStudent = false;
    private boolean isTeacher = false;
    private boolean isAdmin = false;

    private void setTableViewData() {
        observableList.clear();
        observableList.addAll(dataList);
        dataTableView.setItems(observableList);
    }

    /** 返回当前角色对应的请假 API 前缀 (student/teacher) */
    private String getLeaveApiPrefix() {
        return isTeacher ? "/api/teacherLeave" : "/api/studentLeave";
    }

    public void initialize() {
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        startDateColumn.setCellValueFactory(new MapValueFactory<>("startDate"));
        endDateColumn.setCellValueFactory(new MapValueFactory<>("endDate"));
        stateColumn.setCellValueFactory(new MapValueFactory<>("stateName"));
        applyTimeColumn.setCellValueFactory(new MapValueFactory<>("applyTime"));

        currentRole = AppStore.getCurrentUserRole() != null ? AppStore.getCurrentUserRole() : "";
        isAdmin = currentRole.contains("ADMIN");
        isStudent = currentRole.contains("STUDENT");
        isTeacher = currentRole.contains("TEACHER");

        if (isAdmin) {
            stateList.add(new OptionItem(-1, "", "全部"));
            stateList.add(new OptionItem(0, "0", "待审核"));
            stateList.add(new OptionItem(1, "1", "已通过"));
            stateList.add(new OptionItem(2, "2", "已拒绝"));
            stateComboBox.getItems().addAll(stateList);
            stateComboBox.getSelectionModel().select(0);
        } else {
            // 学生/教师只看自己的记录
            stateComboBox.setVisible(false);
            searchTextField.setVisible(false);
            if (approveButton != null) approveButton.setVisible(false);
            if (rejectButton != null) rejectButton.setVisible(false);
            if (deleteButton != null) deleteButton.setVisible(false);
        }
        onQueryButtonClick();
    }

    @FXML protected void onQueryButtonClick() {
        DataRequest req = new DataRequest();
        DataResponse res;

        if (isAdmin) {
            req.add("search", searchTextField.getText());
            if (stateComboBox.getSelectionModel().getSelectedItem() != null) {
                String val = stateComboBox.getSelectionModel().getSelectedItem().getValue();
                if (val != null && !val.isEmpty()) req.add("state", val);
            }
            res = HttpRequestUtil.request(getLeaveApiPrefix() + "/getLeaveList", req);
        } else {
            res = HttpRequestUtil.request(getLeaveApiPrefix() + "/getMyLeaveList", req);
        }

        if (res != null && res.getCode() == 0) {
            dataList = (ArrayList<Map>) res.getData();
            setTableViewData();
        }
    }

    @FXML protected void onApplyButtonClick() {
        startDateField.setText(""); endDateField.setText(""); reasonArea.setText("");
    }

    @FXML protected void onSaveButtonClick() {
        if (startDateField.getText().isEmpty() || endDateField.getText().isEmpty()) {
            MessageDialog.showDialog("请填写起止日期"); return;
        }

        DataRequest req = new DataRequest();
        DataResponse res;

        if (isAdmin) {
            Map<String, Object> form = new HashMap<>();
            form.put("startDate", startDateField.getText());
            form.put("endDate", endDateField.getText());
            form.put("reason", reasonArea.getText());
            req.add("form", form);
            res = HttpRequestUtil.request(getLeaveApiPrefix() + "/leaveSave", req);
        } else {
            req.add("startDate", startDateField.getText());
            req.add("endDate", endDateField.getText());
            req.add("reason", reasonArea.getText());
            res = HttpRequestUtil.request(getLeaveApiPrefix() + "/applyLeave", req);
        }

        if (res != null && res.getCode() == 0) {
            MessageDialog.showDialog("申请已提交");
            onQueryButtonClick();
        } else MessageDialog.showDialog(res != null ? res.getMsg() : "提交失败");
    }

    @FXML protected void onApproveButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        DataRequest req = new DataRequest();
        req.add("leaveId", CommonMethod.getInteger(form, "leaveId"));
        DataResponse res = HttpRequestUtil.request(getLeaveApiPrefix() + "/leaveApprove", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("已批准"); onQueryButtonClick(); }
    }

    @FXML protected void onRejectButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        DataRequest req = new DataRequest();
        req.add("leaveId", CommonMethod.getInteger(form, "leaveId"));
        DataResponse res = HttpRequestUtil.request(getLeaveApiPrefix() + "/leaveReject", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("已拒绝"); onQueryButtonClick(); }
    }

    @FXML protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        if (MessageDialog.choiceDialog("确认删除?") != MessageDialog.CHOICE_YES) return;
        DataRequest req = new DataRequest();
        req.add("leaveId", CommonMethod.getInteger(form, "leaveId"));
        DataResponse res = HttpRequestUtil.request(getLeaveApiPrefix() + "/leaveDelete", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("删除成功"); onQueryButtonClick(); }
    }

    @Override public void doNew() { onApplyButtonClick(); }
    @Override public void doSave() { onSaveButtonClick(); }
    @Override public void doDelete() { onDeleteButtonClick(); }
}
