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
    Button,
} from "@mui/material";
import api from "../../api/axiosClient";
import { Category } from "../../types";

interface Props {
    categories: Category[];
    reload: () => void;
}

export default function CategoriesTab({ categories, reload }: Props) {
    const [newCategory, setNewCategory] = useState({
        name: "",
        description: "",
    });

    const [editingId, setEditingId] = useState<number | null>(null);
    const [editData, setEditData] = useState({ name: "", description: "" });

    // ✅ Thêm danh mục
    const handleAdd = async () => {
        try {
            await api.post("/categories", newCategory);
            alert("✅ Thêm danh mục thành công!");
            setNewCategory({ name: "", description: "" });
            reload();
        } catch (err: any) {
            console.error("❌ Lỗi khi thêm danh mục:", err);
            alert(err.response?.data?.error || "Không thể thêm danh mục!");
        }
    };

    // ✅ Chuyển sang chế độ sửa
    const handleEdit = (c: Category) => {
        setEditingId(c.id);
        setEditData({ name: c.name, description: c.description || "" });
    };

    // ✅ Lưu cập nhật
    const handleSave = async (id: number) => {
        try {
            await api.put(`/categories/${id}`, editData);
            alert("💾 Cập nhật danh mục thành công!");
            setEditingId(null);
            reload();
        } catch (err: any) {
            console.error("❌ Lỗi khi cập nhật:", err);
            alert(err.response?.data?.error || "Không thể cập nhật danh mục!");
        }
    };

    // ✅ Hủy sửa
    const handleCancel = () => {
        setEditingId(null);
        setEditData({ name: "", description: "" });
    };

    return (
        <Box mt={3}>
            <Typography variant="h5">📂 Quản lý danh mục</Typography>

            {/* Form thêm danh mục */}
            <Box sx={{ display: "flex", gap: 2, my: 2 }}>
                <TextField
                    label="Tên danh mục"
                    value={newCategory.name}
                    onChange={(e) =>
                        setNewCategory({ ...newCategory, name: e.target.value })
                    }
                />
                <TextField
                    label="Mô tả"
                    value={newCategory.description}
                    onChange={(e) =>
                        setNewCategory({ ...newCategory, description: e.target.value })
                    }
                />
                <Button variant="contained" onClick={handleAdd}>
                    ➕ Thêm danh mục
                </Button>
            </Box>

            {/* Bảng danh mục */}
            <Table>
                <TableHead sx={{ backgroundColor: "#1976d2" }}>
                    <TableRow>
                        <TableCell sx={{ color: "white" }}>ID</TableCell>
                        <TableCell sx={{ color: "white" }}>Tên</TableCell>
                        <TableCell sx={{ color: "white" }}>Mô tả</TableCell>
                        <TableCell sx={{ color: "white" }} align="center">
                            Hành động
                        </TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>
                    {categories.length === 0 ? (
                        <TableRow>
                            <TableCell colSpan={4} align="center">
                                Chưa có danh mục nào.
                            </TableCell>
                        </TableRow>
                    ) : (
                        categories.map((c) => (
                            <TableRow key={c.id}>
                                <TableCell>{c.id}</TableCell>

                                {/* Nếu đang sửa */}
                                {editingId === c.id ? (
                                    <>
                                        <TableCell>
                                            <TextField
                                                fullWidth
                                                size="small"
                                                value={editData.name}
                                                onChange={(e) =>
                                                    setEditData({
                                                        ...editData,
                                                        name: e.target.value,
                                                    })
                                                }
                                            />
                                        </TableCell>
                                        <TableCell>
                                            <TextField
                                                fullWidth
                                                size="small"
                                                value={editData.description}
                                                onChange={(e) =>
                                                    setEditData({
                                                        ...editData,
                                                        description: e.target.value,
                                                    })
                                                }
                                            />
                                        </TableCell>
                                        <TableCell align="center">
                                            <Button
                                                variant="contained"
                                                color="success"
                                                sx={{ mr: 1 }}
                                                onClick={() => handleSave(c.id)}
                                            >
                                                💾 Lưu
                                            </Button>
                                            <Button
                                                variant="outlined"
                                                color="error"
                                                onClick={handleCancel}
                                            >
                                                ❌ Hủy
                                            </Button>
                                        </TableCell>
                                    </>
                                ) : (
                                    <>
                                        <TableCell>{c.name}</TableCell>
                                        <TableCell>{c.description}</TableCell>
                                        <TableCell align="center">
                                            <Button
                                                variant="outlined"
                                                onClick={() => handleEdit(c)}
                                            >
                                                ✏️ Sửa
                                            </Button>
                                        </TableCell>
                                    </>
                                )}
                            </TableRow>
                        ))
                    )}
                </TableBody>
            </Table>
        </Box>
    );
}
