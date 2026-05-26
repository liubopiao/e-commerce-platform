package controller;

import dao.UserDao;
import dto.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/RegisterUserServlet")
public class RegisterUserServlet extends HttpServlet {

    private UserDao userDao = new UserDao();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. 设置请求编码（必须在获取参数之前）
        request.setCharacterEncoding("UTF-8");
        // 2. 设置响应编码
        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String sex = request.getParameter("sex");
        String pieceName = request.getParameter("peiceName");
        String phone = request.getParameter("phone");
        String province = request.getParameter("province");
        String district = request.getParameter("district");
        String detailAddress = request.getParameter("detailAddress");

        if (password == null || !password.equals(confirmPassword)) {
            response.sendRedirect("registerUser.jsp?error=1");
        }

        if (userDao.userExists(username)) {
            response.sendRedirect("registerUser.jsp?error=2");
            return;
        }

        User user = new User();
        user.setUserName(username);
        user.setPassword(password);
        user.setSex(sex);
        user.setPeiceName(pieceName);
        user.setPhone(phone);
        user.setProvince(province);
        user.setDistrict(district);
        user.setDetailAddress(detailAddress);

        if (userDao.insertUser(user)) {
            response.sendRedirect("login.jsp");
        } else {
            response.sendRedirect("registerUser.jsp?error=3");
        }
    }
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

}