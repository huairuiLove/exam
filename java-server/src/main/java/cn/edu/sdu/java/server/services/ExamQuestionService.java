package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamQuestion;
import cn.edu.sdu.java.server.models.Exam;
import cn.edu.sdu.java.server.models.Question;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.ExamQuestionRepository;
import cn.edu.sdu.java.server.repositorys.ExamRepository;
import cn.edu.sdu.java.server.repositorys.QuestionRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExamQuestionService {
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    public ExamQuestionService(ExamQuestionRepository examQuestionRepository, ExamRepository examRepository, QuestionRepository questionRepository) {
        this.examQuestionRepository=examQuestionRepository; this.examRepository=examRepository; this.questionRepository=questionRepository;
    }

    private String getTypeName(Integer t){ if(t==null)return ""; return switch(t){case 1->"单选";case 2->"多选";case 3->"判断";case 4->"简答";default->"未知";}; }

    public DataResponse getExamQuestionList(DataRequest dataRequest) {
        Integer examId=dataRequest.getInteger("examId");
        List<ExamQuestion> list=examQuestionRepository.findByExamExamId(examId!=null?examId:0);
        List<Map<String,Object>> dataList=new ArrayList<>();
        for(ExamQuestion eq:list){
            Map<String,Object> m=new HashMap<>();
            m.put("examQuestionId",eq.getExamQuestionId()+"");
            m.put("questionId",eq.getQuestion()!=null?eq.getQuestion().getQuestionId()+"":"");
            m.put("content",eq.getQuestion()!=null?eq.getQuestion().getContent():"");
            m.put("type",eq.getQuestion()!=null&&eq.getQuestion().getType()!=null?eq.getQuestion().getType()+"":"");
            m.put("typeName",eq.getQuestion()!=null?getTypeName(eq.getQuestion().getType()):"");
            m.put("answer",eq.getQuestion()!=null?eq.getQuestion().getAnswer():"");
            m.put("score",eq.getScore()!=null?eq.getScore()+"":"");
            m.put("orderNum",eq.getOrderNum()!=null?eq.getOrderNum()+"":"");
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse examQuestionSave(DataRequest dataRequest) {
        Integer examId=dataRequest.getInteger("examId");
        Integer questionId=dataRequest.getInteger("questionId");
        Double score=dataRequest.getDouble("score");
        if(examId==null||questionId==null) return CommonMethod.getReturnMessageError("缺少参数");
        List<Integer> usedIds=examQuestionRepository.findQuestionIdsByExamId(examId);
        if(usedIds.contains(questionId)) return CommonMethod.getReturnMessageError("该题目已添加到此考试");
        ExamQuestion eq=new ExamQuestion();
        examRepository.findById(examId).ifPresent(eq::setExam);
        questionRepository.findById(questionId).ifPresent(eq::setQuestion);
        eq.setScore(score!=null?score:0.0);
        long cnt=examQuestionRepository.countByExamExamId(examId);
        eq.setOrderNum((int)cnt+1);
        examQuestionRepository.save(eq);
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse examQuestionDelete(DataRequest dataRequest) {
        Integer examQuestionId=dataRequest.getInteger("examQuestionId");
        if(examQuestionId!=null) examQuestionRepository.deleteById(examQuestionId);
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getAvailableQuestionList(DataRequest dataRequest) {
        Integer examId=dataRequest.getInteger("examId");
        List<Integer> usedIds=examQuestionRepository.findQuestionIdsByExamId(examId!=null?examId:0);
        List<Question> allList=questionRepository.findAll();
        List<OptionItem> items=new ArrayList<>();
        for(Question q:allList){
            if(!usedIds.contains(q.getQuestionId())){
                items.add(new OptionItem(q.getQuestionId(),q.getQuestionId()+"","["+getTypeName(q.getType())+"]"+q.getContent()));
            }
        }
        return new OptionItemList(0,items);
    }
}