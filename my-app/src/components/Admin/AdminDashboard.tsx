import { useEffect, useState } from "react";
import { Box, Typography, Paper } from "@mui/material";
import {
    BarChart,
    Bar,
    XAxis,
    YAxis,
    Tooltip,
    ResponsiveContainer,
    PieChart,
    Pie,
    Cell,
} from "recharts";
import api from "../../api/axiosClient";

export default function AdminDashboard() {
    const [orderStats, setOrderStats] = useState<any[]>([]);
    const [revenueStats, setRevenueStats] = useState<any[]>([]);

    useEffect(() => {
        const fetchStats = async () => {
            try {
                const res1 = await api.get("/admin/stats/orders");
                const res2 = await api.get("/admin/stats/revenue");
                setOrderStats(res1.data);
                setRevenueStats(res2.data);
            } catch (error) {
                console.error("❌ Lỗi tải thống kê:", error);
            }
        };
        fetchStats();
    }, []);

    return (
        <Box sx={{ p: 3 }}>
            <Typography variant="h4" gutterBottom>
                📊 Báo cáo thống kê
            </Typography>

            {/* Layout 2 biểu đồ bằng flexbox */}
            <Box
                sx={{
                    display: "flex",
                    flexWrap: "wrap",
                    gap: 3,
                    justifyContent: "space-between",
                }}
            >
                {/* Biểu đồ cột - Trạng thái đơn hàng */}
                <Paper
                    sx={{
                        flex: "1 1 45%",
                        p: 2,
                        minWidth: 350,
                    }}
                >
                    <Typography variant="h6" gutterBottom>
                        Trạng thái đơn hàng
                    </Typography>
                    <ResponsiveContainer width="100%" height={300}>
                        <BarChart data={orderStats}>
                            <XAxis dataKey="status" />
                            <YAxis />
                            <Tooltip />
                            <Bar dataKey="count" fill="#1976d2" />
                        </BarChart>
                    </ResponsiveContainer>
                </Paper>

                {/* Biểu đồ tròn - Doanh thu theo tháng */}
                <Paper
                    sx={{
                        flex: "1 1 45%",
                        p: 2,
                        minWidth: 350,
                    }}
                >
                    <Typography variant="h6" gutterBottom>
                        Doanh thu theo tháng
                    </Typography>
                    <ResponsiveContainer width="100%" height={300}>
                        <PieChart>
                            <Pie
                                data={revenueStats}
                                dataKey="total"
                                nameKey="month"
                                outerRadius={100}
                                label
                            >
                                {revenueStats.map((_, i) => (
                                    <Cell
                                        key={i}
                                        fill={["#1976d2", "#26a69a", "#ff7043", "#9ccc65"][i % 4]}
                                    />
                                ))}
                            </Pie>
                            <Tooltip />
                        </PieChart>
                    </ResponsiveContainer>
                </Paper>
            </Box>
        </Box>
    );
}
