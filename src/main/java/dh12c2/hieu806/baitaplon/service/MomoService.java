package dh12c2.hieu806.baitaplon.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dh12c2.hieu806.baitaplon.entity.Order;
import dh12c2.hieu806.baitaplon.repository.OrderRepository;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class MomoService {

    private final OrderRepository orderRepo;

    public MomoService(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    // ==========================
    // ⚙️ Cấu hình MoMo Test
    // ==========================
    private static final String ENDPOINT     = "https://test-payment.momo.vn/v2/gateway/api/create";
    private static final String PARTNER_CODE = "MOMOBKUN20180529";
    private static final String ACCESS_KEY   = "klm05TvNBzhg7h7j";
    private static final String SECRET_KEY   = "at67qH6mk8w5Y1nAyMoYKMWACiEi2bsa";

    private static final String RETURN_URL = "http://localhost:3000/payment/momo/callback";
    private static final String NOTIFY_URL = "https://prelexical-nonlubricious-vanita.ngrok-free.dev/api/payment/momo/ipn";

    // ==========================
    // 💳 Tạo yêu cầu thanh toán
    // ==========================
    public String createPayment(Long orderId, double amount) throws Exception {
        // 🧩 Validate ID thật trong DB
        if (orderId == null || orderId > 1_000_000_000L) {
            throw new IllegalArgumentException("⚠️ orderId không hợp lệ (timestamp hoặc null), cần ID thật trong DB!");
        }

        String requestId = UUID.randomUUID().toString();
        String momoOrderId = System.currentTimeMillis() + "_" + orderId;
        String orderInfo = "Thanh toán đơn hàng #" + orderId;
        String requestType = "payWithATM";

        // ✅ Lưu momo_order_id vào DB
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("❌ Order not found in DB với id: " + orderId));
        order.setMomoOrderId(momoOrderId);
        orderRepo.save(order);
        System.out.println("💾 [DB] Lưu momo_order_id = " + momoOrderId + " cho đơn hàng #" + orderId);

        // 🔐 Sinh chữ ký HMAC SHA256
        String rawHash = "accessKey=" + ACCESS_KEY +
                "&amount=" + (int) amount +
                "&extraData=" +
                "&ipnUrl=" + NOTIFY_URL +
                "&orderId=" + momoOrderId +
                "&orderInfo=" + orderInfo +
                "&partnerCode=" + PARTNER_CODE +
                "&redirectUrl=" + RETURN_URL +
                "&requestId=" + requestId +
                "&requestType=" + requestType;

        Mac hmacSHA256 = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        hmacSHA256.init(secretKey);
        String signature = bytesToHex(hmacSHA256.doFinal(rawHash.getBytes(StandardCharsets.UTF_8)));

        // 📦 JSON gửi đi
        Map<String, Object> payload = new HashMap<>();
        payload.put("partnerCode", PARTNER_CODE);
        payload.put("partnerName", "ShopFashion");
        payload.put("storeId", "ShopFashion_01");
        payload.put("requestId", requestId);
        payload.put("amount", (int) amount);
        payload.put("orderId", momoOrderId);
        payload.put("orderInfo", orderInfo);
        payload.put("redirectUrl", RETURN_URL);
        payload.put("ipnUrl", NOTIFY_URL);
        payload.put("lang", "vi");
        payload.put("extraData", "");
        payload.put("requestType", requestType);
        payload.put("signature", signature);

        ObjectMapper mapper = new ObjectMapper();
        String jsonPayload = mapper.writeValueAsString(payload);

        // 🌐 Gửi request tới MoMo endpoint
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("📤 [MoMo Request] " + jsonPayload);
        System.out.println("📥 [MoMo Response] " + response.body());

        // 🧾 Xử lý phản hồi JSON
        JsonNode node = mapper.readTree(response.body());
        if (node.has("payUrl")) {
            String payUrl = node.get("payUrl").asText();
            System.out.println("✅ [MoMo] payUrl = " + payUrl);
            return payUrl;
        } else if (node.has("errorCode")) {
            throw new RuntimeException("⚠️ MoMo ErrorCode: " + node.get("errorCode").asText());
        } else {
            throw new RuntimeException("❌ MoMo không trả về payUrl: " + response.body());
        }
    }

    // ==========================
    // 🔐 Chuyển byte[] → hex
    // ==========================
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
