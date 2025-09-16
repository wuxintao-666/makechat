package org.example.service;

import org.apache.ibatis.session.SqlSession;
import org.example.mapper.UserMapper;
import org.example.model.User;
import org.example.model.Friendship;
import org.example.model.Message;
import org.example.util.MyBatisUtil;

import java.util.List;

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
    
    public User findUserByUsername(String username) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            return userMapper.findByUsername(username);
        } catch (Exception e) {
            System.err.println("根据用户名查找用户时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return null;
        }
    }
    
    public User findUserById(Long id) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            return userMapper.findById(id);
        } catch (Exception e) {
            System.err.println("根据ID查找用户时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return null;
        }
    }
    
    public List<User> findAllUsers() {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            return userMapper.findAllUsers();
        } catch (Exception e) {
            System.err.println("查找所有用户时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return null;
        }
    }
    
    public boolean sendFriendRequest(Long userId, Long friendId) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            
            // 检查是否已经存在好友关系
            Friendship existingFriendship = findFriendshipBetweenUsers(userId, friendId);
            if (existingFriendship != null) {
                return false; // 好友关系已存在
            }
            
            // 创建好友申请
            Friendship friendship = new Friendship(userId, friendId, "pending");
            int result = userMapper.insertFriendship(friendship);
            
            if (result > 0) {
                sqlSession.commit();
                return true; // 好友申请发送成功
            } else {
                sqlSession.rollback();
                return false; // 好友申请发送失败
            }
        } catch (Exception e) {
            System.err.println("发送好友申请时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        }
    }
    
    public List<Friendship> findFriendshipsByUserId(Long userId) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            return userMapper.findFriendshipsByUserId(userId);
        } catch (Exception e) {
            System.err.println("查找好友关系时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return null;
        }
    }
    
    public boolean acceptFriendRequest(Long userId, Long friendId) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            
            // 更新好友关系状态（包括双向关系）
            int result = userMapper.updateFriendshipStatus(userId, friendId, "accepted");
            
            if (result > 0) {
                sqlSession.commit();
                return true; // 好友申请接受成功
            } else {
                sqlSession.rollback();
                return false; // 好友申请接受失败
            }
        } catch (Exception e) {
            System.err.println("接受好友申请时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        }
    }
    
    public Friendship findFriendshipBetweenUsers(Long userId, Long friendId) {
        List<Friendship> friendships = findFriendshipsByUserId(userId);
        if (friendships != null) {
            for (Friendship friendship : friendships) {
                if ((friendship.getUserId().equals(userId) && friendship.getFriendId().equals(friendId)) ||
                    (friendship.getUserId().equals(friendId) && friendship.getFriendId().equals(userId))) {
                    return friendship;
                }
            }
        }
        return null;
    }
    
    public boolean sendMessage(Long senderId, Long receiverId, String content) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            
            // 创建消息
            Message message = new Message(senderId, receiverId, content);
            int result = userMapper.insertMessage(message);
            
            if (result > 0) {
                sqlSession.commit();
                return true; // 消息发送成功
            } else {
                sqlSession.rollback();
                return false; // 消息发送失败
            }
        } catch (Exception e) {
            System.err.println("发送消息时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        }
    }
    
    public List<Message> findMessagesByReceiverId(Long receiverId) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            return userMapper.findMessagesByReceiverId(receiverId);
        } catch (Exception e) {
            System.err.println("查找消息时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return null;
        }
    }
    
    public boolean deleteFriend(Long userId, Long friendId) {
        try(SqlSession sqlSession = MyBatisUtil.getSqlSession()){
            UserMapper userMapper = sqlSession.getMapper(UserMapper.class);
            
            // 删除双向好友关系
            int result1 = userMapper.deleteFriendship(userId, friendId);
            int result2 = userMapper.deleteFriendship(friendId, userId);
            
            if (result1 > 0 || result2 > 0) {
                sqlSession.commit();
                return true; // 好友关系删除成功
            } else {
                sqlSession.rollback();
                return false; // 好友关系删除失败
            }
        } catch (Exception e) {
            System.err.println("删除好友时发生异常: " + e.getMessage());
            e.printStackTrace(System.err);
            return false;
        }
    }
}