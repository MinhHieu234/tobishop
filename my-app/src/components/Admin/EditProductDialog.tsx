import {
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    Button,
    TextField,
    MenuItem,
} from "@mui/material";
import { useState, useEffect } from "react";
import api from "../../api/axiosClient";
import { Product, Category } from "../../types";

interface Props {
    open: boolean;
    product: Product | null;
    categories: Category[];
    onClose: () => void;
    reload: () => void;
}

export default function EditProductDialog({
                                              open,
                                              product,
                                              categories,
                                              onClose,
                                              reload,
                                          }: Props) {
    const [data, setData] = useState<Product | null>(null);

    useEffect(() => {
        setData(product);
    }, [product]);

    const handleSave = async () => {
        if (!data) return;

        try {
            const payload = {
                name: data.name,
                price: data.price,
                stock: data.stock,
                description: data.description,
                imageUrl: data.imageUrl,
                color: data.color,
                size: data.size,
                categoryId: data.categoryId || 1, // tránh null
            };

            await api.put(`/admin/products/${data.id}`, payload);
            alert("✅ Cập nhật sản phẩm thành công!");
            reload();
            onClose();
        } catch (err: any) {
            console.error("❌ Lỗi khi cập nhật sản phẩm:", err);
            alert(err.response?.data?.error || "Không thể cập nhật sản phẩm!");
        }
    };

    return (
        <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
            <DialogTitle>✏️ Chỉnh sửa sản phẩm</DialogTitle>
            <DialogContent sx={{ display: "flex", flexDirection: "column", gap: 2, mt: 1 }}>
                {data && (
                    <>
                        <TextField
                            label="Tên sản phẩm"
                            value={data.name}
                            onChange={(e) => setData({ ...data, name: e.target.value })}
                        />
                        <TextField
                            label="Giá"
                            type="number"
                            value={data.price}
                            onChange={(e) => setData({ ...data, price: +e.target.value })}
                        />
                        <TextField
                            label="Kho"
                            type="number"
                            value={data.stock}
                            onChange={(e) => setData({ ...data, stock: +e.target.value })}
                        />
                        <TextField
                            label="Mô tả"
                            multiline
                            rows={3}
                            value={data.description || ""}
                            onChange={(e) => setData({ ...data, description: e.target.value })}
                        />
                        <TextField
                            label="Ảnh (URL)"
                            value={data.imageUrl || ""}
                            onChange={(e) => setData({ ...data, imageUrl: e.target.value })}
                        />
                        <TextField
                            label="Màu"
                            value={data.color || ""}
                            onChange={(e) => setData({ ...data, color: e.target.value })}
                        />
                        <TextField
                            label="Size"
                            value={data.size || ""}
                            onChange={(e) => setData({ ...data, size: e.target.value })}
                        />
                        <TextField
                            select
                            label="Danh mục"
                            value={data.categoryId || ""}
                            onChange={(e) => setData({ ...data, categoryId: +e.target.value })}
                        >
                            <MenuItem value="">-- Chọn danh mục --</MenuItem>
                            {categories.map((c) => (
                                <MenuItem key={c.id} value={c.id}>
                                    {c.name}
                                </MenuItem>
                            ))}
                        </TextField>
                    </>
                )}
            </DialogContent>

            <DialogActions>
                <Button onClick={onClose}>Hủy</Button>
                <Button onClick={handleSave} variant="contained" color="primary">
                    💾 Lưu thay đổi
                </Button>
            </DialogActions>
        </Dialog>
    );
}
