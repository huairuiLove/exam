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

public class SubjectController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> numColumn,nameColumn,creditColumn,descriptionColumn;
    @FXML private TextField numField,nameField,creditField,descriptionField,searchTextField;
    private Integer subjectId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    public void initialize(){
        numColumn.setCellValueFactory(new MapValueFactory<>("num"));
        nameColumn.setCellValueFactory(new MapValueFactory<>("name"));
        creditColumn.setCellValueFactory(new MapValueFactory<>("credit"));
        descriptionColumn.setCellValueFactory(new MapValueFactory<>("description"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){clearPanel();return;}
        subjectId=CommonMethod.getInteger(form,"subjectId");
        numField.setText(CommonMethod.getString(form,"num"));
        nameField.setText(CommonMethod.getString(form,"name"));
        creditField.setText(CommonMethod.getString(form,"credit"));
        descriptionField.setText(CommonMethod.getString(form,"description"));
    }

    private void clearPanel(){subjectId=null;numField.setText("");nameField.setText("");creditField.setText("");descriptionField.setText("");}

    @FXML protected void onQueryButtonClick(){
        DataRequest req=new DataRequest();req.add("numName",searchTextField.getText());
        DataResponse res=HttpRequestUtil.request("/api/subject/getSubjectList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onAddButtonClick(){clearPanel();}

    @FXML protected void onDeleteButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择，不能删除");return;}
        if(MessageDialog.choiceDialog("确认要删除吗?")!=MessageDialog.CHOICE_YES)return;
        DataRequest req=new DataRequest();req.add("subjectId",CommonMethod.getInteger(form,"subjectId"));
        DataResponse res=HttpRequestUtil.request("/api/subject/subjectDelete",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("删除成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"删除失败");
    }

    @FXML protected void onSaveButtonClick(){
        if(numField.getText().isEmpty()){MessageDialog.showDialog("科目编号不能为空");return;}
        Map<String,Object> form=new HashMap<>();
        form.put("num",numField.getText());form.put("name",nameField.getText());
        form.put("credit",creditField.getText());form.put("description",descriptionField.getText());
        DataRequest req=new DataRequest();req.add("subjectId",subjectId);req.add("form",form);
        DataResponse res=HttpRequestUtil.request("/api/subject/subjectSave",req);
        if(res!=null&&res.getCode()==0){subjectId=CommonMethod.getIntegerFromObject(res.getData());MessageDialog.showDialog("保存成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"保存失败");
    }

    @Override public void doNew(){clearPanel();}
    @Override public void doSave(){onSaveButtonClick();}
    @Override public void doDelete(){onDeleteButtonClick();}
}