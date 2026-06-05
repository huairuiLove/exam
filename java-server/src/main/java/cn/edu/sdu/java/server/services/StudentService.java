package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.*;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.payload.response.OptionItem;
import cn.edu.sdu.java.server.payload.response.OptionItemList;
import cn.edu.sdu.java.server.repositorys.*;
import cn.edu.sdu.java.server.util.ComDataUtil;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import cn.edu.sdu.java.server.util.ValidationUtil;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.util.*;

@Service
public class StudentService {
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);
    private final PersonRepository personRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final UserTypeRepository userTypeRepository;
    private final PasswordEncoder encoder;
    private final FamilyMemberRepository familyMemberRepository;
    private final SystemService systemService;
    public StudentService(PersonRepository personRepository, StudentRepository studentRepository, UserRepository userRepository,
                          UserTypeRepository userTypeRepository, PasswordEncoder encoder, FamilyMemberRepository familyMemberRepository, SystemService systemService) {
        this.personRepository = personRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.userTypeRepository = userTypeRepository;
        this.encoder = encoder;
        this.familyMemberRepository = familyMemberRepository;
        this.systemService = systemService;
    }

    public Map<String,Object> getMapFromStudent(Student s) {
        Map<String,Object> m = new HashMap<>();
        Person p;
        if(s == null) return m;
        m.put("major",s.getMajor());
        m.put("className",s.getClassName());
        m.put("grade",s.getGrade());
        String ps = s.getPoliticsStatus();
        m.put("politicsStatus",ps);
        m.put("politicsStatusName", getPoliticsStatusName(ps));
        p = s.getPerson();
        if(p == null) return m;
        m.put("personId", s.getPersonId());
        m.put("num",p.getNum());
        m.put("name",p.getName());
        m.put("dept",p.getDept());
        m.put("card",p.getCard());
        String gender = p.getGender();
        m.put("gender",gender);
        m.put("genderName", ComDataUtil.getInstance().getDictionaryLabelByValue("XBM", gender));
        m.put("birthday", p.getBirthday());
        m.put("email",p.getEmail());
        m.put("phone",p.getPhone());
        m.put("address",p.getAddress());
        m.put("introduce",p.getIntroduce());
        return m;
    }

    public List<Map<String,Object>> getStudentMapList(String numName) {
        List<Map<String,Object>> dataList = new ArrayList<>();
        List<Student> sList = studentRepository.findStudentListByNumName(numName);
        if (sList == null || sList.isEmpty()) return dataList;
        for (Student student : sList) dataList.add(getMapFromStudent(student));
        return dataList;
    }

    public DataResponse getStudentList(DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        if (numName == null || numName.isEmpty()) {
            numName = dataRequest.getString("studentNum");
            if (numName == null || numName.isEmpty()) numName = dataRequest.getString("name");
            if (numName == null || numName.isEmpty()) numName = dataRequest.getString("phone");
            if (numName == null) numName = "";
        }
        return CommonMethod.getReturnData(getStudentMapList(numName));
    }

    public DataResponse getStudentCount(DataRequest dataRequest) {
        return CommonMethod.getReturnData((int) studentRepository.count());
    }

    public OptionItemList getClassOptionItemList(DataRequest dataRequest) {
        List<String> classes = studentRepository.findDistinctClassNames();
        List<OptionItem> items = new ArrayList<>();
        int i = 1;
        for (String c : classes) {
            items.add(new OptionItem(i++, c, c));
        }
        List<OptionItem> dictItems = ComDataUtil.getInstance().getDictionaryOptionItemList("BJM");
        if (dictItems != null) {
            for (OptionItem o : dictItems) {
                boolean exists = items.stream().anyMatch(it -> o.getTitle().equals(it.getTitle()));
                if (!exists) items.add(o);
            }
        }
        return new OptionItemList(0, items);
    }

    public DataResponse importStudentsFromExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) return CommonMethod.getReturnMessageError("文件为空");
        int count = 0;
        try (InputStream in = file.getInputStream(); XSSFWorkbook wb = new XSSFWorkbook(in)) {
            XSSFSheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String num = getCellString(row.getCell(1));
                String name = getCellString(row.getCell(2));
                if (num == null || num.isEmpty() || name == null || name.isEmpty()) continue;
                Map<String, Object> form = new HashMap<>();
                form.put("num", num);
                form.put("name", name);
                form.put("dept", getCellString(row.getCell(3)));
                form.put("major", getCellString(row.getCell(4)));
                form.put("className", getCellString(row.getCell(5)));
                form.put("card", getCellString(row.getCell(6)));
                form.put("gender", getCellString(row.getCell(7)));
                form.put("birthday", getCellString(row.getCell(8)));
                form.put("email", getCellString(row.getCell(9)));
                form.put("phone", getCellString(row.getCell(10)));
                form.put("address", getCellString(row.getCell(11)));
                DataRequest req = new DataRequest();
                Optional<Student> exist = studentRepository.findByPersonNum(num);
                exist.ifPresent(s -> req.add("personId", s.getPersonId()));
                req.add("form", form);
                studentEditSave(req);
                count++;
            }
        } catch (Exception e) {
            log.error("导入学生失败", e);
            return CommonMethod.getReturnMessageError("导入失败: " + e.getMessage());
        }
        return CommonMethod.getReturnData(count);
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> "";
        };
    }

    public DataResponse studentDelete(DataRequest dataRequest) {
        Integer personId = dataRequest.getInteger("personId");
        if (personId != null && personId > 0) {
            Optional<Student> op = studentRepository.findById(personId);
            if(op.isPresent()) {
                Student s = op.get();
                Optional<User> uOp = userRepository.findById(personId);
                uOp.ifPresent(userRepository::delete);
                Person p = s.getPerson();
                studentRepository.delete(s);
                personRepository.delete(p);
            }
        }
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse getStudentInfo(DataRequest dataRequest) {
        Integer personId = dataRequest.getInteger("personId");
        Student s = null;
        if (personId != null) {
            Optional<Student> op = studentRepository.findById(personId);
            if (op.isPresent()) s = op.get();
        }
        return CommonMethod.getReturnData(getMapFromStudent(s));
    }

    public DataResponse studentEditSave(DataRequest dataRequest) {
        Integer personId = dataRequest.getInteger("personId");
        Map<String,Object> form = dataRequest.getMap("form");
        String num = CommonMethod.getString(form, "num");
        Student s = null;
        Person p;
        User u;
        Optional<Student> op;
        boolean isNew = false;
        if (personId != null) {
            op = studentRepository.findById(personId);
            if (op.isPresent()) s = op.get();
        }
        Optional<Person> nOp = personRepository.findByNum(num);
        if (nOp.isPresent()) {
            if (s == null || !s.getPerson().getNum().equals(num)) {
                return CommonMethod.getReturnMessageError("新学号已经存在，不能添加或修改！");
            }
        }
        if (s == null) {
            ValidationUtil.validateStudentNum(num);
            p = new Person(); p.setNum(num); p.setType("1");
            personRepository.saveAndFlush(p);
            personId = p.getPersonId();
            String password = encoder.encode("123456");
            u = new User(); u.setPerson(p); u.setUserName(num); u.setPassword(password);
            u.setUserType(userTypeRepository.findByName(EUserType.ROLE_STUDENT.name()));
            u.setCreateTime(DateTimeTool.parseDateTime(new Date()));
            u.setCreatorId(CommonMethod.getPersonId());
            userRepository.saveAndFlush(u);
            s = new Student(); s.setPerson(p);
            studentRepository.saveAndFlush(s);
            isNew = true;
        } else {
            p = s.getPerson();
        }
        personId = p.getPersonId();
        if (!num.equals(p.getNum())) {
            Optional<User> uOp = userRepository.findByPersonPersonId(personId);
            if (uOp.isPresent()) { u = uOp.get(); u.setUserName(num); userRepository.saveAndFlush(u); }
            p.setNum(num);
        }
        p.setName(CommonMethod.getString(form, "name"));
        p.setDept(CommonMethod.getString(form, "dept"));
        p.setCard(CommonMethod.getString(form, "card"));
        p.setGender(CommonMethod.getString(form, "gender"));
        p.setBirthday(CommonMethod.getString(form, "birthday"));
        p.setEmail(CommonMethod.getString(form, "email"));
        p.setPhone(CommonMethod.getString(form, "phone"));
        p.setAddress(CommonMethod.getString(form, "address"));
        personRepository.save(p);
        s.setMajor(CommonMethod.getString(form, "major"));
        String cn = CommonMethod.getString(form, "className");
        s.setClassName(cn);
        s.setGrade(CommonMethod.getString(form, "grade"));
        s.setPoliticsStatus(CommonMethod.getString(form, "politicsStatus"));
        if (cn != null && !cn.isEmpty() && s.getGrade() == null) {
            String grade = deriveGradeFromClassName(cn);
            if (grade != null) s.setGrade(grade);
        }
        studentRepository.save(s);
        systemService.modifyLog(s, isNew);
        return CommonMethod.getReturnData(s.getPersonId());
    }

    public ResponseEntity<StreamingResponseBody> getStudentListExcl(DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        List<Map<String,Object>> list = getStudentMapList(numName);
        Integer[] widths = {8, 20, 10, 15, 15, 15, 25, 10, 15, 30, 20, 30};
        int i, j;
        String[] titles = {"序号", "学号", "姓名", "学院", "专业", "班级", "证件号码", "性别", "出生日期", "邮箱", "电话", "地址"};
        String outPutSheetName = "student.xlsx";
        XSSFWorkbook wb = new XSSFWorkbook();
        XSSFCellStyle style = CommonMethod.createCellStyle(wb, 11);
        XSSFSheet sheet = wb.createSheet(outPutSheetName);
        for (j = 0; j < widths.length; j++) sheet.setColumnWidth(j, widths[j] * 256);
        XSSFRow row = sheet.createRow(0);
        XSSFCell[] cell = new XSSFCell[widths.length];
        for (j = 0; j < widths.length; j++) { cell[j] = row.createCell(j); cell[j].setCellStyle(style); cell[j].setCellValue(titles[j]); }
        Map<String,Object> m;
        if (list != null && !list.isEmpty()) {
            for (i = 0; i < list.size(); i++) {
                row = sheet.createRow(i + 1);
                for (j = 0; j < widths.length; j++) { cell[j] = row.createCell(j); cell[j].setCellStyle(style); }
                m = list.get(i);
                cell[0].setCellValue((i + 1) + "");
                cell[1].setCellValue(CommonMethod.getString(m, "num"));
                cell[2].setCellValue(CommonMethod.getString(m, "name"));
                cell[3].setCellValue(CommonMethod.getString(m, "dept"));
                cell[4].setCellValue(CommonMethod.getString(m, "major"));
                cell[5].setCellValue(CommonMethod.getString(m, "className"));
                cell[6].setCellValue(CommonMethod.getString(m, "card"));
                cell[7].setCellValue(CommonMethod.getString(m, "genderName"));
                cell[8].setCellValue(CommonMethod.getString(m, "birthday"));
                cell[9].setCellValue(CommonMethod.getString(m, "email"));
                cell[10].setCellValue(CommonMethod.getString(m, "phone"));
                cell[11].setCellValue(CommonMethod.getString(m, "address"));
            }
        }
        try {
            StreamingResponseBody stream = wb::write;
            return ResponseEntity.ok().contentType(CommonMethod.exelType).body(stream);
        } catch (Exception e) { return ResponseEntity.internalServerError().build(); }
    }

    public DataResponse getStudentPageData(DataRequest dataRequest) {
        String numName = dataRequest.getString("numName");
        Integer cPage = dataRequest.getCurrentPage();
        int size = 40;
        Page<Student> page = studentRepository.findStudentPageByNumName(numName, PageRequest.of(cPage, size));
        List<Map<String,Object>> dataList = new ArrayList<>();
        if (page != null) {
            for (Student student : page.getContent()) dataList.add(getMapFromStudent(student));
        }
        Map<String,Object> data = new HashMap<>();
        data.put("dataTotal", page != null ? page.getTotalElements() : 0);
        data.put("pageSize", size);
        data.put("dataList", dataList);
        return CommonMethod.getReturnData(data);
    }

    public DataResponse getFamilyMemberList(DataRequest dataRequest) {
        Integer personId = dataRequest.getInteger("personId");
        List<FamilyMember> fList = familyMemberRepository.findByStudentPersonId(personId);
        List<Map<String,Object>> dataList = new ArrayList<>();
        if (fList != null) {
            for (FamilyMember f : fList) {
                Map<String,Object> m = new HashMap<>();
                m.put("memberId", f.getMemberId());
                m.put("personId", f.getStudent().getPersonId());
                m.put("relation", f.getRelation());
                m.put("name", f.getName());
                m.put("gender", f.getGender());
                m.put("age", f.getAge() + "");
                m.put("unit", f.getUnit());
                dataList.add(m);
            }
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse familyMemberSave(DataRequest dataRequest) {
        Map<String,Object> form = dataRequest.getMap("form");
        Integer personId = CommonMethod.getInteger(form, "personId");
        Integer memberId = CommonMethod.getInteger(form, "memberId");
        FamilyMember f = null;
        if (memberId != null) { Optional<FamilyMember> op = familyMemberRepository.findById(memberId); if (op.isPresent()) f = op.get(); }
        if (f == null) {
            f = new FamilyMember();
            assert personId != null;
            f.setStudent(studentRepository.findById(personId).get());
        }
        f.setRelation(CommonMethod.getString(form, "relation"));
        f.setName(CommonMethod.getString(form, "name"));
        f.setGender(CommonMethod.getString(form, "gender"));
        f.setAge(CommonMethod.getInteger(form, "age"));
        f.setUnit(CommonMethod.getString(form, "unit"));
        familyMemberRepository.save(f);
        return CommonMethod.getReturnMessageOK();
    }

    public DataResponse familyMemberDelete(DataRequest dataRequest) {
        Integer memberId = dataRequest.getInteger("memberId");
        Optional<FamilyMember> op = familyMemberRepository.findById(memberId);
        op.ifPresent(familyMemberRepository::delete);
        return CommonMethod.getReturnMessageOK();
    }

    public OptionItemList getStudentOptionItemList(DataRequest dataRequest) {
        List<Student> list = studentRepository.findStudentListByNumName("");
        List<OptionItem> items = new ArrayList<>();
        for (Student s : list) {
            if (s.getPerson() != null) {
                items.add(new OptionItem(s.getPersonId(), s.getPersonId() + "",
                        s.getPerson().getNum() + "-" + s.getPerson().getName()));
            }
        }
        return new OptionItemList(0, items);
    }

    private String getPoliticsStatusName(String s) {
        if (s == null) return "";
        return switch (s) { case "1" -> "群众"; case "2" -> "共青团员"; case "3" -> "中共党员"; case "4" -> "民主党派"; default -> "未知"; };
    }

    private String deriveGradeFromClassName(String className) {
        if (className == null || className.isEmpty()) return null;
        StringBuilder digits = new StringBuilder();
        for (char c : className.toCharArray()) {
            if (Character.isDigit(c)) digits.append(c);
            else if (digits.length() > 0) break;
        }
        if (digits.length() == 0) return null;
        String d = digits.toString();
        if (d.length() == 2) d = "20" + d;
        if (d.length() >= 4) return d.substring(0, 4);
        return null;
    }

    public DataResponse getStudentIntroduceData(DataRequest dataRequest) {
        Integer personId = dataRequest.getInteger("personId");
        Optional<Student> sOp;
        if (personId == null || personId <= 0) {
            sOp = studentRepository.findByPersonNum(CommonMethod.getUsername());
        } else {
            sOp = studentRepository.findById(personId);
        }
        if (sOp.isEmpty()) return CommonMethod.getReturnMessageError("学生不存在！");
        Student s = sOp.get();
        Map<String,Object> data = new HashMap<>();
        data.put("info", getMapFromStudent(s));
        return CommonMethod.getReturnData(data);
    }
}