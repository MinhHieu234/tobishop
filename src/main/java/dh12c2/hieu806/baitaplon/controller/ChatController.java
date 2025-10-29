package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*") // Cho phép React gọi
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping
    public Map<String, String> chat(@RequestBody Map<String, String> body) {
        try {
            if (body == null || !body.containsKey("message")) {
                return Map.of("reply", "⚠️ Không nhận được nội dung tin nhắn.");
            }

            String message = body.get("message");
            System.out.println("💬 [ChatController] Nhận tin nhắn: " + message);

            // Gọi ChatGPT
            String reply = chatService.askChatGPT(message);
            System.out.println("🤖 [ChatController] Trả lời: " + reply);

            return Map.of("reply", reply);

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("error", "❌ Lỗi xử lý chatbot: " + e.getMessage());
        }
    }

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("message", "✅ ChatController đang hoạt động!");
    }
}
