package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamScore;
import cn.edu.sdu.java.server.models.StatisticsDay;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.*;
import cn.edu.sdu.java.server.util.CommonMethod;
import cn.edu.sdu.java.server.util.DateTimeTool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class StatisticsService {
    private final UserRepository userRepository;
    private final StatisticsDayRepository statisticsDayRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final ExamRepository examRepository;
    private final ExamScoreRepository examScoreRepository;

    public StatisticsService(UserRepository userRepository, StatisticsDayRepository statisticsDayRepository,
                             StudentRepository studentRepository, SubjectRepository subjectRepository,
                             ExamRepository examRepository, ExamScoreRepository examScoreRepository) {
        this.userRepository = userRepository;
        this.statisticsDayRepository = statisticsDayRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.examRepository = examRepository;
        this.examScoreRepository = examScoreRepository;
    }

    public DataResponse getMainPageData(DataRequest dataRequest) {
        Date day = new Date();
        Date monthDay = DateTimeTool.prevMonth(day);
        long total = userRepository.count();
        Integer monthCount = userRepository.countLastLoginTime(DateTimeTool.parseDateTime(monthDay, "yyyy-MM-dd") + " 00:00:00");
        Integer dayCount = userRepository.countLastLoginTime(DateTimeTool.parseDateTime(day, "yyyy-MM-dd") + " 00:00:00");
        Map<String, Object> data = new HashMap<>();
        Map<String, Object> m = new HashMap<>();
        m.put("total", (int) total);
        m.put("monthCount", monthCount);
        m.put("dayCount", dayCount);
        data.put("onlineUser", m);
        List<?> nList = userRepository.getCountList();
        List<Map<String, Object>> userTypeList = new ArrayList<>();
        for (Object o : nList) {
            m = new HashMap<>();
            Object[] a = (Object[]) o;
            Integer id = (Integer) a[0];
            Long l = (Long) a[1];
            String name = switch (id) {
                case 1 -> "管理员";
                case 2 -> "学生";
                case 3 -> "教师";
                default -> "";
            };
            m.put("name", name);
            m.put("value", l.intValue());
            userTypeList.add(m);
        }
        data.put("userTypeList", userTypeList);
        List<StatisticsDay> sList = statisticsDayRepository.findListByDay(
                DateTimeTool.parseDateTime(monthDay, "yyyyMMdd"), DateTimeTool.parseDateTime(day, "yyyyMMdd"));
        List<String> dayList = new ArrayList<>();
        List<String> lList = new ArrayList<>();
        List<String> rList = new ArrayList<>();
        List<String> cList = new ArrayList<>();
        List<String> mList = new ArrayList<>();
        for (StatisticsDay s : sList) {
            dayList.add(s.getDay());
            lList.add("" + s.getLoginCount());
            rList.add("" + s.getRequestCount());
            cList.add("" + s.getCreateCount());
            mList.add("" + s.getLoginCount());
        }
        m = new HashMap<>();
        m.put("value", dayList);
        m.put("label1", lList);
        m.put("label2", rList);
        data.put("requestData", m);
        m = new HashMap<>();
        m.put("value", dayList);
        m.put("label1", cList);
        m.put("label2", mList);
        data.put("operateData", m);
        return CommonMethod.getReturnData(data);
    }

    private List<ExamScore> getValidScores() {
        List<ExamScore> all = examScoreRepository.findAll();
        List<ExamScore> valid = new ArrayList<>();
        for (ExamScore s : all) {
            if (s.getMark() != null && s.getMark() >= 0) valid.add(s);
        }
        return valid;
    }

    public DataResponse getSystemSummary(DataRequest dataRequest) {
        List<ExamScore> scores = getValidScores();
        Map<String, Object> data = new HashMap<>();
        data.put("totalStudents", (int) studentRepository.count());
        data.put("totalSubjects", (int) subjectRepository.count());
        data.put("totalExams", (int) examRepository.count());
        data.put("totalScores", scores.size());
        double avg = scores.stream().mapToDouble(s -> s.getMark().doubleValue()).average().orElse(0);
        long pass = scores.stream().filter(s -> s.getMark() >= 60).count();
        double passRate = scores.isEmpty() ? 0 : pass * 100.0 / scores.size();
        data.put("avgScore", Math.round(avg * 10) / 10.0);
        data.put("passRate", Math.round(passRate * 10) / 10.0);
        return CommonMethod.getReturnData(data);
    }

    public DataResponse getScoreDistribution(DataRequest dataRequest) {
        List<ExamScore> scores = getValidScores();
        int[] buckets = new int[5];
        for (ExamScore s : scores) {
            double m = s.getMark();
            if (m >= 90) buckets[0]++;
            else if (m >= 80) buckets[1]++;
            else if (m >= 70) buckets[2]++;
            else if (m >= 60) buckets[3]++;
            else buckets[4]++;
        }
        String[] names = {"优秀(90-100)", "良好(80-89)", "中等(70-79)", "及格(60-69)", "不及格(<60)"};
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", names[i]);
            m.put("value", buckets[i]);
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse getClassAvgScores(DataRequest dataRequest) {
        List<ExamScore> scores = getValidScores();
        Map<String, List<Double>> classMarks = new HashMap<>();
        for (ExamScore s : scores) {
            if (s.getStudent() == null) continue;
            String cls = s.getStudent().getClassName();
            if (cls == null || cls.isEmpty()) cls = "未分班";
            classMarks.computeIfAbsent(cls, k -> new ArrayList<>()).add(s.getMark().doubleValue());
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Map.Entry<String, List<Double>> e : classMarks.entrySet()) {
            double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
            Map<String, Object> m = new HashMap<>();
            m.put("className", e.getKey());
            m.put("avgScore", Math.round(avg * 10) / 10.0);
            dataList.add(m);
        }
        dataList.sort(Comparator.comparing(a -> (String) a.get("className")));
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse getScoreTrend(DataRequest dataRequest) {
        List<ExamScore> scores = getValidScores();
        Map<String, List<Double>> monthMarks = new TreeMap<>();
        for (ExamScore s : scores) {
            String time = s.getEntryTime();
            String month = (time != null && time.length() >= 7) ? time.substring(5, 7) + "月" : "未知";
            monthMarks.computeIfAbsent(month, k -> new ArrayList<>()).add(s.getMark().doubleValue());
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Map.Entry<String, List<Double>> e : monthMarks.entrySet()) {
            double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
            Map<String, Object> m = new HashMap<>();
            m.put("month", e.getKey());
            m.put("avgScore", Math.round(avg * 10) / 10.0);
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse getClassStatistics(DataRequest dataRequest) {
        List<ExamScore> scores = getValidScores();
        Map<String, List<Double>> classMarks = new HashMap<>();
        for (ExamScore s : scores) {
            if (s.getStudent() == null) continue;
            String cls = s.getStudent().getClassName();
            if (cls == null || cls.isEmpty()) cls = "未分班";
            classMarks.computeIfAbsent(cls, k -> new ArrayList<>()).add(s.getMark().doubleValue());
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Map.Entry<String, List<Double>> e : classMarks.entrySet()) {
            List<Double> marks = e.getValue();
            double avg = marks.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            long pass = marks.stream().filter(v -> v >= 60).count();
            double passRate = marks.isEmpty() ? 0 : pass * 100.0 / marks.size();
            double max = marks.stream().mapToDouble(Double::doubleValue).max().orElse(0);
            double min = marks.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            Map<String, Object> m = new HashMap<>();
            m.put("className", e.getKey());
            m.put("total", marks.size());
            m.put("avgScore", String.format("%.1f", avg));
            m.put("passRate", String.format("%.1f%%", passRate));
            m.put("maxScore", String.format("%.0f", max));
            m.put("minScore", String.format("%.0f", min));
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }
}
