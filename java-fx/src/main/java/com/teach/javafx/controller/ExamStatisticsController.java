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

public class ExamStatisticsController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> examNameColumn,subjectNameColumn,studentCountColumn,passCountColumn,failCountColumn,avgScoreColumn,maxScoreColumn,minScoreColumn,passRateColumn;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    public void initialize(){
        examNameColumn.setCellValueFactory(new MapValueFactory<>("examName"));
        subjectNameColumn.setCellValueFactory(new MapValueFactory<>("subjectName"));
        studentCountColumn.setCellValueFactory(new MapValueFactory<>("studentCount"));
        passCountColumn.setCellValueFactory(new MapValueFactory<>("passCount"));
        failCountColumn.setCellValueFactory(new MapValueFactory<>("failCount"));
        avgScoreColumn.setCellValueFactory(new MapValueFactory<>("avgScore"));
        maxScoreColumn.setCellValueFactory(new MapValueFactory<>("maxScore"));
        minScoreColumn.setCellValueFactory(new MapValueFactory<>("minScore"));
        passRateColumn.setCellValueFactory(new MapValueFactory<>("passRate"));
        onQueryButtonClick();
    }

    @FXML protected void onQueryButtonClick(){
        DataRequest req=new DataRequest();
        DataResponse res=HttpRequestUtil.request("/api/examStatistics/getExamStatisticsList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onDoStatisticsButtonClick(){
        if(MessageDialog.choiceDialog("确认重新计算统计数据?")!=MessageDialog.CHOICE_YES)return;
        DataRequest req=new DataRequest();
        DataResponse res=HttpRequestUtil.request("/api/examStatistics/doExamStatistics",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("统计完成");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"统计失败");
    }

    @Override public void doNew(){}
    @Override public void doSave(){}
    @Override public void doDelete(){}
}