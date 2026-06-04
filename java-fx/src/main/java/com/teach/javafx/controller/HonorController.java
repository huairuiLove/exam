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

public class HonorController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> studentNumColumn, studentNameColumn, titleColumn, levelColumn, awardDateColumn;
    @FXML private ComboBox<OptionItem> studentComboBox;
    @FXML private TextField titleField, levelField, awardDateField, descriptionField, searchTextField;

    private Integer honorId = null;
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
        levelColumn.setCellValueFactory(new MapValueFactory<>("level"));
        awardDateColumn.setCellValueFactory(new MapValueFactory<>("awardDate"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        studentList = HttpRequestUtil.requestOptionItemList("/api/student/getStudentOptionItemList", new DataRequest());
        if (studentList == null) studentList = new ArrayList<>();
        studentComboBox.getItems().addAll(studentList);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change) {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { clearPanel(); return; }
        honorId = CommonMethod.getInteger(form, "honorId");
        titleField.setText(CommonMethod.getString(form, "title"));
        levelField.setText(CommonMethod.getString(form, "level"));
        awardDateField.setText(CommonMethod.getString(form, "awardDate"));
        descriptionField.setText(CommonMethod.getString(form, "description"));
        CommonMethod.selectComboBoxItem(studentComboBox, studentList, CommonMethod.getString(form, "personId"));
    }

    private void clearPanel() {
        honorId = null;
        titleField.setText(""); levelField.setText(""); awardDateField.setText("");
        descriptionField.setText(""); studentComboBox.getSelectionModel().select(-1);
    }

    @FXML protected void onQueryButtonClick() {
        DataRequest req = new DataRequest();
        req.add("search", searchTextField.getText());
        DataResponse res = HttpRequestUtil.request("/api/honor/getHonorList", req);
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
        req.add("honorId", CommonMethod.getInteger(form, "honorId"));
        DataResponse res = HttpRequestUtil.request("/api/honor/honorDelete", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("删除成功"); onQueryButtonClick(); }
    }

    @FXML protected void onSaveButtonClick() {
        if (studentComboBox.getSelectionModel().getSelectedItem() == null || titleField.getText().isEmpty()) {
            MessageDialog.showDialog("请选择学生并填写荣誉名称"); return;
        }
        Map<String, Object> form = new HashMap<>();
        form.put("personId", studentComboBox.getSelectionModel().getSelectedItem().getValue());
        form.put("title", titleField.getText());
        form.put("level", levelField.getText());
        form.put("awardDate", awardDateField.getText());
        form.put("description", descriptionField.getText());
        DataRequest req = new DataRequest();
        req.add("honorId", honorId);
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/honor/honorSave", req);
        if (res != null && res.getCode() == 0) {
            honorId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("保存成功");
            onQueryButtonClick();
        } else MessageDialog.showDialog(res != null ? res.getMsg() : "保存失败");
    }

    @Override public void doNew() { clearPanel(); }
    @Override public void doSave() { onSaveButtonClick(); }
    @Override public void doDelete() { onDeleteButtonClick(); }
}
