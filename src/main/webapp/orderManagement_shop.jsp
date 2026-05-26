<%@ page import="dto.Shop" %>
<%@ page import="java.util.HashMap" %>
<%@ page import="java.util.List" %>
<%@ page import="dto.Order" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 检查用户是否登录且是店铺角色
    if (session.getAttribute("user") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    HashMap<String, String> user = (HashMap<String, String>) session.getAttribute("user");
    String roleId = user.get("roleId");

    // 检查是否是店铺角色
    if (!"3".equals(roleId)) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }

    Shop shop = (Shop) session.getAttribute("shop");
    List<Order> orders = (List<Order>) request.getAttribute("orders");
%>

<html>
<head>
    <title>店铺订单管理 - 秒购</title>
    <style>
        * {
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            margin: 0;
            padding: 0;
            background-color: #f5f5f5;
        }

        .header {
            background-color: #ff5000;
            color: white;
            padding: 10px;
            text-align: center;
        }

        .sidebar {
            width: 200px;
            background-color: #fff;
            position: fixed;
            height: 100%;
            overflow: auto;
            box-shadow: 2px 0 5px rgba(0,0,0,0.1);
        }

        .sidebar a {
            display: block;
            color: black;
            padding: 16px;
            text-decoration: none;
            border-bottom: 1px solid #eee;
        }

        .sidebar a.active {
            background-color: #ff5000;
            color: white;
        }

        .sidebar a:hover:not(.active) {
            background-color: #ff7a33;
            color: white;
        }

        .content {
            margin-left: 200px;
            padding: 20px;
            min-height: 100vh;
        }

        .page-title {
            margin-bottom: 20px;
            color: #333;
            border-bottom: 2px solid #ff5000;
            padding-bottom: 10px;
        }

        .order-table {
            width: 100%;
            border-collapse: collapse;
            background-color: white;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }

        .order-table th {
            background-color: #f8f9fa;
            padding: 12px;
            text-align: left;
            border-bottom: 2px solid #dee2e6;
            font-weight: bold;
            color: #495057;
        }

        .order-table td {
            padding: 12px;
            border-bottom: 1px solid #dee2e6;
        }

        .order-table tr:hover {
            background-color: #f8f9fa;
        }

        .status-badge {
            display: inline-block;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 12px;
            font-weight: bold;
        }

        .status-submitted {
            background-color: #fff3cd;
            color: #856404;
        }

        .status-ready {
            background-color: #d1ecf1;
            color: #0c5460;
        }

        .status-shipped {
            background-color: #d4edda;
            color: #155724;
        }

        .status-received {
            background-color: #cce5ff;
            color: #004085;
        }

        .status-evaluated {
            background-color: #e2e3e5;
            color: #383d41;
        }

        .status-cancelled {
            background-color: #f8d7da;
            color: #721c24;
        }

        .btn {
            padding: 6px 12px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 14px;
            margin: 2px;
        }

        .btn-primary {
            background-color: #ff5000;
            color: white;
        }

        .btn-primary:hover {
            background-color: #ff6a33;
        }

        .btn-secondary {
            background-color: #6c757d;
            color: white;
        }

        .btn-secondary:hover {
            background-color: #5a6268;
        }

        .btn-sm {
            padding: 4px 8px;
            font-size: 12px;
        }

        .no-orders {
            text-align: center;
            padding: 40px 20px;
            background-color: white;
            border-radius: 4px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }

        .no-orders p {
            color: #6c757d;
            margin: 10px 0;
        }

        .shop-info {
            background-color: white;
            padding: 15px;
            border-radius: 4px;
            margin-bottom: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }

        .shop-name {
            font-size: 18px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
        }

        .shop-id {
            color: #6c757d;
            font-size: 14px;
        }
    </style>
</head>

<body>
<div class="header">
    <h1>店铺订单管理 - 秒购</h1>
</div>

<div class="sidebar">
    <a href="${pageContext.request.contextPath}/index.jsp">返回主页</a>
    <a href="${pageContext.request.contextPath}/myShop.jsp">我的店铺</a>
    <a href="${pageContext.request.contextPath}/manageProducts.jsp">商品管理</a>
    <a href="${pageContext.request.contextPath}/orderManagement_shop.jsp" class="active">店铺订单</a>
    <a href="${pageContext.request.contextPath}/logout" id="logoutLink">退出登录</a>
</div>

<div class="content">
    <% if (shop != null) { %>
    <div class="shop-info">
        <div class="shop-name"><%= shop.getShopName() %></div>
        <div class="shop-id">店铺ID: <%= shop.getShopId() %></div>
    </div>
    <% } %>

    <h2 class="page-title">订单管理</h2>

    <% if (orders != null && !orders.isEmpty()) { %>
    <table class="order-table">
        <thead>
        <tr>
            <th>订单号</th>
            <th>用户ID</th>
            <th>订单金额</th>
            <th>订单状态</th>
            <th>收货地址</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <% for (Order order : orders) {
            // 根据数据库支持的6种状态设置CSS类
            String status = order.getStatus();
            String statusClass = "";

            // 使用数据库实际支持的状态值
            if ("已提交".equals(status)) {
                statusClass = "status-submitted";
            } else if ("待发货".equals(status)) {
                statusClass = "status-ready";
            } else if ("已发货".equals(status)) {
                statusClass = "status-shipped";
            } else if ("已收货".equals(status)) {
                statusClass = "status-received";
            } else if ("已取消".equals(status)) {
                statusClass = "status-cancelled";
            } else if ("已评价".equals(status)) {
                statusClass = "status-evaluated";
            }
        %>
        <tr>
            <td><%= order.getOrderId() %></td>
            <td><%= order.getUserId() %></td>
            <td>¥<%= order.getTotalPrice() != null ? String.format("%.2f", order.getTotalPrice()) : "0.00" %></td>
            <td>
                <span class="status-badge <%= statusClass %>"><%= order.getStatus() %></span>
            </td>
            <td><%= order.getAddress() != null ? order.getAddress() : "暂无地址" %></td>
            <td>
                <%
                    // 根据实际数据库状态显示操作按钮
                    // 只有"已提交"状态可以"确认订单"（变为"待发货"）
                    // 只有"待发货"状态可以"发货"（变为"已发货"）
                    if ("已提交".equals(status)) {
                %>
                <button class="btn btn-primary btn-sm" onclick="confirmOrder(<%= order.getOrderId() %>)">确认订单</button>
                <% } else if ("待发货".equals(status)) { %>
                <button class="btn btn-primary btn-sm" onclick="shipOrder(<%= order.getOrderId() %>)">发货</button>
                <% } %>
                <button class="btn btn-secondary btn-sm" onclick="viewOrderDetails(<%= order.getOrderId() %>)">详情</button>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } else { %>
    <div class="no-orders">
        <h3>暂无订单</h3>
        <p>您的店铺还没有收到任何订单</p>
        <p>请继续推广您的商品！</p>
    </div>
    <% } %>
</div>

<script>
    // 确认订单（将状态从"已提交"改为"待发货"）
    function confirmOrder(orderId) {
        if (confirm("确认处理此订单吗？订单状态将变为'待发货'。")) {
            updateOrderStatus(orderId, "confirm");
        }
    }

    // 发货（将状态从"待发货"改为"已发货"）
    function shipOrder(orderId) {
        if (confirm("确认发货吗？订单状态将变为'已发货'。")) {
            updateOrderStatus(orderId, "ship");
        }
    }

    // 更新订单状态
    function updateOrderStatus(orderId, action) {
        var xhr = new XMLHttpRequest();
        xhr.open('PUT', 'ShopOrderServlet?orderId=' + orderId + '&action=' + action, true);
        xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');

        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                if (xhr.status === 200) {
                    try {
                        var response = JSON.parse(xhr.responseText);
                        if (response.success) {
                            alert(response.message);
                            window.location.reload();
                        } else {
                            alert("操作失败: " + (response.message || "未知错误"));
                        }
                    } catch (e) {
                        alert("服务器响应格式错误");
                    }
                } else {
                    alert("请求失败，状态码: " + xhr.status);
                }
            }
        };

        xhr.onerror = function() {
            alert("网络错误，请检查连接");
        };

        xhr.send();
    }

    // 查看订单详情
    function viewOrderDetails(orderId) {
        window.open('ShopOrderDetailsServlet?orderId=' + orderId, '_blank');
    }

    // 登出确认
    document.getElementById('logoutLink').addEventListener('click', function(e) {
        if (!confirm('确定要退出登录吗？')) {
            e.preventDefault();
        }
    });

    // 响应式处理
    window.addEventListener('resize', function() {
        if (window.innerWidth <= 768) {
            document.querySelector('.sidebar').style.position = 'relative';
            document.querySelector('.content').style.marginLeft = '0';
        } else {
            document.querySelector('.sidebar').style.position = 'fixed';
            document.querySelector('.content').style.marginLeft = '200px';
        }
    });
</script>
</body>
</html>