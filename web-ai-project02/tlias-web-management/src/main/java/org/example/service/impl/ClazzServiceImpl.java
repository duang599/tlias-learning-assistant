package org.example.service.impl;

import org.example.mapper.ClazzMapper;
import org.example.pojo.Clazz;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClazzServiceImpl implements ClazzService {

    @Autowired
    private ClazzMapper clazzMapper;


    @Override
    public List<Clazz> findAll() {
        return clazzMapper.findall();
    }

    @Override
    public void deleteClass(Integer id) {
        clazzMapper.deleteClass(id);
    }

    @Override
    public void addClass(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.addClass(clazz);
    }


    //修改班级数据回显
    @Override
    public Clazz findClazzById(Integer id) {
        Clazz clazz = clazzMapper.findClazzById(id);
        return clazz;
    }
    //修改班级
    @Override
    public void updateClass(Clazz clazz) {
        if(clazz.getId()==null){

        }
        clazz.setUpdateTime(LocalDateTime.now());
        clazzMapper.updateClass(clazz);
    }

}
