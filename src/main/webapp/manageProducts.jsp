<%--<%@ page import="java.util.ArrayList" %>--%>
<%--<%@ page import="java.util.HashMap" %>--%>
<%--<%@ page import="Product.ProductDao" %>--%>
<%--<%@ page import="dto.Shop" %>--%>
<%--<%@ page contentType="text/html;charset=UTF-8" language="java" %>--%>
<%--<html>--%>
<%--<head>--%>
<%--    <title>管理商品</title>--%>
<%--    <style>--%>
<%--        body {--%>
<%--            font-family: Arial, sans-serif;--%>
<%--            background-color: #f4f4f4;--%>
<%--            margin: 0;--%>
<%--            padding: 0;--%>
<%--        }--%>
<%--        .container {--%>
<%--            width: 80%;--%>
<%--            margin: auto;--%>
<%--            overflow: hidden;--%>
<%--            padding: 20px;--%>
<%--            background-color: #fff;--%>
<%--            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);--%>
<%--            border-radius: 8px;--%>
<%--        }--%>
<%--        h1 {--%>
<%--            text-align: center;--%>
<%--            color: #333;--%>
<%--            margin-bottom: 20px;--%>
<%--        }--%>
<%--        form {--%>
<%--            background: #f9f9f9;--%>
<%--            padding: 20px;--%>
<%--            border-radius: 8px;--%>
<%--            margin-bottom: 20px;--%>
<%--            border: 1px solid #ddd;--%>
<%--        }--%>
<%--        label {--%>
<%--            display: block;--%>
<%--            margin-bottom: 5px;--%>
<%--            font-weight: bold;--%>
<%--        }--%>
<%--        input[type="text"],--%>
<%--        input[type="number"],--%>
<%--        textarea {--%>
<%--            width: 100%;--%>
<%--            padding: 10px;--%>
<%--            margin-bottom: 10px;--%>
<%--            border: 1px solid #ccc;--%>
<%--            border-radius: 4px;--%>
<%--        }--%>
<%--        button {--%>
<%--            background: #007bff;--%>
<%--            color: #fff;--%>
<%--            padding: 10px 20px;--%>
<%--            border: none;--%>
<%--            border-radius: 4px;--%>
<%--            cursor: pointer;--%>
<%--            margin-top: 10px;--%>
<%--        }--%>
<%--        button:hover {--%>
<%--            background: #0056b3;--%>
<%--        }--%>
<%--        table {--%>
<%--            width: 100%;--%>
<%--            border-collapse: collapse;--%>
<%--            margin-top: 20px;--%>
<%--        }--%>
<%--        th, td {--%>
<%--            padding: 12px;--%>
<%--            text-align: left;--%>
<%--            border-bottom: 1px solid #ddd;--%>
<%--        }--%>
<%--        th {--%>
<%--            background-color: #007bff;--%>
<%--            color: #fff;--%>
<%--            font-weight: bold;--%>
<%--        }--%>
<%--        tr:hover {--%>
<%--            background-color: #f5f5f5;--%>
<%--        }--%>
<%--        .btn-delete {--%>
<%--            background: #dc3545;--%>
<%--            color: #fff;--%>
<%--            padding: 5px 10px;--%>
<%--            border: none;--%>
<%--            border-radius: 4px;--%>
<%--            cursor: pointer;--%>
<%--            margin-left: 10px;--%>
<%--        }--%>
<%--        .btn-delete:hover {--%>
<%--            background: #c82333;--%>
<%--        }--%>
<%--        .btn-edit {--%>
<%--            background: #28a745;--%>
<%--            color: #fff;--%>
<%--            padding: 5px 10px;--%>
<%--            border: none;--%>
<%--            border-radius: 4px;--%>
<%--            cursor: pointer;--%>
<%--        }--%>
<%--        .btn-edit:hover {--%>
<%--            background: #218838;--%>
<%--        }--%>
<%--    </style>--%>
<%--</head>--%>
<%--<body>--%>
<%--<h1>管理商品</h1>--%>
<%--<%--%>
<%--    HashMap<String,String> user =  (HashMap<String, String>) request.getSession().getAttribute("user");--%>
<%--    if(user==null){--%>
<%--        request.getRequestDispatcher("login.jsp").forward(request,response);--%>
<%--        return;--%>
<%--    }--%>
<%--    int userId = Integer.parseInt(user.get("userId"));// 从会话中获取用户ID--%>
<%--    String roleId = user.get("roleId");// 从会话中获取角色ID--%>
<%--%>--%>
<%--<!-- 增加商品的表单 -->--%>
<%--<form action="${pageContext.request.contextPath}/favorites" method="get">--%>
<%--    <input type="hidden" name="action" value="add">--%>
<%--    <input type="hidden" id="userId" name="userId" value="<%=userId%>">--%>
<%--    <label for="productName">商品名称:</label>--%>
<%--    <input type="text" id="productName" name="productName" required><br>--%>
<%--    <label for="productDescription">商品描述:</label>--%>
<%--    <textarea id="productDescription" name="productDescription" required></textarea><br>--%>
<%--    <label for="price">价格:</label>--%>
<%--    <input type="number" id="price" name="price" required><br>--%>
<%--    <label for="image">图片:</label>--%>
<%--    <input type="text" id="image" name="image" required><br>--%>
<%--    <label for="stockQuantity">库存数量:</label>--%>
<%--    <input type="number" id="stockQuantity" name="stockQuantity" required><br>--%>
<%--    <button type="submit">增加商品</button>--%>
<%--</form>--%>

<%--<!-- 商品列表 -->--%>
<%--<%--%>

<%--    ProductDao productDao = new ProductDao();--%>

<%--    ArrayList<HashMap<String, String>> productsList=null;--%>
<%--    if ("3".equals(roleId)) {--%>
<%--        // 获取店铺信息--%>
<%--        Shop shop = (Shop) session.getAttribute("shop");--%>
<%--        if (shop == null) {--%>
<%--            response.sendRedirect("login.jsp");--%>
<%--            return;--%>
<%--        }--%>
<%--        // 获取ID--%>
<%--        int shopUserId = shop.getUserId();--%>
<%--        productsList = productDao.getProductsByShopUserId(shopUserId);--%>
<%--    }else if("1".equals(roleId)){--%>
<%--        productsList = productDao.connectToDatabase();--%>
<%--    }--%>

<%--%>--%>
<%--<h2>商品列表</h2>--%>
<%--<table border="1">--%>
<%--    <tr>--%>
<%--        <th>商品ID</th>--%>
<%--        <th>商品名称</th>--%>
<%--        <th>商品描述</th>--%>
<%--        <th>价格</th>--%>
<%--        <th>图片</th>--%>
<%--        <th>库存数量</th>--%>
<%--        <th>操作</th>--%>
<%--    </tr>--%>
<%--    <% for (HashMap<String, String> product : productsList) { %>--%>
<%--    <tr>--%>
<%--        <td><%= product.get("pid") %></td>--%>
<%--        <td><%= product.get("name") %></td>--%>
<%--        <td><%= product.get("description") %></td>--%>
<%--        <td><%= product.get("price") %></td>--%>
<%--        <td><%= product.get("image") %></td>--%>
<%--        <td><%= product.get("total") %></td>--%>

<%--        <td>--%>
<%--            <form action="${pageContext.request.contextPath}/favorites" method="get">--%>
<%--                <input type="hidden" name="action" value="delete">--%>
<%--                <input type="hidden" name="productId" value="<%= product.get("pid") %>">--%>
<%--                <button type="submit">删除</button>--%>
<%--            </form>--%>
<%--        </td>--%>
<%--    </tr>--%>
<%--    <% } %>--%>
<%--</table>--%>


<%--</body>--%>
<%--</html>--%>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.HashMap" %>
<%@ page import="Product.ProductDao" %>
<%@ page import="dto.Shop" %>
<%@ page import="dao.ShopDao" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>管理商品</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f4f4f4;
            margin: 0;
            padding: 0;
        }
        .container {
            width: 80%;
            margin: auto;
            overflow: hidden;
            padding: 20px;
            background-color: #fff;
            box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
            border-radius: 8px;
        }
        h1 {
            text-align: center;
            color: #333;
            margin-bottom: 20px;
        }
        .role-info {
            background-color: #e9ecef;
            padding: 10px 15px;
            border-radius: 5px;
            margin-bottom: 20px;
            border-left: 4px solid #007bff;
        }
        form {
            background: #f9f9f9;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
            border: 1px solid #ddd;
        }
        label {
            display: block;
            margin-bottom: 5px;
            font-weight: bold;
        }
        input[type="text"],
        input[type="number"],
        textarea,
        select {
            width: 100%;
            padding: 10px;
            margin-bottom: 10px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }
        .readonly-field {
            background-color: #f8f9fa;
            border: 1px solid #ced4da;
            color: #495057;
            cursor: not-allowed;
        }
        button {
            background: #007bff;
            color: #fff;
            padding: 10px 20px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            margin-top: 10px;
        }
        button:hover {
            background: #0056b3;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background-color: #007bff;
            color: #fff;
            font-weight: bold;
        }
        tr:hover {
            background-color: #f5f5f5;
        }
        .btn-delete {
            background: #dc3545;
            color: #fff;
            padding: 5px 10px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            margin-left: 10px;
        }
        .btn-delete:hover {
            background: #c82333;
        }
        .btn-edit {
            background: #28a745;
            color: #fff;
            padding: 5px 10px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
        }
        .btn-edit:hover {
            background: #218838;
        }
        .shop-tag {
            display: inline-block;
            background-color: #e9ecef;
            padding: 2px 8px;
            border-radius: 3px;
            font-size: 12px;
            color: #495057;
            margin-right: 5px;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>管理商品</h1>
    <%
        HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");
        if(user == null){
            request.getRequestDispatcher("login.jsp").forward(request,response);
            return;
        }
        int userId = Integer.parseInt(user.get("userId"));
        String roleId = user.get("roleId");
        String roleName = "";

        if ("1".equals(roleId)) {
            roleName = "管理员";
        } else if ("3".equals(roleId)) {
            roleName = "店铺";
        }

        Shop currentShop = null;
        if ("3".equals(roleId)) {
            currentShop = (Shop) session.getAttribute("shop");
        }
    %>

    <div class="role-info">
        当前角色：<strong><%= roleName %></strong>
        <% if (currentShop != null) { %>
        | 店铺：<strong><%= currentShop.getShopName() %></strong> (ID: <%= currentShop.getShopId() %>)
        <% } %>
    </div>

    <!-- 增加商品的表单 -->
    <form action="${pageContext.request.contextPath}/favorites" method="get">
        <h3>增加新商品</h3>
        <input type="hidden" name="action" value="add">
        <input type="hidden" id="userId" name="userId" value="<%=userId%>">

        <!-- 店铺信息（根据角色显示不同） -->
        <% if ("3".equals(roleId) && currentShop != null) { %>
        <!-- 店铺角色：显示店铺信息（只读） -->
        <div style="background: #e9ecef; padding: 10px; border-radius: 4px; margin-bottom: 10px;">
            <strong>店铺信息：</strong><br>
            店铺名称：<span style="color: #007bff;"><%= currentShop.getShopName() %></span><br>
            店铺ID：<span style="color: #28a745;"><%= currentShop.getShopId() %></span>
        </div>
        <input type="hidden" name="shopId" value="<%= currentShop.getShopId() %>">
        <input type="hidden" name="shopName" value="<%= currentShop.getShopName() %>">

        <% } else if ("1".equals(roleId)) { %>
        <!-- 管理员角色：可以选择所有店铺 -->
        <label for="shopSelect">选择店铺:</label>
        <select id="shopSelect" name="shopId" required>
            <option value="">请选择店铺</option>
            <%
                // 加载所有店铺供管理员选择
                ShopDao shopDao = new ShopDao();
                List<Shop> allShops = shopDao.getAllShops();
                for (Shop shop : allShops) {
            %>
            <option value="<%= shop.getShopId() %>"><%= shop.getShopName() %> (ID: <%= shop.getShopId() %>)</option>
            <% } %>
        </select><br>
        <% } %>

        <label for="productName">商品名称:</label>
        <input type="text" id="productName" name="productName" required maxlength="20"><br>

        <label for="productDescription">商品描述:</label>
        <textarea id="productDescription" name="productDescription" required></textarea><br>

        <label for="price">价格:</label>
        <input type="number" id="price" name="price" required min="0" step="0.01"><br>

        <label for="image">图片URL:</label>
        <input type="text" id="image" name="image" required placeholder="例如：/images/product.jpg"><br>

        <label for="stockQuantity">库存数量:</label>
        <input type="number" id="stockQuantity" name="stockQuantity" required min="0"><br>

        <button type="submit">增加商品</button>
    </form>

    <!-- 商品列表 -->
    <%
        ProductDao productDao = new ProductDao();
        ArrayList<HashMap<String, String>> productsList = null;

        if ("3".equals(roleId)) {
            // 店铺角色：显示本店铺的商品
            if (currentShop == null) {
                response.sendRedirect("login.jsp");
                return;
            }
            int shopUserId = currentShop.getUserId();
            productsList = productDao.getProductsByShopUserId(shopUserId);

        } else if ("1".equals(roleId)) {
            // 管理员：显示所有商品（需要包含店铺信息）
            productsList = productDao.connectToDatabase();

            // 为每个商品添加店铺信息
            ShopDao shopDao = new ShopDao();
            for (HashMap<String, String> product : productsList) {
                int productUserId = Integer.parseInt(product.get("uid"));
                Shop productShop = shopDao.getShopByUserId(productUserId);
                if (productShop != null) {
                    product.put("shopId", String.valueOf(productShop.getShopId()));
                    product.put("shopName", productShop.getShopName());
                } else {
                    product.put("shopId", "0");
                    product.put("shopName", "个人商品");
                }
            }
        }
    %>

    <h2>商品列表
        <% if ("3".equals(roleId)) { %>
        <small style="font-size: 14px; color: #666;">（本店铺商品）</small>
        <% } else { %>
        <small style="font-size: 14px; color: #666;">（全部商品）</small>
        <% } %>
    </h2>

    <% if (productsList == null || productsList.isEmpty()) { %>
    <div style="text-align: center; padding: 20px; color: #666;">
        <h3>暂无商品</h3>
        <p>还没有商品数据</p>
    </div>
    <% } else { %>
    <table border="1">
        <tr>
            <th>商品ID</th>
            <th>商品名称</th>
            <th>商品描述</th>
            <th>价格</th>
            <th>图片</th>
            <th>库存</th>
            <% if (!"3".equals(roleId)) { %>
            <th>所属店铺</th>
            <th>店铺ID</th>
            <% } %>
            <th>操作</th>
        </tr>
        <% for (HashMap<String, String> product : productsList) { %>
        <tr>
            <td><%= product.get("pid") %></td>
            <td><%= product.get("name") %></td>
            <td><%= product.get("description") %></td>
            <td>¥<%= product.get("price") %></td>
            <td>
                <% if (product.get("image") != null && !product.get("image").isEmpty()) { %>
                <img src="<%= product.get("image") %>" style="max-width: 60px; max-height: 60px;" alt="商品图片">
                <% } else { %>
                无图片
                <% } %>
            </td>
            <td><%= product.get("total") %></td>

            <!-- 非店铺角色显示店铺信息 -->
            <% if (!"3".equals(roleId)) { %>
            <td>
                <span class="shop-tag"><%= product.get("shopName") %></span>
            </td>
            <td><%= product.get("shopId") %></td>
            <% } %>

            <td>
                <%
                    boolean canDelete = false;
                    if ("3".equals(roleId)) {
                        // 店铺只能删除自己的商品
                        canDelete = currentShop != null &&
                                String.valueOf(currentShop.getUserId()).equals(product.get("uid"));
                    } else if ("1".equals(roleId)) {
                        // 管理员可以删除所有商品
                        canDelete = true;
                    }
                %>

                <% if (canDelete) { %>
                <form action="${pageContext.request.contextPath}/favorites" method="get" style="display: inline;">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="productId" value="<%= product.get("pid") %>">
                    <button type="submit" class="btn-delete" onclick="return confirm('确定要删除这个商品吗？')">删除</button>
                </form>
<%--                <button class="btn-edit" onclick="editProduct(<%= product.get("pid") %>)">编辑</button>--%>
                <% } else { %>
                <span style="color: #999; font-size: 12px;">无权操作</span>
                <% } %>
            </td>
        </tr>
        <% } %>
    </table>
    <% } %>
</div>

<script>
    <%--function editProduct(productId) {--%>
    <%--    // 跳转到编辑页面--%>
    <%--    window.location.href = '${pageContext.request.contextPath}/editProduct.jsp?pid=' + productId;--%>
    <%--}--%>

    // 如果是店铺角色，在表单加载时自动填充店铺信息
    document.addEventListener('DOMContentLoaded', function() {
        <% if ("3".equals(roleId) && currentShop != null) { %>
        console.log('当前店铺：<%= currentShop.getShopName() %>');
        <% } %>
    });
</script>
</body>
</html>