package dh12c2.hieu806.baitaplon.controller;

import dh12c2.hieu806.baitaplon.entity.*;
import dh12c2.hieu806.baitaplon.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewRepository reviewRepo;
    private final UserRepository userRepo;
    private final ProductRepository productRepo;

    public ReviewController(ReviewRepository reviewRepo, UserRepository userRepo, ProductRepository productRepo) {
        this.reviewRepo = reviewRepo;
        this.userRepo = userRepo;
        this.productRepo = productRepo;
    }

    // 🧩 1️⃣ Lấy toàn bộ review (cho admin)
    @GetMapping("/all")
    public ResponseEntity<?> getAllReviews() {
        try {
            List<Review> reviews = reviewRepo.findAll();
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "❌ Lỗi khi tải danh sách đánh giá: " + e.getMessage()
            ));
        }
    }

    // 🧩 2️⃣ Lấy danh sách review theo sản phẩm
    @GetMapping("/product/{productId}")
    public ResponseEntity<?> getReviewsByProduct(@PathVariable Long productId) {
        Product p = productRepo.findById(productId).orElse(null);
        if (p == null)
            return ResponseEntity.status(404).body(Map.of("error", "❌ Sản phẩm không tồn tại"));

        return ResponseEntity.ok(reviewRepo.findByProduct(p));
    }

    // 🧩 3️⃣ Người dùng gửi đánh giá
    @PostMapping("/add")
    public ResponseEntity<?> addReview(@RequestBody Map<String, Object> body) {
        try {
            Long userId = Long.valueOf(body.get("userId").toString());
            Long productId = Long.valueOf(body.get("productId").toString());
            int rating = ((Number) body.get("rating")).intValue();
            String comment = body.get("comment").toString();

            User user = userRepo.findById(userId).orElse(null);
            Product product = productRepo.findById(productId).orElse(null);

            if (user == null || product == null)
                return ResponseEntity.badRequest().body(Map.of("error", "❌ User hoặc Product không tồn tại"));

            // 🧩 Kiểm tra người dùng đã mua sản phẩm chưa
            if (!reviewRepo.hasUserPurchasedProduct(userId, productId)) {
                return ResponseEntity.status(403).body(Map.of(
                        "error", "⚠️ Bạn chưa mua sản phẩm này nên không thể đánh giá"
                ));
            }

            // 🧩 Kiểm tra đã đánh giá rồi
            if (reviewRepo.existsByProductAndUser(product, user)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "⚠️ Bạn đã đánh giá sản phẩm này rồi"
                ));
            }

            Review review = new Review();
            review.setProduct(product);
            review.setUser(user);
            review.setRating(rating);
            review.setComment(comment);
            reviewRepo.save(review);

            return ResponseEntity.ok(Map.of("message", "✅ Đánh giá thành công!"));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                    "error", "❌ Lỗi khi xử lý đánh giá: " + e.getMessage()
            ));
        }
    }
}
