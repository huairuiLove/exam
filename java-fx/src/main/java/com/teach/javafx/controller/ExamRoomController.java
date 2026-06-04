package com.teach.javafx.controller;

import com.teach.javafx.controller.base.ToolController;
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

public class ExamRoomController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> numColumn,nameColumn,buildingColumn,capacityColumn,descriptionColumn;
    @FXML private TextField numField,nameField,buildingField,capacityField,descriptionField,searchTextField;
    private Integer examRoomId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    public void initialize(){
        numColumn.setCellValueFactory(new MapValueFactory<>("num"));
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        buildingColumn.setCellValueFactory(new MapValueFactory<>("building"));
        capacityColumn.setCellValueFactory(new MapValueFactory<>("capacity"));
        descriptionColumn.setCellValueFactory(new MapValueFactory<>("description"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){clearPanel();return;}
        examRoomId=CommonMethod.getInteger(form,"examRoomId");
        numField.setText(CommonMethod.getString(form,"num"));
        nameField.setText(CommonMethod.getString(form,"name"));
        buildingField.setText(CommonMethod.getString(form,"building"));
        capacityField.setText(CommonMethod.getString(form,"capacity"));
        descriptionField.setText(CommonMethod.getString(form,"description"));
    }

    private void clearPanel(){examRoomId=null;numField.setText("");nameField.setText("");buildingField.setText("");capacityField.setText("");descriptionField.setText("");}

    @FXML protected void onQueryButtonClick(){
        DataRequest req=new DataRequest();req.add("numName",searchTextField.getText());
        DataResponse res=HttpRequestUtil.request("/api/examRoom/getExamRoomList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onAddButtonClick(){clearPanel();}

    @FXML protected void onDeleteButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        if(MessageDialog.choiceDialog("确认删除?")!=MessageDialog.CHOICE_YES)return;
        DataRequest req=new DataRequest();req.add("examRoomId",CommonMethod.getInteger(form,"examRoomId"));
        DataResponse res=HttpRequestUtil.request("/api/examRoom/examRoomDelete",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("删除成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"删除失败");
    }

    @FXML protected void onSaveButtonClick(){
        if(numField.getText().isEmpty()){MessageDialog.showDialog("考场编号不能为空");return;}
        Map<String,Object> form=new HashMap<>();
        form.put("num",numField.getText());form.put("name",nameField.getText());
        form.put("building",buildingField.getText());form.put("capacity",capacityField.getText());
        form.put("description",descriptionField.getText());
        DataRequest req=new DataRequest();req.add("examRoomId",examRoomId);req.add("form",form);
        DataResponse res=HttpRequestUtil.request("/api/examRoom/examRoomSave",req);
        if(res!=null&&res.getCode()==0){examRoomId=CommonMethod.getIntegerFromObject(res.getData());MessageDialog.showDialog("保存成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"保存失败");
    }

    @Override public void doNew(){clearPanel();}
    @Override public void doSave(){onSaveButtonClick();}
    @Override public void doDelete(){onDeleteButtonClick();}
}