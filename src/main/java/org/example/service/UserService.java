package org.example.service;

import org.apache.ibatis.session.SqlSession;
import org.example.mapper.UserMapper;
import org.example.model.User;
import org.example.util.MyBatisUtil;

public class UserService {
    
    public boolean registerUser(String username, String password, String email) {
        // 参数校验
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty() || 
            email == null || email.trim().isEmpty()) {
            return false;
        }
        
    
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            
            // 检查用户名是否已存在
            User existingUser = userMapper.findByUsername(username);
            if (existingUser != null) {
                return false; // 用户名已存在
            }
            
            // 检查邮箱是否已存在
            existingUser = userMapper.findByEmail(email);
            if (existingUser != null) {
                return false; // 邮箱已存在
            }
            
            // 创建新用户
            User newUser = new User(username, password, email);
            int result = userMapper.insertUser(newUser);
            
            if (result > 0) {
                sqlSession.commit();
                return true; // 注册成功
            } else {
                sqlSession.rollback();
                return false; // 注册失败
            }
        } catch (Exception e) {
            System.err.println("注册用户时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        } 
    }
    
    public boolean isUsernameExists(String username) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            User user = userMapper.findByUsername(username);
            return user != null;
        } catch (Exception e) {
            System.err.println("检查用户名是否存在时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        } 
    }
    
    public boolean isEmailExists(String email) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            User user = userMapper.findByEmail(email);
            return user != null;
        } catch (Exception e) {
            System.err.println("检查邮箱是否存在时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        } 
    }
    
    public boolean authenticateUser(String username, String password) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            User user = userMapper.findByUsername(username);
            
            // 检查用户是否存在且密码匹配
            if (user != null && user.getPassword().equals(password)) {
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("用户认证时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        }
    }
}