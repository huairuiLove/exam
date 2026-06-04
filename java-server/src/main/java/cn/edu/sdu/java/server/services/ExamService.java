package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Exam;
import cn.edu.sdu.java.server.models.Subject;
import cn.edu.sdu.java.server.models.Person;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.ExamRepository;
import cn.edu.sdu.java.server.repositorys.SubjectRepository;
import cn.edu.sdu.java.server.repositorys.ExamQuestionRepository;
import cn.edu.sdu.java.server.repositorys.ExamRoomPlanRepository;
import cn.edu.sdu.java.server.repositorys.PersonRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExamService {
    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;
    private final PersonRepository personRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamRoomPlanRepository examRoomPlanRepository;
    public ExamService(ExamRepository examRepository, SubjectRepository subjectRepository, PersonRepository personRepository,
                       ExamQuestionRepository examQuestionRepository, ExamRoomPlanRepository examRoomPlanRepository) {
        this.examRepository=examRepository; this.subjectRepository=subjectRepository; this.personRepository=personRepository;
        this.examQuestionRepository=examQuestionRepository; this.examRoomPlanRepository=examRoomPlanRepository;
    }

    private String getStateName(Integer state) {
        if(state==null) return "未知";
        return switch(state){case 0->"草稿";case 1->"待审核";case 2->"已发布";case 3->"进行中";case 4->"已结束";default->"未知";};
    }

    public DataResponse getExamList(DataRequest dataRequest) {
        String search=dataRequest.getString("numName"); if(search==null)search="";
        Integer state=dataRequest.getInteger("state");
        List<Exam> list=examRepository.findExamList(search,state);
        List<Map<String,Object>> dataList=new ArrayList<>();
        for(Exam e:list){
            Map<String,Object> m=new HashMap<>();
            m.put("examId",e.getExamId()+"");
            m.put("subjectId",e.getSubject()!=null?e.getSubject().getSubjectId()+"":"");
            m.put("subjectName",e.getSubject()!=null?e.getSubject().getName():"");
            m.put("name",e.getName());
            m.put("examDate",e.getExamDate());
            m.put("startTime",e.getStartTime());
            m.put("endTime",e.getEndTime());
            m.put("totalScore",e.getTotalScore()!=null?e.getTotalScore()+"":"");
            m.put("passScore",e.getPassScore()!=null?e.getPassScore()+"":"");
            m.put("duration",e.getDuration()!=null?e.getDuration()+"":"");
            m.put("state",e.getState()!=null?e.getState()+"":"");
            m.put("stateName",getStateName(e.getState()));
            m.put("creatorName",e.getCreator()!=null?e.getCreator().getName():"");
            m.put("description",e.getDescription());
            m.put("questionCount",examQuestionRepository.countByExamExamId(e.getExamId())+"");
            m.put("planCount",examRoomPlanRepository.countByExamExamId(e.getExamId())+"");
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse examSave(DataRequest dataRequest) {
        Integer examId=dataRequest.getInteger("examId");
        Map<String,Object> form=dataRequest.getMap("form");
        if(examId==null && form!=null) examId=CommonMethod.getInteger(form,"examId");
        Exam e=null;
        if(examId!=null&&examId>0){Optional<Exam> op=examRepository.findById(examId);if(op.isPresent())e=op.get();}
        if(e==null){e=new Exam();e.setState(0);
            Integer personId=CommonMethod.getPersonId();
            if(personId!=null){Optional<Person> op=personRepository.findById(personId);if(op.isPresent())e.setCreator(op.get());}
        }
        String sid=CommonMethod.getString(form,"subjectId");
        if(sid!=null&&!sid.isEmpty()){try{subjectRepository.findById(Integer.parseInt(sid)).ifPresent(e::setSubject);}catch(Exception ex){}}
        e.setName(CommonMethod.getString(form,"name"));
        e.setExamDate(CommonMethod.getString(form,"examDate"));
        e.setStartTime(CommonMethod.getString(form,"startTime"));
        e.setEndTime(CommonMethod.getString(form,"endTime"));
        String ts=CommonMethod.getString(form,"totalScore");
        if(ts!=null&&!ts.isEmpty()){try{e.setTotalScore(Integer.parseInt(ts));}catch(Exception ex){}}
        String ps=CommonMethod.getString(form,"passScore");
        if(ps!=null&&!ps.isEmpty()){try{e.setPassScore(Integer.parseInt(ps));}catch(Exception ex){}}
        String dur=CommonMethod.getString(form,"duration");
        if(dur!=null&&!dur.isEmpty()){try{e.setDuration(Integer.parseInt(dur));}catch(Exception ex){}}
        e.setDescription(CommonMethod.getString(form,"description"));
        e = examRepository.save(e);
        return CommonMethod.getReturnData(e.getExamId());
    }

    public DataResponse examDelete(DataRequest dataRequest) {
        Integer examId=dataRequest.getInteger("examId");
        if(examId!=null){
            examQuestionRepository.deleteByExamExamId(examId);
            examRoomPlanRepository.deleteByExamExamId(examId);
            examRepository.deleteById(examId);
        }
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse examSubmitReview(DataRequest dataRequest) {
        return changeState(dataRequest,0,1,"审核提交");
    }
    public DataResponse examPublish(DataRequest dataRequest) {
        return changeState(dataRequest,1,2,"发布考试");
    }
    public DataResponse examStart(DataRequest dataRequest) {
        return changeState(dataRequest,2,3,"开始考试");
    }
    public DataResponse examEnd(DataRequest dataRequest) {
        return changeState(dataRequest,3,4,"结束考试");
    }

    private DataResponse changeState(DataRequest dataRequest, int fromState, int toState, String action) {
        Integer examId=dataRequest.getInteger("examId");
        if(examId==null) return CommonMethod.getReturnMessageError("缺少考试ID");
        Optional<Exam> op=examRepository.findById(examId);
        if(!op.isPresent()) return CommonMethod.getReturnMessageError("考试不存在");
        Exam e=op.get();
        if(e.getState()!=fromState) return CommonMethod.getReturnMessageError(action+"失败，当前状态不正确");
        e.setState(toState);
        examRepository.save(e);
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getExamOptionItemList(DataRequest dataRequest) {
        List<Exam> list=examRepository.findByState(2);
        List<OptionItem> items=new ArrayList<>();
        for(Exam e:list) items.add(new OptionItem(e.getExamId(),e.getExamId()+"",e.getName()));
        return new OptionItemList(0,items);
    }

    public DataResponse getActiveExamCount(DataRequest dataRequest) {
        long count = examRepository.countByState(2) + examRepository.countByState(3);
        return CommonMethod.getReturnData((int) count);
    }
}