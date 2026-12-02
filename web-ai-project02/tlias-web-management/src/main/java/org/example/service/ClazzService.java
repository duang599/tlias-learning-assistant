package org.example.service;

import org.example.pojo.Clazz;

import java.util.List;


public interface ClazzService {
    List<Clazz> findAll();

    void deleteClass(Integer id);

    void addClass(Clazz clazz);

    void updateClass(Clazz clazz);

    Clazz findClazzById(Integer id);
}
