package dh12c2.hieu806.baitaplon.service;

import dh12c2.hieu806.baitaplon.dto.*;
import dh12c2.hieu806.baitaplon.entity.*;
import dh12c2.hieu806.baitaplon.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final CartItemRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;
    private final MomoService momoService;

    public OrderService(OrderRepository orderRepo,
                        CartItemRepository cartRepo,
                        ProductRepository productRepo,
                        UserRepository userRepo,
                        MomoService momoService) {
        this.orderRepo = orderRepo;
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.momoService = momoService;
    }

    // ================== 🛒 GIỎ HÀNG ==================
    public CartDTO getCart(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));

        List<CartItemDTO> items = cartRepo.findByUser(user).stream()
                .map(CartItemDTO::fromEntity)
                .toList();

        double total = items.stream()
                .mapToDouble(CartItemDTO::getTotalPrice)
                .sum();

        return new CartDTO(items, total);
    }

    public CartItem addToCart(Long userId, Long productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("❌ Quantity must be > 0");

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Product not found"));

        if (product.getStock() < qty)
            throw new IllegalArgumentException("❌ Not enough stock");

        return cartRepo.findByUserAndProduct(user, product)
                .map(existing -> {
                    int newQty = existing.getQuantity() + qty;
                    if (product.getStock() < newQty)
                        throw new IllegalArgumentException("❌ Not enough stock for update");
                    existing.setQuantity(newQty);
                    return cartRepo.save(existing);
                })
                .orElseGet(() -> {
                    CartItem item = new CartItem();
                    item.setUser(user);
                    item.setProduct(product);
                    item.setQuantity(qty);
                    return cartRepo.save(item);
                });
    }

    public CartItem updateCartItem(Long userId, Long productId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("❌ Quantity must be > 0");

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Product not found"));

        CartItem item = cartRepo.findByUserAndProduct(user, product)
                .orElseThrow(() -> new IllegalArgumentException("❌ Cart item not found"));

        if (product.getStock() < qty)
            throw new IllegalArgumentException("❌ Not enough stock");

        item.setQuantity(qty);
        return cartRepo.save(item);
    }

    public void removeFromCart(Long userId, Long productId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Product not found"));

        cartRepo.findByUserAndProduct(user, product)
                .ifPresent(cartRepo::delete);
    }

    // ================== 💳 ĐẶT HÀNG ==================
    @Transactional
    public Map<String, Object> placeOrder(Long userId, String paymentMethod) throws Exception {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        List<CartItem> cart = cartRepo.findByUser(user);

        if (cart.isEmpty()) throw new IllegalArgumentException("❌ Cart is empty");

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        double total = 0.0;
        for (CartItem ci : cart) {
            Product p = ci.getProduct();
            if (p.getStock() < ci.getQuantity())
                throw new IllegalArgumentException("❌ Not enough stock for " + p.getName());

            // Giảm tồn kho
            p.setStock(p.getStock() - ci.getQuantity());
            productRepo.save(p);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(p.getPrice() * ci.getQuantity());
            order.getItems().add(oi);
            total += oi.getPrice();
        }

        order.setTotalPrice(total);
        Order savedOrder = orderRepo.save(order);

        // ✅ Xóa giỏ hàng
        cartRepo.deleteAll(cart);

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", savedOrder.getId());
        response.put("total", total);

        // ✅ Nếu thanh toán bằng MoMo thì tạo link thanh toán
        if ("momo".equalsIgnoreCase(paymentMethod)) {
            String momoOrderId = System.currentTimeMillis() + "_" + savedOrder.getId();
            savedOrder.setMomoOrderId(momoOrderId);
            orderRepo.save(savedOrder);

            String payUrl = momoService.createPayment(savedOrder.getId(), total);
            response.put("payUrl", payUrl);
            response.put("momoOrderId", momoOrderId);
        }

        return response;
    }

    // ================== 👤 USER ==================
    public Order findById(Long orderId) {
        return orderRepo.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Order not found with id: " + orderId));
    }

    public Order findByMomoOrderId(String momoOrderId) {
        return orderRepo.findByMomoOrderId(momoOrderId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Order not found with momo_order_id: " + momoOrderId));
    }

    public List<Order> getOrdersByUser(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("❌ User not found"));
        return orderRepo.findByUser(user);
    }

    // ================== 🧩 ADMIN ==================
    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }

    @Transactional
    public Order updateStatus(Long orderId, OrderStatus status) {
        Order order = findById(orderId);
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(status);

        // Nếu hủy đơn => hoàn lại tồn kho
        if (status == OrderStatus.CANCELLED && oldStatus != OrderStatus.CANCELLED) {
            order.getItems().forEach(item -> {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepo.save(product);
            });
        }

        return orderRepo.save(order);
    }

    // ================== 🪙 MOMO CALLBACK ==================
    public void updateOrderStatusByMomo(String momoOrderId, String status) {
        Optional<Order> optionalOrder = orderRepo.findByMomoOrderId(momoOrderId);

        if (optionalOrder.isEmpty()) {
            System.err.println("⚠️ [MoMo IPN] Không tìm thấy đơn hàng momo_order_id = " + momoOrderId);
            return;
        }

        Order order = optionalOrder.get();

        try {
            order.setStatus(OrderStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            order.setStatus(OrderStatus.PENDING);
        }

        orderRepo.save(order);
        System.out.println("✅ [MoMo IPN] Đơn hàng MoMo " + momoOrderId + " → trạng thái: " + order.getStatus().name());
    }

    // ================== 🧾 DTO HỖ TRỢ ==================
    public List<OrderDTO> getOrderHistoryDTO(Long userId) {
        return getOrdersByUser(userId).stream()
                .map(this::toOrderDTO)
                .collect(Collectors.toList());
    }

    public OrderDTO getOrderDetailDTO(Long orderId, Long userId) {
        Order order = findById(orderId);
        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("❌ Access denied: This order does not belong to you");
        }
        return toOrderDTO(order);
    }

    // ✅ CHỈNH LẠI HÀM CHUYỂN ENTITY → DTO (thêm createdAt & updatedAt)
    private OrderDTO toOrderDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getStatus().name(),
                order.getTotalPrice(),
                order.getCreatedAt(),    // ✅ thêm ngày tạo
                order.getUpdatedAt(),    // ✅ thêm ngày cập nhật
                order.getUser() != null ? UserDTO.fromEntity(order.getUser()) : null,
                order.getItems() != null
                        ? order.getItems().stream()
                        .map(OrderItemDTO::fromEntity)
                        .collect(Collectors.toList())
                        : null
        );
    }
}
