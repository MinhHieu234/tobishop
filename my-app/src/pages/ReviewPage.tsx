import { useEffect, useState } from "react";
import {
    Box,
    Typography,
    TextField,
    Button,
    Rating,
    Alert,
    CircularProgress,
} from "@mui/material";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";
import api from "../api/axiosClient";
import { useParams, useNavigate } from "react-router-dom";

interface Product {
    id: number;
    name: string;
    price: number;
    imageUrl?: string;
}

export default function ReviewPage() {
    const { id } = useParams(); // productId
    const navigate = useNavigate();
    const { userId, token } = useSelector((state: RootState) => state.auth);

    const [rating, setRating] = useState<number | null>(5);
    const [comment, setComment] = useState("");
    const [message, setMessage] = useState<string | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [product, setProduct] = useState<Product | null>(null);
    const [loading, setLoading] = useState(true);

    // ✅ Load thông tin sản phẩm
    useEffect(() => {
        if (!id) return;
        const fetchProduct = async () => {
            try {
                setLoading(true);
                const res = await api.get(`/public/products/${id}`);
                setProduct(res.data);
            } catch {
                setError("❌ Không tìm thấy sản phẩm này!");
                setProduct(null);
            } finally {
                setLoading(false);
            }
        };
        fetchProduct();
    }, [id]);

    // ✅ Gửi đánh giá
    const handleSubmit = async () => {
        if (!token) {
            alert("⚠️ Bạn cần đăng nhập để đánh giá sản phẩm!");
            navigate("/login");
            return;
        }

        if (!rating || comment.trim() === "") {
            setMessage("⚠️ Vui lòng nhập đầy đủ thông tin trước khi gửi!");
            return;
        }

        try {
            const res = await api.post("/reviews/add", {
                userId,
                productId: id,
                rating,
                comment,
            });
            setMessage(res.data.message || "✅ Đánh giá thành công!");
            setComment("");
            setRating(5);
        } catch (err: any) {
            console.error("❌ Lỗi khi gửi đánh giá:", err);
            setMessage(err.response?.data?.error || "Không thể gửi đánh giá!");
        }
    };

    // ✅ Chuẩn hóa ảnh
    const getImageUrl = (url?: string) => {
        if (!url) return "/no-image.png";
        if (url.startsWith("http")) return url;
        return `http://localhost:8080${url}`;
    };

    if (loading)
        return (
            <Box textAlign="center" mt={10}>
                <CircularProgress />
                <Typography mt={2}>Đang tải sản phẩm...</Typography>
            </Box>
        );

    if (error)
        return (
            <Box textAlign="center" mt={10}>
                <Alert severity="error">{error}</Alert>
                <Button variant="contained" sx={{ mt: 2 }} onClick={() => navigate("/")}>
                    ← Quay lại trang chủ
                </Button>
            </Box>
        );

    return (
        <Box sx={{ p: 4, maxWidth: 600, mx: "auto" }}>
            {/* 🖼️ Thông tin sản phẩm */}
            {product && (
                <Box
                    sx={{
                        display: "flex",
                        alignItems: "center",
                        gap: 2,
                        mb: 3,
                        p: 2,
                        borderRadius: 2,
                        boxShadow: "0 2px 6px rgba(0,0,0,0.1)",
                    }}
                >
                    <img
                        src={getImageUrl(product.imageUrl)}
                        alt={product.name}
                        style={{
                            width: 90,
                            height: 90,
                            objectFit: "cover",
                            borderRadius: 8,
                        }}
                        onError={(e) => {
                            (e.target as HTMLImageElement).src = "/no-image.png";
                        }}
                    />
                    <Box>
                        <Typography variant="h6">{product.name}</Typography>
                        <Typography variant="body2" color="gray">
                            Giá: {product.price.toLocaleString()}₫
                        </Typography>
                    </Box>
                </Box>
            )}

            <Typography variant="h5" gutterBottom>
                ✍️ Đánh giá sản phẩm #{id}
            </Typography>

            {message && (
                <Alert severity="info" sx={{ mb: 2 }}>
                    {message}
                </Alert>
            )}

            <Rating
                value={rating}
                onChange={(e, val) => setRating(val)}
                sx={{ mb: 2 }}
            />
            <TextField
                label="Nhận xét của bạn"
                multiline
                rows={4}
                fullWidth
                value={comment}
                onChange={(e) => setComment(e.target.value)}
            />
            <Button variant="contained" sx={{ mt: 2 }} onClick={handleSubmit}>
                Gửi đánh giá
            </Button>
        </Box>
    );
}
