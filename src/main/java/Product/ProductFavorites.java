package Product;

import dto.Product;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

/**
 * 商品收藏功能Servlet
 * 处理与商品收藏相关的所有请求
 *
 * 访问路径：/favorites
 * 支持的操作：添加商品、删除商品、查看收藏夹
 */
@WebServlet("/favorites")
public class ProductFavorites extends HttpServlet {

    /**
     * 处理GET请求 - 执行商品收藏相关操作
     *
     * 支持的action参数：
     * 1. "add" - 添加商品（到店铺商品列表）
     * 2. "delete" - 删除商品
     * 3. "favorites" - 查看用户收藏夹
     *
     * @param request HTTP请求对象，包含用户请求参数
     * @param response HTTP响应对象，用于返回响应数据
     * @throws ServletException 如果发生Servlet相关的错误
     * @throws IOException 如果发生输入输出错误
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. 获取请求中的action参数，确定要执行的操作类型
        String action = request.getParameter("action");

        // 2. 创建商品数据访问对象，用于数据库操作
        ProductDao productDao = new ProductDao();

        // 3. 根据action参数执行不同的业务逻辑
        // -----------------------------------------------------------------
        // 操作类型A：添加商品（实际上是添加商品到店铺，而不是添加到收藏夹）
        // -----------------------------------------------------------------
        if ("add".equals(action)) {
            // 3.1 从会话中获取当前登录用户信息
            HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");

            // 3.2 检查用户是否已登录，未登录则跳转到登录页面
            if(user == null){
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return; // 终止方法执行，跳转到登录页
            }

            // 3.3 获取用户ID，用于关联商品和用户（店铺）
            int userId = Integer.parseInt(user.get("userId"));

            // 3.4 从请求参数中获取商品详细信息
            String productName = request.getParameter("productName");          // 商品名称
            String productDescription = request.getParameter("productDescription"); // 商品描述
            double price = Double.parseDouble(request.getParameter("price"));  // 商品价格
            String image = request.getParameter("image");                      // 商品图片路径
            int stockQuantity = Integer.parseInt(request.getParameter("stockQuantity")); // 库存数量

            // 3.5 创建商品对象并设置属性
            // 注意：productId设为0，由数据库自动生成
            Product product = new Product(0, userId, productName, productDescription, price, stockQuantity);
            product.setImage(image); // 设置图片路径

            // 3.6 调用DAO层方法，将商品添加到数据库
            productDao.addProduct(product);

            // 3.7 添加成功后，转发到商品管理页面
            request.getRequestDispatcher("/manageProducts.jsp").forward(request, response);

            // -----------------------------------------------------------------
            // 操作类型B：删除商品
            // -----------------------------------------------------------------
        } else if ("delete".equals(action)) {
            // 4.1 从请求参数中获取要删除的商品ID
            int productId = Integer.parseInt(request.getParameter("productId"));

            // 4.2 调用DAO层方法，从数据库中删除指定商品
            productDao.deleteProduct(productId);

            // 4.3 删除成功后，转发到商品管理页面
            request.getRequestDispatcher("/manageProducts.jsp").forward(request, response);

            // -----------------------------------------------------------------
            // 操作类型C：查看用户收藏夹
            // -----------------------------------------------------------------
        } else if ("favorites".equals(action)) {
            // 5.1 从会话中获取当前登录用户信息
            HashMap<String,String> user = (HashMap<String, String>) request.getSession().getAttribute("user");

            // 5.2 检查用户是否已登录
            if(user == null){
                request.getRequestDispatcher("login.jsp").forward(request, response);
                return;
            }

            // 5.3 获取用户ID，用于查询该用户的收藏夹
            int userId = Integer.parseInt(user.get("userId"));

            // 5.4 初始化收藏夹列表
            List<HashMap<String, String>> favorites = null;

            try {
                // 5.5 调用DAO层方法，根据用户ID查询收藏夹商品
                favorites = productDao.getFavoritesByUserId(userId);
            } catch (SQLException e) {
                // 5.6 数据库查询异常处理
                throw new RuntimeException("查询收藏夹失败", e);
            }

            // 5.7 将收藏夹数据存入请求作用域，供JSP页面使用
            request.setAttribute("favorites", favorites);

            // 5.8 打印调试信息（生产环境中应使用日志框架）
            System.out.println("收藏夹数据: " + favorites);

            // 5.9 转发到首页或其他页面显示收藏夹
            // 注意：这里转发到 "/force"，可能是一个首页Servlet
            request.getRequestDispatcher("/force").forward(request, response);
        }

        // 注意：如果action参数不匹配上述任何操作，方法将正常结束，不执行任何操作
        // 实际项目中应考虑添加默认处理逻辑或错误处理
    }
}