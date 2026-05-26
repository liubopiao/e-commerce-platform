<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>注册店铺</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f8f9fa;
            margin: 0;
            padding: 20px;
        }

        .container {
            max-width: 500px;
            margin: 40px auto;
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }

        h2 {
            text-align: center;
            color: #333;
            margin-bottom: 25px;
        }

        .form-group {
            margin-bottom: 15px;
        }

        label {
            display: block;
            margin-bottom: 5px;
            color: #333;
            font-weight: 500;
        }

        input[type="text"],
        input[type="tel"],
        input[type="password"],
        select {
            width: 100%;
            padding: 8px 12px;
            border: 1px solid #ccc;
            border-radius: 4px;
            font-size: 14px;
        }

        input:focus,
        select:focus {
            border-color: #2196F3;
            outline: none;
        }

        .submit-btn {
            width: 100%;
            padding: 12px;
            background-color: #2196F3;
            color: white;
            border: none;
            border-radius: 4px;
            font-size: 16px;
            cursor: pointer;
            margin-top: 10px;
        }

        .submit-btn:hover {
            background-color: #1976D2;
        }

        .back-link {
            display: block;
            text-align: center;
            margin-top: 20px;
            color: #666;
            text-decoration: none;
        }

        .back-link:hover {
            color: #333;
        }
    </style>
    <script>
        // 页面加载时检查是否有错误参数
        window.onload = function() {
            // 获取 URL 中的 error 参数
            var urlParams = new URLSearchParams(window.location.search);
            var errorCode = urlParams.get('error');

            if (errorCode === '1') {
                // 显示错误信息
                document.getElementById('errorMessage').style.display = 'block';
                document.getElementById('errorMessage').textContent = '注册失败，请检查您的输入信息';
            }
        };
    </script>
</head>
<body>
<div class="container">
    <h2>注册店铺</h2>
    <div id="errorMessage" class="error-message">
        注册失败，请检查您的输入信息。
    </div>
    <form action="RegisterShopServlet" method="post">
        <input type="hidden" name="registerType" value="shop">
        <div class="form-group">
            <label>店铺名:</label>
            <input type="text" name="username" required placeholder="请输入店铺名称">
        </div>

        <div class="form-group">
            <label for="userName">账户名:</label>
            <input type="text" id="userName" name="userName" required placeholder="请输入账户名">
        </div>

        <div class="form-group">
            <label for="peiceName">联系人:</label>
            <input type="text" id="peiceName" name="peiceName" required placeholder="请输入联系人姓名">
        </div>

        <div class="form-group">
            <label for="sex">性别:</label>
            <select id="sex" name="sex" required>
                <option value="保密">保密</option>
            </select>
        </div>

        <div class="form-group">
            <label for="phone">电话:</label>
            <input type="tel" id="phone" name="phone" required placeholder="请输入联系电话">
        </div>

        <div class="form-group">
            <label for="province">省份:</label>
            <input type="text" id="province" name="province" required placeholder="请输入省份">
        </div>

        <div class="form-group">
            <label for="district">地区:</label>
            <input type="text" id="district" name="district" required placeholder="请输入地区">
        </div>

        <div class="form-group">
            <label for="detailAddress">详细地址:</label>
            <input type="text" id="detailAddress" name="detailAddress" required placeholder="请输入详细地址">
        </div>

        <div class="form-group">
            <label for="password">登录密码:</label>
            <input type="password" id="password" name="password" required placeholder="请输入密码">
        </div>

        <div class="form-group">
            <label for="confirmPassword">确认密码:</label>
            <input type="password" id="confirmPassword" name="confirmPassword" required placeholder="请再次输入密码">
        </div>

        <button type="submit" class="submit-btn">注册店铺</button>
    </form>

    <a href="${pageContext.request.contextPath}/login.jsp" class="back-link">返回登录</a>
</div>
</body>
</html>