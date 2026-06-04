package cn.edu.sdu.java.server.util;

import cn.edu.sdu.java.server.config.BusinessException;

import java.util.regex.Pattern;

/**
 * 请求参数校验工具类
 * 
 * 提供统一的参数校验方法，所有控制器都应使用此类进行参数校验
 * 
 * @author 山东大学 软件学院 第七组
 * @version 2.0
 */
public class ValidationUtil {
    
    // ==================== 正则表达式常量 ====================
    
    /** 手机号正则：1开头，第二位3-9，后跟9位数字 */
    public static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    /** 邮箱正则 */
    public static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    
    /** 时间正则：HH:mm格式 */
    public static final Pattern TIME_PATTERN = Pattern.compile("^([01]?[0-9]|2[0-3]):[0-5][0-9]$");
    
    /** 日期正则：YYYY-MM-DD格式 */
    public static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    
    /** 学号正则：6-20位数字 */
    public static final Pattern STUDENT_NUM_PATTERN = Pattern.compile("^\\d{6,20}$");
    
    /** 身份证号正则：15位或18位 */
    public static final Pattern ID_CARD_PATTERN = Pattern.compile("^\\d{15}|\\d{18}$");
    
    /** URL正则 */
    public static final Pattern URL_PATTERN = Pattern.compile("^(https?|ftp)://[^\\s/$.?#].[^\\s]*$");
    
    /** IP地址正则 */
    public static final Pattern IP_PATTERN = Pattern.compile("^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$");
    
    // ==================== 通用校验方法 ====================
    
    /**
     * 校验对象是否为null
     * @param obj 待校验对象
     * @param fieldName 字段名称（用于错误提示）
     * @throws BusinessException 如果对象为null
     */
    public static void requireNonNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new BusinessException(fieldName + "不能为空");
        }
    }
    
    /**
     * 校验字符串是否为空
     * @param str 待校验字符串
     * @param fieldName 字段名称
     * @throws BusinessException 如果字符串为null或空
     */
    public static void requireNonEmpty(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(fieldName + "不能为空");
        }
    }
    
    /**
     * 校验字符串长度范围
     * @param str 字符串
     * @param fieldName 字段名称
     * @param minLength 最小长度
     * @param maxLength 最大长度
     * @throws BusinessException 如果长度不在范围内
     */
    public static void validateLength(String str, String fieldName, int minLength, int maxLength) {
        if (str == null) {
            throw new BusinessException(fieldName + "不能为空");
        }
        int len = str.trim().length();
        if (len < minLength) {
            throw new BusinessException(fieldName + "长度不能少于" + minLength + "个字符");
        }
        if (len > maxLength) {
            throw new BusinessException(fieldName + "长度不能超过" + maxLength + "个字符");
        }
    }
    
    /**
     * 校验字符串是否匹配正则表达式
     * @param str 字符串
     * @param pattern 正则表达式
     * @param fieldName 字段名称
     * @param errorMsg 错误提示
     * @throws BusinessException 如果不匹配
     */
    public static void validatePattern(String str, Pattern pattern, String fieldName, String errorMsg) {
        if (str == null || !pattern.matcher(str).matches()) {
            throw new BusinessException(errorMsg);
        }
    }
    
    /**
     * 校验数字范围
     * @param num 数字
     * @param fieldName 字段名称
     * @param min 最小值
     * @param max 最大值
     * @throws BusinessException 如果数字不在范围内
     */
    public static void validateRange(double num, String fieldName, double min, double max) {
        if (num < min || num > max) {
            throw new BusinessException(fieldName + "必须在" + min + "到" + max + "之间");
        }
    }
    
    /**
     * 校验整数范围
     * @param num 整数
     * @param fieldName 字段名称
     * @param min 最小值
     * @param max 最大值
     * @throws BusinessException 如果整数不在范围内
     */
    public static void validateIntegerRange(int num, String fieldName, int min, int max) {
        if (num < min || num > max) {
            throw new BusinessException(fieldName + "必须在" + min + "到" + max + "之间");
        }
    }
    
    // ==================== 特定字段校验 ====================
    
    /**
     * 校验手机号
     * @param phone 手机号
     * @throws BusinessException 如果手机号格式错误
     */
    public static void validatePhone(String phone) {
        validatePattern(phone, PHONE_PATTERN, "手机号", "手机号格式错误");
    }
    
    /**
     * 校验邮箱
     * @param email 邮箱
     * @throws BusinessException 如果邮箱格式错误
     */
    public static void validateEmail(String email) {
        if (email != null && !email.trim().isEmpty()) {
            validatePattern(email, EMAIL_PATTERN, "邮箱", "邮箱格式错误");
        }
    }
    
    /**
     * 校验学号
     * @param studentNum 学号
     * @throws BusinessException 如果学号格式错误
     */
    public static void validateStudentNum(String studentNum) {
        requireNonEmpty(studentNum, "学号");
        validatePattern(studentNum, STUDENT_NUM_PATTERN, "学号", "学号格式错误（6-20位数字）");
    }
    
    /**
     * 校验时间格式
     * @param time 时间字符串
     * @param fieldName 字段名称
     * @throws BusinessException 如果时间格式错误
     */
    public static void validateTime(String time, String fieldName) {
        requireNonEmpty(time, fieldName);
        validatePattern(time, TIME_PATTERN, fieldName, fieldName + "格式错误（请使用HH:mm格式）");
    }
    
    /**
     * 校验日期格式
     * @param date 日期字符串
     * @param fieldName 字段名称
     * @throws BusinessException 如果日期格式错误
     */
    public static void validateDate(String date, String fieldName) {
        requireNonEmpty(date, fieldName);
        validatePattern(date, DATE_PATTERN, fieldName, fieldName + "格式错误（请使用YYYY-MM-DD格式）");
    }
    
    /**
     * 校验考试分数
     * @param score 分数
     * @param maxScore 最高分
     * @throws BusinessException 如果分数无效
     */
    public static void validateScore(Double score, Double maxScore) {
        if (score == null) {
            throw new BusinessException("分数不能为空");
        }
        if (score < 0) {
            throw new BusinessException("分数不能为负数");
        }
        if (maxScore != null && score > maxScore) {
            throw new BusinessException("分数不能超过" + maxScore);
        }
    }
    
    /**
     * 校验ID
     * @param id ID值
     * @param entityName 实体名称
     * @throws BusinessException 如果ID无效
     */
    public static void validateId(Integer id, String entityName) {
        if (id == null || id <= 0) {
            throw new BusinessException(entityName + "ID无效");
        }
    }
    
    // ==================== 业务逻辑校验 ====================
    
    /**
     * 校验考试状态转换是否合法
     * @param currentState 当前状态
     * @param targetState 目标状态
     * @throws BusinessException 如果状态转换不合法
     */
    public static void validateStateTransition(int currentState, int targetState) {
        // 状态：0-草稿, 1-待审核, 2-已发布, 3-进行中, 4-已结束
        boolean valid = false;
        
        switch (currentState) {
            case 0: // 草稿
                valid = targetState == 1; // 可以提交审核
                break;
            case 1: // 待审核
                valid = targetState == 2; // 可以发布
                break;
            case 2: // 已发布
                valid = targetState == 3; // 可以开始
                break;
            case 3: // 进行中
                valid = targetState == 4; // 可以结束
                break;
            default:
                valid = false;
        }
        
        if (!valid) {
            throw new BusinessException("状态转换不合法：无法从" + getStateName(currentState) + "转换到" + getStateName(targetState));
        }
    }
    
    /**
     * 获取状态名称
     */
    public static String getStateName(int state) {
        switch (state) {
            case 0: return "草稿";
            case 1: return "待审核";
            case 2: return "已发布";
            case 3: return "进行中";
            case 4: return "已结束";
            default: return "未知";
        }
    }
    
    /**
     * 校验考试日期是否在未来
     * @param examDate 考试日期
     * @throws BusinessException 如果日期不在未来
     */
    public static void validateFutureDate(String examDate) {
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(examDate);
            java.time.LocalDate today = java.time.LocalDate.now();
            
            if (date.isBefore(today)) {
                throw new BusinessException("考试日期不能早于今天");
            }
        } catch (java.time.format.DateTimeParseException e) {
            throw new BusinessException("日期格式错误");
        }
    }
    
    /**
     * 校验开始时间是否早于结束时间
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @throws BusinessException 如果时间设置不合理
     */
    public static void validateTimeRange(String startTime, String endTime) {
        if (startTime != null && endTime != null) {
            if (startTime.compareTo(endTime) >= 0) {
                throw new BusinessException("开始时间必须早于结束时间");
            }
        }
    }
}
