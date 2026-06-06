package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
import com.teach.javafx.request.*;
import com.teach.javafx.util.CommonMethod;
import com.teach.javafx.controller.base.MessageDialog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import java.util.*;

public class CourseSelectionController extends ToolController {
    @FXML private TableView<Map> availableTable, selectedTable;
    @FXML private TableColumn<Map,String> availNumColumn, availNameColumn, availCreditColumn, availStatusColumn;
    @FXML private TableColumn<Map,String> selNumColumn, selNameColumn, selCreditColumn;

    private ArrayList<Map> availableList = new ArrayList<>();
    private ArrayList<Map> selectedList = new ArrayList<>();
    private ObservableList<Map> availObs = FXCollections.observableArrayList();
    private ObservableList<Map> selObs = FXCollections.observableArrayList();

    public void initialize() {
        availNumColumn.setCellValueFactory(new MapValueFactory<>("num"));
        availNameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        availCreditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        availStatusColumn.setCellValueFactory(new MapValueFactory<>("status"));
        selNumColumn.setCellValueFactory(new MapValueFactory<>("num"));
        selNameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        selCreditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        onRefreshClick();
    }

    @FXML protected void onRefreshClick() {
        DataResponse res = HttpRequestUtil.request("/api/courseSelection/getAvailableSubjects", new DataRequest());
        if (res != null && res.getCode() == 0) {
            availableList = (ArrayList<Map>) res.getData();
            availObs.clear();
            for (Map m : availableList) {
                boolean sel = CommonMethod.getBoolean(m, "selected");
                m.put("status", sel ? "已选" : "未选");
                availObs.add(m);
            }
            availableTable.setItems(availObs);
        }
        DataResponse res2 = HttpRequestUtil.request("/api/courseSelection/getMySelectedSubjects", new DataRequest());
        if (res2 != null && res2.getCode() == 0) {
            selectedList = (ArrayList<Map>) res2.getData();
            selObs.clear(); selObs.addAll(selectedList); selectedTable.setItems(selObs);
        }
    }

    @FXML protected void onSelectClick() {
        Map form = availableTable.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择科目"); return; }
        if ("已选".equals(CommonMethod.getString(form, "status"))) { MessageDialog.showDialog("已选过该科目"); return; }
        DataRequest req = new DataRequest();
        req.add("subjectId", CommonMethod.getInteger(form, "subjectId"));
        DataResponse res = HttpRequestUtil.request("/api/courseSelection/toggleSubject", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("选课成功"); onRefreshClick(); }
        else MessageDialog.showDialog(res != null ? res.getMsg() : "选课失败");
    }

    @FXML protected void onUnselectClick() {
        Map form = availableTable.getSelectionModel().getSelectedItem();
        if (form == null) { MessageDialog.showDialog("请先选择科目"); return; }
        if (!"已选".equals(CommonMethod.getString(form, "status"))) { MessageDialog.showDialog("该科目未选"); return; }
        DataRequest req = new DataRequest();
        req.add("subjectId", CommonMethod.getInteger(form, "subjectId"));
        DataResponse res = HttpRequestUtil.request("/api/courseSelection/toggleSubject", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("退课成功"); onRefreshClick(); }
        else MessageDialog.showDialog(res != null ? res.getMsg() : "退课失败");
    }

    @Override public void doNew() {}
    @Override public void doSave() {}
    @Override public void doDelete() {}
}
