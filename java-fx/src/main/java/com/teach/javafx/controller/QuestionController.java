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

public class QuestionController extends ToolController {
    @FXML private TableView<Map> dataTableView;
    @FXML private TableColumn<Map,String> questionIdColumn,subjectNameColumn,typeNameColumn,contentColumn,answerColumn,scoreColumn,difficultyColumn;
    @FXML private ComboBox<OptionItem> subjectComboBox,typeComboBox,difficultyComboBox;
    @FXML private TextField searchTextField,contentField,optionAField,optionBField,optionCField,optionDField,answerField,scoreField;
    @FXML private ComboBox<OptionItem> formSubjectComboBox,formTypeComboBox,formDifficultyComboBox;
    private Integer questionId=null;
    private ArrayList<Map> dataList=new ArrayList<>();
    private ObservableList<Map> observableList=FXCollections.observableArrayList();
    private List<OptionItem> subjectList=new ArrayList<>(),typeList=new ArrayList<>(),diffList=new ArrayList<>();
    private List<OptionItem> formSubjectList=new ArrayList<>(),formTypeList=new ArrayList<>(),formDiffList=new ArrayList<>();

    private void setTableViewData(){observableList.clear();for(Map m:dataList)observableList.add(m);dataTableView.setItems(observableList);}

    public void initialize(){
        questionIdColumn.setCellValueFactory(new MapValueFactory<>("questionId"));
        subjectNameColumn.setCellValueFactory(new MapValueFactory<>("subjectName"));
        typeNameColumn.setCellValueFactory(new MapValueFactory<>("typeName"));
        contentColumn.setCellValueFactory(new MapValueFactory<>("content"));
        answerColumn.setCellValueFactory(new MapValueFactory<>("answer"));
        scoreColumn.setCellValueFactory(new MapValueFactory<>("score"));
        difficultyColumn.setCellValueFactory(new MapValueFactory<>("difficultyName"));
        dataTableView.getSelectionModel().getSelectedIndices().addListener(this::onSelect);
        DataRequest req=new DataRequest();
        subjectList=HttpRequestUtil.requestOptionItemList("/api/subject/getSubjectOptionItemList",req);
        if(subjectList==null)subjectList=new ArrayList<>();
        formSubjectList.addAll(subjectList);
        formSubjectComboBox.getItems().addAll(formSubjectList);
        subjectList.add(0,new OptionItem(0,null,"全部"));
        subjectComboBox.getItems().addAll(subjectList);
        typeList.add(new OptionItem(1,"1","单选"));typeList.add(new OptionItem(2,"2","多选"));
        typeList.add(new OptionItem(3,"3","判断"));typeList.add(new OptionItem(4,"4","简答"));
        formTypeList.addAll(typeList);
        formTypeComboBox.getItems().addAll(formTypeList);
        typeList.add(0,new OptionItem(0,null,"全部"));
        typeComboBox.getItems().addAll(typeList);
        diffList.add(new OptionItem(1,"easy","容易"));diffList.add(new OptionItem(2,"medium","中等"));diffList.add(new OptionItem(3,"hard","困难"));
        formDiffList.addAll(diffList);
        formDifficultyComboBox.getItems().addAll(formDiffList);
        diffList.add(0,new OptionItem(0,null,"全部"));
        difficultyComboBox.getItems().addAll(diffList);
        onQueryButtonClick();
    }

    public void onSelect(ListChangeListener.Change change){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){clearPanel();return;}
        questionId=CommonMethod.getInteger(form,"questionId");
        CommonMethod.selectComboBoxItem(formSubjectComboBox,formSubjectList,CommonMethod.getString(form,"subjectId"));
        CommonMethod.selectComboBoxItem(formTypeComboBox,formTypeList,CommonMethod.getString(form,"type"));
        CommonMethod.selectComboBoxItem(formDifficultyComboBox,formDiffList,CommonMethod.getString(form,"difficulty"));
        contentField.setText(CommonMethod.getString(form,"content"));
        optionAField.setText(CommonMethod.getString(form,"optionA"));optionBField.setText(CommonMethod.getString(form,"optionB"));
        optionCField.setText(CommonMethod.getString(form,"optionC"));optionDField.setText(CommonMethod.getString(form,"optionD"));
        answerField.setText(CommonMethod.getString(form,"answer"));scoreField.setText(CommonMethod.getString(form,"score"));
    }

    private void clearPanel(){
        questionId=null;formSubjectComboBox.getSelectionModel().select(-1);formTypeComboBox.getSelectionModel().select(-1);
        formDifficultyComboBox.getSelectionModel().select(-1);contentField.setText("");optionAField.setText("");optionBField.setText("");
        optionCField.setText("");optionDField.setText("");answerField.setText("");scoreField.setText("");
    }

    @FXML protected void onQueryButtonClick(){
        DataRequest req=new DataRequest();
        OptionItem subj=subjectComboBox.getSelectionModel().getSelectedItem();
        if(subj!=null&&subj.getValue()!=null)req.add("subjectId",subj.getValue());
        OptionItem tp=typeComboBox.getSelectionModel().getSelectedItem();
        if(tp!=null&&tp.getValue()!=null)req.add("type",tp.getValue());
        OptionItem diff=difficultyComboBox.getSelectionModel().getSelectedItem();
        if(diff!=null&&diff.getValue()!=null)req.add("difficulty",diff.getValue());
        req.add("numName",searchTextField.getText());
        DataResponse res=HttpRequestUtil.request("/api/question/getQuestionList",req);
        if(res!=null&&res.getCode()==0){dataList=(ArrayList<Map>)res.getData();setTableViewData();}
    }

    @FXML protected void onAddButtonClick(){clearPanel();}

    @FXML protected void onDeleteButtonClick(){
        Map form=dataTableView.getSelectionModel().getSelectedItem();
        if(form==null){MessageDialog.showDialog("没有选择");return;}
        if(MessageDialog.choiceDialog("确认删除?")!=MessageDialog.CHOICE_YES)return;
        DataRequest req=new DataRequest();req.add("questionId",CommonMethod.getInteger(form,"questionId"));
        DataResponse res=HttpRequestUtil.request("/api/question/questionDelete",req);
        if(res!=null&&res.getCode()==0){MessageDialog.showDialog("删除成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"删除失败");
    }

    @FXML protected void onSaveButtonClick(){
        if(contentField.getText().isEmpty()){MessageDialog.showDialog("题干不能为空");return;}
        Map<String,Object> form=new HashMap<>();
        if(formSubjectComboBox.getSelectionModel().getSelectedItem()!=null)form.put("subjectId",formSubjectComboBox.getSelectionModel().getSelectedItem().getValue());
        if(formTypeComboBox.getSelectionModel().getSelectedItem()!=null)form.put("type",formTypeComboBox.getSelectionModel().getSelectedItem().getValue());
        if(formDifficultyComboBox.getSelectionModel().getSelectedItem()!=null)form.put("difficulty",formDifficultyComboBox.getSelectionModel().getSelectedItem().getValue());
        form.put("content",contentField.getText());form.put("optionA",optionAField.getText());form.put("optionB",optionBField.getText());
        form.put("optionC",optionCField.getText());form.put("optionD",optionDField.getText());
        form.put("answer",answerField.getText());form.put("score",scoreField.getText());
        DataRequest req=new DataRequest();req.add("questionId",questionId);req.add("form",form);
        DataResponse res=HttpRequestUtil.request("/api/question/questionSave",req);
        if(res!=null&&res.getCode()==0){questionId=CommonMethod.getIntegerFromObject(res.getData());MessageDialog.showDialog("保存成功");onQueryButtonClick();}
        else MessageDialog.showDialog(res!=null?res.getMsg():"保存失败");
    }

    @Override public void doNew(){clearPanel();}
    @Override public void doSave(){onSaveButtonClick();}
    @Override public void doDelete(){onDeleteButtonClick();}
}