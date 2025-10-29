import { useState, useEffect } from "react";
import { Box, Typography, Tabs, Tab } from "@mui/material";
import api from "../api/axiosClient";

// 🧩 Import các tab con
import OrdersTab from "../components/Admin/OrdersTab";
import ProductsTab from "../components/Admin/ProductsTab";
import CategoriesTab from "../components/Admin/CategoriesTab";
import CustomersTab from "../components/Admin/CustomersTab";
import ReviewsTab from "../components/Admin/ReviewsTab";
import AdminDashboard from "../components/Admin/AdminDashboard"; // 🔥 thêm dòng này

// 🧾 Kiểu dữ liệu dùng chung
import { Order, Product, Category, Person as Customer } from "../types";

export default function AdminPage() {
    const [tab, setTab] = useState(0);

    const [orders, setOrders] = useState<Order[]>([]);
    const [products, setProducts] = useState<Product[]>([]);
    const [categories, setCategories] = useState<Category[]>([]);
    const [customers, setCustomers] = useState<Customer[]>([]);

    // ===============================
    // ⚙️ Hàm parse an toàn
    // ===============================
    const ensureArray = (data: any, label: string) => {
        console.log(`📦 [${label}] API response:`, data);
        if (Array.isArray(data)) return data;
        if (Array.isArray(data?.data)) return data.data;
        if (Array.isArray(data?.content)) return data.content;
        if (Array.isArray(data?.data?.content)) return data.data.content;
        console.warn(`⚠️ [${label}] Không phải mảng, nhận:`, data);
        return [];
    };

    // ===============================
    // ⚙️ Load dữ liệu
    // ===============================
    const loadOrders = async () => {
        try {
            const res = await api.get("/admin/orders");
            setOrders(ensureArray(res.data, "orders"));
        } catch (err: any) {
            console.error("❌ Lỗi load đơn hàng:", err);
            setOrders([]);
        }
    };

    const loadProducts = async () => {
        try {
            const res = await api.get("/admin/products");
            setProducts(ensureArray(res.data, "products"));
        } catch (err: any) {
            console.error("❌ Lỗi load sản phẩm:", err);
            setProducts([]);
        }
    };

    const loadCategories = async () => {
        try {
            const res = await api.get("/categories");
            setCategories(ensureArray(res.data, "categories"));
        } catch (err: any) {
            console.error("❌ Lỗi load danh mục:", err);
            setCategories([]);
        }
    };

    const loadCustomers = async () => {
        try {
            const res = await api.get("/customers");
            setCustomers(ensureArray(res.data, "customers"));
        } catch (err: any) {
            if (err.response?.status === 403) {
                console.warn("⚠️ Bạn không có quyền xem danh sách khách hàng.");
            } else {
                console.error("❌ Lỗi load khách hàng:", err);
            }
            setCustomers([]);
        }
    };

    // ===============================
    // 🚀 Gọi API khi load trang
    // ===============================
    useEffect(() => {
        const fetchAll = async () => {
            await Promise.allSettled([
                loadOrders(),
                loadProducts(),
                loadCategories(),
                loadCustomers(),
            ]);
        };
        fetchAll();
    }, []);

    // ===============================
    // 🧱 Giao diện chính
    // ===============================
    return (
        <Box sx={{ p: 3 }}>
            <Typography variant="h4" gutterBottom>
                🛠️ Quản lý Admin
            </Typography>

            {/* Thanh Tabs */}
            <Tabs
                value={tab}
                onChange={(e, v) => setTab(v)}
                sx={{ mb: 2 }}
                textColor="primary"
                indicatorColor="primary"
                variant="scrollable"
                scrollButtons="auto"
            >
                <Tab label="Đơn hàng" />
                <Tab label="Sản phẩm" />
                <Tab label="Danh mục" />
                <Tab label="Khách hàng" />
                <Tab label="Đánh giá" />
                <Tab label="📊 Thống kê" /> {/* 🔥 thêm tab mới */}
            </Tabs>

            {/* Tab 0: Đơn hàng */}
            {tab === 0 && <OrdersTab orders={orders} reload={loadOrders} />}

            {/* Tab 1: Sản phẩm */}
            {tab === 1 && (
                <ProductsTab
                    products={products}
                    categories={categories}
                    reload={loadProducts}
                />
            )}

            {/* Tab 2: Danh mục */}
            {tab === 2 && (
                <CategoriesTab categories={categories} reload={loadCategories} />
            )}

            {/* Tab 3: Khách hàng */}
            {tab === 3 && (
                <CustomersTab customers={customers} reload={loadCustomers} />
            )}

            {/* Tab 4: Đánh giá */}
            {tab === 4 && <ReviewsTab />}

            {/* Tab 5: Thống kê */}
            {tab === 5 && <AdminDashboard />} {/* 🔥 thêm dòng này */}
        </Box>
    );
}
