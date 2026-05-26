<%--
  商品收藏夹页面 (myFavorites.jsp)
  功能：显示用户收藏的商品列表
  访问路径：通过 /favorites?action=favorites 访问
--%>

<%-- 导入Java类 --%>
<%@ page import="java.util.HashMap" %>
<%@ page import="java.util.Objects" %>
<%@ page import="java.util.ArrayList" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%-- 导入JSTL核心标签库，用于循环显示商品 --%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <title>我的关注</title>  <%-- 页面标题 --%>
    <style>
        /* 商品图片样式：限制最大宽度和高度 */
        .img{
            max-width: 90%;
            max-height: 100px;
        }

        /* 搜索区域样式 */
        .search button{
            background-color: orange;
            height: 23px;
            width: 60px;
            border: none;
            border-radius: 5px;
        }
        .search input{
            height: 23px;
            width: 200px;
        }
        .search div{
            width: 60px;
        }
        .search{
            padding-right: 20px;
            width: 300px;
            display: flex;
            align-items: center;
        }

        /* 价格样式：灰色小字体 */
        .price{
            color: grey;
            font-size: 12px;
        }

        /* 商品描述样式：限制3行，超出显示省略号 */
        .product a p {
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 3; /* 限制为3行 */
            overflow: hidden;
            text-overflow: ellipsis;
            height: 75px;
        }

        /* 商品链接占满整个商品区域 */
        .product a{
            width: 100%;
        }

        /* 单个商品容器样式 */
        .product{
            width: 20%;           /* 每行显示5个商品 */
            min-width: 200px;     /* 最小宽度 */
            background-color: white;
            line-height: 25px;
            border-color: #6c757d;
            border-width: 1px;
        }

        /* 全局重置样式 */
        *{
            margin: 0;
            padding: 0;
        }

        /* 主体内容区域：商品列表容器 */
        .body{
            padding: 10px;
            min-width: 600px;
            display: flex;
            justify-content: left;  /* 左对齐 */
            flex-wrap: wrap;        /* 允许换行 */
            background-color: #f1f1f1;
        }

        /* 激活状态的导航标签 */
        .active{
            background-color: grey;
        }

        /* 顶部导航栏 */
        .top-nav{
            display: inline-flex;
            width: 100%;
            min-width: 600px;
            height: 50px;
            border-bottom: 1px solid;
            font-size: 16px;
            align-items: center;
            justify-content: space-between;  /* 左右两端对齐 */
        }

        /* 导航标签样式 */
        .nav-tab{
            width: 120px;
            height: 50px;
            line-height: 50px;
            text-align: center;
        }
        .nav-tab:hover{
            background-color: grey;  /* 鼠标悬停效果 */
        }

        /* 网站Logo样式 */
        .logo{
            display: inline-flex;
            font-size: 24px;
            width: 120px;
            height: 50px;
            justify-content: center;
            align-items: center;
            text-align: center;
            background-color: orange;
            font-weight: bolder;
        }

        /* 链接通用样式 */
        a{
            display: inline-block;
            text-decoration: none;
            color: inherit;
            cursor: default;
            outline: none;
        }
    </style>
</head>
<body>
<%-- ==================== 顶部导航栏 ==================== --%>
<div class="top-nav">
    <%-- 左侧导航区域 --%>
    <div style="display: flex">
        <%-- 网站Logo，点击返回首页 --%>
        <a class="logo" href="${pageContext.request.contextPath}/index">秒购</a>

        <%-- 导航菜单项 --%>
        <a class="nav-tab" href="${pageContext.request.contextPath}/index">推荐商品</a>
        <a class="nav-tab" href="${pageContext.request.contextPath}/OrderServlet" target="_blank">订单管理</a>
        <a class="nav-tab" href="${pageContext.request.contextPath}/CartServlet" target="_blank">购物车</a>
        <a class="nav-tab" href="${pageContext.request.contextPath}/myPage.jsp" target="_blank">我的</a>

        <%-- 当前页面：我的关注/收藏夹 --%>
        <a class="nav-tab" href="${pageContext.request.contextPath}/favorites?action=favorites">我的关注</a>

        <%--
          JSP脚本：检查用户角色，动态显示管理菜单
          功能：只有管理员(roleId=1)才能看到"商品管理"链接
        --%>
        <%
            // 从session中获取用户信息
            HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");
            int userRole = 0;  // 默认角色为0（普通用户）

            if(user == null){
                // 用户未登录，userRole保持为0
            } else {
                // 用户已登录，获取角色ID
                userRole = Integer.parseInt(user.get("roleId"));
            }
        %>

        <%--
          商品管理链接：只有管理员可见
          display属性：roleId=1时显示，否则隐藏
        --%>
        <a style="display: <%=userRole==1?"inline-block":"none"%>"
           class="nav-tab"
           href="${pageContext.request.contextPath}/manageProducts.jsp"
           target="_blank">商品管理</a>
    </div>

    <%-- 右侧搜索区域 --%>
    <div class="search">
        <div>搜索：</div>
        <label>
            <input type="text" value="" name="search"/>
        </label>
        <button>搜索</button>
    </div>
</div>

<%-- ==================== 商品展示区域 ==================== --%>
<div class="body">
    <%--
      使用JSTL的forEach标签循环显示收藏的商品
      ${favorites}：从request作用域获取的商品列表
      ${product}：循环中的当前商品对象
    --%>
    <c:forEach var="product" items="${favorites}">
        <%-- 单个商品容器 --%>
        <div class="product">
                <%--
                  商品链接：点击跳转到商品详情页
                  /productDetail?pid=${product.pid}：传递商品ID参数
                --%>
            <a href="${pageContext.request.contextPath}/productDetail?pid=${product.pid}">
                    <%-- 商品名称 --%>
                <h4>${product.name}</h4>

                    <%-- 商品图片 --%>
                <img class="img" src="${product.image}" alt="商品图片">

                    <%-- 商品价格 --%>
                <div class="price">价格：${product.price}</div>

                    <%-- 商品描述（限制3行） --%>
                <p>${product.description}</p>
            </a>
        </div>
    </c:forEach>
</div>
</body>
</html>