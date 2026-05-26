package dao;

import dto.User;
import utils.JDBCUtil;

import java.sql.*;
import java.util.HashMap;

public class UserDao {
    private String sanitizeSexValue(String sex) {
        if (sex == null) {
            return "保密";
        }

        // 去除空格
        sex = sex.trim();

        // 处理可能的英文值
        if ("male".equalsIgnoreCase(sex) || "man".equalsIgnoreCase(sex)) {
            return "男";
        }
        if ("female".equalsIgnoreCase(sex) || "woman".equalsIgnoreCase(sex)) {
            return "女";
        }

        // 检查是否为有效的中文值
        if ("男".equals(sex) || "女".equals(sex) || "保密".equals(sex)) {
            return sex;
        }

        // 默认值
        return "保密";
    }
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (ROLE_ID,USER_NAME, PASSWORD, SEX, PEICE_NAME, PHONE, PROVINCE, DISTRICT, DETAIL_ADDRESS) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = JDBCUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, 2);
            preparedStatement.setString(2, user.getUserName());
            preparedStatement.setString(3, user.getPassword());
            String safeSex = sanitizeSexValue(user.getSex());
            preparedStatement.setString(4, safeSex);
//            preparedStatement.setString(4, user.getSex());
            preparedStatement.setString(5, user.getPeiceName());
            preparedStatement.setString(6, user.getPhone());
            preparedStatement.setString(7, user.getProvince());
            preparedStatement.setString(8, user.getDistrict());
            preparedStatement.setString(9, user.getDetailAddress());
            int rowsInserted = preparedStatement.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    //用户名已存在
    public boolean userExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE USER_NAME = ?";
        try (Connection connection = JDBCUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    //检索用户信息
    public HashMap<String, String> getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE USER_NAME=?";
        HashMap<String,String> row = new HashMap<>();
        try (Connection connection = JDBCUtil.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                row.put("username", resultSet.getString("USER_NAME"));
                row.put("password", resultSet.getString("PASSWORD"));
                row.put("userId", resultSet.getString("USER_ID"));
                row.put("roleId", resultSet.getString("ROLE_ID"));
                row.put("sex", resultSet.getString("SEX"));
                row.put("peiceName", resultSet.getString("PEICE_NAME"));
                row.put("phone", resultSet.getString("PHONE"));
                row.put("province", resultSet.getString("PROVINCE"));
                row.put("district", resultSet.getString("DISTRICT"));
                row.put("detailAddress", resultSet.getString("DETAIL_ADDRESS"));


            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return row; //用户名不存在
    }

    //ResultSet对象转化为User对象
    private User convertResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setUserId(resultSet.getInt("userId"));
        user.setRoleId(resultSet.getInt("roleId"));
        user.setUserName(resultSet.getString("userName"));
        user.setPassword(resultSet.getString("password"));
        user.setSex(resultSet.getString("sex"));
        user.setPeiceName(resultSet.getString("peiceName"));
        user.setPhone(resultSet.getString("phone"));
        user.setProvince(resultSet.getString("province"));
        user.setDistrict(resultSet.getString("district"));
        user.setDetailAddress(resultSet.getString("detailAddress"));

        return user;
    }

    public String getUserRole(int userId) {
        String sql = "SELECT ROLE_NAME FROM users u JOIN roles r ON u.ROLE_ID = r.ROLE_ID WHERE u.USER_ID = ?";
        try (Connection connection = JDBCUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, userId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getString("ROLE_NAME");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 根据用户ID删除用户
     */
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE USER_ID = ?";

        try (Connection connection = JDBCUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);
            int rowsDeleted = preparedStatement.executeUpdate();
            return rowsDeleted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    /**
     * 插入用户并返回生成的用户ID
     * 注意：您的表结构中USER_ID应该是自增主键
     */
    public int insertUserAndGetId(User user) {
        String sql = "INSERT INTO users (ROLE_ID, USER_NAME, PASSWORD, SEX, PEICE_NAME, PHONE, PROVINCE, DISTRICT, DETAIL_ADDRESS) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = JDBCUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // 设置参数
            // 注意：这里从user对象获取roleId，如果没有设置就使用默认值2（店铺商家）
            int roleId = (user.getRoleId() > 0) ? user.getRoleId() : 2;
            preparedStatement.setInt(1, roleId);
            preparedStatement.setString(2, user.getUserName());
            preparedStatement.setString(3, user.getPassword());
            String safeSex = sanitizeSexValue(user.getSex());
            preparedStatement.setString(4, safeSex);
            preparedStatement.setString(5, user.getPeiceName());
            preparedStatement.setString(6, user.getPhone());
            preparedStatement.setString(7, user.getProvince());
            preparedStatement.setString(8, user.getDistrict());
            preparedStatement.setString(9, user.getDetailAddress());

            // 执行插入
            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                // 获取生成的用户ID
                ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1); // 返回USER_ID
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // 插入失败返回-1
    }

}

