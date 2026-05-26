<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>登录</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f5f5f5; /* 背景颜色 */
            margin: 0;
            padding: 20px;
        }
        .login-container {
            width: 300px;
            margin: 100px auto; /* 水平居中 */
            padding: 20px;
            background-color: #ffffff; /* 表单背景颜色 */
            border-radius: 8px; /* 圆角边框 */

        }
        .login-container h2 {
            color: #ff6600; /* 标题颜色 */
            text-align: center; /* 文本居中 */
        }
        .login-container label {
            display: block; /* 标签显示为块级元素 */
            margin-bottom: 5px;
            color: #666666; /* 文本颜色 */
        }
        .login-container input[type="text"],
        .login-container input[type="password"] {
            width: 100%; /* 输入框宽度 */
            padding: 10px;
            border: 1px solid #cccccc; /* 边框颜色 */
            border-radius: 4px; /* 圆角边框 */
            box-sizing: border-box; /* 包括边框的宽度 */
            margin-bottom: 10px;
        }
        .login-container button {
            width: 100%; /* 按钮宽度 */
            padding: 10px;
            background-color: #ff6600; /* 按钮背景颜色 */
            color: #ffffff; /* 文本颜色 */
            border: none; /* 无边框 */
            border-radius: 4px; /* 圆角边框 */
            cursor: pointer; /* 鼠标悬停时的光标 */
            transition: background-color 0.3s; /* 背景色过渡效果 */
            margin-bottom: 10px;
        }
        .login-container button:hover {
            background-color: #e55000; /* 悬停时背景颜色 */
        }
        .nav-tab {
            display: block;
            width: 100%; /* 按钮宽度 */
            /*padding: 10px;*/
            /*background-color: #ff6600; !* 按钮背景颜色 *!*/
            /*color: #ffffff; !* 文本颜色 *!*/
            /*border: none; !* 无边框 *!*/
            /*border-radius: 4px; !* 圆角边框 *!*/
            cursor: pointer; /* 鼠标悬停时的光标 */
            transition: background-color 0.3s; /* 背景色过渡效果 */
        }
        .nav-tab:hover {
            background-color: #e55000; /* 悬停时背景颜色 */
        }
    </style>
</head>
<body>
<div class="login-container">
    <h2>登录到秒购</h2>
    <form action="LoginServlet" method="post">
        <div>
            <label>账号名:</label>
            <input type="text" name="username" required>
        </div>
        <div>
            <label>登录密码:</label>
            <input type="password" name="password" required>
        </div>
        <div>
            <button type="submit">登录</button>
        </div>
        <div>
            <a class="nav-tab" href="${pageContext.request.contextPath}
            /chooseRigister.jsp" target="_blank">还没有账号？点击注册</a>
        </div>
    </form>
</div>



<c:if test="${param.error == 'true'}">
    <p style="color: red;">登录失败，请检查您的用户名和密码。</p>
</c:if>
</body>
</html>