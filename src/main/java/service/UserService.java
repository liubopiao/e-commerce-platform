package service;

import dao.UserDao;

import java.util.HashMap;
import java.util.regex.Pattern;

public class UserService {
    private UserDao userDao = new UserDao();

    // 密码验证常量
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 20;
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^.{6,20}$");

    /**
     * 验证密码格式
     * @param password 待验证的密码
     * @return 验证结果，null表示通过，否则返回错误信息
     */
    public String validatePasswordFormat(String password) {
        if (password == null) {
            return "密码不能为空";
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            return "密码长度不能少于" + MIN_PASSWORD_LENGTH + "位";
        }

        if (password.length() > MAX_PASSWORD_LENGTH) {
            return "密码长度不能超过" + MAX_PASSWORD_LENGTH + "位";
        }

        // 使用正则表达式验证
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            return "密码长度需在" + MIN_PASSWORD_LENGTH + "-" + MAX_PASSWORD_LENGTH + "位之间";
        }

        return null; // 验证通过
    }

    /**
     * 使用正则表达式的简化版本
     */
    public boolean isPasswordValid(String password) {
        if (password == null) return false;
        return password.length() >= MIN_PASSWORD_LENGTH &&
                password.length() <= MAX_PASSWORD_LENGTH;
    }

    public boolean isLogin(String username, String password) {
        // 可选：在登录时验证密码格式
        String validationError = validatePasswordFormat(password);
        if (validationError != null) {
            System.out.println("密码格式错误: " + validationError);
            return false;
        }

        HashMap<String,String> user = userDao.getUserByUsername(username);
        System.out.println(user);
        if (user != null && user.get("password").equals(password)) {
            return true; // 密码匹配
        } else {
            return false; // 用户名不存在或密码不匹配
        }
    }

    public HashMap<String, String> getUserInfoByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    public String getUserRole(int userId) {
        String role = userDao.getUserRole(userId);
        if (role != null) {
            return role;
        } else {
            System.out.println("错误: 没有获取用户的权限");
            return null;
        }
    }
}