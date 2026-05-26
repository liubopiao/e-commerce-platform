<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>注册用户</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f0f2f5;
            margin: 0;
            padding: 20px;
        }

        .container {
            max-width: 500px;
            margin: 40px auto;
            background: white;
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }

        h2 {
            text-align: center;
            color: #333;
            margin-bottom: 30px;
            padding-bottom: 15px;
            border-bottom: 2px solid #f0f2f5;
        }

        .form-group {
            margin-bottom: 20px;
        }

        label {
            display: block;
            margin-bottom: 8px;
            color: #555;
            font-weight: bold;
        }

        input[type="text"],
        input[type="tel"],
        input[type="password"],
        select {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }

        input:focus,
        select:focus {
            outline: none;
            border-color: #4CAF50;
            box-shadow: 0 0 0 2px rgba(76, 175, 80, 0.1);
        }

        .submit-btn {
            width: 100%;
            padding: 12px;
            background-color: #4CAF50;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            transition: background-color 0.3s;
        }

        .submit-btn:hover {
            background-color: #45a049;
        }

        .error-message {
            color: #f44336;
            text-align: center;
            margin-top: 20px;
            padding: 10px;
            background-color: #ffebee;
            border-radius: 5px;
            display: none;
        }

        @media (max-width: 600px) {
            .container {
                margin: 20px;
                padding: 20px;
            }
        }
    </style>
    <script>
        // 页面加载时检查是否有错误参数
        window.onload = function() {
            // 获取 URL 中的 error 参数
            var urlParams = new URLSearchParams(window.location.search);
            var errorCode = urlParams.get('error');

            if (errorCode) {
                var errorMessage = "";

                // 根据不同的错误码显示不同的信息
                switch(errorCode) {
                    case "1":
                        errorMessage = "两次输入的密码不一致，请重新输入";
                        break;
                    case "2":
                        errorMessage = "用户名已存在，请更换用户名";
                        break;
                    case "3":
                        errorMessage = "注册失败，数据库错误，请稍后重试";
                        break;
                    default:
                        errorMessage = "未知错误";
                }

                if (errorMessage) {
                    // 显示错误信息
                    document.getElementById('errorMessage').style.display = 'block';
                    document.getElementById('errorMessage').textContent = errorMessage;

                    // 根据错误类型自动聚焦到相关输入框
                    if (errorCode === "1") {
                        // 密码错误，聚焦到密码输入框
                        document.getElementById("password").focus();
                        document.getElementById("password").select(); // 选中文本
                    } else if (errorCode === "2") {
                        // 用户名已存在，聚焦到用户名输入框
                        document.querySelector('input[name="username"]').focus();
                        document.querySelector('input[name="username"]').select();
                    }

                    // 5秒后自动隐藏错误信息（可选）
                    // setTimeout(function() {
                    //     document.getElementById('errorMessage').style.display = 'none';
                    // }, 5000);
                }
            }
        };
    </script>
</head>
<body>
<div class="container">
    <h2>注册账号</h2>

    <div id="errorMessage" class="error-message">
        注册失败，请检查您的输入信息。
    </div>

    <form action="RegisterUserServlet" method="post">
<%--        <input type="hidden" name="registerType" value="user">--%>
        <div class="form-group">
            <label>账号名:</label>
            <input type="text" name="username" required>
        </div>

        <div class="form-group">
            <label for="sex">性别:</label>
            <select id="sex" name="sex" required>
                <option value="保密">保密</option>
                <option value="男">男</option>
                <option value="女">女</option>
            </select>
        </div>

        <div class="form-group">
            <label for="peiceName">联系人:</label>
            <input type="text" id="peiceName" name="peiceName" required>
        </div>

        <div class="form-group">
            <label for="phone">电话:</label>
            <input type="tel" id="phone" name="phone" required>
        </div>

        <div class="form-group">
            <label for="province">省份:</label>
            <input type="text" id="province" name="province" required>
        </div>

        <div class="form-group">
            <label for="district">地区:</label>
            <input type="text" id="district" name="district" required>
        </div>

        <div class="form-group">
            <label for="detailAddress">详细地址:</label>
            <input type="text" id="detailAddress" name="detailAddress" required>
        </div>

        <div class="form-group">
            <label for="password">登录密码:</label>
            <input type="password" name="password" id="password" required>
        </div>

        <div class="form-group">
            <label for="confirmPassword">确认密码:</label>
            <input type="password" name="confirmPassword" id="confirmPassword" required>
        </div>

        <button type="submit" class="submit-btn">注册</button>
    </form>
</div>
</body>
</html>