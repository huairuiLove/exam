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

public class ExamRoomPlanController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> roomNameColumn,buildingColumn,capacityColumn,invigilatorNameColumn,examDateColumn,startTimeColumn,endTimeColumn,registeredColumn;
    @FXML private ComboBox<OptionItem> examComboBox,roomComboBox,invigilatorComboBox;
    @FXML private TextField examDateField,startTimeField,endTimeField,capacityField;
    private Integer planId=null,currentExamId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();
    private List<OptionItem> examList=new ArrayList<>(),roomList=new ArrayList<>(),invigList=new ArrayList<>();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    public void initialize(){
        roomNameColumn.setCellValueFactory(new MapValueFactory<>("roomName"));
        buildingColumn.setCellValueFactory(new MapValueFactory<>("building"));
        capacityColumn.setCellValueFactory(new MapValueFactory<>("capacity"));
        invigilatorNameColumn.setCellValueFactory(new MapValueFactory<>("invigilatorName"));
        examDateColumn.setCellValueFactory(new MapValueFactory<>("examDate"));
        startTimeColumn.setCellValueFactory(new MapValueFactory<>("startTime"));
        endTimeColumn.setCellValueFactory(new MapValueFactory<>("endTime"));
        registeredColumn.setCellValueFactory(new MapValueFactory<>("registeredCount"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        DataRequest req=new DataRequest();
        DataResponse examRes=HttpRequestUtil.request("/api/exam/getExamList",req);
        if(examRes!=null&&examRes.getCode()==0){
            ArrayList<Map> maps=(ArrayList<Map>)examRes.getData();
            for(Map m:maps){examList.add(new OptionItem(CommonMethod.getInteger(m,"examId"),CommonMethod.getInteger(m,"examId")+"",CommonMethod.getString(m,"name")));}
        }examComboBox.getItems().addAll(examList);
        List<OptionItem> roomItems=HttpRequestUtil.requestOptionItemList("/api/examRoom/getExamRoomOptionItemList",req);
        if(roomItems==null)roomItems=new ArrayList<>();roomList=roomItems;
        roomComboBox.getItems().addAll(roomList);
        List<OptionItem> invItems=HttpRequestUtil.requestOptionItemList("/api/examRoomPlan/getInvigilatorOptionItemList",req);
        if(invItems==null)invItems=new ArrayList<>();invigList=invItems;
        invigilatorComboBox.getItems().addAll(invigList);
    }

    public void onSelect(ListChangeListener.Change change){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){clearPanel();return;}
        planId=CommonMethod.getInteger(form,"planId");currentExamId=CommonMethod.getInteger(form,"examId");
        CommonMethod.selectComboBoxItem(roomComboBox,roomList,CommonMethod.getString(form,"roomId"));
        CommonMethod.selectComboBoxItem(invigilatorComboBox,invigList,CommonMethod.getString(form,"invigilatorId"));
        examDateField.setText(CommonMethod.getString(form,"examDate"));
        startTimeField.setText(CommonMethod.getString(form,"startTime"));endTimeField.setText(CommonMethod.getString(form,"endTime"));
        capacityField.setText(CommonMethod.getString(form,"capacity"));
    }

    private void clearPanel(){planId=null;roomComboBox.getSelectionModel().select(-1);invigilatorComboBox.getSelectionModel().select(-1);
        examDateField.setText("");startTimeField.setText("");endTimeField.setText("");capacityField.setText("");}

    @FXML protected void onQueryButtonClick(){
        currentExamId=getSelectedExamId();
        DataRequest req=new DataRequest();req.add("examId",currentExamId);
        DataResponse res=HttpRequestUtil.request("/api/examRoomPlan/getExamRoomPlanList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    private Integer getSelectedExamId(){
        OptionItem item=examComboBox.getSelectionModel().getSelectedItem();
        return item==null?null:Integer.parseInt(item.getValue());
    }

    @FXML protected void onAddButtonClick(){clearPanel();}
    @FXML protected void onDeleteButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        if(MessageDialog.choiceDialog("确认删除?")!=MessageDialog.CHOICE_YES)return;
        DataRequest req=new DataRequest();req.add("planId",CommonMethod.getInteger(form,"planId"));
        DataResponse res=HttpRequestUtil.request("/api/examRoomPlan/examRoomPlanDelete",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("删除成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"删除失败");
    }

    @FXML protected void onSaveButtonClick(){
        currentExamId=getSelectedExamId();
        if(currentExamId==null){MessageDialog.showDialog("请选择考试");return;}
        if(roomComboBox.getSelectionModel().getSelectedItem()==null){MessageDialog.showDialog("请选择考场");return;}
        DataRequest req=new DataRequest();
        req.add("planId",planId);req.add("examId",currentExamId);
        req.add("roomId",Integer.parseInt(roomComboBox.getSelectionModel().getSelectedItem().getValue()));
        if(invigilatorComboBox.getSelectionModel().getSelectedItem()!=null)req.add("invigilatorId",Integer.parseInt(invigilatorComboBox.getSelectionModel().getSelectedItem().getValue()));
        req.add("examDate",examDateField.getText());req.add("startTime",startTimeField.getText());req.add("endTime",endTimeField.getText());
        req.add("capacity",capacityField.getText());
        DataResponse res=HttpRequestUtil.request("/api/examRoomPlan/examRoomPlanSave",req);
        if(res!=null&&res.getCode()==0){planId=CommonMethod.getIntegerFromObject(res.getData());MessageDialog.showDialog("保存成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"保存失败");
    }

    @Override public void doNew(){clearPanel();}
    @Override public void doSave(){onSaveButtonClick();}
    @Override public void doDelete(){onDeleteButtonClick();}
}
