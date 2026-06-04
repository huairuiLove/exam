package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.Subject;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.SubjectRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SubjectService {
    private final SubjectRepository subjectRepository;
    public SubjectService(SubjectRepository subjectRepository) { this.subjectRepository = subjectRepository; }

    public DataResponse getSubjectList(DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        if(numName == null) numName = "";
        List<Subject> list = subjectRepository.findSubjectListByNumName(numName);
        List<Map<String,Object>> dataList = new ArrayList<>();
        for (Subject c : list) {
            Map<String,Object> m = new HashMap<>();
            m.put("subjectId", c.getSubjectId()+"");
            m.put("num", c.getNum());
            m.put("name", c.getName());
            m.put("credit", c.getCredit()!=null ? c.getCredit()+"" : "");
            m.put("description", c.getDescription());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse subjectSave(DataRequest dataRequest) {
        Integer subjectId = dataRequest.getInteger("subjectId");
        Map<String,Object> form = dataRequest.getMap("form");
        Subject c = null;
        if(subjectId != null && subjectId > 0) {
            Optional<Subject> op = subjectRepository.findById(subjectId);
            if(op.isPresent()) c = op.get();
        }
        if(c == null) c = new Subject();
        c.setNum(CommonMethod.getString(form,"num"));
        c.setName(CommonMethod.getString(form,"name"));
        String credit = CommonMethod.getString(form,"credit");
        if(credit!=null && !credit.isEmpty()) { try{c.setCredit(Double.parseDouble(credit));}catch(Exception e){} }
        c.setDescription(CommonMethod.getString(form,"description"));
        subjectRepository.save(c);
        return CommonMethod.getReturnData(c.getSubjectId());
    }

    public DataResponse getSubjectCount(DataRequest dataRequest) {
        return CommonMethod.getReturnData((int) subjectRepository.count());
    }

    public DataResponse subjectDelete(DataRequest dataRequest) {
        Integer subjectId = dataRequest.getInteger("subjectId");
        if(subjectId!=null) subjectRepository.deleteById(subjectId);
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getSubjectOptionItemList(DataRequest dataRequest) {
        List<Subject> list = subjectRepository.findAll();
        List<OptionItem> items = new ArrayList<>();
        for (Subject c : list) items.add(new OptionItem(c.getSubjectId(), c.getSubjectId()+"", c.getNum()+"-"+c.getName()));
        return new OptionItemList(0, items);
    }
}