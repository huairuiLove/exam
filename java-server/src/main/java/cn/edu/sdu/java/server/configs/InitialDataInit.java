package cn.edu.sdu.java.server.configs;

import cn.edu.sdu.java.server.models.*;
import cn.edu.sdu.java.server.repositorys.*;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 首次启动时写入基础业务数据。
 * 可通过 app.init-data.enabled=false 关闭。
 */
@Component
@Order(20)
public class InitialDataInit implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialDataInit.class);
    private static final String MARKER = "init_data_seeded";
    private static final String LEGACY_MARKER = "demo_data_seeded";

    private final SystemInfoRepository systemInfoRepository;
    private final PersonRepository personRepository;
    private final UserRepository userRepository;
    private final UserTypeRepository userTypeRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final QuestionRepository questionRepository;
    private final ExamRoomRepository examRoomRepository;
    private final ExamRepository examRepository;
    private final ExamRoomPlanRepository examRoomPlanRepository;
    private final ExamRegistrationRepository examRegistrationRepository;
    private final ExamScoreRepository examScoreRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final CourseRepository courseRepository;
    private final StudentLeaveRepository studentLeaveRepository;
    private final HonorRepository honorRepository;
    private final SocialPracticeRepository socialPracticeRepository;
    private final ConsumptionRepository consumptionRepository;
    private final StatisticsDayRepository statisticsDayRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final DictionaryInfoRepository dictionaryInfoRepository;
    private final ModifyLogRepository modifyLogRepository;
    private final RequestLogRepository requestLogRepository;
    private final ExamStatisticsRepository examStatisticsRepository;
    private final SubjectMajorGradeRepository subjectMajorGradeRepository;
    private final StudentSubjectRepository studentSubjectRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.init-data.enabled:true}")
    private boolean enabled;

    private final Random random = new Random(20260531);
    private Date today;
    private Calendar todayCal;
    private String todayStr;
    private String now;
    private UserType studentType;
    private UserType teacherType;
    private Person defaultTeacher;

    public InitialDataInit(SystemInfoRepository systemInfoRepository, PersonRepository personRepository,
                        UserRepository userRepository, UserTypeRepository userTypeRepository,
                        StudentRepository studentRepository, TeacherRepository teacherRepository,
                        SubjectRepository subjectRepository, QuestionRepository questionRepository,
                        ExamRoomRepository examRoomRepository, ExamRepository examRepository,
                        ExamRoomPlanRepository examRoomPlanRepository,
                        ExamRegistrationRepository examRegistrationRepository,
                        ExamScoreRepository examScoreRepository,
                        ExamQuestionRepository examQuestionRepository,
                        CourseRepository courseRepository, StudentLeaveRepository studentLeaveRepository,
                        HonorRepository honorRepository, SocialPracticeRepository socialPracticeRepository,
                        ConsumptionRepository consumptionRepository,
                        StatisticsDayRepository statisticsDayRepository,
                        FamilyMemberRepository familyMemberRepository,
                        DictionaryInfoRepository dictionaryInfoRepository,
                        ModifyLogRepository modifyLogRepository,
                        RequestLogRepository requestLogRepository,
                        ExamStatisticsRepository examStatisticsRepository,
                        SubjectMajorGradeRepository subjectMajorGradeRepository,
                        StudentSubjectRepository studentSubjectRepository,
                        PasswordEncoder passwordEncoder) {
        this.systemInfoRepository = systemInfoRepository;
        this.personRepository = personRepository;
        this.userRepository = userRepository;
        this.userTypeRepository = userTypeRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.questionRepository = questionRepository;
        this.examRoomRepository = examRoomRepository;
        this.examRepository = examRepository;
        this.examRoomPlanRepository = examRoomPlanRepository;
        this.examRegistrationRepository = examRegistrationRepository;
        this.examScoreRepository = examScoreRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.courseRepository = courseRepository;
        this.studentLeaveRepository = studentLeaveRepository;
        this.honorRepository = honorRepository;
        this.socialPracticeRepository = socialPracticeRepository;
        this.consumptionRepository = consumptionRepository;
        this.statisticsDayRepository = statisticsDayRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.dictionaryInfoRepository = dictionaryInfoRepository;
        this.modifyLogRepository = modifyLogRepository;
        this.requestLogRepository = requestLogRepository;
        this.examStatisticsRepository = examStatisticsRepository;
        this.subjectMajorGradeRepository = subjectMajorGradeRepository;
        this.studentSubjectRepository = studentSubjectRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            log.info("基础数据初始化已关闭 (app.init-data.enabled=false)");
            return;
        }
        initClock();
        try {
            if (!isDataSeeded()) {
                seedInitialData();
                markSeeded();
                log.info("=== 基础数据初始化完成 ===");
            }
            repairData();
            syncDataTimes();
            log.info("业务数据时间已同步，基准日期: {}", todayStr);
        } catch (Exception e) {
            log.error("基础数据处理失败", e);
        }
    }

    private boolean isDataSeeded() {
        return systemInfoRepository.findByName(MARKER) != null
                || systemInfoRepository.findByName(LEGACY_MARKER) != null;
    }

    private void initClock() {
        today = new Date();
        todayCal = Calendar.getInstance();
        todayCal.setTime(today);
        now = DateTimeTool.parseDateTime(today);
        todayStr = DateTimeTool.parseDateTime(today, "yyyy-MM-dd");
    }

    private String dateOffset(int days) {
        Calendar c = (Calendar) todayCal.clone();
        c.add(Calendar.DAY_OF_MONTH, days);
        return DateTimeTool.parseDateTime(c.getTime(), "yyyy-MM-dd");
    }

    private String dateTimeOffset(int days) {
        Calendar c = (Calendar) todayCal.clone();
        c.add(Calendar.DAY_OF_MONTH, days);
        c.set(Calendar.HOUR_OF_DAY, 8 + random.nextInt(10));
        c.set(Calendar.MINUTE, random.nextInt(60));
        c.set(Calendar.SECOND, random.nextInt(60));
        return DateTimeTool.parseDateTime(c.getTime());
    }

    private int examDayOffset(int index, int total) {
        if (total <= 1) {
            return 0;
        }
        int pastCount = Math.max(1, total * 2 / 5);
        int futureCount = Math.max(1, total - pastCount - 1);
        if (index < pastCount) {
            if (pastCount == 1) {
                return -14;
            }
            return -42 + (index * 35 / (pastCount - 1));
        }
        if (index == pastCount) {
            return 0;
        }
        int futureIndex = index - pastCount - 1;
        if (futureCount == 1) {
            return 14;
        }
        return 7 + (futureIndex * 42 / (futureCount - 1));
    }

    private int examStateForDate(String examDate) {
        if (examDate == null) {
            return 0;
        }
        if (examDate.compareTo(todayStr) < 0) {
            return 2;
        }
        if (examDate.equals(todayStr)) {
            return 1;
        }
        return 0;
    }

    private String[] currentSemesters() {
        int year = todayCal.get(Calendar.YEAR);
        int month = todayCal.get(Calendar.MONTH) + 1;
        int startYear = month >= 9 ? year : year - 1;
        return new String[]{
                startYear + "-" + (startYear + 1) + "-1",
                startYear + "-" + (startYear + 1) + "-2",
                (startYear + 1) + "-" + (startYear + 2) + "-1"
        };
    }

    protected void seedInitialData() {
        seedUserTypes();
        studentType = userTypeRepository.findByName(EUserType.ROLE_STUDENT.name());
        teacherType = userTypeRepository.findByName(EUserType.ROLE_TEACHER.name());
        UserType adminType = userTypeRepository.findByName(EUserType.ROLE_ADMIN.name());
        if (studentType == null || teacherType == null) {
            log.warn("用户类型未就绪，跳过基础数据");
            return;
        }

        seedAdmin(adminType);
        defaultTeacher = resolveDefaultTeacher();
        List<Person> teachers = seedTeachers(6);
        if (defaultTeacher == null && !teachers.isEmpty()) {
            defaultTeacher = teachers.getFirst();
        }

        List<Subject> subjects = seedSubjects();
        List<ExamRoom> rooms = seedExamRooms(12);
        List<Question> questions = seedQuestions(subjects);
        seedStudents(100);
        List<Student> students = studentRepository.findAll();
        seedSubjectMajorGrades(subjects);

        List<Exam> exams = seedExams(subjects, teachers);
        List<ExamRoomPlan> plans = seedExamRoomPlans(exams, rooms, teachers);
        seedExamQuestions(exams, questions);
        List<ExamRegistration> registrations = seedRegistrations(students, exams, plans);
        seedScores(registrations, teachers);
        seedCourses(subjects, teachers);
        seedStudentAffairs(students);
        seedStatisticsDays();
        seedFamilyMembers(students);
        seedDictionaryInfo();
        seedModifyLogs(teachers, students);
        seedRequestLogs(teachers, students);
        seedExamStatistics();

        log.info("基础数据: 科目{} 题目{} 学生{} 考试{} 报名{} 成绩{}",
                subjects.size(), questions.size(), students.size(), exams.size(),
                registrations.size(), examScoreRepository.count());
    }

    /** 每次启动都执行的数据修复：补年级、补新科目的映射、确保测试账号可用 */
    private void repairData() {
        fillStudentGrades();
        repairSubjectMajorGrades();
        ensureStudentCanSelectCourses();
    }

    /** 确保 S20220001 等测试学生能正常选课 */
    private void ensureStudentCanSelectCourses() {
        // 找到 S20220001
        var sOp = personRepository.findByNum("S20220001");
        if (sOp.isEmpty()) {
            log.warn("S20220001 不存在，跳过选课数据修复");
            return;
        }
        Person person = sOp.get();
        var studentOp = studentRepository.findById(person.getPersonId());
        if (studentOp.isEmpty()) {
            // S20220001 存在 person 但没有 student 记录，补建
            log.warn("S20220001 缺少学生记录，正在补建");
            Student s = new Student();
            s.setPerson(person);
            s.setMajor("软件工程");
            s.setClassName("软件2022级1班");
            s.setGrade("2022");
            studentRepository.save(s);
        } else {
            Student s = studentOp.get();
            // 确保 major/grade 不为空
            boolean changed = false;
            if (s.getMajor() == null || s.getMajor().isEmpty()) { s.setMajor("软件工程"); changed = true; }
            if (s.getClassName() == null || s.getClassName().isEmpty()) { s.setClassName("软件2022级1班"); changed = true; }
            if (s.getGrade() == null || s.getGrade().isEmpty()) { s.setGrade("2022"); changed = true; }
            if (changed) studentRepository.save(s);
        }
        log.info("S20220001 学生数据已确保正确 (major=软件工程, grade=2022)");

        // 确保 subject_major_grade 有 软件工程/2022 的映射
        var existing = subjectMajorGradeRepository.findByMajorAndGrade("软件工程", "2022");
        List<Subject> subjects = subjectRepository.findAll();
        int smgAdded = 0;
        for (Subject subj : subjects) {
            boolean has = existing.stream().anyMatch(e -> e.getSubject().getSubjectId().equals(subj.getSubjectId()));
            if (!has) {
                SubjectMajorGrade smg = new SubjectMajorGrade();
                smg.setSubject(subj);
                smg.setMajor("软件工程");
                smg.setGrade("2022");
                subjectMajorGradeRepository.save(smg);
                smgAdded++;
            }
        }
        if (smgAdded > 0) log.info("补建了 {} 条 软件工程/2022 科目映射", smgAdded);

        // 为 S20220001 预置一些选课数据，确保选课面板有内容
        var student = studentRepository.findById(person.getPersonId()).orElse(null);
        if (student != null) {
            int preSelected = 0;
            for (Subject subj : subjects) {
                if (preSelected >= 4) break; // 预选4门
                boolean already = studentSubjectRepository
                        .findByStudentPersonIdAndSubjectSubjectId(student.getPersonId(), subj.getSubjectId())
                        .isPresent();
                if (!already) {
                    StudentSubject ss = new StudentSubject();
                    ss.setStudent(student);
                    ss.setSubject(subj);
                    studentSubjectRepository.save(ss);
                    preSelected++;
                }
            }
            if (preSelected > 0) log.info("为 S20220001 预置了 {} 门选课", preSelected);
        }
    }

    private void markSeeded() {
        SystemInfo legacy = systemInfoRepository.findByName(LEGACY_MARKER);
        if (legacy != null) {
            systemInfoRepository.delete(legacy);
        }
        SystemInfo info = new SystemInfo();
        info.setName(MARKER);
        info.setValue(todayStr);
        info.setDes("系统基础数据导入标记");
        systemInfoRepository.save(info);
    }

    /**
     * 每次启动将考试、报名、成绩、课程学期、统计日数据对齐到当前日期。
     */
    private void syncDataTimes() {
        upgradeLegacyMarker();
        migrateLegacyIdentifiers();

        List<Exam> exams = examRepository.findAll().stream()
                .sorted(Comparator.comparing(Exam::getExamId))
                .toList();
        for (int i = 0; i < exams.size(); i++) {
            Exam exam = exams.get(i);
            int dayOffset = examDayOffset(i, exams.size());
            String examDate = dateOffset(dayOffset);
            exam.setExamDate(examDate);
            exam.setState(examStateForDate(examDate));
            examRepository.save(exam);

            for (ExamRoomPlan plan : examRoomPlanRepository.findByExamExamId(exam.getExamId())) {
                plan.setExamDate(examDate);
                plan.setStartTime(exam.getStartTime());
                plan.setEndTime(exam.getEndTime());
                examRoomPlanRepository.save(plan);
            }
        }

        for (ExamRegistration r : examRegistrationRepository.findAll()) {
            if (r.getExam() == null || r.getExam().getExamDate() == null) {
                continue;
            }
            Date examDate = DateTimeTool.formatDateTime(r.getExam().getExamDate(), "yyyy-MM-dd");
            if (examDate == null) {
                continue;
            }
            Calendar c = Calendar.getInstance();
            c.setTime(examDate);
            c.add(Calendar.DAY_OF_MONTH, -(1 + random.nextInt(12)));
            r.setRegisterTime(DateTimeTool.parseDateTime(c.getTime()));
            if (r.getExam().getState() != null && r.getExam().getState() == 2) {
                if (r.getState() == null || r.getState() != 2) {
                    r.setState(1);
                }
            }
            examRegistrationRepository.save(r);
        }

        for (ExamScore score : examScoreRepository.findAll()) {
            if (score.getExam() == null || score.getExam().getExamDate() == null) {
                continue;
            }
            Date examDate = DateTimeTool.formatDateTime(score.getExam().getExamDate(), "yyyy-MM-dd");
            if (examDate == null) {
                continue;
            }
            Calendar c = Calendar.getInstance();
            c.setTime(examDate);
            c.add(Calendar.DAY_OF_MONTH, 1 + random.nextInt(4));
            score.setEntryTime(DateTimeTool.parseDateTime(c.getTime()));
            if (score.getExam().getState() != null && score.getExam().getState() == 2 && score.getState() == null) {
                score.setState(1);
            }
            examScoreRepository.save(score);
        }

        String[] semesters = currentSemesters();
        List<Course> courses = courseRepository.findAll();
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            course.setSemester(semesters[i % semesters.length]);
            courseRepository.save(course);
        }

        SystemInfo marker = systemInfoRepository.findByName(MARKER);
        if (marker != null) {
            marker.setValue(todayStr);
            systemInfoRepository.save(marker);
        }

        seedStatisticsDays();
    }

    private void upgradeLegacyMarker() {
        SystemInfo legacy = systemInfoRepository.findByName(LEGACY_MARKER);
        if (legacy == null) {
            return;
        }
        SystemInfo current = systemInfoRepository.findByName(MARKER);
        if (current != null) {
            systemInfoRepository.delete(legacy);
            return;
        }
        legacy.setName(MARKER);
        legacy.setValue(todayStr);
        legacy.setDes("系统基础数据导入标记");
        systemInfoRepository.save(legacy);
    }

    private void migrateLegacyIdentifiers() {
        int teacherSeq = 3;
        for (Person person : personRepository.findAll()) {
            String num = person.getNum();
            if (num == null || !num.startsWith("T-DEMO-")) {
                continue;
            }
            String newNum = nextTeacherNum(teacherSeq);
            teacherSeq = Integer.parseInt(newNum.substring(1)) + 1;
            updatePersonNum(person, newNum);
        }

        int roomSeq = 101;
        for (ExamRoom room : examRoomRepository.findAll()) {
            String num = room.getNum();
            if (num == null || !num.startsWith("R-DEMO-")) {
                continue;
            }
            room.setNum("JX" + String.format("%03d", roomSeq++));
            examRoomRepository.save(room);
        }
    }

    private String nextTeacherNum(int start) {
        int seq = start;
        String newNum;
        do {
            newNum = "T" + String.format("%03d", seq++);
        } while (personRepository.findByNum(newNum).isPresent());
        return newNum;
    }

    private void updatePersonNum(Person person, String newNum) {
        person.setNum(newNum);
        personRepository.save(person);
        userRepository.findByPersonPersonId(person.getPersonId()).ifPresent(user -> {
            user.setUserName(newNum);
            userRepository.save(user);
        });
    }

    private Person resolveDefaultTeacher() {
        Optional<User> teacherUser = userRepository.findByUserName("teacher");
        if (teacherUser.isPresent() && teacherUser.get().getPerson() != null) {
            return teacherUser.get().getPerson();
        }
        List<Teacher> list = teacherRepository.findAll();
        if (!list.isEmpty() && list.getFirst().getPerson() != null) {
            return list.getFirst().getPerson();
        }
        return null;
    }

    private void seedUserTypes() {
        for (EUserType eType : EUserType.values()) {
            if (userTypeRepository.findByName(eType.name()) == null) {
                UserType ut = new UserType();
                ut.setName(eType.name());
                userTypeRepository.save(ut);
            }
        }
    }

    private void seedAdmin(UserType adminType) {
        if (userRepository.findByUserName("admin").isPresent()) {
            return;
        }
        Person p = new Person();
        p.setNum("admin");
        p.setName("系统管理员");
        p.setType("0");
        p.setGender("1");
        p.setDept("软件学院");
        p.setEmail("admin@sdu.edu.cn");
        p.setPhone("13800000000");
        p = personRepository.save(p);

        User u = new User();
        u.setPerson(p);
        u.setUserName("admin");
        u.setPassword(passwordEncoder.encode("123456"));
        u.setUserType(adminType);
        u.setCreateTime(now);
        u.setLoginCount(0);
        userRepository.save(u);
        log.info("管理员用户已创建: admin / 123456");
    }

    private List<Person> seedTeachers(int count) {
        String[] names = {"赵明", "钱芳", "孙伟", "周静", "吴强", "郑丽", "王磊", "冯娜"};
        List<Person> teachers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String num = "T" + String.format("%03d", 3 + i);
            if (personRepository.findByNum(num).isPresent()) {
                continue;
            }
            Person p = new Person();
            p.setNum(num);
            p.setName(names[i % names.length] + (i / names.length + 1));
            p.setType("2");
            p.setGender(i % 2 == 0 ? "1" : "2");
            p.setDept("软件学院");
            p.setBirthday("198" + (i % 10) + "-0" + (1 + i % 9) + "-15");
            p.setEmail(num.toLowerCase() + "@sdu.edu.cn");
            p.setPhone("139" + String.format("%08d", 10000000 + i));
            personRepository.saveAndFlush(p);

            User u = new User();
            u.setPerson(p);
            u.setUserName(num);
            u.setPassword(passwordEncoder.encode("123456"));
            u.setUserType(teacherType);
            u.setCreateTime(now);
            u.setLoginCount(random.nextInt(15));
            userRepository.saveAndFlush(u);

            Teacher t = new Teacher();
            t.setPerson(p);
            t.setTitle(i % 3 == 0 ? "教授" : "副教授");
            t.setDegree(i % 2 == 0 ? "博士" : "硕士");
            teacherRepository.saveAndFlush(t);
            teachers.add(p);
        }
        return teachers;
    }

    private List<Subject> seedSubjects() {
        String[][] defs = {
                {"CS201", "Java高级编程", "4.0", "面向对象与框架开发"},
                {"CS202", "数据结构与算法", "3.5", "线性表、树、图及算法分析"},
                {"CS203", "数据库系统", "3.0", "SQL、事务与索引优化"},
                {"CS204", "操作系统", "3.5", "进程、内存与文件系统"},
                {"CS205", "计算机网络", "3.0", "TCP/IP 与应用层协议"},
                {"CS206", "软件工程", "2.5", "需求、设计与测试"},
                {"CS207", "Web开发技术", "3.0", "前后端分离与 REST"},
                {"CS208", "人工智能导论", "3.0", "机器学习基础"},
                {"CS209", "编译原理", "3.0", "词法、语法与语义分析"},
                {"CS210", "计算机组成", "3.5", "CPU 与存储体系结构"},
                {"CS211", "离散数学", "3.0", "集合、图论与逻辑"},
                {"CS212", "Python程序设计", "2.5", "数据分析与脚本开发"},
                {"CS213", "知识表示", "2.0", "本体、知识图谱与语义网络"},
                {"CS214", "数据挖掘", "3.0", "关联规则、聚类与分类算法"},
                {"CS215", "深度学习", "3.0", "CNN、RNN与Transformer架构"},
                {"CS216", "自然语言处理", "2.5", "分词、句法分析与语义理解"},
        };
        List<Subject> subjects = new ArrayList<>();
        for (String[] d : defs) {
            Optional<Subject> existing = subjectRepository.findByNum(d[0]);
            if (existing.isPresent()) {
                subjects.add(existing.get());
                continue;
            }
            Subject s = new Subject();
            s.setNum(d[0]);
            s.setName(d[1]);
            s.setCredit(Double.parseDouble(d[2]));
            s.setDescription(d[3]);
            subjects.add(subjectRepository.save(s));
        }
        return subjects;
    }

    private void seedSubjectMajorGrades(List<Subject> subjects) {
        String[][] majorGrades = {
                {"软件工程", "2021"}, {"软件工程", "2022"}, {"软件工程", "2023"},
                {"计算机科学与技术", "2021"}, {"计算机科学与技术", "2022"}, {"计算机科学与技术", "2023"},
                {"数据科学与大数据", "2021"}, {"数据科学与大数据", "2022"},
                {"人工智能", "2022"}, {"人工智能", "2023"}
        };
        int added = 0;
        for (Subject subj : subjects) {
            // 检查该科目是否已有映射，没有的话才添加
            if (!subjectMajorGradeRepository.findBySubjectSubjectId(subj.getSubjectId()).isEmpty()) continue;
            for (String[] mg : majorGrades) {
                SubjectMajorGrade smg = new SubjectMajorGrade();
                smg.setSubject(subj);
                smg.setMajor(mg[0]);
                smg.setGrade(mg[1]);
                subjectMajorGradeRepository.save(smg);
                added++;
            }
        }
        if (added > 0) log.info("新增了 {} 条科目-专业-年级映射", added);
    }

    private List<ExamRoom> seedExamRooms(int count) {
        List<ExamRoom> rooms = new ArrayList<>();
        String[] buildings = {"教学楼A", "教学楼B", "实验楼C", "综合楼D"};
        for (int i = 1; i <= count; i++) {
            String num = "JX" + String.format("%03d", 100 + i);
            ExamRoom room = new ExamRoom();
            room.setNum(num);
            room.setName(buildings[i % buildings.length] + "-" + (100 + i) + "教室");
            room.setBuilding(buildings[i % buildings.length]);
            room.setCapacity(40 + random.nextInt(40));
            room.setDescription("标准机考/笔试考场，配备监控");
            rooms.add(examRoomRepository.save(room));
        }
        return rooms;
    }

    private List<Question> seedQuestions(List<Subject> subjects) {
        List<Question> all = new ArrayList<>();
        String[] choiceAnswers = {"A", "B", "C", "D"};
        for (Subject subject : subjects) {
            for (int i = 1; i <= 25; i++) {
                Question q = new Question();
                q.setSubject(subject);
                int type = 1 + random.nextInt(3);
                q.setType(type);
                q.setDifficulty(new String[]{"easy","medium","hard","hard"}[random.nextInt(4)]);
                q.setScore(type == 3 ? 2.0 : 5.0);
                if (type == 1 || type == 2) {
                    q.setContent(subject.getName() + " 第" + i + "题：以下说法正确的是？");
                    q.setOptionA("选项A：基础概念");
                    q.setOptionB("选项B：进阶理解");
                    q.setOptionC("选项C：常见误区");
                    q.setOptionD("选项D：综合应用");
                    q.setAnswer(choiceAnswers[random.nextInt(4)]);
                } else if (type == 3) {
                    q.setContent(subject.getName() + " 判断题第" + i + "题：该表述正确。");
                    q.setOptionA("正确");
                    q.setOptionB("错误");
                    q.setAnswer(random.nextBoolean() ? "正确" : "错误");
                } else {
                    q.setContent(subject.getName() + " 简答题第" + i + "题：请简述核心原理。");
                    q.setAnswer("参考答案：结合" + subject.getName() + "知识点作答。");
                }
                all.add(questionRepository.save(q));
            }
        }
        return all;
    }

    private List<Student> seedStudents(int count) {
        String[] surnames = {"张", "李", "王", "刘", "陈", "杨", "赵", "黄", "周", "吴"};
        String[] given = {"伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "洋", "艳", "勇", "军", "杰", "娟", "涛"};
        String[] classes = {"软件2022级1班", "软件2022级2班", "计科2022级1班", "人工智能2022级1班"};
        String[] majors = {"软件工程", "软件工程", "计算机科学与技术", "人工智能"};
        List<Student> students = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            String num = "S2022" + String.format("%04d", i);
            if (personRepository.findByNum(num).isPresent()) {
                continue;
            }
            int clsIdx = i % classes.length;
            String name = surnames[i % surnames.length] + given[i % given.length]
                    + (i > 50 ? String.valueOf(i % 10) : "");

            Person p = new Person();
            p.setNum(num);
            p.setName(name);
            p.setType("1");
            p.setGender(i % 2 == 0 ? "2" : "1");
            p.setDept("软件学院");
            p.setBirthday("2004-" + String.format("%02d", 1 + i % 12) + "-" + String.format("%02d", 1 + i % 28));
            p.setEmail(num.toLowerCase() + "@sdu.edu.cn");
            p.setPhone("138" + String.format("%08d", 20000000 + i));
            p.setAddress("山东省济南市历城区" + (i % 20 + 1) + "号");
            personRepository.saveAndFlush(p);

            User u = new User();
            u.setPerson(p);
            u.setUserName(num);
            u.setPassword(passwordEncoder.encode("123456"));
            u.setUserType(studentType);
            u.setCreateTime(now);
            u.setLoginCount(random.nextInt(30));
            userRepository.saveAndFlush(u);

            Student s = new Student();
            s.setPerson(p);
            s.setMajor(majors[clsIdx]);
            s.setClassName(classes[clsIdx]);
            s.setGrade("2022");
            students.add(studentRepository.saveAndFlush(s));
        }
        return students;
    }

    /** 补填已有学生的 grade 字段（从 className 或学号中提取年级） */
    private void fillStudentGrades() {
        List<Student> all = studentRepository.findAll();
        int updated = 0;
        for (Student s : all) {
            if (s.getGrade() != null && !s.getGrade().isEmpty()) continue;
            String grade = null;
            // 从班级名提取：软件2022级1班 → 2022
            if (s.getClassName() != null) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{4})级").matcher(s.getClassName());
                if (m.find()) grade = m.group(1);
            }
            // 从学号提取：S20220001 → 2022
            if (grade == null && s.getPerson() != null && s.getPerson().getNum() != null) {
                String num = s.getPerson().getNum();
                if (num.length() >= 5) grade = num.substring(1, 5);
            }
            if (grade != null) {
                s.setGrade(grade);
                studentRepository.save(s);
                updated++;
            }
        }
        if (updated > 0) log.info("补填了 {} 名学生的年级字段", updated);
    }

    /** 每次启动都确保所有科目都有专业-年级映射 */
    private void repairSubjectMajorGrades() {
        List<Subject> subjects = subjectRepository.findAll();
        String[][] majorGrades = {
                {"软件工程", "2021"}, {"软件工程", "2022"}, {"软件工程", "2023"},
                {"计算机科学与技术", "2021"}, {"计算机科学与技术", "2022"}, {"计算机科学与技术", "2023"},
                {"数据科学与大数据", "2021"}, {"数据科学与大数据", "2022"},
                {"人工智能", "2022"}, {"人工智能", "2023"}
        };
        int added = 0;
        for (Subject subj : subjects) {
            if (!subjectMajorGradeRepository.findBySubjectSubjectId(subj.getSubjectId()).isEmpty()) continue;
            for (String[] mg : majorGrades) {
                SubjectMajorGrade smg = new SubjectMajorGrade();
                smg.setSubject(subj);
                smg.setMajor(mg[0]);
                smg.setGrade(mg[1]);
                subjectMajorGradeRepository.save(smg);
                added++;
            }
        }
        if (added > 0) log.info("补填了 {} 条科目-专业-年级映射", added);
    }

    private List<Exam> seedExams(List<Subject> subjects, List<Person> teachers) {
        Person creator = defaultTeacher != null ? defaultTeacher
                : (teachers.isEmpty() ? null : teachers.getFirst());
        List<Exam> exams = new ArrayList<>();
        String[] suffixes = {"期中考试", "期末考试", "补考", "阶段测验"};
        int total = 15;

        for (int i = 0; i < total; i++) {
            Subject subject = subjects.get(i % subjects.size());
            String examDate = dateOffset(examDayOffset(i, total));

            Exam exam = new Exam();
            exam.setSubject(subject);
            exam.setName(subject.getName() + suffixes[i % suffixes.length]);
            exam.setExamDate(examDate);
            exam.setStartTime(i % 2 == 0 ? "09:00" : "14:00");
            exam.setEndTime(i % 2 == 0 ? "11:00" : "16:00");
            exam.setDuration(i % 2 == 0 ? 120 : 150);
            exam.setTotalScore(100);
            exam.setPassScore(60);
            exam.setState(examStateForDate(examDate));
            exam.setDescription("请携带学生证，闭卷考试。");
            if (creator != null) {
                exam.setCreator(creator);
            }
            exams.add(examRepository.save(exam));
        }
        return exams;
    }

    private List<ExamRoomPlan> seedExamRoomPlans(List<Exam> exams, List<ExamRoom> rooms, List<Person> teachers) {
        List<ExamRoomPlan> plans = new ArrayList<>();
        Person invigilator = defaultTeacher != null ? defaultTeacher
                : (teachers.isEmpty() ? null : teachers.getFirst());

        for (int i = 0; i < exams.size(); i++) {
            Exam exam = exams.get(i);
            ExamRoom room = rooms.get(i % rooms.size());
            ExamRoomPlan plan = new ExamRoomPlan();
            plan.setExam(exam);
            plan.setExamRoom(room);
            plan.setCapacity(room.getCapacity());
            plan.setExamDate(exam.getExamDate());
            plan.setStartTime(exam.getStartTime());
            plan.setEndTime(exam.getEndTime());
            if (invigilator != null) {
                plan.setInvigilator(invigilator);
            }
            plans.add(examRoomPlanRepository.save(plan));

            if (i % 3 == 0 && rooms.size() > 1) {
                ExamRoom room2 = rooms.get((i + 1) % rooms.size());
                ExamRoomPlan plan2 = new ExamRoomPlan();
                plan2.setExam(exam);
                plan2.setExamRoom(room2);
                plan2.setCapacity(room2.getCapacity());
                plan2.setExamDate(exam.getExamDate());
                plan2.setStartTime(exam.getStartTime());
                plan2.setEndTime(exam.getEndTime());
                if (invigilator != null) {
                    plan2.setInvigilator(invigilator);
                }
                plans.add(examRoomPlanRepository.save(plan2));
            }
        }
        return plans;
    }

    private void seedExamQuestions(List<Exam> exams, List<Question> questions) {
        for (Exam exam : exams) {
            if (exam.getSubject() == null) {
                continue;
            }
            List<Question> subjectQuestions = questions.stream()
                    .filter(q -> q.getSubject() != null
                            && Objects.equals(q.getSubject().getSubjectId(), exam.getSubject().getSubjectId()))
                    .limit(20)
                    .toList();
            int order = 1;
            for (Question q : subjectQuestions) {
                ExamQuestion eq = new ExamQuestion();
                eq.setExam(exam);
                eq.setQuestion(q);
                eq.setScore(q.getScore());
                eq.setOrderNum(order++);
                examQuestionRepository.save(eq);
            }
        }
    }

    private List<ExamRegistration> seedRegistrations(List<Student> students, List<Exam> exams,
                                                     List<ExamRoomPlan> plans) {
        List<ExamRegistration> registrations = new ArrayList<>();
        if (students.isEmpty() || exams.isEmpty() || plans.isEmpty()) {
            return registrations;
        }

        Map<Integer, List<ExamRoomPlan>> planByExam = new HashMap<>();
        for (ExamRoomPlan plan : plans) {
            if (plan.getExam() == null) {
                continue;
            }
            planByExam.computeIfAbsent(plan.getExam().getExamId(), k -> new ArrayList<>()).add(plan);
        }

        Calendar cal = Calendar.getInstance();
        for (Exam exam : exams) {
            List<ExamRoomPlan> examPlans = planByExam.get(exam.getExamId());
            if (examPlans == null || examPlans.isEmpty()) {
                continue;
            }
            Date examDate = DateTimeTool.formatDateTime(exam.getExamDate(), "yyyy-MM-dd");
            int seat = 1;
            for (Student student : students) {
                if (random.nextInt(100) >= 72) {
                    continue;
                }
                ExamRoomPlan plan = examPlans.get(random.nextInt(examPlans.size()));
                long exists = examRegistrationRepository.countByStudentAndExam(
                        student.getPersonId(), exam.getExamId());
                if (exists > 0) {
                    continue;
                }

                ExamRegistration r = new ExamRegistration();
                r.setStudent(student);
                r.setExam(exam);
                r.setPlan(plan);
                r.setSeatNum(seat++);
                int roll = random.nextInt(100);
                if (exam.getState() != null && exam.getState() == 2) {
                    r.setState(1);
                } else if (roll < 15) {
                    r.setState(0);
                } else if (roll < 25) {
                    r.setState(2);
                } else {
                    r.setState(1);
                }
                if (examDate != null) {
                    cal.setTime(examDate);
                    cal.add(Calendar.DAY_OF_MONTH, -(1 + random.nextInt(12)));
                    r.setRegisterTime(DateTimeTool.parseDateTime(cal.getTime()));
                } else {
                    r.setRegisterTime(dateTimeOffset(-random.nextInt(10)));
                }
                registrations.add(examRegistrationRepository.save(r));
            }
        }
        return registrations;
    }

    private void seedScores(List<ExamRegistration> registrations, List<Person> teachers) {
        Person examiner = defaultTeacher != null ? defaultTeacher
                : (teachers.isEmpty() ? null : teachers.getFirst());
        Calendar cal = Calendar.getInstance();
        for (ExamRegistration r : registrations) {
            if (r.getState() == null || r.getState() != 1) {
                continue;
            }
            if (r.getExam() == null || r.getExam().getState() == null || r.getExam().getState() != 2) {
                continue;
            }
            if (examScoreRepository.findByRegistrationRegistrationId(r.getRegistrationId()).isPresent()) {
                continue;
            }
            ExamScore score = new ExamScore();
            score.setRegistration(r);
            score.setStudent(r.getStudent());
            score.setExam(r.getExam());
            double mark = 45 + random.nextInt(56) + random.nextDouble();
            score.setMark((int)Math.round(mark));
            score.setState(random.nextInt(100) < 70 ? 2 : 1);
            if (examiner != null) {
                score.setExaminer(examiner);
            }
            Date examDate = DateTimeTool.formatDateTime(r.getExam().getExamDate(), "yyyy-MM-dd");
            if (examDate != null) {
                cal.setTime(examDate);
                cal.add(Calendar.DAY_OF_MONTH, 1 + random.nextInt(4));
                score.setEntryTime(DateTimeTool.parseDateTime(cal.getTime()));
            } else {
                score.setEntryTime(now);
            }
            examScoreRepository.save(score);
        }
    }

    private void seedCourses(List<Subject> subjects, List<Person> teachers) {
        String[] semesters = currentSemesters();
        int idx = 0;
        for (Subject subject : subjects) {
            for (String semester : semesters) {
                Course c = new Course();
                c.setNum("C-" + subject.getNum() + "-" + semester.replace("-", ""));
                c.setName(subject.getName());
                if (!teachers.isEmpty()) c.setTeacher(teachers.get(idx % teachers.size()));
                c.setCredit(subject.getCredit());
                c.setHours(subject.getCredit() != null ? (int) (subject.getCredit() * 16) : 48);
                c.setSemester(semester);
                c.setDescription(subject.getDescription());
                c.setSubject(subject);
                courseRepository.save(c);
                idx++;
            }
        }
    }

    private void seedStudentAffairs(List<Student> students) {
        if (students.isEmpty()) {
            return;
        }
        String[] leaveReasons = {"因病请假", "事假回家", "参加竞赛", "实习面试", "家庭事务"};
        String[] honorTitles = {"三好学生", "优秀干部", "编程竞赛二等奖", "数学建模省赛一等奖", "志愿服务先进个人"};
        String[] honorLevels = {"校级", "院级", "省级", "国家级"};
        String[] practiceTitles = {"社区支教", "企业实习", "开源项目贡献", "暑期社会实践", "科技下乡"};
        String[] consumeItems = {"食堂消费", "图书馆打印", "超市购物", "水电缴费", "教材购买"};
        String[] consumeCategories = {"餐饮", "学习", "生活", "其他"};

        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 80; i++) {
            Student s = students.get(random.nextInt(students.size()));
            StudentLeave leave = new StudentLeave();
            leave.setStudent(s);
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(60));
            String start = DateTimeTool.parseDateTime(cal.getTime(), "yyyy-MM-dd");
            cal.add(Calendar.DAY_OF_MONTH, 1 + random.nextInt(5));
            leave.setStartDate(start);
            leave.setEndDate(DateTimeTool.parseDateTime(cal.getTime(), "yyyy-MM-dd"));
            leave.setReason(leaveReasons[random.nextInt(leaveReasons.length)]);
            leave.setState(random.nextInt(100) < 75 ? 1 : random.nextInt(2));
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(60));
            leave.setApplyTime(DateTimeTool.parseDateTime(cal.getTime()));
            studentLeaveRepository.save(leave);
        }

        for (int i = 0; i < 60; i++) {
            Student s = students.get(random.nextInt(students.size()));
            Honor h = new Honor();
            h.setStudent(s);
            h.setTitle(honorTitles[random.nextInt(honorTitles.length)]);
            h.setLevel(honorLevels[random.nextInt(honorLevels.length)]);
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(400));
            h.setAwardDate(DateTimeTool.parseDateTime(cal.getTime(), "yyyy-MM-dd"));
            h.setDescription("表现突出，获得" + h.getTitle());
            honorRepository.save(h);
        }

        for (int i = 0; i < 50; i++) {
            Student s = students.get(random.nextInt(students.size()));
            SocialPractice p = new SocialPractice();
            p.setStudent(s);
            p.setTitle(practiceTitles[random.nextInt(practiceTitles.length)]);
            p.setOrganization("山东大学实践基地" + (i % 5 + 1));
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(200));
            p.setStartDate(DateTimeTool.parseDateTime(cal.getTime(), "yyyy-MM-dd"));
            cal.add(Calendar.DAY_OF_MONTH, 7 + random.nextInt(20));
            p.setEndDate(DateTimeTool.parseDateTime(cal.getTime(), "yyyy-MM-dd"));
            p.setDescription("完成实践报告并获良好评价");
            socialPracticeRepository.save(p);
        }

        for (int i = 0; i < 200; i++) {
            Student s = students.get(random.nextInt(students.size()));
            Consumption c = new Consumption();
            c.setStudent(s);
            c.setItem(consumeItems[random.nextInt(consumeItems.length)]);
            c.setCategory(consumeCategories[random.nextInt(consumeCategories.length)]);
            c.setAmount(Math.round((5 + random.nextDouble() * 95) * 100) / 100.0);
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(90));
            c.setConsumeDate(DateTimeTool.parseDateTime(cal.getTime(), "yyyy-MM-dd"));
            c.setNote("校园一卡通消费");
            consumptionRepository.save(c);
        }
    }

    private void seedStatisticsDays() {
        Calendar cal = Calendar.getInstance();
        cal.setTime(today);
        for (int i = 29; i >= 0; i--) {
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_MONTH, -i);
            String day = DateTimeTool.parseDateTime(cal.getTime(), "yyyyMMdd");
            if (!statisticsDayRepository.findListByDay(day, day).isEmpty()) {
                continue;
            }
            StatisticsDay sd = new StatisticsDay();
            sd.setDay(day);
            sd.setLoginCount(20 + random.nextInt(80));
            sd.setRequestCount(100 + random.nextInt(400));
            sd.setCreateCount(5 + random.nextInt(30));
            sd.setModifyCount(3 + random.nextInt(20));
            statisticsDayRepository.save(sd);
        }
    }

    private void seedFamilyMembers(List<Student> students) {
        if (!familyMemberRepository.findAll().isEmpty()) return;
        String[] relations = {"父亲", "母亲", "哥哥", "姐姐", "弟弟", "妹妹"};
        String[] surnames = {"王", "李", "张", "刘", "陈", "杨", "赵", "黄", "周", "吴"};
        String[] givenNames = {"建国", "秀英", "伟", "芳", "强", "丽", "明", "娟", "军", "敏",
                "志强", "玉兰", "文", "桂英", "磊", "秀兰", "勇", "秀珍", "涛", "静"};
        int count = 0;
        for (Student s : students) {
            int memberCount = 1 + random.nextInt(3);
            for (int j = 0; j < memberCount; j++) {
                FamilyMember fm = new FamilyMember();
                fm.setStudent(s);
                fm.setRelation(relations[random.nextInt(relations.length)]);
                fm.setName(surnames[random.nextInt(surnames.length)] + givenNames[random.nextInt(givenNames.length)]);
                fm.setGender(random.nextBoolean() ? "1" : "2");
                fm.setAge(18 + random.nextInt(50));
                String[] units = {"教师", "医生", "工程师", "工人", "农民", "个体户", "公务员", "退休"};
                fm.setUnit(units[random.nextInt(units.length)]);
                familyMemberRepository.save(fm);
                count++;
            }
        }
        log.info("家庭成员数据已创建: {} 条", count);
    }

    private void seedDictionaryInfo() {
        if (!dictionaryInfoRepository.findAll().isEmpty()) return;
        Map<String, String> typeLabels = new LinkedHashMap<>();
        typeLabels.put("XBM", "性别");
        typeLabels.put("QSTYPE", "题型");
        typeLabels.put("DIFF", "难度");
        typeLabels.put("LEAVE_STATE", "请假状态");
        typeLabels.put("EXAM_STATE", "考试状态");
        typeLabels.put("REG_STATE", "报名状态");
        Map<String, Integer> typeIds = new HashMap<>();
        for (Map.Entry<String, String> e : typeLabels.entrySet()) {
            DictionaryInfo root = dictionaryInfoRepository.findByValue(e.getKey());
            if (root == null) {
                root = new DictionaryInfo();
                root.setPid(0);
                root.setValue(e.getKey());
                root.setLabel(e.getValue());
                dictionaryInfoRepository.save(root);
            }
            typeIds.put(e.getKey(), root.getId());
        }
        String[][] items = {
                {"XBM", "1", "男"}, {"XBM", "2", "女"},
                {"QSTYPE", "1", "单选"}, {"QSTYPE", "2", "多选"}, {"QSTYPE", "3", "判断"}, {"QSTYPE", "4", "简答"},
                {"DIFF", "1", "容易"}, {"DIFF", "2", "中等"}, {"DIFF", "3", "困难"},
                {"LEAVE_STATE", "0", "待审核"}, {"LEAVE_STATE", "1", "已通过"}, {"LEAVE_STATE", "2", "已拒绝"},
                {"EXAM_STATE", "0", "草稿"}, {"EXAM_STATE", "1", "待审核"}, {"EXAM_STATE", "2", "已发布"},
                {"EXAM_STATE", "3", "进行中"}, {"EXAM_STATE", "4", "已结束"},
                {"REG_STATE", "0", "待审核"}, {"REG_STATE", "1", "已通过"}, {"REG_STATE", "2", "已拒绝"}, {"REG_STATE", "3", "已取消"},
        };
        for (String[] item : items) {
            Integer pid = typeIds.get(item[0]);
            if (pid == null) continue;
            DictionaryInfo di = new DictionaryInfo();
            di.setPid(pid);
            di.setValue(item[1]);
            di.setLabel(item[2]);
            dictionaryInfoRepository.save(di);
        }
        log.info("数据字典已创建: {} 项", dictionaryInfoRepository.count());
    }

    private void seedModifyLogs(List<Person> teachers, List<Student> students) {
        if (!modifyLogRepository.findAll().isEmpty()) return;
        String[] tables = {"exam", "question", "student", "course", "exam_score", "subject", "exam_room", "honor", "consumption"};
        String[] actions = {"新增", "修改", "删除"};
        List<Person> operators = new ArrayList<>(teachers);
        operators.addAll(students.stream().map(Student::getPerson).toList());
        int count = 0;
        for (int i = 0; i < 50; i++) {
            ModifyLog ml = new ModifyLog();
            ml.setType(random.nextBoolean() ? "0" : "1");
            ml.setTableName(tables[random.nextInt(tables.length)]);
            String action = actions[random.nextInt(actions.length)];
            ml.setInfo(action + ml.getTableName() + "记录");
            Calendar cal = (Calendar) todayCal.clone();
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(30));
            cal.set(Calendar.HOUR_OF_DAY, 8 + random.nextInt(12));
            ml.setOperateTime(DateTimeTool.parseDateTime(cal.getTime()));
            Person op = operators.get(random.nextInt(operators.size()));
            ml.setOperatorId(op.getPersonId());
            modifyLogRepository.save(ml);
            count++;
        }
        log.info("修改日志已创建: {} 条", count);
    }

    private void seedRequestLogs(List<Person> teachers, List<Student> students) {
        if (!requestLogRepository.findAll().isEmpty()) return;
        String[] urls = {"/api/exam/getExamList", "/api/student/getStudentList", "/api/subject/getSubjectList",
                "/api/question/getQuestionList", "/api/course/getCourseList", "/api/examScore/getExamScoreList",
                "/api/examRegistration/getExamRegistrationList", "/api/examRoom/getExamRoomList",
                "/api/honor/getHonorList", "/api/consumption/getConsumptionList", "/api/studentLeave/getLeaveList"};
        List<String> usernames = new ArrayList<>();
        usernames.add("admin");
        for (Person t : teachers) usernames.add(t.getNum());
        for (Student s : students) usernames.add(s.getPerson().getNum());
        int count = 0;
        for (int i = 0; i < 100; i++) {
            RequestLog rl = new RequestLog();
            rl.setUrl(urls[random.nextInt(urls.length)]);
            rl.setUsername(usernames.get(random.nextInt(usernames.size())));
            Calendar cal = (Calendar) todayCal.clone();
            cal.add(Calendar.DAY_OF_MONTH, -random.nextInt(30));
            cal.set(Calendar.HOUR_OF_DAY, 8 + random.nextInt(12));
            rl.setStartTime(DateTimeTool.parseDateTime(cal.getTime()));
            rl.setRequestTime(Math.round((0.01 + random.nextDouble() * 0.5) * 1000) / 1000.0);
            requestLogRepository.save(rl);
            count++;
        }
        log.info("请求日志已创建: {} 条", count);
    }

    private void seedExamStatistics() {
        if (!examStatisticsRepository.findAll().isEmpty()) return;
        List<Exam> finished = examRepository.findAll().stream()
                .filter(e -> e.getExamDate() != null && e.getExamDate().compareTo(todayStr) < 0)
                .toList();
        if (finished.isEmpty()) return;
        for (Exam exam : finished) {
            List<ExamScore> scores = examScoreRepository.findByExamExamId(exam.getExamId());
            if (scores.isEmpty()) continue;
            ExamStatistics stat = new ExamStatistics();
            stat.setExam(exam);
            stat.setYear(exam.getExamDate() != null && exam.getExamDate().length() >= 4
                    ? exam.getExamDate().substring(0, 4) : String.valueOf(todayCal.get(Calendar.YEAR)));
            int total = scores.size();
            int passCount = 0;
            double sum = 0;
            int maxS = 0, minS = Integer.MAX_VALUE;
            boolean hasScore = false;
            for (ExamScore sc : scores) {
                if (sc.getMark() != null) {
                    int mark = sc.getMark();
                    sum += mark;
                    if (!hasScore || mark > maxS) maxS = mark;
                    if (!hasScore || mark < minS) minS = mark;
                    hasScore = true;
                    if (exam.getPassScore() != null && mark >= exam.getPassScore()) passCount++;
                }
            }
            stat.setStudentCount(total);
            stat.setPassCount(passCount);
            stat.setFailCount(total - passCount);
            stat.setAvgScore(total > 0 ? sum / total : 0);
            stat.setMaxScore((double) maxS);
            stat.setMinScore(hasScore ? (double) minS : 0);
            stat.setPassRate(total > 0 ? (double) passCount / total * 100 : 0);
            examStatisticsRepository.save(stat);
        }
        log.info("考试统计数据已创建: {} 条", examStatisticsRepository.count());
    }
}
