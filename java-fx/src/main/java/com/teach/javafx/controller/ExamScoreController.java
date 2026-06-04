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

public class ExamScoreController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> studentNumColumn,studentNameColumn,classNameColumn,examNameColumn,subjectNameColumn,markColumn,stateColumn,examinerColumn,entryTimeColumn;
    @FXML private ComboBox<OptionItem> examComboBox;
    @FXML private TextField markField;
    private Integer selectedScoreId=null,selectedRegistrationId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();
    private List<OptionItem> examList=new ArrayList<>();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    public void initialize(){
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        classNameColumn.setCellValueFactory(new MapValueFactory<>("className"));
        examNameColumn.setCellValueFactory(new MapValueFactory<>("examName"));
        subjectNameColumn.setCellValueFactory(new MapValueFactory<>("subjectName"));
        markColumn.setCellValueFactory(new MapValueFactory<>("mark"));
        stateColumn.setCellValueFactory(new MapValueFactory<>("stateName"));
        examinerColumn.setCellValueFactory(new MapValueFactory<>("examinerName"));
        entryTimeColumn.setCellValueFactory(new MapValueFactory<>("entryTime"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        DataRequest req=new DataRequest();
        DataResponse examRes=HttpRequestUtil.request("/api/exam/getExamList",req);
        if(examRes!=null&&examRes.getCode()==0){
            ArrayList<Map> maps=(ArrayList<Map>)examRes.getData();
            for(Map m:maps){examList.add(new OptionItem(CommonMethod.getInteger(m,"examId"),CommonMethod.getInteger(m,"examId")+"",CommonMethod.getString(m,"name")));}
        }examComboBox.getItems().addAll(examList);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){return;}
        selectedScoreId=CommonMethod.getInteger(form,"scoreId");
        selectedRegistrationId=CommonMethod.getInteger(form,"registrationId");
        markField.setText(CommonMethod.getString(form,"mark"));
    }

    @FXML protected void onQueryButtonClick(){
        Integer eid=null;
        if(examComboBox.getSelectionModel().getSelectedItem()!=null)eid=Integer.parseInt(examComboBox.getSelectionModel().getSelectedItem().getValue());
        DataRequest req=new DataRequest();req.add("examId",eid);
        DataResponse res=HttpRequestUtil.request("/api/examScore/getExamScoreList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onSaveButtonClick(){
        if(selectedRegistrationId==null){MessageDialog.showDialog("请先在列表中选择一条报名记录");return;}
        if(markField.getText().isEmpty()){MessageDialog.showDialog("请输入成绩");return;}
        try{Double.parseDouble(markField.getText());}catch(Exception e){MessageDialog.showDialog("成绩必须是数字");return;}
        DataRequest req=new DataRequest();
        req.add("registrationId",selectedRegistrationId);req.add("mark",Double.parseDouble(markField.getText()));
        DataResponse res=HttpRequestUtil.request("/api/examScore/scoreSave",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("保存成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"保存失败");
    }

    @FXML protected void onConfirmButtonClick(){
        if(selectedScoreId==null){MessageDialog.showDialog("没有选择");return;}
        DataRequest req=new DataRequest();req.add("scoreId",selectedScoreId);
        DataResponse res=HttpRequestUtil.request("/api/examScore/scoreConfirm",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("成绩已确认");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"操作失败");
    }

    @Override public void doNew(){}
    @Override public void doSave(){onSaveButtonClick();}
    @Override public void doDelete(){}
}