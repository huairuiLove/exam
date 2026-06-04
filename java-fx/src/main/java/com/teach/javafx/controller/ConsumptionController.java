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

public class ConsumptionController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map, String> studentNumColumn, studentNameColumn, itemColumn, amountColumn, consumeDateColumn, categoryColumn;
    @FXML private ComboBox<OptionItem> categoryComboBox;
    @FXML private TextField itemField, amountField, consumeDateField, noteField, searchTextField;

    private Integer consumptionId = null;
    private ArrayList<Map> dataList = new ArrayList<>();
    private ObservableList<Map> observableList = FXCollections.observableArrayList();
    private List<OptionItem> categoryList = new ArrayList<>();

    private void setTableViewData() {
        observableList.clear();
        observableList.addAll(dataList);
        dataTableView.setItems(observableList);
    }

    public void initialize() {
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        itemColumn.setCellValueFactory(new MapValueFactory<>("item"));
        amountColumn.setCellValueFactory(new MapValueFactory<>("amount"));
        consumeDateColumn.setCellValueFactory(new MapValueFactory<>("consumeDate"));
        categoryColumn.setCellValueFactory(new MapValueFactory<>("category"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        categoryList.add(new OptionItem(1, "餐饮", "餐饮"));
        categoryList.add(new OptionItem(2, "交通", "交通"));
        categoryList.add(new OptionItem(3, "购物", "购物"));
        categoryList.add(new OptionItem(4, "娱乐", "娱乐"));
        categoryList.add(new OptionItem(5, "其他", "其他"));
        categoryComboBox.getItems().addAll(categoryList);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change) {
        Map form = dataTableView.getSelectionModel().getSelectedItem();
        if (form == null) { clearPanel(); return; }
        consumptionId = CommonMethod.getInteger(form, "consumptionId");
        itemField.setText(CommonMethod.getString(form, "item"));
        amountField.setText(CommonMethod.getString(form, "amount"));
        consumeDateField.setText(CommonMethod.getString(form, "consumeDate"));
        noteField.setText(CommonMethod.getString(form, "note"));
        CommonMethod.selectComboBoxItem(categoryComboBox, categoryList, CommonMethod.getString(form, "category"));
    }

    private void clearPanel() {
        consumptionId = null;
        itemField.setText(""); amountField.setText(""); consumeDateField.setText("");
        noteField.setText(""); categoryComboBox.getSelectionModel().select(-1);
    }

    @FXML protected void onQueryButtonClick() {
        DataRequest req = new DataRequest();
        req.add("search", searchTextField.getText());
        DataResponse res = HttpRequestUtil.request("/api/consumption/getConsumptionList", req);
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
        req.add("consumptionId", CommonMethod.getInteger(form, "consumptionId"));
        DataResponse res = HttpRequestUtil.request("/api/consumption/consumptionDelete", req);
        if (res != null && res.getCode() == 0) { MessageDialog.showDialog("删除成功"); onQueryButtonClick(); }
    }

    @FXML protected void onSaveButtonClick() {
        if (itemField.getText().isEmpty()) { MessageDialog.showDialog("请填写消费项目"); return; }
        Map<String, Object> form = new HashMap<>();
        form.put("item", itemField.getText());
        form.put("amount", amountField.getText());
        form.put("consumeDate", consumeDateField.getText());
        form.put("note", noteField.getText());
        if (categoryComboBox.getSelectionModel().getSelectedItem() != null) {
            form.put("category", categoryComboBox.getSelectionModel().getSelectedItem().getValue());
        }
        DataRequest req = new DataRequest();
        req.add("consumptionId", consumptionId);
        req.add("form", form);
        DataResponse res = HttpRequestUtil.request("/api/consumption/consumptionSave", req);
        if (res != null && res.getCode() == 0) {
            consumptionId = CommonMethod.getIntegerFromObject(res.getData());
            MessageDialog.showDialog("保存成功");
            onQueryButtonClick();
        } else MessageDialog.showDialog(res != null ? res.getMsg() : "保存失败");
    }

    @Override public void doNew() { clearPanel(); }
    @Override public void doSave() { onSaveButtonClick(); }
    @Override public void doDelete() { onDeleteButtonClick(); }
}
