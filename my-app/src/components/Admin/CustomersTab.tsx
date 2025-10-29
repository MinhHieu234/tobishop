import React, { useState, useEffect } from "react";
import {
    Box,
    Button,
    TextField,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    Typography,
} from "@mui/material";
import api from "../../api/axiosClient";
import { Customer } from "../../types";

interface Props {
    customers: Customer[];
    reload: () => void;
}

export default function CustomersTab({ customers, reload }: Props) {
    const [search, setSearch] = useState("");
    const [open, setOpen] = useState(false);
    const [form, setForm] = useState<Customer>({
        fullName: "",
        email: "",
        phone: "",
        address: "",
    });
    const [editing, setEditing] = useState<Customer | null>(null);
    const [filtered, setFiltered] = useState<Customer[]>(customers);

    // ✅ Cập nhật danh sách khi prop thay đổi
    useEffect(() => {
        setFiltered(customers);
    }, [customers]);

    // 🔍 Tìm kiếm khách hàng
    const handleSearch = async () => {
        if (!search.trim()) {
            setFiltered(customers);
            return;
        }
        try {
            const res = await api.get(`/customers/search?keyword=${search}`);
            // vì backend trả dạng { status, message, data }
            setFiltered(res.data.data || []);
        } catch (err) {
            console.error("❌ Lỗi khi tìm kiếm:", err);
            alert("❌ Lỗi khi tìm kiếm khách hàng!");
        }
    };

    // 💾 Cập nhật thông tin khách hàng
    const handleSave = async () => {
        if (!editing) return;
        try {
            await api.put(`/customers/${editing.id}`, form);
            reload();
            setOpen(false);
        } catch (err) {
            console.error("❌ Lỗi cập nhật:", err);
            alert("❌ Lỗi khi cập nhật khách hàng!");
        }
    };

    // 🗑️ Xóa khách hàng
    const handleDelete = async (id?: number) => {
        if (!id) return;
        if (window.confirm("Bạn có chắc chắn muốn xóa khách hàng này?")) {
            try {
                await api.delete(`/customers/${id}`);
                reload();
            } catch (err) {
                console.error("❌ Lỗi xóa khách hàng:", err);
                alert("❌ Lỗi khi xóa khách hàng!");
            }
        }
    };

    return (
        <Box sx={{ mt: 3 }}>
            <Typography variant="h5" gutterBottom>
                👤 Quản lý khách hàng
            </Typography>

            {/* Thanh tìm kiếm */}
            <Box sx={{ display: "flex", gap: 2, mb: 2 }}>
                <TextField
                    size="small"
                    label="Tìm kiếm..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    onKeyDown={(e) => e.key === "Enter" && handleSearch()}
                />
                <Button variant="contained" onClick={handleSearch}>
                    Tìm
                </Button>
            </Box>

            {/* Bảng danh sách khách hàng */}
            <Table>
                <TableHead>
                    <TableRow>
                        <TableCell>#</TableCell>
                        <TableCell>Họ tên</TableCell>
                        <TableCell>Email</TableCell>
                        <TableCell>SĐT</TableCell>
                        <TableCell>Địa chỉ</TableCell>
                        <TableCell>Hành động</TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>
                    {filtered.length > 0 ? (
                        filtered.map((c, i) => (
                            <TableRow key={c.id}>
                                <TableCell>{i + 1}</TableCell>
                                <TableCell>{c.fullName || "(Chưa có tên)"}</TableCell>
                                <TableCell>{c.email}</TableCell>
                                <TableCell>{c.phone}</TableCell>
                                <TableCell>{c.address}</TableCell>
                                <TableCell>
                                    <Button
                                        size="small"
                                        onClick={() => {
                                            setEditing(c);
                                            setForm(c);
                                            setOpen(true);
                                        }}
                                    >
                                        Sửa
                                    </Button>
                                    <Button
                                        size="small"
                                        color="error"
                                        onClick={() => handleDelete(c.id)}
                                    >
                                        Xóa
                                    </Button>
                                </TableCell>
                            </TableRow>
                        ))
                    ) : (
                        <TableRow>
                            <TableCell colSpan={6} align="center">
                                Không có khách hàng nào.
                            </TableCell>
                        </TableRow>
                    )}
                </TableBody>
            </Table>

            {/* Popup cập nhật khách hàng */}
            <Dialog open={open} onClose={() => setOpen(false)}>
                <DialogTitle>Cập nhật khách hàng</DialogTitle>
                <DialogContent
                    sx={{ display: "flex", flexDirection: "column", gap: 2, mt: 1 }}
                >
                    <TextField
                        label="Họ tên"
                        value={form.fullName || ""}
                        onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                    />
                    <TextField label="Email" value={form.email} disabled />
                    <TextField
                        label="SĐT"
                        value={form.phone || ""}
                        onChange={(e) => setForm({ ...form, phone: e.target.value })}
                    />
                    <TextField
                        label="Địa chỉ"
                        value={form.address || ""}
                        onChange={(e) => setForm({ ...form, address: e.target.value })}
                    />
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setOpen(false)}>Hủy</Button>
                    <Button variant="contained" onClick={handleSave}>
                        Lưu
                    </Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
}
