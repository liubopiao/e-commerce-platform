package dao;

import dto.OrderDetail;
import utils.JDBCUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailDao {
    public void createOrderDetail(int orderId, int productId, int quantity, double price) {
        String sql = "INSERT INTO order_details (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // 设置占位符参数
            pstmt.setInt(1, orderId);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantity);
            pstmt.setDouble(4, price);

            // 执行插入操作
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("订单详情插入成功！");
            } else {
                System.out.println("订单详情插入失败！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // 可以选择记录日志或抛出运行时异常
            throw new RuntimeException("创建订单详情时发生错误", e);
        }
    }

    public List<OrderDetail> getOrderDetailsByOrderId(int orderId) {
        List<OrderDetail> orderDetails = new ArrayList<>();
        String sql = "SELECT \n" +
                "    od.product_id, \n" +
                "    od.quantity, \n" +
                "    od.price, \n" +
                "    p.PRODUCT_NAME  \n" +
                "FROM \n" +
                "    order_details od \n" +
                "INNER JOIN \n" +
                "    products p \n" +
                "ON \n" +
                "    od.product_id = p.PRODUCT_ID \n" +
                "WHERE \n" +
                "    od.order_id = ?\n";

        try (Connection connection = JDBCUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            // 设置查询参数
            preparedStatement.setInt(1, orderId);

            // 执行查询
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    // 创建 OrderDetail 对象并填充数据
                    OrderDetail detail = new OrderDetail();
                    detail.setProductName(resultSet.getString("product_name"));
                    detail.setQuantity(resultSet.getInt("quantity"));
                    detail.setPrice(resultSet.getBigDecimal("price"));
                    detail.setProductId(resultSet.getInt("product_id"));
                    // 添加到列表
                    orderDetails.add(detail);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return orderDetails;
    }
    /**
     * 检查商品是否在订单中（用于验证）
     */
    public boolean isProductInOrder(int orderId, int productId) {
        boolean exists = false;
        String sql = "SELECT COUNT(*) FROM order_details WHERE order_id = ? AND product_id = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            pstmt.setInt(2, productId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                exists = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exists;
    }

    /**
     * 批量创建订单详情（一次性插入多个商品）
     */
    public boolean batchCreateOrderDetails(int orderId, List<OrderDetail> details) {
        String sql = "INSERT INTO order_details (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (OrderDetail detail : details) {
                pstmt.setInt(1, orderId);
                pstmt.setInt(2, detail.getProductId());
                pstmt.setInt(3, detail.getQuantity());
                pstmt.setBigDecimal(4, detail.getPrice());
                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            return results.length > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取订单总金额（通过订单详情计算）
     */
    public BigDecimal calculateOrderTotal(int orderId) {
        BigDecimal total = BigDecimal.ZERO;
        String sql = "SELECT SUM(quantity * price) as total FROM order_details WHERE order_id = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                total = rs.getBigDecimal("total");
                if (rs.wasNull()) {
                    total = BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return total;
    }
}
