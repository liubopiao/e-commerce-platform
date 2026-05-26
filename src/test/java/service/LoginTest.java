package service;

// 创建一个测试类
public class LoginTest {
    public static void main(String[] args) {
        UserService service = new UserService();
        boolean result = service.isLogin("小红", "111111");
        System.out.println("测试结果: " + result);
    }
}