package controller;

import dao.OrderDao;
import dao.OrderDetailDao;
import dto.Order;
import dto.OrderDetail;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/ShopOrderDetailsServlet")
public class ShopOrderDetailsServlet extends HttpServlet {
    private OrderDao orderDao = new OrderDao();
    private OrderDetailDao orderDetailDao = new OrderDetailDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String orderIdStr = request.getParameter("orderId");
        if (orderIdStr == null) {
            response.sendRedirect("orderManagement_shop.jsp");
            return;
        }

        try {
            int orderId = Integer.parseInt(orderIdStr);

            // 获取订单基本信息
            Order order = orderDao.getOrderById(orderId);
            if (order == null) {
                response.sendRedirect("orderManagement_shop.jsp");
                return;
            }

            // 获取订单详情（商品列表）
            List<OrderDetail> orderDetails = orderDetailDao.getOrderDetailsByOrderId(orderId);

            // 设置到request属性中
            request.setAttribute("order", order);
            request.setAttribute("orderDetails", orderDetails);

            // 转发到订单详情页面
            request.getRequestDispatcher("shopOrderDetail.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect("orderManagement_shop.jsp");
        }
    }
}