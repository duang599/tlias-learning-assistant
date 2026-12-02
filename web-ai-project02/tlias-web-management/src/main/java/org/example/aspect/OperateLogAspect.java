package org.example.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.pojo.OperateLog;
import org.example.service.OperateLogService;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
public class OperateLogAspect {

    private static final int MAX_TEXT_LENGTH = 2000;
    private static final String TRUNCATED_SUFFIX = "...";

    private final OperateLogService operateLogService;
    private final JsonMapper jsonMapper;

    public OperateLogAspect(OperateLogService operateLogService, JsonMapper jsonMapper) {
        this.operateLogService = operateLogService;
        this.jsonMapper = jsonMapper;
    }

    /*
     * 切入点：拦截所有被 @Log 注解标注的方法
     * */
    @Pointcut("@annotation(org.example.anno.Log)")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object recordOperateLog(ProceedingJoinPoint joinPoint) throws Throwable {

        HttpServletRequest request = currentRequest();

        LocalDateTime operateTime = LocalDateTime.now();
        long begin = System.nanoTime();

        Object result = joinPoint.proceed();

        long costTime = (System.nanoTime() - begin) / 1_000_000;

        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();

            OperateLog operateLog = new OperateLog();
            operateLog.setOperateEmpId(currentEmpId(request));
            operateLog.setOperateTime(operateTime);
            operateLog.setClassName(ClassUtils.getUserClass(joinPoint.getTarget()).getName());
            operateLog.setMethodName(signature.getName());
            operateLog.setMethodParams(truncate(toJson(joinPoint.getArgs())));
            operateLog.setReturnValue(truncate(toJson(result)));
            operateLog.setCostTime(costTime);

            operateLogService.insert(operateLog);
        } catch (Exception e) {
            // 记录日志失败绝不能影响正常业务返回，只打错误日志
            log.error("操作日志记录失败，方法：{}", joinPoint.getSignature().toShortString(), e);
        }

        return result;
    }

    /*
     * 取当前请求对象；非 Web 线程返回 null
     * */
    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    /*
     * 取操作人ID：TokenInterceptor 校验 JWT 后把员工id放进了 request 的 currentUserId 属性
     * 登录等未被拦截器处理的请求取不到，此时 operateEmpId 记为 null
     * */
    private Integer currentEmpId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        Object value = request.getAttribute("currentUserId");
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.toString());
        } catch (NumberFormatException e) {
            log.warn("无法解析当前登录员工ID：{}", value);
            return null;
        }
    }

    /*
     * 对象转 JSON 字符串；序列化失败（如参数里有 MultipartFile）时退化为 toString，避免日志功能反过来搞崩业务
     * */
    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return jsonMapper.writeValueAsString(value);
        } catch (Exception e) {
            return String.valueOf(value);
        }
    }

    /*
     * 按 operate_log 字段长度截断，防止 MySQL 抛 Data too long
     * */
    private String truncate(String text) {
        if (text == null || text.length() <= MAX_TEXT_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_TEXT_LENGTH - TRUNCATED_SUFFIX.length()) + TRUNCATED_SUFFIX;
    }
}
