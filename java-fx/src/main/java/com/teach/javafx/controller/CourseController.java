package com.teach.javafx.controller;

import com.teach.javafx.AppStore;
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

public class CourseController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> numColumn, nameColumn, teacherColumn, majorGradesColumn, creditColumn, semesterColumn, subjectNameColumn;
    @FXML private TextField numField, nameField, creditField, hoursField, semesterField, descriptionField, searchTextField;
    @FXML private ComboBox<OptionItem> subjectComboBox, teacherComboBox;

    private Integer courseId = null;
    private ArrayList<Map> dataList = new ArrayList<>();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> subjectList = new ArrayList<>(), teacherList = new ArrayList<>();
    private boolean isTeacher = false;

    private void setTableViewData() {
        observableList.clear(); observableList.addAll(dataList); dataTableView.setItems(observableList);
    }

    public void initialize() {
        numColumn.setCellValueFactory(new MapValueFactory<>("num"));
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        teacherColumn.setCellValueFactory(new MapValueFactory<>("teacher"));
        majorGradesColumn.setCellValueFactory(new MapValueFactory<>("majorGrades"));
        creditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        semesterColumn.setCellValueFactory(new MapValueFactory<>("semester"));
        subjectNameColumn.setCellValueFactory(new MapValueFactory<>("subjectName"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);

        isTeacher = AppStore.getJwt() != null && "ROLE_TEACHER".equals(AppStore.getJwt().getRole());

        DataRequest req = new DataRequest();
        subjectList = HttpRequestUtil.requestOptionItemList("/api/subject/getSubjectOptionItemList", req);
        if (subjectList == null) subjectList = new ArrayList<>();
        subjectComboBox.getItems().addAll(subjectList);

        teacherList = HttpRequestUtil.requestOptionItemList("/api/base/getTeacherOptionItemList", req);
        if (teacherList == null) teacherList = new ArrayList<>();
        teacherComboBox.getItems().addAll(teacherList);

        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change) {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { clearPanel(); return; }
        courseId = CommonMethod.getInteger(form, "courseId");
        numField.setText(CommonMethod.getString(form, "num"));
        nameField.setText(CommonMethod.getString(form, "name"));
        creditField.setText(CommonMethod.getString(form, "credit"));
        hoursField.setText(CommonMethod.getString(form, "hours"));
        semesterField.setText(CommonMethod.getString(form, "semester"));
        descriptionField.setText(CommonMethod.getString(form, "description"));
        CommonMethod.selectComboBoxItem(subjectComboBox, subjectList, CommonMethod.getString(form, "subjectId"));
        CommonMethod.selectComboBoxItem(teacherComboBox, teacherList, CommonMethod.getString(form, "teacherId"));
    }

    private void clearPanel() {
        courseId = null;
        numField.setText(""); nameField.setText(""); creditField.setText(""); hoursField.setText("");
        semesterField.setText(""); descriptionField.setText("");
        subjectComboBox.getSelectionModel().select(-1);
        teacherComboBox.getSelectionModel().select(-1);
    }

    @FXML protected void onQueryButtonClick() {
        DataRequest req = new DataRequest();
        req.add("numName", searchTextField.getText());
        String api = isTeacher ? "/api/course/getMyTeachingCourses" : "/api/course/getCourseList";
        DataResponse res = HttpRequestUtil.request(api, req);
        if (res != null && res.getCode() == 0) {
            dataList = (ArrayList<Map>) res.getData();
            setTableViewData();
        }
    }

    @FXML protected void onAddButtonClick() { clearPanel(); }

    @FXML protected void onDeleteButtonClick() {
        if (isTeacher) { MessageDialog.showDialog("无权操作"); return; }
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择记录"); return; }
        if (MessageDialog.choiceDialog("确认删除?") != MessageDialog.CHOICE_YES) return;
        DataRequest req = new DataRequest();
        req.add("courseId", CommonMethod.getInteger(form, "courseId"));
        DataResponse res = HttpRequestUtil.request("/api/course/courseDelete", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("删除成功"); onQueryButtonClick(); }
    }

    @FXML protected void onSaveButtonClick() {
        if (isTeacher) { MessageDialog.showDialog("无权操作"); return; }
        if (numField.getText().isEmpty() || nameField.getText().isEmpty()) {
            MessageDialog.showDialog("编号和名称不能为空"); return;
        }
        Map<String, Object> form = new HashMap<>();
        form.put("num", numField.getText());
        form.put("name", nameField.getText());
        if (teacherComboBox.getSelectionModel().getSelectedItem() != null) {
            form.put("teacherId", teacherComboBox.getSelectionModel().getSelectedItem().getValue());
        }
        form.put("credit", creditField.getText());
        form.put("hours", hoursField.getText());
        form.put("semester", semesterField.getText());
        form.put("description", descriptionField.getText());
        if (subjectComboBox.getSelectionModel().getSelectedItem() != null) {
            form.put("subjectId", subjectComboBox.getSelectionModel().getSelectedItem().getValue());
        }
        DataRequest req = new DataRequest();
        req.add("courseId", courseId);
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/course/courseSave", req);
        if (res != null && res.getCode() == 0) {
            courseId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("保存成功"); onQueryButtonClick();
        } else MessageDialog.showDialog(res != null ? res.getMsg() : "保存失败");
    }

    @Override public void doNew() { if (!isTeacher) clearPanel(); }
    @Override public void doSave() { onSaveButtonClick(); }
    @Override public void doDelete() { onDeleteButtonClick(); }
}
