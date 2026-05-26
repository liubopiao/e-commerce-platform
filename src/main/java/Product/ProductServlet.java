package Product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import dto.Product;
import dao.ShopDao;
import dto.Shop;

// 使用 @WebServlet 注解将此类声明为 Servlet，并指定访问路径
@WebServlet("/Product.ProductServlet")
public class ProductServlet extends HttpServlet {

    // 处理 HTTP GET 请求
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 第一步：创建商品数据访问对象，从数据库获取所有商品
        ProductDao productDao = new ProductDao();
        // productsList 是一个包含多个 HashMap 的列表，每个 HashMap 代表一个商品
        ArrayList<HashMap<String, String>> productsList = productDao.connectToDatabase();

        // 第二步：为每个商品添加店铺信息
        // 创建店铺数据访问对象
        ShopDao shopDao = new ShopDao();
        // 遍历所有商品
        for (HashMap<String, String> product : productsList) {
            // 从商品信息中获取用户ID（uid），并将其转换为整数
            int productUserId = Integer.parseInt(product.get("uid"));

            // 根据用户ID查询对应的店铺信息
            Shop productShop = shopDao.getShopByUserId(productUserId);

            // 判断店铺是否存在
            if (productShop != null) {
                // 如果店铺存在，将店铺名称添加到商品信息中
                product.put("shopName", productShop.getShopName());
            } else {
                // 如果店铺不存在，设置默认值为"个人商品"
                product.put("shopName", "个人商品");
            }
        }

        // 第三步：手动构建 JSON 字符串
        // 使用 StringBuilder 高效拼接字符串
        StringBuilder jsonBuilder = new StringBuilder();

        // 开始构建 JSON 数组
        jsonBuilder.append("[");

        // 遍历商品列表，为每个商品生成 JSON 对象
        for (int i = 0; i < productsList.size(); i++) {
            // 获取当前商品的信息 Map
            HashMap<String, String> productMap = productsList.get(i);

            // 开始构建一个商品对象的 JSON
            jsonBuilder.append("{");

            // 添加商品ID字段
            jsonBuilder.append("\"pid\":").append("\"").append(productMap.get("pid")).append("\",");
            // 添加商品名称字段
            jsonBuilder.append("\"name\":").append("\"").append(productMap.get("name")).append("\",");
            // 添加商品描述字段
            jsonBuilder.append("\"description\":").append("\"").append(productMap.get("description")).append("\",");
            // 添加商品图片字段
            jsonBuilder.append("\"image\":").append("\"").append(productMap.get("image")).append("\",");
            // 添加商品价格字段
            jsonBuilder.append("\"price\":").append("\"").append(productMap.get("price")).append("\",");
            // 添加店铺名称字段（这是前面查询并添加的）
            jsonBuilder.append("\"shopName\":").append("\"").append(productMap.get("shopName")).append("\"");

            // 结束当前商品对象
            jsonBuilder.append("}");

            // 如果不是最后一个商品，添加逗号分隔符
            if (i < productsList.size() - 1) {
                jsonBuilder.append(",");
            }
        }

        // 结束 JSON 数组
        jsonBuilder.append("]");

        // 将 StringBuilder 转换为完整的 JSON 字符串
        String json = jsonBuilder.toString();

        // 第四步：设置响应内容并返回给前端
        // 设置响应的内容类型为 JSON，告诉浏览器这是 JSON 数据
        response.setContentType("application/json");
        // 设置字符编码为 UTF-8，支持中文
        response.setCharacterEncoding("UTF-8");
        // 将 JSON 字符串写入响应输出流，发送给前端
        response.getWriter().write(json);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        ProductDao productDao = new ProductDao();

        if ("add".equals(action)) {
            HashMap<String,String> user =  (HashMap<String, String>) request.getSession().getAttribute("user");
            if(user==null){
                request.getRequestDispatcher("login.jsp").forward(request,response);
                return;
            }
            int userId = Integer.parseInt(user.get("userId"));// 从会话中获取用户ID
            String productName = request.getParameter("productName");
            String productDescription = request.getParameter("productDescription");
            double price = Double.parseDouble(request.getParameter("price"));
            String image = request.getParameter("image");
            int stockQuantity = Integer.parseInt(request.getParameter("stockQuantity"));

            Product product = new Product(0, userId, productName, productDescription, price, stockQuantity);
            product.setImage(image);

            productDao.addProduct(product);
        } else if ("delete".equals(action)) {
            // 删除商品
            int productId = Integer.parseInt(request.getParameter("productId"));
            productDao.deleteProduct(productId);
        }else if ("favorites".equals(action)) {
            HashMap<String,String> user =  (HashMap<String, String>) request.getSession().getAttribute("user");
            if(user==null){
                request.getRequestDispatcher("login.jsp").forward(request,response);
                return;
            }
            int userId = Integer.parseInt(user.get("userId"));// 从会话中获取用户ID
            List<HashMap<String, String>> favorites = null;
            try {
                favorites = productDao.getFavoritesByUserId(userId);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            request.setAttribute("favorites", favorites);
            System.out.println(favorites);
            request.getRequestDispatcher("/force").forward(request, response);
        }
    }
}