package com.question.dati.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.question.dati.entity.User;
import com.question.dati.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public void addUser(User user) {
        user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        userMapper.insert(user);
    }
    
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }
    
    public void updateUser(User user) {
        // 如果密码不为空，则加密密码
        // 注意：只有当密码不是已加密的格式时才进行加密
        if (user.getPassword() != null && !user.getPassword().isEmpty() 
                && !user.getPassword().startsWith("$2a$")) { // BCrypt加密后的字符串以$2a$开头
            user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
        }
        userMapper.updateById(user);
    }
    
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }
    
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return userMapper.selectOne(queryWrapper);
    }
    
    public boolean importUsersFromCSV(MultipartFile file) throws Exception {
        List<User> users = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            // 跳过标题行
            reader.readLine();
            
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                if (fields.length >= 4) {
                    User user = new User();
                    user.setUsername(fields[0].trim());
                    user.setPassword(fields[1].trim());
                    user.setNickname(fields[2].trim());
                    user.setIsAdmin(Integer.parseInt(fields[3].trim()));
                    users.add(user);
                }
            }
            
            // 批量插入用户
            for (User user : users) {
                addUser(user);
            }
            
            return true;
        }
    }
}