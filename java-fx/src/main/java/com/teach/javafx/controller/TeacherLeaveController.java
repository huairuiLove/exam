package com.teach.javafx.controller;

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

/**
 * 管理员管理教师请假的面板，固定使用 /api/teacherLeave/* 端点
 */
public class TeacherLeaveController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> studentNumColumn, studentNameColumn, startDateColumn, endDateColumn, stateColumn, applyTimeColumn;
    @FXML private ComboBox<OptionItem> stateComboBox;
    @FXML private TextField searchTextField, startDateField, endDateField;
    @FXML private TextArea reasonArea;

    private ArrayList<Map> dataList = new ArrayList<>();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> stateList = new ArrayList<>();
    private static final String API_PREFIX = "/api/teacherLeave";

    private void setTableViewData() {
        observableList.clear();
        observableList.addAll(dataList);
        dataTableView.setItems(observableList);
    }

    public void initialize() {
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        startDateColumn.setCellValueFactory(new MapValueFactory<>("startDate"));
        endDateColumn.setCellValueFactory(new MapValueFactory<>("endDate"));
        stateColumn.setCellValueFactory(new MapValueFactory<>("stateName"));
        applyTimeColumn.setCellValueFactory(new MapValueFactory<>("applyTime"));

        stateList.add(new OptionItem(-1, "", "全部"));
        stateList.add(new OptionItem(0, "0", "待审核"));
        stateList.add(new OptionItem(1, "1", "已通过"));
        stateList.add(new OptionItem(2, "2", "已拒绝"));
        stateComboBox.getItems().addAll(stateList);
        stateComboBox.getSelectionModel().select(0);
        onQueryButtonClick();
    }

    @FXML protected void onQueryButtonClick() {
        DataRequest req = new DataRequest();
        req.add("search", searchTextField.getText());
        if (stateComboBox.getSelectionModel().getSelectedItem() != null) {
            String val = stateComboBox.getSelectionModel().getSelectedItem().getValue();
            if (val != null && !val.isEmpty()) req.add("state", val);
        }
        DataResponse res = HttpRequestUtil.request(API_PREFIX + "/getLeaveList", req);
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
        Map<String, Object> form = new HashMap<>();
        form.put("startDate", startDateField.getText());
        form.put("endDate", endDateField.getText());
        form.put("reason", reasonArea.getText());
        DataRequest req = new DataRequest();
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request(API_PREFIX + "/leaveSave", req);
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
        DataResponse res = HttpRequestUtil.request(API_PREFIX + "/leaveApprove", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("已批准"); onQueryButtonClick(); }
    }

    @FXML protected void onRejectButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        DataRequest req = new DataRequest();
        req.add("leaveId", CommonMethod.getInteger(form, "leaveId"));
        DataResponse res = HttpRequestUtil.request(API_PREFIX + "/leaveReject", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("已拒绝"); onQueryButtonClick(); }
    }

    @FXML protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        if (MessageDialog.choiceDialog("确认删除?") != MessageDialog.CHOICE_YES) return;
        DataRequest req = new DataRequest();
        req.add("leaveId", CommonMethod.getInteger(form, "leaveId"));
        DataResponse res = HttpRequestUtil.request(API_PREFIX + "/leaveDelete", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("删除成功"); onQueryButtonClick(); }
    }

    @Override public void doNew() { onApplyButtonClick(); }
    @Override public void doSave() { onSaveButtonClick(); }
    @Override public void doDelete() { onDeleteButtonClick(); }
}
