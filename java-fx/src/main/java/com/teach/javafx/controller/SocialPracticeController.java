package com.teach.javafx.controller;

import com.teach.javafx.controller.base.MessageDialog;
import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.*;
import com.teach.javafx.util.CommonMethod;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;

import java.util.*;

public class SocialPracticeController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> studentNumColumn, studentNameColumn, titleColumn, organizationColumn, startDateColumn, endDateColumn;
    @FXML private ComboBox<OptionItem> studentComboBox;
    @FXML private TextField titleField, organizationField, startDateField, endDateField, descriptionField, searchTextField;

    private Integer practiceId = null;
    private ArrayList<Map> dataList = new ArrayList<>();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> studentList = new ArrayList<>();

    private void setTableViewData() {
        observableList.clear();
        observableList.addAll(dataList);
        dataTableView.setItems(observableList);
    }

    public void initialize() {
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        titleColumn.setCellValueFactory(new MapValueFactory<>("title"));
        organizationColumn.setCellValueFactory(new MapValueFactory<>("organization"));
        startDateColumn.setCellValueFactory(new MapValueFactory<>("startDate"));
        endDateColumn.setCellValueFactory(new MapValueFactory<>("endDate"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        studentList = HttpRequestUtil.requestOptionItemList("/api/student/getStudentOptionItemList", new DataRequest());
        if (studentList == null) studentList = new ArrayList<>();
        studentComboBox.getItems().addAll(studentList);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change) {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { clearPanel(); return; }
        practiceId = CommonMethod.getInteger(form, "practiceId");
        titleField.setText(CommonMethod.getString(form, "title"));
        organizationField.setText(CommonMethod.getString(form, "organization"));
        startDateField.setText(CommonMethod.getString(form, "startDate"));
        endDateField.setText(CommonMethod.getString(form, "endDate"));
        descriptionField.setText(CommonMethod.getString(form, "description"));
        CommonMethod.selectComboBoxItem(studentComboBox, studentList, CommonMethod.getString(form, "personId"));
    }

    private void clearPanel() {
        practiceId = null;
        titleField.setText(""); organizationField.setText(""); startDateField.setText("");
        endDateField.setText(""); descriptionField.setText("");
        studentComboBox.getSelectionModel().select(-1);
    }

    @FXML protected void onQueryButtonClick() {
        DataRequest req = new DataRequest();
        req.add("search", searchTextField.getText());
        DataResponse res = HttpRequestUtil.request("/api/socialPractice/getPracticeList", req);
        if (res != null && res.getCode() == 0) {
            dataList = (ArrayList<Map>) res.getData();
            setTableViewData();
        }
    }

    @FXML protected void onAddButtonClick() { clearPanel(); }

    @FXML protected void onDeleteButtonClick() {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        if (MessageDialog.choiceDialog("确认删除?") != MessageDialog.CHOICE_YES) return;
        DataRequest req = new DataRequest();
        req.add("practiceId", CommonMethod.getInteger(form, "practiceId"));
        DataResponse res = HttpRequestUtil.request("/api/socialPractice/practiceDelete", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("删除成功"); onQueryButtonClick(); }
    }

    @FXML protected void onSaveButtonClick() {
        if (studentComboBox.getSelectionModel().getSelectedItem() == null || titleField.getText().isEmpty()) {
            MessageDialog.showDialog("请选择学生并填写项目名称"); return;
        }
        Map<String, Object> form = new HashMap<>();
        form.put("personId", studentComboBox.getSelectionModel().getSelectedItem().getValue());
        form.put("title", titleField.getText());
        form.put("organization", organizationField.getText());
        form.put("startDate", startDateField.getText());
        form.put("endDate", endDateField.getText());
        form.put("description", descriptionField.getText());
        DataRequest req = new DataRequest();
        req.add("practiceId", practiceId);
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/socialPractice/practiceSave", req);
        if (res != null && res.getCode() == 0) {
            practiceId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("保存成功");
            onQueryButtonClick();
        } else MessageDialog.showDialog(res != null ? res.getMsg() : "保存失败");
    }

    @Override public void doNew() { clearPanel(); }
    @Override public void doSave() { onSaveButtonClick(); }
    @Override public void doDelete() { onDeleteButtonClick(); }
}
