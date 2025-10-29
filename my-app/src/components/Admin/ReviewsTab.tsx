import React, { useEffect, useState } from "react";
import {
    Box,
    Typography,
    Paper,
    Table,
    TableHead,
    TableRow,
    TableCell,
    TableBody,
    CircularProgress,
    Container,
    Rating,
    Chip,
} from "@mui/material";
import api from "../../api/axiosClient";

interface Review {
    id: number;
    rating: number;
    comment: string;
    createdAt: string;
    user: { id: number; username: string };
    product: { id: number; name: string };
}

export default function ReviewsTab() {
    const [reviews, setReviews] = useState<Review[]>([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchReviews = async () => {
            try {
                const res = await api.get("/reviews/all");
                setReviews(res.data || []);
            } catch (err) {
                console.error("❌ Lỗi lấy danh sách đánh giá:", err);
            } finally {
                setLoading(false);
            }
        };
        fetchReviews();
    }, []);

    if (loading)
        return (
            <Box sx={{ textAlign: "center", mt: 5 }}>
                <CircularProgress />
            </Box>
        );

    return (
        <Container maxWidth="lg" sx={{ mt: 4 }}>
            <Typography variant="h4" gutterBottom>
                🧑‍💼 Quản lý đánh giá sản phẩm
            </Typography>

            {reviews.length === 0 ? (
                <Typography color="text.secondary">Chưa có đánh giá nào.</Typography>
            ) : (
                <Paper sx={{ mt: 2, borderRadius: 2, overflow: "hidden" }}>
                    <Table>
                        <TableHead sx={{ backgroundColor: "#1976d230" }}>
                            <TableRow>
                                <TableCell>ID</TableCell>
                                <TableCell>Sản phẩm</TableCell>
                                <TableCell>Người dùng</TableCell>
                                <TableCell align="center">Số sao</TableCell>
                                <TableCell>Bình luận</TableCell>
                                <TableCell>Ngày tạo</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {reviews.map((r) => (
                                <TableRow key={r.id}>
                                    <TableCell>{r.id}</TableCell>
                                    <TableCell>
                                        <Chip
                                            label={r.product?.name || "Không rõ"}
                                            color="primary"
                                            variant="outlined"
                                        />
                                    </TableCell>
                                    <TableCell>{r.user?.username || "Ẩn danh"}</TableCell>
                                    <TableCell align="center">
                                        <Rating value={r.rating} readOnly />
                                    </TableCell>
                                    <TableCell>{r.comment || "—"}</TableCell>
                                    <TableCell>
                                        {new Date(r.createdAt).toLocaleString("vi-VN")}
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </Paper>
            )}
        </Container>
    );
}
