<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>选择注册</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f5f5f5;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
            margin: 0;
        }

        .container {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            text-align: center;
        }

        h1 {
            color: #333;
            margin-bottom: 30px;
        }

        .nav-tab {
            display: block;
            width: 300px;
            margin: 15px auto;
            padding: 15px 20px;
            text-decoration: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: bold;
            transition: all 0.3s;
        }

        .user-btn {
            background-color: #4CAF50;
            color: white;
            border: 2px solid #4CAF50;
        }

        .user-btn:hover {
            background-color: #45a049;
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(76, 175, 80, 0.3);
        }

        .shop-btn {
            background-color: #2196F3;
            color: white;
            border: 2px solid #2196F3;
        }

        .shop-btn:hover {
            background-color: #1976D2;
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(33, 150, 243, 0.3);
        }

        .return-btn {
            background-color: #f8f9fa;
            color: #333;
            border: 2px solid #dee2e6;
            margin-top: 30px;
        }

        .return-btn:hover {
            background-color: #e9ecef;
            transform: translateY(-2px);
        }

        .divider {
            margin: 20px 0;
            color: #999;
            font-size: 14px;
        }
    </style>
</head>
<body>
<div class="container">
    <h1>请选择注册类型</h1>

    <a class="nav-tab user-btn" href="${pageContext.request.contextPath}/registerUser.jsp" target="_blank">
        注册成为用户
    </a>

    <div class="divider">或</div>

    <a class="nav-tab shop-btn" href="${pageContext.request.contextPath}/registerShop.jsp" target="_blank">
        注册成为店铺
    </a>

    <a class="nav-tab return-btn" href="${pageContext.request.contextPath}/login.jsp" target="_blank">
        返回登录
    </a>
</div>
</body>
</html>
