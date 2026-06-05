package cn.edu.sdu.java.server.services;

import cn.edu.sdu.java.server.models.ExamStatistics;
import cn.edu.sdu.java.server.models.Exam;
import cn.edu.sdu.java.server.models.ExamScore;
import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.repositorys.ExamStatisticsRepository;
import cn.edu.sdu.java.server.repositorys.ExamRepository;
import cn.edu.sdu.java.server.repositorys.ExamScoreRepository;
import cn.edu.sdu.java.server.util.CommonMethod;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExamStatisticsService {
    private final ExamStatisticsRepository examStatisticsRepository;
    private final ExamRepository examRepository;
    private final ExamScoreRepository examScoreRepository;
    public ExamStatisticsService(ExamStatisticsRepository examStatisticsRepository, ExamRepository examRepository,
            ExamScoreRepository examScoreRepository) {
        this.examStatisticsRepository = examStatisticsRepository;
        this.examRepository = examRepository;
        this.examScoreRepository = examScoreRepository;
    }

    public DataResponse getExamStatisticsList(DataRequest dataRequest) {
        List<ExamStatistics> list = examStatisticsRepository.findAll();
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (ExamStatistics s : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("statisticsId", s.getStatisticsId() + "");
            m.put("examId", s.getExam() != null ? s.getExam().getExamId() + "" : "");
            m.put("examName", s.getExam() != null ? s.getExam().getName() : "");
            m.put("subjectName", s.getExam() != null && s.getExam().getSubject() != null ? s.getExam().getSubject().getName() : "");
            m.put("year", s.getYear());
            m.put("studentCount", s.getStudentCount() != null ? s.getStudentCount() + "" : "0");
            m.put("passCount", s.getPassCount() != null ? s.getPassCount() + "" : "0");
            m.put("failCount", s.getFailCount() != null ? s.getFailCount() + "" : "0");
            m.put("avgScore", s.getAvgScore() != null ? String.format("%.1f", s.getAvgScore()) : "0");
            m.put("maxScore", s.getMaxScore() != null ? String.format("%.1f", s.getMaxScore()) : "0");
            m.put("minScore", s.getMinScore() != null ? String.format("%.1f", s.getMinScore()) : "0");
            m.put("passRate", s.getPassRate() != null ? String.format("%.1f%%", s.getPassRate()) : "0%");
            dataList.add(m);
        }
        return CommonMethod.getReturnData(dataList);
    }

    public DataResponse doExamStatistics(DataRequest dataRequest) {
        List<Exam> exams = examRepository.findByState(4);
        for (Exam exam : exams) {
            recalculateForExam(exam);
        }
        return CommonMethod.getReturnMessageOK();
    }

    public void recalculateForExam(Integer examId) {
        examRepository.findById(examId).ifPresent(this::recalculateForExam);
    }

    private void recalculateForExam(Exam exam) {
        List<ExamScore> scores = examScoreRepository.findByExamExamId(exam.getExamId());
        ExamStatistics stat;
        Optional<ExamStatistics> existing = examStatisticsRepository.findByExamExamId(exam.getExamId());
        if (existing.isPresent()) {
            stat = existing.get();
        } else {
            stat = new ExamStatistics();
            stat.setExam(exam);
        }
        stat.setYear(exam.getExamDate() != null && exam.getExamDate().length() >= 4 ? exam.getExamDate().substring(0, 4) : "");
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
        stat.setMaxScore(hasScore ? (double) maxS : 0);
        stat.setMinScore(hasScore ? (double) minS : 0);
        stat.setPassRate(total > 0 ? (double) passCount / total * 100 : 0);
        examStatisticsRepository.save(stat);
    }
}