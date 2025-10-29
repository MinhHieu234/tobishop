import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import {
    Button,
    Box,
    Typography,
    CircularProgress,
    Card,
    CardMedia,
    CardContent,
    Divider,
    TextField,
    MenuItem,
} from "@mui/material";

interface Product {
    id: number;
    name: string;
    price: number;
    stock: number;
    description?: string;
    imageUrl?: string;
    color?: string;
    size?: string;
    categoryName?: string;
}

const ProductDetail: React.FC = () => {
    const { id } = useParams<{ id: string }>();
    const [product, setProduct] = useState<Product | null>(null);
    const [loading, setLoading] = useState(true);
    const [quantity, setQuantity] = useState(1);
    const [selectedSize, setSelectedSize] = useState("");
    const navigate = useNavigate();

    useEffect(() => {
        const fetchData = async () => {
            try {
                const res = await axiosClient.get(`/public/products/${id}`);
                setProduct(res.data);
            } catch (error) {
                console.error("❌ Lỗi tải chi tiết sản phẩm:", error);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, [id]);

    if (loading) return <CircularProgress sx={{ mt: 5 }} />;
    if (!product)
        return (
            <Typography variant="h6" sx={{ mt: 5, color: "red" }}>
                ❌ Không tìm thấy sản phẩm!
            </Typography>
        );

    const sizeOptions = product.size ? product.size.split(",") : [];

    // ✅ Gọi API /cart/add
    const handleAddToCart = async () => {
        const token = localStorage.getItem("token");
        if (!token) {
            alert("⚠️ Bạn cần đăng nhập để thêm sản phẩm vào giỏ hàng!");
            navigate("/login");
            return;
        }

        try {
            const res = await axiosClient.post("/cart/add", {
                productId: product.id,
                quantity,
                size: selectedSize || null,
            });
            console.log("✅ [CART ADD SUCCESS]", res.data);
            alert(res.data.message || "Đã thêm vào giỏ hàng!");
        } catch (err: any) {
            console.error("❌ [CART ADD ERROR]", err.response?.data || err.message);
            alert(err.response?.data?.error || "Không thể thêm vào giỏ hàng!");
        }
    };

    const handleBuyNow = async () => {
        await handleAddToCart();
        navigate("/cart");
    };

    return (
        <Box sx={{ display: "flex", justifyContent: "center", mt: 5 }}>
            <Card sx={{ maxWidth: 900, p: 3, boxShadow: 3, borderRadius: 4 }}>
                <Box
                    sx={{
                        display: "grid",
                        gridTemplateColumns: { xs: "1fr", md: "1fr 1fr" },
                        gap: 3,
                    }}
                >
                    <CardMedia
                        component="img"
                        image={product.imageUrl || "https://via.placeholder.com/400"}
                        alt={product.name}
                        sx={{
                            width: "100%",
                            height: 350,
                            objectFit: "contain",
                            borderRadius: 3,
                        }}
                    />

                    <CardContent>
                        <Typography variant="h4" gutterBottom>
                            {product.name}
                        </Typography>

                        <Typography variant="h5" color="primary" gutterBottom>
                            💰 {product.price.toLocaleString()} VND
                        </Typography>

                        <Divider sx={{ my: 2 }} />

                        <Typography>
                            <strong>Danh mục:</strong> {product.categoryName || "Không có"}
                        </Typography>
                        <Typography>
                            <strong>Tồn kho:</strong>{" "}
                            {product.stock > 0 ? `${product.stock} sản phẩm` : "Hết hàng"}
                        </Typography>

                        {sizeOptions.length > 0 && (
                            <TextField
                                select
                                fullWidth
                                label="Chọn size"
                                value={selectedSize}
                                onChange={(e) => setSelectedSize(e.target.value)}
                                sx={{ mt: 2 }}
                            >
                                {sizeOptions.map((s) => (
                                    <MenuItem key={s.trim()} value={s.trim()}>
                                        {s.trim()}
                                    </MenuItem>
                                ))}
                            </TextField>
                        )}

                        <TextField
                            type="number"
                            label="Số lượng"
                            fullWidth
                            value={quantity}
                            onChange={(e) => setQuantity(Number(e.target.value))}
                            sx={{ mt: 2 }}
                            inputProps={{ min: 1, max: product.stock }}
                        />

                        <Divider sx={{ my: 2 }} />
                        <Typography sx={{ color: "#555" }}>
                            {product.description || "Không có mô tả chi tiết."}
                        </Typography>

                        <Box sx={{ mt: 3, display: "flex", gap: 2 }}>
                            <Button variant="contained" color="primary" onClick={handleAddToCart}>
                                🛒 Thêm vào giỏ
                            </Button>
                            <Button variant="contained" color="error" onClick={handleBuyNow}>
                                ⚡ Mua ngay
                            </Button>
                            <Button variant="outlined" onClick={() => navigate(-1)}>
                                ← Quay lại
                            </Button>
                        </Box>
                    </CardContent>
                </Box>
            </Card>
        </Box>
    );
};

export default ProductDetail;
