package org.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.example.pojo.EmpExpr;

import java.util.List;

/*
 *员工工作经历接口
 * */
@Mapper
public interface EmpExprMapper {

    /*
    * 批量保存员工的工作经历信息
    * */
    void insertBatch(List<EmpExpr> exprList);


    void deleteByEmpIds(List<Integer> ids);

    List<EmpExpr> getByExprId(Integer id);
}
