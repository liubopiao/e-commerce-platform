package controller;

import dao.ShopDao;
import dto.Shop;
import dao.UserDao;
import dto.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/RegisterShopServlet")
public class RegisterShopServlet extends HttpServlet {

    private UserDao userDao = new UserDao();
    private ShopDao shopDao = new ShopDao();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. 设置编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 2. 获取表单参数
        String shopName = request.getParameter("username");      // 店铺名
        String userName = request.getParameter("userName");      // 账户名（用户登录名）
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String sex = request.getParameter("sex");
        String contactPerson = request.getParameter("peiceName"); // 联系人
        String phone = request.getParameter("phone");
        String province = request.getParameter("province");
        String district = request.getParameter("district");
        String detailAddress = request.getParameter("detailAddress");

        // 3. 基本验证
        if (password == null || !password.equals(confirmPassword)) {
            response.sendRedirect("registerShop.jsp?error=1"); // 密码不匹配
            return;
        }

        // 4. 检查账户名是否已存在
        if (userDao.userExists(userName)) {
            response.sendRedirect("registerShop.jsp?error=2"); // 账户名已存在
            return;
        }

        // 5. 检查店铺名是否已存在（需要shopDao的方法）
        if (shopDao.shopExists(shopName)) {
            response.sendRedirect("registerShop.jsp?error=3"); // 店铺名已存在
            return;
        }

        try {
            // 6. 先创建用户账户（店铺商家用户）
            User user = new User();
            user.setUserName(userName);
            user.setPassword(password);
            user.setSex(sex);
            user.setPeiceName(contactPerson);
            user.setPhone(phone);
            user.setProvince(province);
            user.setDistrict(district);
            user.setDetailAddress(detailAddress);
            user.setRoleId(3); // 设置角色为店铺商家

            // 插入用户并获取生成的用户ID
            int userId = userDao.insertUserAndGetId(user);

            if (userId <= 0) {
                response.sendRedirect("registerShop.jsp?error=4"); // 用户创建失败
                return;
            }

            // 7. 创建店铺信息
            Shop shop = new Shop();
            shop.setShopName(shopName);
            shop.setPassword(password); // 店铺密码可以与用户密码相同
            shop.setContactPerson(contactPerson);
            shop.setContactPhone(phone);
            shop.setGender(sex);
            shop.setProvince(province);
            shop.setDistrict(district);
            shop.setDetailAddress(detailAddress);
            shop.setUserId(userId); // 设置关联的用户ID

            // 8. 插入店铺信息
            boolean shopSuccess = shopDao.insertShop(shop);

            if (shopSuccess) {
                // 注册成功，跳转到登录页面
                response.sendRedirect("login.jsp?register=success");
            } else {
                // 店铺创建失败，删除已创建的用户（可选）
                userDao.deleteUser(userId);
                response.sendRedirect("registerShop.jsp?error=5"); // 店铺创建失败
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("registerShop.jsp?error=6"); // 系统错误
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET请求时跳转到注册页面
        response.sendRedirect("registerShop.jsp");
    }
}