package dao;

import dto.Shop;
import utils.JDBCUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShopDao {

    /**
     * 检查店铺名是否已存在
     */
    public boolean shopExists(String shopName) {
        String sql = "SELECT COUNT(*) FROM shops WHERE shop_name = ?";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shopName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 插入店铺信息
     */
    public boolean insertShop(Shop shop) {
        String sql = "INSERT INTO shops (shop_name, password, contact_person, contact_phone, " +
                "gender, province, district, detail_address, user_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shop.getShopName());
            pstmt.setString(2, shop.getPassword());
            pstmt.setString(3, shop.getContactPerson());
            pstmt.setString(4, shop.getContactPhone());
            pstmt.setString(5, shop.getGender());
            pstmt.setString(6, shop.getProvince());
            pstmt.setString(7, shop.getDistrict());
            pstmt.setString(8, shop.getDetailAddress());
            pstmt.setInt(9, shop.getUserId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 根据用户ID获取店铺信息
     */
    public Shop getShopByUserId(int userId) {
        String sql = "SELECT * FROM shops WHERE user_id = ?";
        Shop shop = null;

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                shop = resultSetToShop(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shop;
    }

    /**
     * 根据店铺ID获取店铺信息
     */
    public Shop getShopById(long shopId) {
        String sql = "SELECT * FROM shops WHERE shop_id = ?";
        Shop shop = null;

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, shopId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                shop = resultSetToShop(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shop;
    }

    /**
     * 更新店铺信息
     */
    public boolean updateShop(Shop shop) {
        String sql = "UPDATE shops SET shop_name = ?, contact_person = ?, contact_phone = ?, " +
                "gender = ?, province = ?, district = ?, detail_address = ? " +
                "WHERE shop_id = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shop.getShopName());
            pstmt.setString(2, shop.getContactPerson());
            pstmt.setString(3, shop.getContactPhone());
            pstmt.setString(4, shop.getGender());
            pstmt.setString(5, shop.getProvince());
            pstmt.setString(6, shop.getDistrict());
            pstmt.setString(7, shop.getDetailAddress());
            pstmt.setLong(8, shop.getShopId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 更新店铺密码
     */
    public boolean updatePassword(long shopId, String newPassword) {
        String sql = "UPDATE shops SET password = ? WHERE shop_id = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPassword);
            pstmt.setLong(2, shopId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 删除店铺（软删除或硬删除，根据需求）
     */
    public boolean deleteShop(long shopId) {
        String sql = "DELETE FROM shops WHERE shop_id = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, shopId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 获取所有店铺列表（供管理员选择）
     */
    public List<Shop> getAllShops() {
        List<Shop> shops = new ArrayList<>();
        String sql = "SELECT * FROM shops ORDER BY shop_id";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Shop shop = new Shop();
                shop.setShopId(rs.getLong("shop_id"));
                shop.setShopName(rs.getString("shop_name"));
                shop.setUserId(rs.getInt("user_id"));
                // ... 设置其他字段
                shops.add(shop);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shops;
    }

    /**
     * 获取所有店铺列表（分页查询）
     */
    public List<Shop> getAllShops(int page, int pageSize) {
        List<Shop> shopList = new ArrayList<>();
        String sql = "SELECT * FROM shops ORDER BY shop_id LIMIT ? OFFSET ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int offset = (page - 1) * pageSize;
            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, offset);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                shopList.add(resultSetToShop(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shopList;
    }

    /**
     * 搜索店铺（按店铺名模糊查询）
     */
    public List<Shop> searchShops(String keyword) {
        List<Shop> shopList = new ArrayList<>();
        String sql = "SELECT * FROM shops WHERE shop_name LIKE ? ORDER BY shop_id";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                shopList.add(resultSetToShop(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shopList;
    }

    /**
     * 获取店铺总数
     */
    public int getTotalShops() {
        String sql = "SELECT COUNT(*) FROM shops";

        try (Connection conn = JDBCUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 验证店铺登录
     */
    public Shop validateLogin(String shopName, String password) {
        String sql = "SELECT * FROM shops WHERE shop_name = ? AND password = ?";
        Shop shop = null;

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shopName);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                shop = resultSetToShop(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shop;
    }

    /**
     * 根据店铺名获取店铺信息
     */
    public Shop getShopByName(String shopName) {
        String sql = "SELECT * FROM shops WHERE shop_name = ?";
        Shop shop = null;

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, shopName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                shop = resultSetToShop(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shop;
    }

    /**
     * 更新店铺状态（如：营业中/休息中/已关闭）
     */
    public boolean updateShopStatus(long shopId, int status) {
        String sql = "UPDATE shops SET status = ? WHERE shop_id = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, status);
            pstmt.setLong(2, shopId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 检查手机号是否已被其他店铺使用
     */
    public boolean phoneExists(String phone, Long excludeShopId) {
        String sql = "SELECT COUNT(*) FROM shops WHERE contact_phone = ?";

        if (excludeShopId != null) {
            sql += " AND shop_id != ?";
        }

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, phone);
            if (excludeShopId != null) {
                pstmt.setLong(2, excludeShopId);
            }

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * ResultSet到Shop对象的转换方法
     */
    private Shop resultSetToShop(ResultSet rs) throws SQLException {
        Shop shop = new Shop();
        shop.setShopId(rs.getLong("shop_id"));
        shop.setShopName(rs.getString("shop_name"));
        shop.setPassword(rs.getString("password"));
        shop.setContactPerson(rs.getString("contact_person"));
        shop.setContactPhone(rs.getString("contact_phone"));
        shop.setGender(rs.getString("gender"));
        shop.setProvince(rs.getString("province"));
        shop.setDistrict(rs.getString("district"));
        shop.setDetailAddress(rs.getString("detail_address"));

        // 检查是否有user_id字段
        try {
            shop.setUserId(rs.getInt("user_id"));
        } catch (SQLException e) {
            // 字段可能不存在，忽略
        }

        // 检查是否有created_at字段
        try {
            Timestamp createdAt = rs.getTimestamp("created_at");
            // 如果需要，可以设置到Shop对象中
        } catch (SQLException e) {
            // 字段可能不存在，忽略
        }

        // 检查是否有status字段
        try {
            int status = rs.getInt("status");
            // 如果需要，可以在Shop类中添加status属性
        } catch (SQLException e) {
            // 字段可能不存在，忽略
        }

        return shop;
    }

    /**
     * 批量删除店铺
     */
    public boolean batchDeleteShops(List<Long> shopIds) {
        if (shopIds == null || shopIds.isEmpty()) {
            return false;
        }

        // 构建IN条件的SQL
        StringBuilder sqlBuilder = new StringBuilder("DELETE FROM shops WHERE shop_id IN (");
        for (int i = 0; i < shopIds.size(); i++) {
            sqlBuilder.append("?");
            if (i < shopIds.size() - 1) {
                sqlBuilder.append(",");
            }
        }
        sqlBuilder.append(")");

        String sql = sqlBuilder.toString();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < shopIds.size(); i++) {
                pstmt.setLong(i + 1, shopIds.get(i));
            }

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}