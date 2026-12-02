package org.example.service;

import org.example.pojo.*;

import java.util.List;

public interface EmpService {
    //PageResult<Emp> page(Integer page, Integer pageSize,String name, Integer gender,LocalDate begin,LocalDate end);

    PageResult<Emp> page(EmpQueryParam empQueryParam);


    void save(Emp emp);

    void delete(List<Integer> ids);

    Emp getById(Integer id);

    void updateInfo(Emp emp);


    /*
    * 员工登录
    * */
    LoginInfo login(Emp emp);
}
