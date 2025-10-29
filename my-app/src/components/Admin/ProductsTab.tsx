import { useState } from "react";
import {
    Box,
    Typography,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    TextField,
    MenuItem,
    Button,
} from "@mui/material";
import api from "../../api/axiosClient";
import EditProductDialog from "./EditProductDialog";
import { Product, Category } from "../../types";

interface Props {
    products: Product[] | any; // 👈 thêm any để tránh lỗi nếu backend trả object
    categories: Category[];
    reload: () => void;
}

export default function ProductsTab({ products, categories, reload }: Props) {
    const [newProduct, setNewProduct] = useState({
        name: "",
        price: 0,
        stock: 0,
        categoryId: "",
        description: "",
        imageUrl: "",
        color: "",
        size: "",
    });

    const [editProduct, setEditProduct] = useState<Product | null>(null);

    // ================== 🟢 Thêm sản phẩm ==================
    const handleAdd = async () => {
        try {
            await api.post("/admin/products", {
                ...newProduct,
                categoryId: Number(newProduct.categoryId) || 1,
            });
            alert("✅ Thêm sản phẩm thành công!");
            setNewProduct({
                name: "",
                price: 0,
                stock: 0,
                categoryId: "",
                description: "",
                imageUrl: "",
                color: "",
                size: "",
            });
            reload();
        } catch (err: any) {
            console.error("❌ Lỗi khi thêm sản phẩm:", err);
            alert(err.response?.data?.error || "Không thể thêm sản phẩm!");
        }
    };

    // ================== 🧱 Giao diện ==================
    return (
        <Box mt={3}>
            <Typography variant="h5" gutterBottom>
                🛒 Quản lý sản phẩm
            </Typography>

            {/* Form thêm sản phẩm */}
            <Box sx={{ display: "flex", flexWrap: "wrap", gap: 2, my: 2 }}>
                <TextField
                    label="Tên sản phẩm"
                    value={newProduct.name}
                    onChange={(e) => setNewProduct({ ...newProduct, name: e.target.value })}
                />
                <TextField
                    label="Giá"
                    type="number"
                    value={newProduct.price}
                    onChange={(e) =>
                        setNewProduct({ ...newProduct, price: Number(e.target.value) })
                    }
                />
                <TextField
                    label="Số lượng"
                    type="number"
                    value={newProduct.stock}
                    onChange={(e) =>
                        setNewProduct({ ...newProduct, stock: Number(e.target.value) })
                    }
                />
                <TextField
                    select
                    label="Danh mục"
                    value={newProduct.categoryId}
                    onChange={(e) =>
                        setNewProduct({ ...newProduct, categoryId: e.target.value })
                    }
                    sx={{ minWidth: 200 }}
                >
                    <MenuItem value="">-- Chọn danh mục --</MenuItem>
                    {Array.isArray(categories) &&
                        categories.map((c) => (
                            <MenuItem key={c.id} value={c.id}>
                                {c.name}
                            </MenuItem>
                        ))}
                </TextField>
                <TextField
                    label="Màu"
                    value={newProduct.color}
                    onChange={(e) => setNewProduct({ ...newProduct, color: e.target.value })}
                />
                <TextField
                    label="Size"
                    value={newProduct.size}
                    onChange={(e) => setNewProduct({ ...newProduct, size: e.target.value })}
                />
                <TextField
                    label="Ảnh (URL)"
                    value={newProduct.imageUrl}
                    onChange={(e) =>
                        setNewProduct({ ...newProduct, imageUrl: e.target.value })
                    }
                    sx={{ minWidth: 300 }}
                />
                <TextField
                    label="Mô tả"
                    value={newProduct.description}
                    onChange={(e) =>
                        setNewProduct({ ...newProduct, description: e.target.value })
                    }
                    sx={{ minWidth: 300 }}
                />
                <Button variant="contained" onClick={handleAdd}>
                    ➕ Thêm sản phẩm
                </Button>
            </Box>

            {/* Bảng sản phẩm */}
            <Table>
                <TableHead sx={{ backgroundColor: "#1976d2" }}>
                    <TableRow>
                        <TableCell sx={{ color: "white" }}>ID</TableCell>
                        <TableCell sx={{ color: "white" }}>Ảnh</TableCell>
                        <TableCell sx={{ color: "white" }}>Tên</TableCell>
                        <TableCell sx={{ color: "white" }}>Giá</TableCell>
                        <TableCell sx={{ color: "white" }}>Kho</TableCell>
                        <TableCell sx={{ color: "white" }}>Danh mục</TableCell>
                        <TableCell sx={{ color: "white" }}>Màu</TableCell>
                        <TableCell sx={{ color: "white" }}>Size</TableCell>
                        <TableCell sx={{ color: "white" }}>Mô tả</TableCell>
                        <TableCell sx={{ color: "white" }}>Thao tác</TableCell>
                    </TableRow>
                </TableHead>

                <TableBody>
                    {/* ✅ Check tránh lỗi map */}
                    {Array.isArray(products) && products.length > 0 ? (
                        products.map((p) => (
                            <TableRow key={p.id} hover>
                                <TableCell>{p.id}</TableCell>
                                <TableCell>
                                    <img
                                        src={p.imageUrl || "https://via.placeholder.com/80"}
                                        alt={p.name}
                                        style={{
                                            width: 70,
                                            height: 70,
                                            objectFit: "cover",
                                            borderRadius: 8,
                                            border: "1px solid #ccc",
                                        }}
                                    />
                                </TableCell>
                                <TableCell>{p.name}</TableCell>
                                <TableCell>{p.price.toLocaleString()} đ</TableCell>
                                <TableCell>{p.stock}</TableCell>
                                <TableCell>{p.category?.name || "—"}</TableCell>
                                <TableCell>{p.color || "—"}</TableCell>
                                <TableCell>{p.size || "—"}</TableCell>
                                <TableCell sx={{ maxWidth: 250 }}>
                                    {p.description || "Không có mô tả"}
                                </TableCell>
                                <TableCell>
                                    <Button
                                        variant="outlined"
                                        size="small"
                                        color="secondary"
                                        onClick={() => setEditProduct(p)}
                                    >
                                        ✏️ Sửa
                                    </Button>
                                </TableCell>
                            </TableRow>
                        ))
                    ) : (
                        <TableRow>
                            <TableCell colSpan={10} align="center">
                                <Typography color="text.secondary" sx={{ py: 2 }}>
                                    📭 Không có sản phẩm nào
                                </Typography>
                            </TableCell>
                        </TableRow>
                    )}
                </TableBody>
            </Table>

            {/* Modal chỉnh sửa */}
            <EditProductDialog
                open={!!editProduct}
                product={editProduct}
                categories={categories}
                onClose={() => setEditProduct(null)}
                reload={reload}
            />
        </Box>
    );
}
