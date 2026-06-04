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

public class ExamRegistrationController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> studentNumColumn,studentNameColumn,classNameColumn,examNameColumn,roomNameColumn,seatNumColumn,stateColumn,registerTimeColumn;
    @FXML private ComboBox<OptionItem> examComboBox, stateComboBox, planComboBox;
    @FXML private TextField searchTextField;
    private Integer currentExamId=null, currentPlanId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();
    private List<OptionItem> examList=new ArrayList<>(), stateList=new ArrayList<>(), planList=new ArrayList<>();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    private void loadPlanList(){
        planList.clear();
        planComboBox.getItems().clear();
        if(currentExamId==null)return;
        DataRequest req=new DataRequest();req.add("examId",currentExamId);
        DataResponse res=HttpRequestUtil.request("/api/examRoomPlan/getExamRoomPlanList",req);
        if(res!=null&&res.getCode()==0){
            ArrayList<Map> maps=(ArrayList<Map>)res.getData();
            for(Map m:maps){
                String title=CommonMethod.getString(m,"roomName")+" ("+CommonMethod.getString(m,"examDate")+" "+CommonMethod.getString(m,"startTime")+")";
                planList.add(new OptionItem(CommonMethod.getInteger(m,"planId"),CommonMethod.getString(m,"planId"),title));
            }
        }
        planComboBox.getItems().addAll(planList);
        if(!planList.isEmpty())planComboBox.getSelectionModel().select(0);
    }

    public void initialize(){
        studentNumColumn.setCellValueFactory(new MapValueFactory<>("studentNum"));
        studentNameColumn.setCellValueFactory(new MapValueFactory<>("studentName"));
        classNameColumn.setCellValueFactory(new MapValueFactory<>("className"));
        examNameColumn.setCellValueFactory(new MapValueFactory<>("examName"));
        roomNameColumn.setCellValueFactory(new MapValueFactory<>("roomName"));
        seatNumColumn.setCellValueFactory(new MapValueFactory<>("seatNum"));
        stateColumn.setCellValueFactory(new MapValueFactory<>("stateName"));
        registerTimeColumn.setCellValueFactory(new MapValueFactory<>("registerTime"));
        DataRequest req=new DataRequest();
        DataResponse examRes=HttpRequestUtil.request("/api/exam/getExamList",req);
        if(examRes!=null&&examRes.getCode()==0){
            ArrayList<Map> maps=(ArrayList<Map>)examRes.getData();
            for(Map m:maps){examList.add(new OptionItem(CommonMethod.getInteger(m,"examId"),CommonMethod.getInteger(m,"examId")+"",CommonMethod.getString(m,"name")));}
        }
        examList.add(0, new OptionItem(-1, "", "全部"));
        examComboBox.getItems().addAll(examList);
        examComboBox.getSelectionModel().select(0);
        examComboBox.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            if (nv != null && !nv.getValue().isEmpty()) {
                currentExamId = Integer.parseInt(nv.getValue());
            } else {
                currentExamId = null;
            }
            loadPlanList();
        });
        stateList = new ArrayList<>();
        stateList.add(new OptionItem(-1, "", "全部"));
        stateList.add(new OptionItem(0, "0", "待审核"));
        stateList.add(new OptionItem(1, "1", "已通过"));
        stateList.add(new OptionItem(2, "2", "已拒绝"));
        stateList.add(new OptionItem(3, "3", "已取消"));
        stateComboBox.getItems().addAll(stateList);
        stateComboBox.getSelectionModel().select(0);
        onQueryButtonClick();
    }

    @FXML protected void onQueryButtonClick(){
        currentExamId = null;
        if (examComboBox.getSelectionModel().getSelectedItem() != null) {
            String examVal = examComboBox.getSelectionModel().getSelectedItem().getValue();
            if (examVal != null && !examVal.isEmpty()) {
                currentExamId = Integer.parseInt(examVal);
            }
        }
        DataRequest req = new DataRequest();
        if (currentExamId != null) req.add("examId", currentExamId);
        req.add("search", searchTextField.getText() != null ? searchTextField.getText() : "");
        if (stateComboBox.getSelectionModel().getSelectedItem() != null) {
            String stateVal = stateComboBox.getSelectionModel().getSelectedItem().getValue();
            if (stateVal != null && !stateVal.isEmpty()) {
                req.add("state", stateVal);
            }
        }
        DataResponse res=HttpRequestUtil.request("/api/examRegistration/getExamRegistrationList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onRegisterButtonClick(){
        if(currentExamId==null){
            if(examComboBox.getSelectionModel().getSelectedItem()!=null){
                String examVal=examComboBox.getSelectionModel().getSelectedItem().getValue();
                if(examVal!=null&&!examVal.isEmpty())currentExamId=Integer.parseInt(examVal);
            }
        }
        if(currentExamId==null){MessageDialog.showDialog("请先选择具体考试（不能选“全部”）");return;}
        if(planComboBox.getSelectionModel().getSelectedItem()==null){MessageDialog.showDialog("请先选择考场安排");return;}
        currentPlanId=Integer.parseInt(planComboBox.getSelectionModel().getSelectedItem().getValue());
        DataRequest req=new DataRequest();req.add("examId",currentExamId);req.add("planId",currentPlanId);
        DataResponse res=HttpRequestUtil.request("/api/examRegistration/registrationSave",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("报名成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"报名失败");
    }

    @FXML protected void onApproveButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        DataRequest req=new DataRequest();req.add("registrationId",CommonMethod.getInteger(form,"registrationId"));
        DataResponse res=HttpRequestUtil.request("/api/examRegistration/registrationApprove",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("审核通过");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"操作失败");
    }

    @FXML protected void onRejectButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        DataRequest req=new DataRequest();req.add("registrationId",CommonMethod.getInteger(form,"registrationId"));
        DataResponse res=HttpRequestUtil.request("/api/examRegistration/registrationReject",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("已拒绝");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"操作失败");
    }

    @FXML protected void onCancelButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        DataRequest req=new DataRequest();req.add("registrationId",CommonMethod.getInteger(form,"registrationId"));
        DataResponse res=HttpRequestUtil.request("/api/examRegistration/registrationCancel",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("已取消");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"操作失败");
    }

    @Override public void doNew(){}
    @Override public void doSave(){}
    @Override public void doDelete(){}
}
