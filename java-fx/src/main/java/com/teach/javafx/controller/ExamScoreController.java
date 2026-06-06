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
            for(Map m:maps){
                String subjectName=CommonMethod.getString(m,"subjectName");
                String name=CommonMethod.getString(m,"name");
                String examDate=CommonMethod.getString(m,"examDate");
                String label=(!subjectName.isEmpty()?subjectName+" - ":"")+name+(!examDate.isEmpty()?" ("+examDate+")":"");
                examList.add(new OptionItem(CommonMethod.getInteger(m,"examId"),CommonMethod.getInteger(m,"examId")+"",label));
            }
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

    private Integer getSelectedExamId(){
        if(examComboBox.getSelectionModel().getSelectedItem()!=null)
            return Integer.parseInt(examComboBox.getSelectionModel().getSelectedItem().getValue());
        return null;
    }

    @FXML protected void onQueryButtonClick(){
        Integer eid=getSelectedExamId();
        DataRequest req=new DataRequest();req.add("examId",eid);
        DataResponse res=HttpRequestUtil.request("/api/examScore/getExamScoreList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onNewButtonClick(){
        Integer eid=getSelectedExamId();
        if(eid==null){MessageDialog.showDialog("请先选择考试");return;}
        DataRequest req=new DataRequest();req.add("examId",eid);
        DataResponse res=HttpRequestUtil.request("/api/examRegistration/getUnscoredRegistrationList",req);
        if(res==null||res.getCode()!=0){MessageDialog.showDialog("获取报名列表失败");return;}
        ArrayList<Map> regList=(ArrayList<Map>)res.getData();
        if(regList==null||regList.isEmpty()){MessageDialog.showDialog("该考试所有报名已有成绩");return;}
        List<String> choices=new ArrayList<>();
        for(Map m:regList){choices.add(m.get("studentNum")+" - "+m.get("studentName")+" ("+m.get("className")+")");}
        ChoiceDialog<String> d=new ChoiceDialog<>(choices.get(0),choices);
        d.setTitle("新建成绩");d.setHeaderText("选择要录入成绩的学生");
        Optional<String> result=d.showAndWait();
        if(result.isPresent()){
            int idx=choices.indexOf(result.get());
            Map selected=regList.get(idx);
            selectedRegistrationId=CommonMethod.getInteger(selected,"registrationId");
            selectedScoreId=null;
            markField.clear();
            markField.requestFocus();
        }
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

    @Override public void doNew(){onNewButtonClick();}
    @Override public void doSave(){onSaveButtonClick();}
    @Override public void doDelete(){}
}