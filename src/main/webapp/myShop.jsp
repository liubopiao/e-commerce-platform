<%@ page import="dto.Shop" %>
<%@ page import="java.util.HashMap" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 检查用户是否登录
    if (session.getAttribute("user") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    // 获取用户信息和店铺信息
    HashMap<String, String> user = (HashMap<String, String>) session.getAttribute("user");
    Shop shop = (Shop) session.getAttribute("shop");
    String userRole = user.get("roleId");
    boolean isShopOwner = "3".equals(userRole);
%>

<html>
<head>
    <title>我的店铺 - 秒购</title>
</head>
<style>
    *{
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
    }
    .sidebar a {
        display: block;
        color: black;
        padding: 16px;
        text-decoration: none;
    }
    .sidebar a.active {
        background-color: #ff5000;
        color: white;
    }
    .sidebar a:hover:not(.active) {
        background-color: #555;
        color: white;
    }
    .content {
        margin-left: 200px;
        padding: 20px;
    }
    .shop-info {
        background-color: #fff;
        padding: 20px;
        border-bottom: 1px solid #e5e5e5;
        margin-bottom: 20px;
    }
    .shop-info h2 {
        color: #333;
        margin-top: 0;
        border-bottom: 2px solid #ff5000;
        padding-bottom: 10px;
    }
    .info-row {
        margin: 10px 0;
        display: flex;
    }
    .info-label {
        font-weight: bold;
        color: #666;
        min-width: 100px;
    }
    .info-value {
        color: #333;
    }
    .action-buttons {
        margin-top: 20px;
        text-align: center;
    }
    .btn {
        padding: 10px 20px;
        border: none;
        border-radius: 4px;
        cursor: pointer;
        font-size: 14px;
        margin: 0 5px;
    }
    .btn-primary {
        background-color: #ff5000;
        color: white;
    }
    .btn-primary:hover {
        background-color: #ff6a33;
    }
    .no-shop {
        text-align: center;
        padding: 40px 20px;
        background-color: #fff;
        border-radius: 4px;
    }
    .role-warning {
        background-color: #fff3cd;
        border: 1px solid #ffeaa7;
        color: #856404;
        padding: 15px;
        border-radius: 4px;
        margin-bottom: 20px;
        text-align: center;
    }
</style>

<body>
<div class="header">
    <h1>我的店铺 - 秒购</h1>
</div>

<div class="sidebar">
    <a href="${pageContext.request.contextPath}/index.jsp">返回主页</a>
    <a href="${pageContext.request.contextPath}/myShop.jsp" class="active">我的店铺</a>

    <% if (isShopOwner && shop != null) { %>
    <a href="${pageContext.request.contextPath}/manageProducts.jsp">商品管理</a>
    <a href="${pageContext.request.contextPath}/OrderServlet?viewType=shop">店铺订单</a>
    <a href="${pageContext.request.contextPath}/OrderServlet?viewType=user" target="_blank">我的订单</a>
    <a href="${pageContext.request.contextPath}/CartServlet" target="_blank">我的购物车</a>
    <a href="${pageContext.request.contextPath}/logout" id="logoutLink">退出登录</a>
    <% } %>

</div>

<div class="content">
    <%
        if (!isShopOwner) {
    %>
    <div class="role-warning">
        <h3>您不是店铺商家</h3>
        <p>当前角色：普通用户（ID: <%= userRole %>）</p>
        <p>如果您想开店，请联系管理员升级为店铺商家角色</p>
    </div>
    <%
    } else if (shop == null) {
    %>
    <div class="no-shop">
        <h2>您还没有创建店铺</h2>
        <p>请先创建一个店铺，开始您的电商之旅</p>
        <button class="btn btn-primary" onclick="location.href='${pageContext.request.contextPath}/registerShop.jsp'">
            立即创建店铺
        </button>
    </div>
    <%
    } else {
    %>
    <div class="shop-info">
        <h2>店铺基本信息</h2>
        <div class="info-row">
            <span class="info-label">店铺ID:</span>
            <span class="info-value"><%= shop.getShopId() %></span>
        </div>
        <div class="info-row">
            <span class="info-label">店铺名称:</span>
            <span class="info-value"><%= shop.getShopName() %></span>
        </div>
        <div class="info-row">
            <span class="info-label">联系人:</span>
            <span class="info-value"><%= shop.getContactPerson() %></span>
        </div>
        <div class="info-row">
            <span class="info-label">性别:</span>
            <span class="info-value"><%= shop.getGender() %></span>
        </div>
    </div>

    <div class="shop-info">
        <h2>联系信息</h2>
        <div class="info-row">
            <span class="info-label">联系电话:</span>
            <span class="info-value"><%= shop.getContactPhone() %></span>
        </div>
    </div>

    <div class="shop-info">
        <h2>地址信息</h2>
        <div class="info-row">
            <span class="info-label">省份:</span>
            <span class="info-value"><%= shop.getProvince() %></span>
        </div>
        <div class="info-row">
            <span class="info-label">地区:</span>
            <span class="info-value"><%= shop.getDistrict() %></span>
        </div>
        <div class="info-row">
            <span class="info-label">详细地址:</span>
            <span class="info-value"><%= shop.getDetailAddress() %></span>
        </div>
    </div>

<%--    <div class="action-buttons">--%>
<%--        <button class="btn btn-primary" onclick="location.href='${pageContext.request.contextPath}/editShopInfo.jsp'">--%>
<%--            编辑店铺信息--%>
<%--        </button>--%>
<%--        <button class="btn btn-primary" onclick="location.href='${pageContext.request.contextPath}/productManage.jsp'">--%>
<%--            管理商品--%>
<%--        </button>--%>
<%--    </div>--%>
    <%
        }
    %>
</div>

<script>
    // 登出链接确认
    document.getElementById('logoutLink').addEventListener('click', function(e) {
        if (!confirm('确定要退出登录吗？')) {
            e.preventDefault();
        }
    });
</script>
</body>
</html>