package org.example.service;

import org.example.pojo.OperateLog;

/*
 * 操作日志业务接口
 * */
public interface OperateLogService {

    /*
     * 保存一条操作日志
     * */
    void insert(OperateLog operateLog);
}
