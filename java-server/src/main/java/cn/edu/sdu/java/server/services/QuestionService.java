package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Question;
import cn.edu.sdu.java.server.models.Subject;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.ExamQuestionRepository;
import cn.edu.sdu.java.server.repositorys.QuestionRepository;
import cn.edu.sdu.java.server.repositorys.SubjectRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final SubjectRepository subjectRepository;
    private final ExamQuestionRepository examQuestionRepository;
    public QuestionService(QuestionRepository questionRepository, SubjectRepository subjectRepository, ExamQuestionRepository examQuestionRepository) {
        this.questionRepository = questionRepository; this.subjectRepository = subjectRepository; this.examQuestionRepository = examQuestionRepository;
    }

    public DataResponse getQuestionList(DataRequest dataRequest) {
        String search=dataRequest.getString("numName"); if(search==null)search="";
        Integer subjectId=dataRequest.getInteger("subjectId");
        Integer type=dataRequest.getInteger("type");
        Integer difficulty=dataRequest.getInteger("difficulty");
        List<Question> list=questionRepository.findQuestionList(search,subjectId,type,difficulty);
        List<Map<String,Object>> dataList=new ArrayList<>();
        for(Question q:list){
            Map<String,Object> m=new HashMap<>();
            m.put("questionId",q.getQuestionId()+"");
            m.put("subjectId",q.getSubject()!=null?q.getSubject().getSubjectId()+"":"");
            m.put("subjectName",q.getSubject()!=null?q.getSubject().getName():"");
            m.put("type",q.getType()!=null?q.getType()+"":"");
            m.put("typeName",getTypeName(q.getType()));
            m.put("content",q.getContent());
            m.put("optionA",q.getOptionA()); m.put("optionB",q.getOptionB());
            m.put("optionC",q.getOptionC()); m.put("optionD",q.getOptionD());
            m.put("answer",q.getAnswer());
            m.put("score",q.getScore()!=null?q.getScore()+"":"");
            m.put("difficulty",q.getDifficulty()!=null?q.getDifficulty()+"":"");
            m.put("difficultyName",getDifficultyName(q.getDifficulty()));
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    private String getTypeName(Integer t){ if(t==null)return ""; return switch(t){case 1->"单选";case 2->"多选";case 3->"判断";case 4->"简答";default->"未知";}; }
    private String getDifficultyName(String d){ if(d==null)return ""; return switch(d.toLowerCase()){case "easy","1"->"容易";case "medium","2"->"中等";case "hard","3"->"困难";default->"未知";}; }

    public DataResponse questionSave(DataRequest dataRequest) {
        Integer questionId=dataRequest.getInteger("questionId");
        Map<String,Object> form=dataRequest.getMap("form");
        Question q=null;
        if(questionId!=null&&questionId>0){Optional<Question> op=questionRepository.findById(questionId);if(op.isPresent())q=op.get();}
        if(q==null) q=new Question();
        String sid=CommonMethod.getString(form,"subjectId");
        if(sid!=null&&!sid.isEmpty()){try{subjectRepository.findById(Integer.parseInt(sid)).ifPresent(q::setSubject);}catch(Exception e){}}
        String t=CommonMethod.getString(form,"type");
        if(t!=null&&!t.isEmpty()){try{q.setType(Integer.parseInt(t));}catch(Exception e){}}
        q.setContent(CommonMethod.getString(form,"content"));
        q.setOptionA(CommonMethod.getString(form,"optionA"));q.setOptionB(CommonMethod.getString(form,"optionB"));
        q.setOptionC(CommonMethod.getString(form,"optionC"));q.setOptionD(CommonMethod.getString(form,"optionD"));
        q.setAnswer(CommonMethod.getString(form,"answer"));
        String sc=CommonMethod.getString(form,"score");
        if(sc!=null&&!sc.isEmpty()){try{q.setScore(Double.parseDouble(sc));}catch(Exception e){}}
        String df=CommonMethod.getString(form,"difficulty");
        if(df!=null&&!df.isEmpty()){q.setDifficulty(df);}
        questionRepository.save(q);
        return CommonMethod.getReturnData(q.getQuestionId());
    }

    @Transactional
    public DataResponse questionDelete(DataRequest dataRequest) {
        Integer questionId=dataRequest.getInteger("questionId");
        if(questionId!=null) {
            examQuestionRepository.deleteByQuestionQuestionId(questionId);
            questionRepository.deleteById(questionId);
        }
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getQuestionOptionItemList(DataRequest dataRequest) {
        List<Subject> list=subjectRepository.findAll();
        List<OptionItem> items=new ArrayList<>();
        for(Subject c:list) items.add(new OptionItem(c.getSubjectId(),c.getSubjectId()+"",c.getName()));
        return new OptionItemList(0,items);
    }
}