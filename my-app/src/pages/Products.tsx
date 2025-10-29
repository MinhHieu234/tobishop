import React, { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import { useSelector } from "react-redux";
import { RootState } from "../store/store";
import { useNavigate } from "react-router-dom";
import {
    Box,
    Button,
    Card,
    CardActions,
    CardContent,
    CardMedia,
    Chip,
    Container,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    MenuItem,
    Pagination,
    Skeleton,
    Snackbar,
    Stack,
    TextField,
    Typography,
    Alert,
} from "@mui/material";
import ShoppingCartIcon from "@mui/icons-material/ShoppingCart";
import FlashOnIcon from "@mui/icons-material/FlashOn";

interface Product {
    id: number;
    name: string;
    price: number;
    stock: number;
    imageUrl?: string;
    description?: string;
    size?: string;
    category?: string;
    discount?: number;
}

const formatVND = (n: number) =>
    (n ?? 0).toLocaleString("vi-VN", {
        style: "currency",
        currency: "VND",
        maximumFractionDigits: 0,
    });

const fallbackImg =
    "https://images.unsplash.com/photo-1520975916090-3105956dac38?q=80&w=1200&auto=format&fit=crop";

export default function Products() {
    const [products, setProducts] = useState<Product[]>([]);
    const [loading, setLoading] = useState(false);
    const [page, setPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [category, setCategory] = useState("all");

    const { username } = useSelector((state: RootState) => state.auth);
    const navigate = useNavigate();

    const [openDialog, setOpenDialog] = useState(false);
    const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);
    const [selectedSize, setSelectedSize] = useState("");

    const [snack, setSnack] = useState({
        open: false,
        msg: "",
        type: "success" as "success" | "error" | "info",
    });

    const limit = 6;

    useEffect(() => {
        const fetchProducts = async () => {
            setLoading(true);
            try {
                const params: any = { page: page - 1, limit };
                if (category !== "all") params.category = category;

                const res = await axiosClient.get("/public/products", { params });
                setProducts(res.data.items || res.data || []);
                setTotalPages(res.data.totalPages || 1);
            } catch (err) {
                console.error(err);
                setSnack({
                    open: true,
                    msg: "Không thể tải danh sách sản phẩm!",
                    type: "error",
                });
            } finally {
                setLoading(false);
            }
        };
        fetchProducts();
    }, [page, category]);

    const handleAddToCart = async (productId: number, size?: string) => {
        const token = localStorage.getItem("token");
        if (!token) {
            setSnack({
                open: true,
                msg: "Bạn cần đăng nhập để thêm sản phẩm!",
                type: "info",
            });
            navigate("/login");
            return;
        }
        try {
            const res = await axiosClient.post("/cart/add", {
                productId,
                quantity: 1,
                size: size || null,
            });
            setSnack({
                open: true,
                msg: res?.data?.message || "Đã thêm vào giỏ hàng!",
                type: "success",
            });
        } catch (err: any) {
            setSnack({
                open: true,
                msg: err?.response?.data?.error || "Không thể thêm vào giỏ!",
                type: "error",
            });
        }
    };

    const handleBuyNow = (product: Product) => {
        if (product.size || product.name.toLowerCase().includes("áo")) {
            setSelectedProduct(product);
            setSelectedSize("");
            setOpenDialog(true);
        } else {
            handleAddToCart(product.id);
            navigate("/cart");
        }
    };

    const handleConfirmSize = () => {
        if (!selectedProduct) return;
        if (!selectedSize) {
            setSnack({
                open: true,
                msg: "Vui lòng chọn size trước khi mua!",
                type: "info",
            });
            return;
        }
        handleAddToCart(selectedProduct.id, selectedSize);
        setOpenDialog(false);
        navigate("/cart");
    };

    const ProductSkeleton = () => (
        <Card
            sx={{
                width: 270,
                borderRadius: 4,
                border: "1px solid",
                borderColor: "divider",
            }}
        >
            <Skeleton variant="rounded" height={180} sx={{ borderRadius: 3 }} />
            <CardContent>
                <Skeleton width="85%" height={24} sx={{ mt: 2 }} />
                <Skeleton width="50%" height={22} />
                <Skeleton width="65%" height={18} />
            </CardContent>
        </Card>
    );

    return (
        <Container maxWidth="lg" sx={{ py: { xs: 3, md: 5 } }}>
            {/* ✅ Bộ lọc danh mục chi tiết */}
            <Stack
                direction="row"
                justifyContent="center"
                spacing={1.5}
                mb={4}
                flexWrap="wrap"
            >
                {[
                    { key: "all", label: "Tất cả" },
                    { key: "ao gió", label: "Áo gió" },
                    { key: "ao bo", label: "Áo bò" },
                    { key: "ao phông", label: "Áo phông" },
                    { key: "áo sơ mi", label: "Áo sơ mi" },
                    { key: "quan", label: "Quần" },
                    { key: "áo mùa đông", label: "Áo mùa đông" },
                ].map((cat) => (
                    <Chip
                        key={cat.key}
                        label={cat.label}
                        color={category === cat.key ? "primary" : "default"}
                        onClick={() => {
                            setCategory(cat.key);
                            setPage(1);
                        }}
                        sx={{
                            fontWeight: 600,
                            px: 1.8,
                            py: 0.5,
                            fontSize: "1rem",
                            borderRadius: "24px",
                            background:
                                category === cat.key
                                    ? "linear-gradient(135deg, #42a5f5, #7e57c2)"
                                    : "#f1f1f1",
                            color: category === cat.key ? "white" : "black",
                            "&:hover": {
                                transform: "scale(1.05)",
                                boxShadow: 2,
                            },
                        }}
                    />
                ))}
            </Stack>

            {/* Danh sách sản phẩm */}
            {loading ? (
                <Box sx={{ display: "flex", flexWrap: "wrap", gap: 3, justifyContent: "center" }}>
                    {Array.from({ length: limit }).map((_, i) => (
                        <ProductSkeleton key={i} />
                    ))}
                </Box>
            ) : products.length === 0 ? (
                <Typography textAlign="center" mt={6} fontWeight={700}>
                    Không có sản phẩm nào 😥
                </Typography>
            ) : (
                <>
                    <Box sx={{ display: "flex", flexWrap: "wrap", gap: 3, justifyContent: "center" }}>
                        {products.map((p) => {
                            const outOfStock = (p.stock ?? 0) <= 0;
                            const discount = p.discount && p.discount > 0;
                            const priceAfterDiscount = discount
                                ? p.price * (1 - (p.discount || 0) / 100)
                                : p.price;

                            return (
                                <Card
                                    key={p.id}
                                    sx={{
                                        width: 270,
                                        borderRadius: 3,
                                        border: "1px solid",
                                        borderColor: "divider",
                                        transition: "all .25s",
                                        overflow: "hidden",
                                        "&:hover": {
                                            transform: "translateY(-6px)",
                                            boxShadow: 6,
                                        },
                                    }}
                                    onClick={() => navigate(`/products/${p.id}`)}
                                >
                                    <CardMedia
                                        component="img"
                                        height="190"
                                        image={p.imageUrl || fallbackImg}
                                        alt={p.name}
                                        sx={{
                                            objectFit: "cover",
                                            transition: "all .3s",
                                            "&:hover": { transform: "scale(1.05)" },
                                        }}
                                    />
                                    <CardContent>
                                        <Typography fontWeight={700} noWrap>
                                            {p.name}
                                        </Typography>
                                        <Typography color="error" fontWeight={800}>
                                            {formatVND(priceAfterDiscount)}
                                        </Typography>
                                        {discount && (
                                            <Typography
                                                variant="body2"
                                                sx={{
                                                    textDecoration: "line-through",
                                                    color: "text.secondary",
                                                }}
                                            >
                                                {formatVND(p.price)}
                                            </Typography>
                                        )}
                                        <Typography color="text.secondary" fontSize="0.9rem">
                                            Tồn kho: {p.stock}
                                        </Typography>
                                    </CardContent>
                                    <CardActions sx={{ px: 2, pb: 2 }}>
                                        <Button
                                            fullWidth
                                            variant="outlined"
                                            startIcon={<ShoppingCartIcon />}
                                            disabled={outOfStock}
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                handleAddToCart(p.id);
                                            }}
                                        >
                                            Thêm
                                        </Button>
                                        <Button
                                            fullWidth
                                            variant="contained"
                                            color="error"
                                            startIcon={<FlashOnIcon />}
                                            disabled={outOfStock}
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                handleBuyNow(p);
                                            }}
                                        >
                                            Mua
                                        </Button>
                                    </CardActions>
                                </Card>
                            );
                        })}
                    </Box>

                    <Box sx={{ display: "flex", justifyContent: "center", mt: 4 }}>
                        <Pagination
                            count={totalPages}
                            page={page}
                            onChange={(e, value) => setPage(value)}
                            color="primary"
                            shape="rounded"
                        />
                    </Box>
                </>
            )}

            {/* Dialog chọn size */}
            <Dialog open={openDialog} onClose={() => setOpenDialog(false)}>
                <DialogTitle>👕 Chọn size</DialogTitle>
                <DialogContent>
                    <Typography>{selectedProduct?.name}</Typography>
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
                    <Button onClick={handleConfirmSize} variant="contained">
                        Xác nhận
                    </Button>
                </DialogActions>
            </Dialog>

            <Snackbar
                open={snack.open}
                autoHideDuration={2500}
                onClose={() => setSnack((s) => ({ ...s, open: false }))}
                anchorOrigin={{ vertical: "bottom", horizontal: "center" }}
            >
                <Alert severity={snack.type} variant="filled">
                    {snack.msg}
                </Alert>
            </Snackbar>
        </Container>
    );
}
