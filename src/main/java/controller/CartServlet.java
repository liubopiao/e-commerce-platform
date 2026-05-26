package controller;

import dto.Address;
import dto.Cart;
import service.CartService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@WebServlet("/CartServlet")
public class CartServlet extends HttpServlet {
    private CartService cartService = new CartService();

    /**
     * 处理购物车的GET请求 - 显示购物车页面
     * URL: /CartServlet (GET请求)
     * 功能：获取当前用户的购物车信息，计算总价，跳转到购物车页面
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. 初始化购物车物品列表
        List<Cart> cartItems = null;

        try {
            // 2. 从会话中获取当前登录用户信息
            HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");

            // 3. 用户未登录检查 - 跳转到登录页面
            if(user == null){
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return; // 提前返回，不再执行后续代码
            }

            // 4. 获取用户ID，用于查询该用户的购物车
            int userId = Integer.parseInt(user.get("userId"));

            // 5. 调用服务层获取购物车商品列表
            cartItems = cartService.getCartItems(userId);

        } catch (SQLException e) {
            // 6. 数据库异常处理
            throw new RuntimeException("获取购物车数据失败", e);
        }

        double totalPrice = cartService.calculateTotalPrice(cartItems);

        double shippingFee = 5.0;

        // 9. 计算应付总金额（商品总价 + 运费）
        double payableAmount = totalPrice + shippingFee;

        // 10. 将数据存入请求属性，供JSP页面使用
        request.setAttribute("cartItems", cartItems);      // 购物车商品列表
        request.setAttribute("totalPrice", totalPrice);    // 商品总价
        request.setAttribute("shippingFee", shippingFee);  // 运费
        request.setAttribute("payableAmount", payableAmount); // 应付总额

        // 11. 转发到购物车显示页面
        request.getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    /**
     * 处理购物车的POST请求 - 执行购物车操作
     * URL: /CartServlet (POST请求)
     * 功能：处理添加商品、更新数量、删除商品等操作，返回JSON响应
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        // 1. 设置响应内容类型为JSON，字符编码为UTF-8
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 2. 获取请求参数：操作类型和商品ID
        String action = request.getParameter("action");  // 操作类型：addItem, updateQuantity等
        String itemId = request.getParameter("itemId");  // 商品ID

        // 3. 调试日志：打印接收到的参数
        System.out.println("收到POST请求 - action: " + action + ", itemId: " + itemId);

        try {
            // 4. 根据action参数执行不同的购物车操作

            /******************* 添加商品到购物车 *******************/
            if ("addItem".equals(action)) {
                // 4.1 检查用户登录状态
                HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");
                if(user == null){
                    request.getRequestDispatcher("login.jsp").forward(request, response);
                    return;
                }

                // 4.2 获取请求参数
                int userId = Integer.parseInt(user.get("userId"));      // 用户ID
                int productId = Integer.parseInt(request.getParameter("itemId")); // 商品ID
                int quantity = Integer.parseInt(request.getParameter("quantity")); // 购买数量

                // 4.3 调用服务层添加商品
                cartService.addItem(userId, productId, quantity);

                // 4.4 返回成功JSON响应
                response.getWriter().write("{\"status\": \"success\", \"message\": \"商品已添加到购物车！\"}");

                /******************* 更新商品数量 *******************/
            } else if ("updateQuantity".equals(action)) {
                // 5.1 获取数量变化值（正数增加，负数减少）
                int delta = Integer.parseInt(request.getParameter("delta"));

                // 5.2 参数验证
                if (itemId == null || delta == 0) {
                    throw new IllegalArgumentException("参数不完整或非法！");
                }

                // 5.3 调用服务层更新数量
                cartService.updateQuantity(itemId, delta);

                // 5.4 返回成功响应
                response.getWriter().write("{\"status\": \"success\", \"message\": \"商品数量更新成功！\"}");

                /******************* 删除单个商品 *******************/
            } else if ("deleteItem".equals(action)) {
                // 6.1 参数验证
                if (itemId == null) {
                    throw new IllegalArgumentException("商品ID不能为空！");
                }

                // 6.2 调用服务层删除商品
                cartService.deleteItem(itemId);

                // 6.3 返回成功响应
                response.getWriter().write("{\"status\": \"success\", \"message\": \"商品删除成功！\"}");

                /******************* 移入收藏夹 *******************/
            } else if ("moveToFavorites".equals(action)) {
                // 7.1 参数验证
                if (itemId == null) {
                    throw new IllegalArgumentException("商品ID不能为空！");
                }

                // 7.2 调用服务层移入收藏夹
                cartService.moveToFavorites(itemId);

                // 7.3 返回成功响应
                response.getWriter().write("{\"status\": \"success\", \"message\": \"商品已移入收藏夹！\"}");

                /******************* 批量删除商品 *******************/
            } else if ("batchDeleteItems".equals(action)) {
                // 8.1 获取要删除的商品ID数组
                String[] itemIds = request.getParameterValues("itemIds");

                // 8.2 参数验证
                if (itemIds == null || itemIds.length == 0) {
                    throw new IllegalArgumentException("请选择要删除的商品！");
                }

                // 8.3 调用服务层批量删除
                cartService.batchDeleteItems(Arrays.asList(itemIds));

                // 8.4 返回成功响应
                response.getWriter().write("{\"status\": \"success\", \"message\": \"批量删除成功！\"}");

                /******************* 去结算 *******************/
            } else if ("checkout".equals(action)) {
                // 9. 处理结算逻辑
                handleCheckout(request, response);

                /******************* 未知操作 *******************/
            } else {
                // 10. 如果action参数不匹配任何已知操作
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400错误
                response.getWriter().write("{\"status\": \"error\", \"message\": \"未知操作！\"}");
            }

        } catch (IllegalArgumentException e) {
            // 11. 参数验证失败异常处理（返回400错误）
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");

        } catch (Exception e) {
            // 12. 其他异常处理（返回500错误）
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\": \"error\", \"message\": \"服务器内部错误，请稍后重试！\"}");
            e.printStackTrace(); // 在服务器日志中记录异常堆栈
        }
    }
    private void handleCheckout(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            HashMap<String,String> user =  (HashMap<String, String>) request.getSession().getAttribute("user");
            if(user==null){
                request.getRequestDispatcher("login.jsp").forward(request,response);
                return;
            }
            int userId = Integer.parseInt(user.get("userId"));// 从会话中获取用户ID
            // 获取购物车数据
            List<Cart> cartItems = cartService.getCartItems(userId);

            if (cartItems == null || cartItems.isEmpty()) {
                response.sendRedirect("/cart.jsp");
                return;
            }

            // 获取收货地址
            Address address = cartService.getDefaultAddress(userId);

            // 如果收货地址为空，提示用户添加地址
            if (address == null) {
                request.setAttribute("errorMessage", "未找到收货地址，请添加收货地址！");
                request.getRequestDispatcher("/cart.jsp").forward(request, response);
                return;
            }

            // 计算总价和运费
            double totalPrice = cartService.calculateTotalPrice(cartItems);
            double shippingFee = 5.0; // 示例：固定运费
            double payableAmount = totalPrice + shippingFee;

            // 设置数据到请求属性
            request.setAttribute("address", address);
            request.setAttribute("cartItems", cartItems);
            request.setAttribute("totalPrice", totalPrice);
            request.setAttribute("shippingFee", shippingFee);
            request.setAttribute("payableAmount", payableAmount);

            // 转发到结算页面
            request.getRequestDispatcher("/checkout.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "服务器内部错误，请稍后再试！");
        }
    }

}
