package controller;

import dao.OrderDao;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/ShopOrderServlet")
public class ShopOrderServlet extends HttpServlet {
    private OrderDao orderDao = new OrderDao();

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        try {
            String orderIdStr = request.getParameter("orderId");
            String action = request.getParameter("action");

            if (orderIdStr == null || action == null) {
                sendJsonResponse(response, false, "参数错误");
                return;
            }

            int orderId = Integer.parseInt(orderIdStr);
            boolean success = false;
            String message = "";
            String newStatus = "";

            // 获取当前订单状态
            String currentStatus = orderDao.getOrderStatus(orderId);

            if (currentStatus == null) {
                sendJsonResponse(response, false, "订单不存在");
                return;
            }

            // 验证状态转换是否允许
            if ("confirm".equals(action)) {
                // 确认订单：只能从"已提交"状态确认，变为"待发货"
                if (!"已提交".equals(currentStatus)) {
                    sendJsonResponse(response, false,
                            String.format("当前订单状态为'%s'，无法确认订单。只能对'已提交'状态的订单进行确认。", currentStatus));
                    return;
                }
                newStatus = "待发货";
                success = orderDao.updateOrderStatus(orderId, newStatus);
                message = success ? "订单确认成功，状态已更新为'待发货'" : "订单确认失败";

            } else if ("ship".equals(action)) {
                // 发货：只能从"待发货"状态发货，变为"已发货"
                if (!"待发货".equals(currentStatus)) {
                    sendJsonResponse(response, false,
                            String.format("当前订单状态为'%s'，无法发货。只能对'待发货'状态的订单进行发货。", currentStatus));
                    return;
                }
                newStatus = "已发货";
                success = orderDao.updateOrderStatus(orderId, newStatus);
                message = success ? "发货成功，状态已更新为'已发货'" : "发货失败";

            } else {
                sendJsonResponse(response, false, "不支持的操作类型");
                return;
            }

            sendJsonResponse(response, success, message);

        } catch (NumberFormatException e) {
            sendJsonResponse(response, false, "订单ID格式错误");
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonResponse(response, false, "系统错误: " + e.getMessage());
        }
    }

    private void sendJsonResponse(HttpServletResponse response, boolean success, String message)
            throws IOException {
        String json = String.format("{\"success\": %s, \"message\": \"%s\"}",
                success, message);
        response.getWriter().write(json);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 可以在这里处理获取店铺订单列表
        // 例如：根据店铺ID查询订单
        try {
            HttpSession session = request.getSession();
            Object shopObj = session.getAttribute("shop");

            if (shopObj == null) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }

            // 假设Shop对象有getShopId()方法
            // Shop shop = (Shop) shopObj;
            // int shopId = shop.getShopId();

            // List<Order> orders = orderDao.getOrdersByShopId(shopId);
            // request.setAttribute("orders", orders);
            // request.getRequestDispatcher("/orderManagement_shop.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "服务器错误");
        }
    }
}