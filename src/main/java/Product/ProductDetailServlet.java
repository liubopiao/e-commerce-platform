package Product;

import dto.Review;
import service.ReviewService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;

@WebServlet("/productDetail")
public class ProductDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 从请求中获取pid
        int pid = Integer.parseInt(request.getParameter("pid"));
        // 使用ProductDao获取产品信息
        ProductDao productDao = new ProductDao();
        HashMap<String, String> productInfo = productDao.getByPid(pid);
        ReviewService reviewService = new ReviewService();
        List<Review> reviews = reviewService.queryReviewsByProductId(pid);
        // 将产品信息放入请求属性中，以便在视图中访问
        request.setAttribute("productInfo", productInfo);
        request.setAttribute("reviews",reviews);
        // 检查商品是否被当前用户收藏
        HashMap<String,String> user =  (HashMap<String, String>) request.getSession().getAttribute("user");
        int userId = 0;
        if(user==null){
        }else{
            userId = Integer.parseInt(user.get("userId"));// 从会话中获取用户ID
        }
        boolean isFavorited = productDao.isFavorite(userId, pid);
        request.setAttribute("isFavorited", isFavorited);
        // 转发请求到JSP页面，productDetail.jsp
        request.getRequestDispatcher("/product").forward(request, response);
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 从请求中获取用户ID、商品ID和操作类型
        int userId = Integer.parseInt(request.getParameter("uid"));
        int productId = Integer.parseInt(request.getParameter("pid"));
        String action = request.getParameter("action"); // 获取操作类型

        ProductDao productDao = new ProductDao();

        try {
            if ("addFavorite".equals(action)) {
                // 添加收藏
                productDao.addFavorite(userId, productId);
                response.sendRedirect("/productDetail?pid=" + productId);
            } else if ("removeFavorite".equals(action)) {
                // 移除收藏
                productDao.removeFavorite(userId, productId);
                response.sendRedirect("/productDetail?pid=" + productId);
            } else {
                // 未知操作
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"status\": \"error\", \"message\": \"未知操作！\"}");
            }
        } catch (NumberFormatException e) {
            // 参数格式错误
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"status\": \"error\", \"message\": \"参数格式错误！\"}");
        } catch (Exception e) {
            // 其他异常
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"status\": \"error\", \"message\": \"服务器内部错误，请稍后重试！\"}");
        }
    }
}