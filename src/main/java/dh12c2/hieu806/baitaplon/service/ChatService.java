package dh12c2.hieu806.baitaplon.service;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ChatService {

    @Value("${openai.api.key}")
    private String apiKey;

    private static final String API_URL = "https://api.openai.com/v1/chat/completions";

    // 🧠 Bộ câu hỏi nhanh (FAQ)
    private static final Map<String, String> FAQ = new LinkedHashMap<>();

    static {
        // 🚚 Vận chuyển
        FAQ.put("freeship", "TobiShop miễn phí vận chuyển cho đơn hàng từ **499.000đ trở lên** 👗");
        FAQ.put("ship free", "Shop freeship với đơn hàng từ **499.000đ** bạn nhé 🚚");
        FAQ.put("phí ship", "Phí ship dao động từ **20.000 - 35.000đ** tùy khu vực 📦");
        FAQ.put("vận chuyển", "Shop gửi hàng toàn quốc qua Giao Hàng Nhanh, J&T và Viettel Post 💨");

        // 🔁 Đổi trả
        FAQ.put("đổi trả", "Bạn có thể **đổi trả trong vòng 7 ngày** nếu sản phẩm chưa qua sử dụng 💬");
        FAQ.put("bảo hành", "Sản phẩm thời trang không có bảo hành, nhưng được hỗ trợ đổi trong 7 ngày nhé 💁‍♀️");
        FAQ.put("hoàn tiền", "Nếu sản phẩm lỗi do nhà sản xuất, TobiShop hoàn tiền 100% 💵");

        // 👕 Size / kích thước
        FAQ.put("size", "Shop có đủ size từ **S đến XL**. Bạn có thể nói chiều cao và cân nặng để tôi tư vấn nhé 👕");
        FAQ.put("kích thước", "Shop có size **S, M, L, XL**, vui lòng xem bảng size chi tiết trên trang sản phẩm 👗");
        FAQ.put("mặc size", "Bạn vui lòng nói chiều cao và cân nặng để tôi giúp chọn size phù hợp nhé 👕");
        FAQ.put("form áo", "Áo dáng regular fit, hơi rộng nhẹ — dễ phối đồ và thoải mái 👔");
        FAQ.put("form quần", "Quần form slim fit, co giãn nhẹ giúp tôn dáng 👖");

        // 💳 Thanh toán
        FAQ.put("thanh toán", "Shop hỗ trợ **COD (nhận hàng trả tiền)** và **chuyển khoản ngân hàng** 💳");
        FAQ.put("online", "Bạn có thể thanh toán online qua MoMo hoặc ngân hàng nhé 🌐");
        FAQ.put("momo", "Shop hỗ trợ thanh toán MoMo — an toàn và nhanh chóng 💜");

        // 🛍️ Sản phẩm / chất lượng
        FAQ.put("chất vải", "Sản phẩm làm từ vải **cotton 100%**, thấm hút mồ hôi tốt và thoáng mát ☁️");
        FAQ.put("xuất xứ", "Sản phẩm của TobiShop được may tại Việt Nam 🇻🇳");
        FAQ.put("sản xuất", "Toàn bộ sản phẩm được sản xuất tại Việt Nam với tiêu chuẩn xuất khẩu 🇻🇳");
        FAQ.put("hàng mới", "Shop cập nhật mẫu mới mỗi tuần, bạn có thể xem mục 'Khuyến mãi' hoặc 'Sản phẩm mới' ✨");

        // 🎁 Khuyến mãi / ưu đãi
        FAQ.put("khuyến mãi", "Hiện TobiShop đang giảm **10% cho đơn từ 500k** và **freeship toàn quốc** 🎉");
        FAQ.put("sale", "Shop đang có chương trình **sale đến 50%**, bạn ghé ngay mục 'Khuyến mãi' nhé 🛍️");
        FAQ.put("giảm giá", "Hiện đang có giảm giá đến **50%** cho áo thun và quần jeans 🔥");

        // 💬 Hỗ trợ
        FAQ.put("liên hệ", "Bạn có thể liên hệ qua **Hotline: 0123 456 789** hoặc fanpage **TobiShop Official** 📞");
        FAQ.put("hotline", "Hotline hỗ trợ khách hàng: **0123 456 789** (8h - 21h) ☎️");
        FAQ.put("giờ mở cửa", "Shop mở cửa **8h00 - 21h00 hàng ngày**, kể cả cuối tuần 🕘");
        FAQ.put("địa chỉ", "TobiShop tại **1 Đại Cồ Việt, Hai Bà Trưng, Hà Nội** 📍");
    }

    public String askChatGPT(String message) {
        try {
            String msg = message.toLowerCase().trim();

            // 1️⃣ Ưu tiên bắt chiều cao + cân nặng
            String sizeSuggestion = detectBodySize(msg);
            if (sizeSuggestion != null) {
                return sizeSuggestion + "\nBạn muốn tôi gợi ý thêm kiểu áo/quần phù hợp không? 👚👖";
            }

            // 2️⃣ Chỉ tra FAQ nếu không chứa số
            if (!msg.matches(".*\\d+.*")) {
                for (Map.Entry<String, String> entry : FAQ.entrySet()) {
                    String key = entry.getKey().toLowerCase();
                    if (msg.contains(key)) {
                        return entry.getValue();
                    }
                }
            }

            // 3️⃣ Nếu không có trong FAQ → gọi OpenAI
            if (apiKey == null || apiKey.isBlank()) {
                throw new IllegalStateException("⚠️ OPENAI_API_KEY chưa được cấu hình!");
            }

            String jsonBody = """
                {
                  "model": "gpt-3.5-turbo",
                  "messages": [
                    {"role": "system", "content": "Bạn là TobiBot, trợ lý thời trang thân thiện của TobiShop. Hãy trả lời ngắn gọn, dễ thương, thân thiện và có emoji."},
                    {"role": "user", "content": "%s"}
                  ]
                }
            """.formatted(message.replace("\"", "'"));

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return "❌ Xin lỗi, máy chủ ChatGPT không phản hồi (mã " + response.statusCode() + ")";
            }

            JSONObject jsonObj = new JSONObject(response.body());
            JSONArray choices = jsonObj.optJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return "🤖 Tôi chưa hiểu rõ ý bạn, bạn có thể nói lại không?";
            }

            JSONObject firstChoice = choices.optJSONObject(0);
            JSONObject messageObj = firstChoice != null ? firstChoice.optJSONObject("message") : null;
            String reply = messageObj != null ? messageObj.optString("content", "") : "";
            return reply.isBlank() ? "🤖 Tôi chưa hiểu rõ ý bạn, bạn có thể nói lại không?" : reply;

        } catch (Exception e) {
            e.printStackTrace();
            return "⚠️ Lỗi hệ thống: " + e.getMessage();
        }
    }

    // 📏 Nhận diện và tư vấn size theo chiều cao + cân nặng
    private String detectBodySize(String message) {
        Pattern pattern = Pattern.compile("(1\\.?[0-9]{2})\\s*(m|met)?\\D*(\\d{2,3})\\s*(kg|cân)?",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(message);

        if (matcher.find()) {
            double height = Double.parseDouble(matcher.group(1));
            int weight = Integer.parseInt(matcher.group(3));
            if (height < 3) height *= 100; // nếu nhập 1.7 → đổi thành 170cm

            String size;
            if (height < 160 && weight < 55) size = "S";
            else if (height < 170 && weight < 65) size = "M";
            else if (height < 180 && weight < 75) size = "L";
            else size = "XL";

            return String.format("Với chiều cao %.0fcm và cân nặng %dkg, bạn nên chọn size **%s** 👕",
                    height, weight, size);
        }

        return null;
    }
}
