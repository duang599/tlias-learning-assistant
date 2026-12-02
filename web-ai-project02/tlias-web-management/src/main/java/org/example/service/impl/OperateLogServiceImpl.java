package org.example.service.impl;

import org.example.mapper.OperateLogMapper;
import org.example.pojo.OperateLog;
import org.example.service.OperateLogService;
import org.springframework.stereotype.Service;

/*
 * 操作日志业务实现
 * */
@Service
public class OperateLogServiceImpl implements OperateLogService {

    private final OperateLogMapper operateLogMapper;

    public OperateLogServiceImpl(OperateLogMapper operateLogMapper) {
        this.operateLogMapper = operateLogMapper;
    }

    /*
     * 单条 insert 由数据库自动提交即可，无需额外事务：
     * 日志在业务方法（service 事务）执行完之后才写入，此时业务事务早已提交或回滚完毕，
     * 不会出现"业务回滚把日志一起回滚"的问题。
     * */
    @Override
    public void insert(OperateLog operateLog) {
        operateLogMapper.insert(operateLog);
    }
}
