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

public class ExamQuestionController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> orderNumColumn,typeNameColumn,contentColumn,scoreColumn;
    @FXML private TableView<Map> availableTableView;
    @FXML private TableColumn<Map,String> avQuestionColumn;
    @FXML private ComboBox<OptionItem> examComboBox;
    @FXML private TextField scoreField;
    private Integer currentExamId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();
    private List<OptionItem> examList=new ArrayList<>();
    private ObservableList<Map> avObservableList=FXCollections.observableArrayList();

    public void initialize(){
        orderNumColumn.setCellValueFactory(new MapValueFactory<>("orderNum"));
        typeNameColumn.setCellValueFactory(new MapValueFactory<>("typeName"));
        contentColumn.setCellValueFactory(new MapValueFactory<>("content"));
        scoreColumn.setCellValueFactory(new MapValueFactory<>("score"));
        avQuestionColumn.setCellValueFactory(new MapValueFactory<>("label"));
        DataRequest req=new DataRequest();
        DataResponse examRes=HttpRequestUtil.request("/api/exam/getExamList",req);
        if(examRes!=null&&examRes.getCode()==0){
            ArrayList<Map> maps=(ArrayList<Map>)examRes.getData();
            for(Map m:maps){examList.add(new OptionItem(CommonMethod.getInteger(m,"examId"),CommonMethod.getInteger(m,"examId")+"",CommonMethod.getString(m,"name")));}
        }examComboBox.getItems().addAll(examList);
        List<OptionItem> subItems=HttpRequestUtil.requestOptionItemList("/api/subject/getSubjectOptionItemList",req);
        loadExamQuestions();
    }

    @FXML protected void onLoadExamButtonClick(){
        if(examComboBox.getSelectionModel().getSelectedItem()!=null){
            currentExamId=Integer.parseInt(examComboBox.getSelectionModel().getSelectedItem().getValue());
        }else{currentExamId=null;}
        loadExamQuestions();
    }

    private void loadExamQuestions(){
        DataRequest req=new DataRequest();req.add("examId",currentExamId!=null?currentExamId:0);
        DataResponse res=HttpRequestUtil.request("/api/examQuestion/getExamQuestionList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();}else{dataList=new ArrayList<>();}
        observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);
    }

    @FXML protected void onQueryAvButtonClick(){
        DataRequest req=new DataRequest();req.add("examId",currentExamId!=null?currentExamId:0);
        List<OptionItem> items=HttpRequestUtil.requestOptionItemList("/api/examQuestion/getAvailableQuestionList",req);
        if(items==null)items=new ArrayList<>();
        avObservableList.clear();
        for(OptionItem item:items){Map m=new HashMap<>();m.put("value",item.getValue());m.put("label",item.getTitle());avObservableList.add(m);}
        availableTableView.setItems(avObservableList);
    }

    @FXML protected void onAddQuestionButtonClick(){
        Map form=availableTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("请选择要添加的题目");return;}
        if(currentExamId==null){MessageDialog.showDialog("请先选择考试");return;}
        Double score=0.0;
        try{score=Double.parseDouble(scoreField.getText());}catch(Exception e){score=0.0;}
        DataRequest req=new DataRequest();req.add("examId",currentExamId);
        req.add("questionId",Integer.parseInt((String)form.get("value")));req.add("score",score);
        DataResponse res=HttpRequestUtil.request("/api/examQuestion/examQuestionSave",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("添加成功");loadExamQuestions();onQueryAvButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"添加失败");
    }

    @FXML protected void onDeleteQuestionButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        DataRequest req=new DataRequest();req.add("examQuestionId",CommonMethod.getInteger(form,"examQuestionId"));
        DataResponse res=HttpRequestUtil.request("/api/examQuestion/examQuestionDelete",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("删除成功");loadExamQuestions();onQueryAvButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"删除失败");
    }

    @Override public void doNew(){}
    @Override public void doSave(){}
    @Override public void doDelete(){}
}