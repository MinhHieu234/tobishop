import React, { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";
import { useNavigate } from "react-router-dom";
import {
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    Button,
    MenuItem,
    TextField,
    CircularProgress,
    Box,
    Typography,
} from "@mui/material";

interface Product {
    id: number;
    name: string;
    price: number;
    stock: number;
    imageUrl?: string;
    description?: string;
    size?: string;
}

const Products: React.FC = () => {
    const [products, setProducts] = useState<Product[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const { username } = useSelector((state: RootState) => state.auth);
    const navigate = useNavigate();

    // Popup chọn size
    const [openDialog, setOpenDialog] = useState(false);
    const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);
    const [selectedSize, setSelectedSize] = useState("");

    // ✅ Lấy danh mục / từ khóa từ URL
    const [category, setCategory] = useState<string | null>(null);
    const [keyword, setKeyword] = useState<string | null>(null);

    useEffect(() => {
        const params = new URLSearchParams(window.location.search);
        setCategory(params.get("category"));
        setKeyword(params.get("keyword"));
    }, [window.location.search]);

    // ✅ Load sản phẩm theo category hoặc keyword
    useEffect(() => {
        const fetchProducts = async () => {
            setLoading(true);
            try {
                const res = await axiosClient.get("/public/products", {
                    params: { category, keyword },
                });

                console.log("📦 [API /public/products] Response:", res.data);

                // ✅ Kiểm tra dạng dữ liệu trả về
                const data = res.data;
                let list: Product[] = [];

                if (Array.isArray(data)) {
                    list = data;
                } else if (Array.isArray(data.items)) {
                    list = data.items;
                } else if (Array.isArray(data.data?.items)) {
                    list = data.data.items;
                } else {
                    console.warn("⚠️ API /public/products không trả về mảng:", data);
                }

                setProducts(list);
            } catch (err) {
                console.error("❌ Lỗi tải sản phẩm:", err);
                alert("Không thể tải danh sách sản phẩm!");
            } finally {
                setLoading(false);
            }
        };
        fetchProducts();
    }, [category, keyword]);

    // ✅ Thêm vào giỏ
    const handleAddToCart = async (productId: number, size?: string) => {
        const token = localStorage.getItem("token");
        if (!token) {
            alert("⚠️ Bạn cần đăng nhập để thêm sản phẩm vào giỏ hàng!");
            navigate("/login");
            return;
        }

        const product = products.find((p) => p.id === productId);
        if (!product) return;

        try {
            setLoading(true);
            const cartItem = {
                id: product.id,
                name: product.name,
                price: product.price,
                quantity: 1,
                imageUrl: product.imageUrl,
                size: size || null,
            };

            const existingCart = JSON.parse(localStorage.getItem("cart") || "[]");
            const updatedCart = [...existingCart, cartItem];
            localStorage.setItem("cart", JSON.stringify(updatedCart));

            alert(`✅ Đã thêm sản phẩm${size ? ` (size ${size})` : ""} vào giỏ hàng!`);
        } catch (err: any) {
            console.error("❌ Lỗi khi thêm vào giỏ:", err);
            alert("Không thể thêm vào giỏ hàng, vui lòng thử lại!");
        } finally {
            setLoading(false);
        }
    };

    // ✅ Mua ngay
    const handleBuyNow = (product: Product) => {
        if (product.size || product.name.toLowerCase().includes("áo")) {
            setSelectedProduct(product);
            setOpenDialog(true);
        } else {
            handleAddToCart(product.id);
            navigate("/cart");
        }
    };

    const handleConfirmSize = () => {
        if (!selectedProduct) return;
        if (!selectedSize) {
            alert("⚠️ Vui lòng chọn size trước khi mua!");
            return;
        }
        handleAddToCart(selectedProduct.id, selectedSize);
        setOpenDialog(false);
        navigate("/cart");
    };

    const handleViewDetail = (id: number) => {
        navigate(`/products/${id}`);
    };

    // 🧩 Nếu đang loading
    if (loading)
        return (
            <Box textAlign="center" mt={10}>
                <CircularProgress />
                <Typography mt={2}>Đang tải sản phẩm...</Typography>
            </Box>
        );

    return (
        <Box textAlign="center" mt={5} px={2}>
            <Typography variant="h5" gutterBottom fontWeight="bold">
                🛍️ {category ? `Sản phẩm thuộc danh mục: ${category.toUpperCase()}` : "Danh sách sản phẩm"}
            </Typography>
            <Typography color="text.secondary">
                Xin chào <b>{username || "Khách"}</b>
            </Typography>

            {products.length === 0 ? (
                <Typography mt={5} fontSize={20}>
                    Không có sản phẩm nào 😥
                </Typography>
            ) : (
                <Box
                    display="flex"
                    justifyContent="center"
                    flexWrap="wrap"
                    gap={3}
                    mt={3}
                >
                    {products.map((p) => (
                        <Box
                            key={p.id}
                            onClick={() => handleViewDetail(p.id)}
                            sx={{
                                width: 230,
                                borderRadius: 2,
                                boxShadow: "0 2px 10px rgba(0,0,0,0.15)",
                                bgcolor: "#fff",
                                p: 2,
                                cursor: "pointer",
                                transition: "transform 0.2s, box-shadow 0.2s",
                                "&:hover": { transform: "translateY(-4px)" },
                            }}
                        >
                            <img
                                src={p.imageUrl || "https://via.placeholder.com/200"}
                                alt={p.name}
                                style={{
                                    width: "100%",
                                    height: 180,
                                    objectFit: "cover",
                                    borderRadius: 8,
                                    marginBottom: 10,
                                }}
                            />
                            <Typography fontWeight="bold">{p.name}</Typography>
                            <Typography color="error" fontWeight="bold">
                                {p.price.toLocaleString()} ₫
                            </Typography>
                            <Typography fontSize={13} color="text.secondary">
                                Tồn kho: {p.stock}
                            </Typography>

                            <Box display="flex" gap={1} mt={1}>
                                <Button
                                    fullWidth
                                    variant="contained"
                                    color="primary"
                                    size="small"
                                    onClick={(e) => {
                                        e.stopPropagation();
                                        handleAddToCart(p.id);
                                    }}
                                >
                                    🛒 Thêm
                                </Button>
                                <Button
                                    fullWidth
                                    variant="contained"
                                    color="error"
                                    size="small"
                                    onClick={(e) => {
                                        e.stopPropagation();
                                        handleBuyNow(p);
                                    }}
                                >
                                    ⚡ Mua
                                </Button>
                            </Box>
                        </Box>
                    ))}
                </Box>
            )}

            {/* 🧩 Popup chọn size */}
            <Dialog open={openDialog} onClose={() => setOpenDialog(false)}>
                <DialogTitle>👕 Chọn size sản phẩm</DialogTitle>
                <DialogContent sx={{ minWidth: 300 }}>
                    <TextField
                        select
                        fullWidth
                        label="Size"
                        value={selectedSize}
                        onChange={(e) => setSelectedSize(e.target.value)}
                        sx={{ mt: 2 }}
                    >
                        {selectedProduct?.size
                            ? selectedProduct.size.split(",").map((s) => (
                                <MenuItem key={s.trim()} value={s.trim()}>
                                    {s.trim()}
                                </MenuItem>
                            ))
                            : ["S", "M", "L", "XL"].map((s) => (
                                <MenuItem key={s} value={s}>
                                    {s}
                                </MenuItem>
                            ))}
                    </TextField>
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpenDialog(false)}>Hủy</Button>
                    <Button variant="contained" onClick={handleConfirmSize}>
                        Xác nhận
                    </Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
};

export default Products;
