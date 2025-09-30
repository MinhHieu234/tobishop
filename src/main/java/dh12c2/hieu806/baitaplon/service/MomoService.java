package dh12c2.hieu806.baitaplon.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private static final String ENDPOINT = "https://test-payment.momo.vn/v2/gateway/api/create";
    private static final String PARTNER_CODE = "MOMOBKUN20180529";
    private static final String ACCESS_KEY   = "klm05TvNBzhg7h7j";
    private static final String SECRET_KEY   = "at67qH6mk8w5Y1nAyMoYKMWACiEi2bsa";

    private static final String RETURN_URL = "http://localhost:3000/payment/momo/callback";
    private static final String NOTIFY_URL = "http://localhost:8080/api/payment/momo/ipn";

    public String createPayment(Long orderId, double amount) throws Exception {
        String requestId = UUID.randomUUID().toString();
        String momoOrderId = System.currentTimeMillis() + "_" + orderId;
        String orderInfo = "Thanh toán đơn hàng #" + orderId;

        // requestType có thể là "captureWallet" (ví MoMo) hoặc "payWithATM"
        String requestType = "captureWallet";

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

        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        String signature = bytesToHex(sha256_HMAC.doFinal(rawHash.getBytes(StandardCharsets.UTF_8)));

        // JSON body
        Map<String, Object> payload = new HashMap<>();
        payload.put("partnerCode", PARTNER_CODE);
        payload.put("partnerName", "SoccerShop");
        payload.put("storeId", "SoccerShop_01");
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

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ENDPOINT))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode node = mapper.readTree(response.body());
        if (node.has("payUrl")) {
            return node.get("payUrl").asText();
        }
        throw new RuntimeException("MoMo không trả về payUrl: " + response.body());
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) result.append(String.format("%02x", b));
        return result.toString();
    }
}
