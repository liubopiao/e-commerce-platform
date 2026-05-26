package service;

import dao.UserDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceTest {

    private UserService userService;

    @Mock
    private UserDao mockUserDao;

    @Before
    public void setUp() {
        // 创建真实UserService，但注入Mock的UserDao
        userService = new UserService();
        // 使用反射注入mock对象
        try {
            java.lang.reflect.Field field = UserService.class.getDeclaredField("userDao");
            field.setAccessible(true);
            field.set(userService, mockUserDao);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ==================== validatePasswordFormat 方法测试 ====================

    @Test
    public void testValidatePasswordFormat_NullPassword() {
        // 测试空密码
        String result = userService.validatePasswordFormat(null);
        assertEquals("密码不能为空", result);
    }

    @Test
    public void testValidatePasswordFormat_TooShortPassword() {
        // 测试过短密码
        String result = userService.validatePasswordFormat("12345"); // 5位
        assertEquals("密码长度不能少于6位", result);
    }

    @Test
    public void testValidatePasswordFormat_TooLongPassword() {
        // 测试过长密码
        String longPassword = "a".repeat(21); // 21位
        String result = userService.validatePasswordFormat(longPassword);
        assertEquals("密码长度不能超过20位", result);
    }

    @Test
    public void testValidatePasswordFormat_ValidMinLength() {
        // 测试最小有效长度
        String result = userService.validatePasswordFormat("123456"); // 6位
        assertNull("6位密码应该通过验证", result);
    }

    @Test
    public void testValidatePasswordFormat_ValidMaxLength() {
        // 测试最大有效长度
        String maxPassword = "a".repeat(20); // 20位
        String result = userService.validatePasswordFormat(maxPassword);
        assertNull("20位密码应该通过验证", result);
    }

    @Test
    public void testValidatePasswordFormat_ValidMiddleLength() {
        // 测试中间长度
        String result = userService.validatePasswordFormat("12345678"); // 8位
        assertNull("8位密码应该通过验证", result);
    }

    // ==================== isPasswordValid 方法测试 ====================

    @Test
    public void testIsPasswordValid_NullPassword() {
        assertFalse(userService.isPasswordValid(null));
    }

    @Test
    public void testIsPasswordValid_TooShort() {
        assertFalse(userService.isPasswordValid("123"));
    }

    @Test
    public void testIsPasswordValid_Valid() {
        assertTrue(userService.isPasswordValid("123456"));
        assertTrue(userService.isPasswordValid("12345678901234567890"));
    }

    @Test
    public void testIsPasswordValid_BoundaryValues() {
        // 边界值测试
        assertFalse(userService.isPasswordValid("12345"));    // 5位，无效
        assertTrue(userService.isPasswordValid("123456"));    // 6位，有效
        assertTrue(userService.isPasswordValid("12345678901234567890"));  // 20位，有效
        assertFalse(userService.isPasswordValid("123456789012345678901")); // 21位，无效
    }

    // ==================== isLogin 方法测试 ====================

    @Test
    public void testIsLogin_Success() {
        // 准备测试数据
        String username = "testUser";
        String password = "validPass123";
        HashMap<String, String> mockUser = new HashMap<>();
        mockUser.put("username", username);
        mockUser.put("password", password);

        // 设置mock行为
        when(mockUserDao.getUserByUsername(username)).thenReturn(mockUser);

        // 执行测试
        boolean result = userService.isLogin(username, password);

        // 验证结果
        assertTrue("登录应该成功", result);
        verify(mockUserDao).getUserByUsername(username);
    }

    @Test
    public void testIsLogin_WrongPassword() {
        String username = "testUser";
        String correctPassword = "correct123";
        String wrongPassword = "wrong123";

        HashMap<String, String> mockUser = new HashMap<>();
        mockUser.put("username", username);
        mockUser.put("password", correctPassword);

        when(mockUserDao.getUserByUsername(username)).thenReturn(mockUser);

        boolean result = userService.isLogin(username, wrongPassword);

        assertFalse("密码错误时登录应该失败", result);
    }

    @Test
    public void testIsLogin_UserNotExist() {
        String username = "nonExistUser";
        String password = "anyPassword";

        when(mockUserDao.getUserByUsername(username)).thenReturn(null);

        boolean result = userService.isLogin(username, password);

        assertFalse("用户不存在时登录应该失败", result);
    }

    @Test
    public void testIsLogin_InvalidPasswordFormat() {
        // 密码格式错误的情况
        String username = "testUser";
        String invalidPassword = "123"; // 太短

        // 由于密码格式错误，不会调用DAO
        boolean result = userService.isLogin(username, invalidPassword);

        assertFalse("密码格式错误时登录应该失败", result);
        verify(mockUserDao, never()).getUserByUsername(anyString());
    }

    // ==================== getUserInfoByUsername 方法测试 ====================

    @Test
    public void testGetUserInfoByUsername_Found() {
        String username = "testUser";
        HashMap<String, String> expectedUser = new HashMap<>();
        expectedUser.put("username", username);
        expectedUser.put("email", "test@example.com");

        when(mockUserDao.getUserByUsername(username)).thenReturn(expectedUser);

        HashMap<String, String> result = userService.getUserInfoByUsername(username);

        assertEquals(expectedUser, result);
        verify(mockUserDao).getUserByUsername(username);
    }

    @Test
    public void testGetUserInfoByUsername_NotFound() {
        String username = "nonExistUser";

        when(mockUserDao.getUserByUsername(username)).thenReturn(null);

        HashMap<String, String> result = userService.getUserInfoByUsername(username);

        assertNull("用户不存在时应返回null", result);
    }

    // ==================== getUserRole 方法测试 ====================

    @Test
    public void testGetUserRole_Success() {
        int userId = 1;
        String expectedRole = "ADMIN";

        when(mockUserDao.getUserRole(userId)).thenReturn(expectedRole);

        String result = userService.getUserRole(userId);

        assertEquals("角色应该匹配", expectedRole, result);
        verify(mockUserDao).getUserRole(userId);
    }

    @Test
    public void testGetUserRole_NotFound() {
        int userId = 999;

        when(mockUserDao.getUserRole(userId)).thenReturn(null);

        String result = userService.getUserRole(userId);

        assertNull("角色不存在时应返回null", result);
        // 注意：这里会打印错误日志，但在单元测试中是正常的
    }

    // ==================== 边界条件测试 ====================

    @Test
    public void testEmptyUsername() {
        // 需要 mock DAO 行为
        when(mockUserDao.getUserByUsername("")).thenReturn(null);

        boolean result = userService.isLogin("", "validPassword123");

        assertFalse("空用户名应该登录失败", result);
    }

    @Test
    public void testPasswordWithSpecialCharacters() {
        // 测试特殊字符密码
        String specialPassword = "123@#$%^";
        String result = userService.validatePasswordFormat(specialPassword);
        assertNull("包含特殊字符的密码应该通过", result);
    }

    @Test
    public void testChinesePassword() {
        // 测试中文字符密码
        String chinesePassword = "密码一二三四";
        String result = userService.validatePasswordFormat(chinesePassword);
        assertNull("中文字符密码应该通过", result);
    }
}