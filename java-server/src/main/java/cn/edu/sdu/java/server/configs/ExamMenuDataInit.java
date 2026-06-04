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

        Optional<MenuInfo> rootMenu = menuInfoRepository.findById(200);
        if (rootMenu.isPresent()) {
            log.info("菜单已存在，跳过初始化");
            return;
        }

        // 清除旧菜单（仅首次初始化）
        List<MenuInfo> allMenus = menuInfoRepository.findAll();
        if (!allMenus.isEmpty()) {
            log.info("清除旧菜单 {} 条", allMenus.size());
            menuInfoRepository.deleteAll(allMenus);
        }

        // === 一级菜单：基本信息管理 (id=200) ===
        // userTypeIds: 查询用 LIKE %userTypeId%，所以必须包含角色ID字符串
        // 空串匹配所有(因为 ?1='' 条件), "1,2,3"匹配所有三种角色
        createMenu(200, "1,2,3", null, null, "基本信息管理");
        createMenu(201, "1,2,3", 200, "subject-panel", "科目管理");
        createMenu(202, "1,2,3", 200, "exam-room-panel", "考场管理");
        createMenu(203, "1,2", 200, "question-panel", "题库管理");
        createMenu(204, "1,2,3", 200, "student-panel", "学生管理");
        createMenu(205, "1,2,3", 200, "course-panel", "课程管理");

        // === 一级菜单：学生事务 (id=230) ===
        createMenu(230, "1,2,3", null, null, "学生事务");
        createMenu(231, "1,2,3", 230, "student-leave-panel", "请假管理");
        createMenu(232, "1,2", 230, "honor-panel", "荣誉奖励");
        createMenu(233, "1,2", 230, "practice-panel", "社会实践");
        createMenu(234, "1,2,3", 230, "consumption-panel", "消费记录");

        // === 一级菜单：考试管理 (id=210) ===
        createMenu(210, "1,2,3", null, null, "考试管理");
        createMenu(211, "1,2", 210, "exam-panel", "考试管理");
        createMenu(212, "1,2", 210, "exam-question-panel", "试卷管理");
        createMenu(213, "1,2", 210, "exam-room-plan-panel", "考场安排");

        // === 一级菜单：报名与成绩 (id=220) ===
        createMenu(220, "1,2,3", null, null, "报名与成绩");
        createMenu(221, "1,2,3", 220, "exam-registration-panel", "考试报名");
        createMenu(222, "1,2", 220, "exam-score-panel", "成绩管理");
        createMenu(223, "1,2,3", 220, "exam-statistics-panel", "考试统计");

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
