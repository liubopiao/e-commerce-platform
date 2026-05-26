package controller;

import dao.ShopDao;
import dto.Address;
import dto.Cart;
import dto.Order;
import dto.Shop;
import service.CartService;
import service.OrderService;
import service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

@WebServlet("/OrderServlet")
public class OrderServlet extends HttpServlet {
    private OrderService orderService = new OrderService();
    private CartService cartService = new CartService();
    private UserService userService = new UserService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");
        if(user == null){
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        int userId = Integer.parseInt(user.get("userId"));
        String roleName = userService.getUserRole(userId);

        // 获取viewType参数
        String viewType = request.getParameter("viewType");

        // 如果没有指定viewType，默认根据角色决定
        if (viewType == null) {
            viewType = roleName; // U, D, S
        }

        System.out.println("角色：" + roleName + ", 查看类型：" + viewType);

        // 根据viewType跳转到不同页面
        switch (viewType) {
            case "user": // 用户查看自己的订单
                List<Order> userOrders = orderService.getOrdersByUserId(userId);
                request.setAttribute("orders", userOrders);
                request.getRequestDispatcher("/orderManagement_user.jsp").forward(request, response);
                break;

            case "shop": // 店铺查看收到的订单
                // 检查是否是店铺角色
                if (!"S".equals(roleName)) {
                    request.setAttribute("error", "您不是店铺角色");
                    request.getRequestDispatcher("error.jsp").forward(request, response);
                    return;
                }

                // 获取店铺信息
                ShopDao shopDao = new ShopDao();
                Shop shop = shopDao.getShopByUserId(userId);

                if (shop == null) {
                    request.setAttribute("error", "您还没有创建店铺");
                    request.getRequestDispatcher("registerShop.jsp").forward(request, response);
                    return;
                }

                // 查询店铺收到的订单（顾客下的订单）
                List<Order> shopOrders = orderService.getOrdersByShopUserId(Math.toIntExact(shop.getShopId()));
                request.setAttribute("orders", shopOrders);
                request.setAttribute("shop", shop); // 传递店铺信息
                request.getRequestDispatcher("/orderManagement_shop.jsp").forward(request, response);
                break;

            case "D": // 管理员
            default: // 默认按原逻辑
                if ("U".equals(roleName)) {
                    List<Order> orders = orderService.getOrdersByUserId(userId);
                    request.setAttribute("orders", orders);
                    request.getRequestDispatcher("/orderManagement_user.jsp").forward(request, response);
                } else if("D".equals(roleName)) {
                    List<Order> orders = orderService.getOrdersByManageId(userId);
                    request.setAttribute("orders", orders);
                    request.getRequestDispatcher("/orderManagement_manage.jsp").forward(request, response);
                } else if("S".equals(roleName)) {
                    // 这里可能有问题：原来是getOrdersByShopUserId，应该是店铺下的订单
                    // 但店铺更需要的是收到的订单，所以用上面shop的逻辑
                    List<Order> orders = orderService.getOrdersByShopUserId(userId);
                    request.setAttribute("orders", orders);
                    request.getRequestDispatcher("/orderManagement_shop.jsp").forward(request, response);
                }
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HashMap<String,String> user =  (HashMap<String, String>) request.getSession().getAttribute("user");
        if(user==null){
            response.sendRedirect("login.jsp");
        }
        int userId = Integer.parseInt(user.get("userId"));// 从会话中获取用户ID
        try {
            // 获取购物车中的商品
            List<Cart> cartItems = cartService.getCartItems(userId);
            if (cartItems == null || cartItems.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"status\": \"error\", \"message\": \"购物车为空！\"}");
                return;
            }

            // 获取收货地址
            Address address = cartService.getDefaultAddress(userId);
            if (address == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"status\": \"error\", \"message\": \"未找到收货地址！\"}");
                return;
            }

            // 计算总价
            double totalPrice = cartService.calculateTotalPrice(cartItems);
            double shippingFee = 5.0; // 假设固定运费
            double payableAmount = totalPrice + shippingFee;

            orderService.createOrder(userId, cartItems, address, payableAmount);

            // 返回成功响应
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"status\": \"success\", \"message\": \"订单提交成功！\"}");

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\": \"error\", \"message\": \"服务器错误，请稍后重试！\"}");
        }
    }

    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        int orderId = Integer.parseInt(request.getParameter("orderId"));

        if ("cancel".equals(action)) {
            // 取消订单
            boolean success = orderService.updateOrderStatus(orderId, "已取消");

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            if (success) {
                response.getWriter().write("{\"status\": \"success\", \"message\": \"订单已取消！\"}");
            } else {
                response.getWriter().write("{\"status\": \"error\", \"message\": \"取消订单失败！\"}");
            }
        }
    }

    // 处理确认收货、确认订单、发货请求
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        int orderId = Integer.parseInt(request.getParameter("orderId"));

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (action == null || orderId <= 0) {
            response.getWriter().write("{\"status\": \"error\", \"message\": \"无效的请求参数！\"}");
            return;
        }

        boolean success = false;
        String message = "";

        try {
            switch (action) {
                case "confirm":
                    // 确认订单逻辑
                    success = orderService.updateOrderStatus(orderId, "待发货");
                    message = success ? "订单已确认！" : "确认订单失败！";
                    break;

                case "ship":
                    // 发货逻辑
                    success = orderService.updateOrderStatus(orderId, "已发货");
                    message = success ? "订单已发货！" : "发货失败！";
                    break;

                case "receive":
                    // 确认收货逻辑
                    success = orderService.updateOrderStatus(orderId, "已收货");
                    message = success ? "订单已确认收货！" : "确认收货失败！";
                    break;

                default:
                    response.getWriter().write("{\"status\": \"error\", \"message\": \"无效的操作类型！\"}");
                    return;
            }

            // 返回结果
            if (success) {
                response.getWriter().write("{\"status\": \"success\", \"message\": \"" + message + "\"}");
            } else {
                response.getWriter().write("{\"status\": \"error\", \"message\": \"" + message + "\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"status\": \"error\", \"message\": \"服务器异常，请稍后再试！\"}");
        }
    }
}
