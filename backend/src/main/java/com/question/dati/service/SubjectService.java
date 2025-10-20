package com.question.dati.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.question.dati.entity.Question;
import com.question.dati.entity.Subject;
import com.question.dati.mapper.SubjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class SubjectService {

    @Autowired
    private SubjectMapper subjectMapper;

    @Autowired
    private QuestionService questionService;

    public List<Subject> getAllSubjects() {
        return subjectMapper.selectList(null);
    }

    // 获取指定用户的所有学科
    public List<Subject> getSubjectsByUserId(Long userId) {
        QueryWrapper<Subject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return subjectMapper.selectList(queryWrapper);
    }

    public List<Subject> getAllSubjectsWithUnansweredCount(Long userId) {
        List<Subject> subjects;

        // 如果用户ID为null，获取所有学科（管理员）
        if (userId == null) {
            subjects = getAllSubjects();
        } else {
            subjects = getSubjectsByUserId(userId);
        }

        // 为每个学科计算未答题数量
        for (Subject subject : subjects) {
            // 获取该学科下未答的题目数量
            // 这里需要与随机抽题的逻辑保持一致，只统计answered=0的题目
            List<Question> allQuestions = questionService.getQuestionsBySubject(subject.getId());
            long unansweredCount = allQuestions.stream()
                    .mapToInt(Question::getAnswered)
                    .filter(answered -> answered == 0)  // 只统计未答题（answered=0）
                    .count();
            subject.setUnansweredCount((int) unansweredCount);
        }

        return subjects;
    }

    public Subject getSubjectById(Long id) {
        return subjectMapper.selectById(id);
    }

    public void addSubject(Subject subject) {
        subjectMapper.insert(subject);
    }

    public void updateSubject(Subject subject) {
        subjectMapper.updateById(subject);
    }

    public void deleteSubject(Long id) {
        subjectMapper.deleteById(id);
    }

    public Subject getSubjectByName(String name) {
        QueryWrapper<Subject> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name);
        return subjectMapper.selectOne(queryWrapper);
    }

    // 检查用户是否可以创建更多学科（配额检查）
    public boolean canCreateSubject(Long userId, int maxSubjects) {
        List<Subject> userSubjects = getSubjectsByUserId(userId);
        return userSubjects.size() < maxSubjects;
    }
}