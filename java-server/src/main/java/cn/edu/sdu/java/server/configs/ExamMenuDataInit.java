package cn.edu.sdu.java.server.configs;

import cn.edu.sdu.java.server.models.MenuInfo;
import cn.edu.sdu.java.server.repositorys.MenuInfoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ExamMenuDataInit implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ExamMenuDataInit.class);
    private final MenuInfoRepository menuInfoRepository;

    public ExamMenuDataInit(MenuInfoRepository menuInfoRepository) {
        this.menuInfoRepository = menuInfoRepository;
    }

    @Override
    public void run(String... args) {
        log.info("=== 考试管理系统菜单初始化开始 ===");

        // 每次启动重新初始化菜单，保证菜单配置正确
        List<MenuInfo> allMenus = menuInfoRepository.findAll();
        if (!allMenus.isEmpty()) {
            log.info("清除旧菜单 {} 条", allMenus.size());
            menuInfoRepository.deleteAll(allMenus);
        }

        // === 管理员菜单：基本信息管理 (id=200) ===
        createMenu(200, "1", null, null, "基本信息管理");
        createMenu(201, "1", 200, "subject-panel", "科目管理");
        createMenu(202, "1", 200, "exam-room-panel", "考场管理");
        createMenu(203, "1", 200, "question-panel", "题库管理");
        createMenu(204, "1", 200, "student-panel", "学生管理");
        createMenu(205, "1", 200, "course-panel", "课程管理");

        // === 管理员菜单：考试管理 (id=210) ===
        createMenu(210, "1", null, null, "考试管理");
        createMenu(211, "1", 210, "exam-panel", "考试管理");
        createMenu(213, "1", 210, "exam-room-plan-panel", "考场安排");

        // === 管理员菜单：报名与成绩 (id=220) ===
        createMenu(220, "1", null, null, "报名与成绩");
        createMenu(221, "1", 220, "exam-registration-panel", "考试报名");
        createMenu(222, "1", 220, "exam-score-panel", "成绩管理");
        createMenu(223, "1", 220, "exam-statistics-panel", "考试统计");

        // === 管理员菜单：学工管理 (id=230) ===
        createMenu(230, "1", null, null, "学工管理");
        createMenu(231, "1", 230, "student-leave-panel", "请假管理(学生)");
        createMenu(232, "1", 230, "honor-panel", "荣誉管理");
        createMenu(233, "1", 230, "consumption-panel", "消费记录");
        createMenu(234, "1", 230, "social-practice-panel", "社会实践");
        createMenu(235, "1", 230, "teacher-leave-panel", "请假管理(教师)");

        // === 教师菜单：监考工作 (id=250) ===
        createMenu(250, "3", null, null, "监考工作");
        createMenu(251, "3", 250, "exam-room-plan-panel", "考场安排");

        // === 教师菜单：授课工作 (id=255) ===
        createMenu(255, "3", null, null, "授课工作");
        createMenu(256, "3", 255, "course-panel", "我的课程");
        createMenu(257, "3", 255, "exam-score-panel", "成绩录入");

        // === 学生菜单：学习服务 (id=240) ===
        createMenu(240, "2", null, null, "学习服务");
        createMenu(241, "2", 240, "course-selection-panel", "选课管理");
        createMenu(242, "2", 240, "exam-score-panel", "我的成绩");
        createMenu(243, "2", 240, "student-leave-panel", "请假申请");

        log.info("=== 考试管理系统菜单初始化完成 ===");
    }

    private void createMenu(int id, String userTypeIds, Integer pid, String name, String title) {
        MenuInfo m = new MenuInfo();
        m.setId(id);
        m.setUserTypeIds(userTypeIds);
        m.setPid(pid);
        m.setName(name);
        m.setTitle(title);
        menuInfoRepository.save(m);
        log.info("菜单: id={}, pid={}, name={}, title={}", id, pid, name, title);
    }
}
