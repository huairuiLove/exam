package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamRoom;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.ExamRoomRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExamRoomService {
    private final ExamRoomRepository examRoomRepository;
    public ExamRoomService(ExamRoomRepository examRoomRepository) { this.examRoomRepository = examRoomRepository; }

    public DataResponse getExamRoomList(DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        if(numName==null) numName="";
        List<ExamRoom> list = examRoomRepository.findExamRoomList(numName);
        List<Map<String,Object>> dataList = new ArrayList<>();
        for (ExamRoom c : list) {
            Map<String,Object> m = new HashMap<>();
            m.put("examRoomId", c.getRoomId()+"");
            m.put("num", c.getNum());
            m.put("name", c.getName());
            m.put("building", c.getBuilding());
            m.put("capacity", c.getCapacity()!=null ? c.getCapacity()+"" : "");
            m.put("description", c.getDescription());
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse examRoomSave(DataRequest dataRequest) {
        Integer examRoomId = dataRequest.getInteger("examRoomId");
        Map<String,Object> form = dataRequest.getMap("form");
        ExamRoom c = null;
        if(examRoomId!=null && examRoomId>0) { Optional<ExamRoom> op=examRoomRepository.findById(examRoomId); if(op.isPresent()) c=op.get(); }
        if(c==null) c=new ExamRoom();
        c.setNum(CommonMethod.getString(form,"num"));
        c.setName(CommonMethod.getString(form,"name"));
        c.setBuilding(CommonMethod.getString(form,"building"));
        String cap=CommonMethod.getString(form,"capacity");
        if(cap!=null&&!cap.isEmpty()){try{c.setCapacity(Integer.parseInt(cap));}catch(Exception e){}}
        c.setDescription(CommonMethod.getString(form,"description"));
        examRoomRepository.save(c);
        return CommonMethod.getReturnData(c.getRoomId());
    }

    public DataResponse examRoomDelete(DataRequest dataRequest) {
        Integer examRoomId=dataRequest.getInteger("examRoomId");
        if(examRoomId!=null) examRoomRepository.deleteById(examRoomId);
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getExamRoomOptionItemList(DataRequest dataRequest) {
        List<ExamRoom> list=examRoomRepository.findAllRooms();
        List<OptionItem> items=new ArrayList<>();
        for(ExamRoom c:list) items.add(new OptionItem(c.getRoomId(),c.getRoomId()+"",c.getNum()+"-"+c.getName()));
        return new OptionItemList(0,items);
    }
}