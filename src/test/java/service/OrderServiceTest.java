package service;

import dao.OrderDao;
import dao.OrderDetailDao;
import dto.Address;
import dto.Cart;
import dto.Order;
import dto.OrderDetail;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class OrderServiceTest {

    // 被测试的服务
    @InjectMocks
    private OrderService orderService;

    // 依赖的DAO
    @Mock
    private OrderDao mockOrderDao;

    @Mock
    private OrderDetailDao mockOrderDetailDao;

    @Mock
    private CartService mockCartService;

    // 测试数据
    private Address testAddress;
    private List<Cart> testCartItems;
    private int testUserId = 1001;

    @Before
    public void setUp() {
        // 初始化测试地址
        testAddress = new Address();
        testAddress.setPeiceName("张三");
        testAddress.setPhone("13800138000");
        testAddress.setProvince("广东省");
        testAddress.setDistrict("深圳市南山区");
        testAddress.setDetailAddress("科技园1号");

        // 初始化测试购物车商品
        testCartItems = new ArrayList<>();
    }

    // ==================== createOrder 方法测试 ====================

    /**
     * 测试场景1：正常创建订单 - 单一店铺商品
     * 路径：所有商品属于同一店铺
     */
    @Test
    public void testCreateOrder_SingleShop_Success() throws SQLException {
        // 准备测试数据 - 同一店铺的商品
        Cart cart1 = createCartItem(1, 101, 10.0, 2, 1); // 商品1，店铺1
        Cart cart2 = createCartItem(2, 102, 20.0, 1, 1); // 商品2，店铺1
        testCartItems.add(cart1);
        testCartItems.add(cart2);

        // 计算预期总价
        double expectedTotalPrice = (10.0 * 2 + 20.0 * 1) + 5.0; // 商品总价 + 运费
        String expectedAddress = "张三 13800138000 广东省 深圳市南山区 科技园1号";

        // 设置Mock行为
        when(mockOrderDao.createOrder(testUserId, expectedTotalPrice, expectedAddress))
                .thenReturn(10001); // 返回订单ID

        // 执行测试
        orderService.createOrder(testUserId, testCartItems, testAddress, expectedTotalPrice);

        // 验证调用顺序和次数
        InOrder inOrder = inOrder(mockOrderDao, mockOrderDetailDao, mockCartService);

        // 验证createOrder被调用1次
        inOrder.verify(mockOrderDao).createOrder(testUserId, expectedTotalPrice, expectedAddress);

        // 验证createOrderDetail被调用2次
        inOrder.verify(mockOrderDetailDao).createOrderDetail(10001, 101, 2, 10.0);
        inOrder.verify(mockOrderDetailDao).createOrderDetail(10001, 102, 1, 20.0);

        // 验证清空购物车
        inOrder.verify(mockCartService).deleteAllItems(testUserId);
    }

    /**
     * 测试场景2：正常创建订单 - 多个店铺商品
     * 路径：商品属于不同店铺，生成多个订单
     */
    @Test
    public void testCreateOrder_MultipleShops_Success() throws SQLException {
        // 准备测试数据 - 不同店铺的商品
        Cart cart1 = createCartItem(1, 101, 10.0, 2, 1); // 店铺1
        Cart cart2 = createCartItem(2, 102, 20.0, 1, 2); // 店铺2
        Cart cart3 = createCartItem(3, 103, 15.0, 3, 1); // 店铺1
        testCartItems.add(cart1);
        testCartItems.add(cart2);
        testCartItems.add(cart3);

        // 计算预期总价
        double shop1Total = (10.0 * 2 + 15.0 * 3) + 5.0; // 店铺1商品 + 运费
        double shop2Total = (20.0 * 1) + 5.0; // 店铺2商品 + 运费
        String expectedAddress = "张三 13800138000 广东省 深圳市南山区 科技园1号";

        // 设置Mock行为
        when(mockOrderDao.createOrder(testUserId, shop1Total, expectedAddress))
                .thenReturn(10001); // 店铺1订单ID
        when(mockOrderDao.createOrder(testUserId, shop2Total, expectedAddress))
                .thenReturn(10002); // 店铺2订单ID

        // 执行测试
        orderService.createOrder(testUserId, testCartItems, testAddress, shop1Total + shop2Total);

        // 验证调用
        verify(mockOrderDao, times(2)).createOrder(eq(testUserId), anyDouble(), eq(expectedAddress));

        // 验证订单详情创建
        verify(mockOrderDetailDao).createOrderDetail(10001, 101, 2, 10.0);
        verify(mockOrderDetailDao).createOrderDetail(10001, 103, 3, 15.0);
        verify(mockOrderDetailDao).createOrderDetail(10002, 102, 1, 20.0);

        // 验证清空购物车
        verify(mockCartService).deleteAllItems(testUserId);
    }

    /**
     * 测试场景3：创建订单 - 空购物车
     * 路径：购物车为空
     */
    @Test
    public void testCreateOrder_EmptyCart() throws SQLException {
        // 空购物车
        testCartItems.clear();

        // 执行测试
        orderService.createOrder(testUserId, testCartItems, testAddress, 0.0);

        // 验证：不应创建订单和订单详情，但应清空购物车
        verify(mockOrderDao, never()).createOrder(anyInt(), anyDouble(), anyString());
        verify(mockOrderDetailDao, never()).createOrderDetail(anyInt(), anyInt(), anyInt(), anyDouble());
        verify(mockCartService).deleteAllItems(testUserId);
    }

    /**
     * 测试场景4：创建订单 - 地址信息不完整
     * 路径：地址字段有null值
     */
    @Test
    public void testCreateOrder_IncompleteAddress() throws SQLException {
        // 准备测试数据
        Cart cart = createCartItem(1, 101, 10.0, 2, 1);
        testCartItems.add(cart);

        // 不完整的地址
        Address incompleteAddress = new Address();
        incompleteAddress.setPeiceName(null);
        incompleteAddress.setPhone("13800138000");
        incompleteAddress.setProvince("广东省");
        incompleteAddress.setDistrict(null);
        incompleteAddress.setDetailAddress("科技园1号");

        String expectedAddress = "null 13800138000 广东省 null 科技园1号";
        double expectedTotalPrice = (10.0 * 2) + 5.0;

        when(mockOrderDao.createOrder(testUserId, expectedTotalPrice, expectedAddress))
                .thenReturn(10001);

        // 执行测试
        orderService.createOrder(testUserId, testCartItems, incompleteAddress, expectedTotalPrice);

        // 验证
        verify(mockOrderDao).createOrder(testUserId, expectedTotalPrice, expectedAddress);
        verify(mockOrderDetailDao).createOrderDetail(10001, 101, 2, 10.0);
        verify(mockCartService).deleteAllItems(testUserId);
    }

    /**
     * 测试场景5：创建订单 - 数据库异常
     * 路径：DAO层抛出SQLException
     */
    @Test(expected = SQLException.class)
    public void testCreateOrder_DatabaseException() throws SQLException {
        // 准备测试数据
        Cart cart = createCartItem(1, 101, 10.0, 2, 1);
        testCartItems.add(cart);

        // 模拟数据库异常
        String expectedAddress = "张三 13800138000 广东省 深圳市南山区 科技园1号";
        double expectedTotalPrice = (10.0 * 2) + 5.0;

        when(mockOrderDao.createOrder(testUserId, expectedTotalPrice, expectedAddress))
                .thenThrow(new SQLException("数据库连接失败"));

        // 执行测试，预期抛出SQLException
        orderService.createOrder(testUserId, testCartItems, testAddress, expectedTotalPrice);
    }

    /**
     * 测试场景6：创建订单 - 商品价格为0或负数
     * 路径：边界值测试
     */
    @Test
    public void testCreateOrder_ZeroOrNegativePrice() throws SQLException {
        // 测试数据：价格为0和负数的商品
        Cart cart1 = createCartItem(1, 101, 0.0, 2, 1);   // 价格为0
        Cart cart2 = createCartItem(2, 102, -5.0, 1, 1);  // 价格为负数
        testCartItems.add(cart1);
        testCartItems.add(cart2);

        double expectedTotalPrice = (0.0 * 2 + (-5.0) * 1) + 5.0; // 注意负数价格
        String expectedAddress = "张三 13800138000 广东省 深圳市南山区 科技园1号";

        when(mockOrderDao.createOrder(testUserId, expectedTotalPrice, expectedAddress))
                .thenReturn(10001);

        orderService.createOrder(testUserId, testCartItems, testAddress, expectedTotalPrice);

        verify(mockOrderDao).createOrder(testUserId, expectedTotalPrice, expectedAddress);
        verify(mockOrderDetailDao).createOrderDetail(10001, 101, 2, 0.0);
        verify(mockOrderDetailDao).createOrderDetail(10001, 102, 1, -5.0);
        verify(mockCartService).deleteAllItems(testUserId);
    }

    // ==================== getOrdersByUserId 方法测试 ====================

    @Test
    public void testGetOrdersByUserId_Success() {
        // 准备测试数据
        List<Order> expectedOrders = Arrays.asList(
                createOrder(10001, testUserId, 25.0, "待付款"),
                createOrder(10002, testUserId, 50.0, "已发货")
        );

        when(mockOrderDao.getOrdersByUserId(testUserId)).thenReturn(expectedOrders);

        // 执行测试
        List<Order> result = orderService.getOrdersByUserId(testUserId);

        // 验证
        assertEquals(2, result.size());
        assertEquals(expectedOrders, result);
        verify(mockOrderDao).getOrdersByUserId(testUserId);
    }

    @Test
    public void testGetOrdersByUserId_NoOrders() {
        // 用户没有订单
        when(mockOrderDao.getOrdersByUserId(testUserId)).thenReturn(new ArrayList<>());

        List<Order> result = orderService.getOrdersByUserId(testUserId);

        assertTrue(result.isEmpty());
        verify(mockOrderDao).getOrdersByUserId(testUserId);
    }

    @Test
    public void testGetOrdersByUserId_NullReturn() {
        // DAO返回null
        when(mockOrderDao.getOrdersByUserId(testUserId)).thenReturn(null);

        List<Order> result = orderService.getOrdersByUserId(testUserId);

        assertNull(result);
        verify(mockOrderDao).getOrdersByUserId(testUserId);
    }

    // ==================== getOrdersByManageId 方法测试 ====================

    @Test
    public void testGetOrdersByManageId_Success() {
        int managerId = 2001;
        List<Order> expectedOrders = Arrays.asList(
                createOrder(10001, 1001, 25.0, "待审核"),
                createOrder(10002, 1002, 50.0, "已审核")
        );

        when(mockOrderDao.getOrdersByManageId(managerId)).thenReturn(expectedOrders);

        List<Order> result = orderService.getOrdersByManageId(managerId);

        assertEquals(2, result.size());
        assertEquals(expectedOrders, result);
        verify(mockOrderDao).getOrdersByManageId(managerId);
    }

    // ==================== getOrdersByShopUserId 方法测试 ====================

    @Test
    public void testGetOrdersByShopUserId_Success() {
        int shopUserId = 3001;
        List<Order> expectedOrders = Arrays.asList(
                createOrder(10001, 1001, 25.0, "待发货"),
                createOrder(10002, 1002, 50.0, "已发货")
        );

        when(mockOrderDao.getOrdersByShopUserId(shopUserId)).thenReturn(expectedOrders);

        List<Order> result = orderService.getOrdersByShopUserId(shopUserId);

        assertEquals(2, result.size());
        assertEquals(expectedOrders, result);
        verify(mockOrderDao).getOrdersByShopUserId(shopUserId);
    }

    // ==================== updateOrderStatus 方法测试 ====================

    /**
     * 判定表法测试：更新订单状态
     * 条件组合：
     * 1. 订单ID有效/无效
     * 2. 状态值有效/无效
     * 3. 数据库更新成功/失败
     */

    @Test
    public void testUpdateOrderStatus_Success() {
        int orderId = 10001;
        String status = "已发货";

        when(mockOrderDao.updateOrderStatus(orderId, status)).thenReturn(true);

        boolean result = orderService.updateOrderStatus(orderId, status);

        assertTrue(result);
        verify(mockOrderDao).updateOrderStatus(orderId, status);
    }

    @Test
    public void testUpdateOrderStatus_Failed() {
        int orderId = 99999; // 不存在的订单
        String status = "已发货";

        when(mockOrderDao.updateOrderStatus(orderId, status)).thenReturn(false);

        boolean result = orderService.updateOrderStatus(orderId, status);

        assertFalse(result);
        verify(mockOrderDao).updateOrderStatus(orderId, status);
    }

    @Test
    public void testUpdateOrderStatus_InvalidStatus() {
        int orderId = 10001;
        String invalidStatus = "无效状态";

        when(mockOrderDao.updateOrderStatus(orderId, invalidStatus)).thenReturn(false);

        boolean result = orderService.updateOrderStatus(orderId, invalidStatus);

        assertFalse(result);
        verify(mockOrderDao).updateOrderStatus(orderId, invalidStatus);
    }

    @Test
    public void testUpdateOrderStatus_NullStatus() {
        int orderId = 10001;

        when(mockOrderDao.updateOrderStatus(orderId, null)).thenReturn(false);

        boolean result = orderService.updateOrderStatus(orderId, null);

        assertFalse(result);
        verify(mockOrderDao).updateOrderStatus(orderId, null);
    }

    @Test
    public void testUpdateOrderStatus_InvalidOrderId() {
        int invalidOrderId = -1;
        String status = "已发货";

        when(mockOrderDao.updateOrderStatus(invalidOrderId, status)).thenReturn(false);

        boolean result = orderService.updateOrderStatus(invalidOrderId, status);

        assertFalse(result);
        verify(mockOrderDao).updateOrderStatus(invalidOrderId, status);
    }

    // ==================== getOrderDetailsByOrderId 方法测试 ====================

    @Test
    public void testGetOrderDetailsByOrderId_Success() {
        int orderId = 10001;
        List<OrderDetail> expectedDetails = Arrays.asList(
                createOrderDetail(1, orderId, 101, 2, 10.0),
                createOrderDetail(2, orderId, 102, 1, 20.0)
        );

        when(mockOrderDetailDao.getOrderDetailsByOrderId(orderId)).thenReturn(expectedDetails);

        List<OrderDetail> result = orderService.getOrderDetailsByOrderId(orderId);

        assertEquals(2, result.size());
        assertEquals(expectedDetails, result);
        verify(mockOrderDetailDao).getOrderDetailsByOrderId(orderId);
    }

    @Test
    public void testGetOrderDetailsByOrderId_NoDetails() {
        int orderId = 10001;

        when(mockOrderDetailDao.getOrderDetailsByOrderId(orderId)).thenReturn(new ArrayList<>());

        List<OrderDetail> result = orderService.getOrderDetailsByOrderId(orderId);

        assertTrue(result.isEmpty());
        verify(mockOrderDetailDao).getOrderDetailsByOrderId(orderId);
    }

    @Test
    public void testGetOrderDetailsByOrderId_InvalidOrderId() {
        int invalidOrderId = -1;

        when(mockOrderDetailDao.getOrderDetailsByOrderId(invalidOrderId)).thenReturn(null);

        List<OrderDetail> result = orderService.getOrderDetailsByOrderId(invalidOrderId);

        assertNull(result);
        verify(mockOrderDetailDao).getOrderDetailsByOrderId(invalidOrderId);
    }

    // ==================== 边界条件和异常测试 ====================

    @Test
    public void testCreateOrder_LargeQuantity() throws SQLException {
        // 测试大数量商品
        Cart cart = createCartItem(1, 101, 10.0, Integer.MAX_VALUE, 1);
        testCartItems.add(cart);

        // 注意：价格计算可能溢出
        double expectedTotalPrice = (10.0 * Integer.MAX_VALUE) + 5.0;
        String expectedAddress = "张三 13800138000 广东省 深圳市南山区 科技园1号";

        when(mockOrderDao.createOrder(testUserId, expectedTotalPrice, expectedAddress))
                .thenReturn(10001);

        orderService.createOrder(testUserId, testCartItems, testAddress, expectedTotalPrice);

        verify(mockOrderDao).createOrder(testUserId, expectedTotalPrice, expectedAddress);
        verify(mockOrderDetailDao).createOrderDetail(10001, 101, Integer.MAX_VALUE, 10.0);
    }

    @Test
    public void testCreateOrder_MaxShopCount() throws SQLException {
        // 测试最大店铺数量（假设最多100个店铺）
        for (int i = 1; i <= 100; i++) {
            Cart cart = createCartItem(i, 100 + i, 10.0, 1, i);
            testCartItems.add(cart);
        }

        String expectedAddress = "张三 13800138000 广东省 深圳市南山区 科技园1号";

        // 每个店铺的总价都是 10.0 + 5.0 = 15.0
        when(mockOrderDao.createOrder(eq(testUserId), eq(15.0), eq(expectedAddress)))
                .thenReturn(10001)  // 第一次调用
                .thenReturn(10002)  // 第二次调用
                // ... 可以继续thenReturn
                .thenReturn(10100); // 第100次调用

        orderService.createOrder(testUserId, testCartItems, testAddress, 1500.0);

        // 验证创建了100个订单
        verify(mockOrderDao, times(100)).createOrder(eq(testUserId), eq(15.0), eq(expectedAddress));
        verify(mockOrderDetailDao, times(100)).createOrderDetail(anyInt(), anyInt(), eq(1), eq(10.0));
    }

    // ==================== 测试辅助方法 ====================

    private Cart createCartItem(int cartId, int productId, double price, int quantity, int shopId) {
        Cart cart = new Cart();
        cart.setCartId(cartId);
        cart.setProductId(productId);
        cart.setPrice(price);
        cart.setQuantity(quantity);
        cart.setShopId(shopId);
        return cart;
    }

    private Order createOrder(int orderId, int userId, double totalPrice, String status) {
        Order order = new Order();
        order.setOrderId(orderId);
        order.setUserId(userId);
        order.setTotalPrice(BigDecimal.valueOf(totalPrice));
        order.setStatus(status);
        return order;
    }

    private OrderDetail createOrderDetail(int detailId, int orderId, int productId, int quantity, double price) {
        OrderDetail detail = new OrderDetail();
        detail.setDetailId(detailId);
        detail.setOrderId(orderId);
        detail.setProductId(productId);
        detail.setQuantity(quantity);
        detail.setPrice(BigDecimal.valueOf(price));
        return detail;
    }
}