package com.question.dati.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.question.dati.entity.AnswerRecord;
import com.question.dati.entity.Question;
import com.question.dati.entity.User;
import com.question.dati.mapper.AnswerRecordMapper;
import com.question.dati.mapper.QuestionMapper;
import com.question.dati.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// QuestionService.java
@Service
public class QuestionService {
    private static final Logger log = LoggerFactory.getLogger(QuestionService.class);
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Autowired
    private AnswerRecordMapper answerRecordMapper;
    
    @Autowired
    private UserMapper userMapper;

    // 按条件随机抽题（默认抽1题）
    public List<Question> getRandomQuestions(Long subjectId, Integer difficulty) {
        return questionMapper.selectRandomByCondition(subjectId, difficulty, 1);
    }
    
    // 按条件和用户ID随机抽题（默认抽1题）
    public List<Question> getRandomQuestionsByUser(Long subjectId, Integer difficulty, Long userId) {
        return questionMapper.selectRandomByConditionAndUser(subjectId, difficulty, userId, 1);
    }
    
    // 根据学科ID获取题目列表
    public List<Question> getQuestionsBySubject(Long subjectId) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("subject_id", subjectId);
        return questionMapper.selectList(queryWrapper);
    }
    
    // 根据学科ID和用户ID获取题目列表
    public List<Question> getQuestionsBySubjectAndUser(Long subjectId, Long userId) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("subject_id", subjectId);
        queryWrapper.eq("user_id", userId);
        return questionMapper.selectList(queryWrapper);
    }
    
    // 根据用户ID获取题目列表
    public List<Question> getQuestionsByUserId(Long userId) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return questionMapper.selectList(queryWrapper);
    }
    
    // 根据难度获取题目列表
    public List<Question> getQuestionsByDifficulty(Integer difficulty) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("difficulty", difficulty);
        return questionMapper.selectList(queryWrapper);
    }
    
    // 获取所有题目（分页）
    public List<Question> getAllQuestions(Integer pageNum, Integer pageSize) {
        Page<Question> page = new Page<>(pageNum, pageSize);
        Page<Question> result = questionMapper.selectPage(page, null);
        return result.getRecords();
    }
    
    // 获取指定用户的所有题目（分页）
    public List<Question> getUserQuestions(Long userId, Integer pageNum, Integer pageSize, Long subjectId, Integer difficulty) {
        Page<Question> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        
        log.info("查询题目 - 用户ID: {}, 学科ID: {}, 难度: {}", userId, subjectId, difficulty);
        
        // 添加筛选条件
        if (subjectId != null) {
            queryWrapper.eq("subject_id", subjectId);
            log.info("添加学科筛选条件: {}", subjectId);
        }
        if (difficulty != null) {
            queryWrapper.eq("difficulty", difficulty);
            log.info("添加难度筛选条件: {}", difficulty);
        }
        
        Page<Question> result = questionMapper.selectPage(page, queryWrapper);
        log.info("查询结果数量: {}", result.getRecords().size());
        return result.getRecords();
    }
    
    // 保持原有的 getUserQuestions 方法以确保向后兼容
    public List<Question> getUserQuestions(Long userId, Integer pageNum, Integer pageSize) {
        return getUserQuestions(userId, pageNum, pageSize, null, null);
    }
    
    // 根据条件获取题目（分页）
    public Page<Question> getQuestionsByPage(Page<Question> page, QueryWrapper<Question> queryWrapper) {
        return questionMapper.selectPage(page, queryWrapper);
    }
    
    // 保存答题记录
    public boolean saveAnswerRecord(AnswerRecord record) {
        record.setCreateTime(LocalDateTime.now());
        return answerRecordMapper.insert(record) > 0;
    }
    
    // 根据用户ID获取答题记录
    public List<AnswerRecord> getAnswerRecordsByUserId(Long userId) {
        QueryWrapper<AnswerRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("create_time");
        return answerRecordMapper.selectList(queryWrapper);
    }
    
    // 根据ID获取题目
    public Question getQuestionById(Long id) {
        return questionMapper.selectById(id);
    }
    
    // 添加题目（仅管理员）
    public void addQuestion(Question question) {
        questionMapper.insert(question);
    }
    
    // 更新题目（仅管理员）
    public void updateQuestion(Question question) {
        questionMapper.updateById(question);
    }
    
    // 删除题目（仅管理员）
    public void deleteQuestion(Long id) {
        questionMapper.deleteById(id);
    }
    
    // 批量删除题目
    public boolean deleteQuestionsByIds(List<Long> ids) {
        return questionMapper.deleteBatchIds(ids) > 0;
    }

    // 批量删除指定用户的题目
    public boolean deleteQuestionsByIdsAndUser(List<Long> ids, Long userId) {
        return questionMapper.delete(new QueryWrapper<Question>()
                .in("id", ids)
                .eq("user_id", userId)) > 0;
    }

    // 根据用户名获取用户ID
    public Long getUserIdByUsername(String username) {
        return userMapper.selectOne(new QueryWrapper<User>().eq("username", username)).getId();
    }
    
    // 批量导入题目
    public boolean importQuestions(List<Question> questions) {
        // 批量插入题目
        for (Question question : questions) {
            questionMapper.insert(question);
        }
        return true;
    }
    
    // 检查用户是否可以创建更多题目（配额检查）
    public boolean canCreateQuestion(Long userId, int maxQuestions) {
        List<Question> userQuestions = getQuestionsByUserId(userId);
        return userQuestions.size() < maxQuestions;
    }
    
    // 重置用户已答题目状态为未答
    public int resetAnsweredQuestions(Long userId) {
        return questionMapper.update(null, new UpdateWrapper<Question>()
                .set("answered", 0)
                .eq("user_id", userId)
                .eq("answered", 1));
    }
}