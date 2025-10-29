import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import { useSelector } from "react-redux";
import { RootState } from "./store/store";

import Header from "./components/Header";
import Footer from "./components/Footer"; // 🧩 Thêm Footer
import Login from "./pages/Login";
import Register from "./pages/Register";
import Home from "./pages/Home";
import CartPage from "./pages/CartPage";
import OrdersPage from "./pages/OrdersPage";
import ProfilePage from "./pages/ProfilePage";
import AdminPage from "./pages/AdminPage";
import PaymentMomoCallback from "./pages/PaymentMomoCallback";
import ProductDetail from "./pages/ProductDetail";
import ProductList from "./pages/ProductList";
import ReviewPage from "./pages/ReviewPage";
import ChatBot from "./components/ChatBot";

export default function App() {
    const { token, role } = useSelector((state: RootState) => state.auth);

    // 🔐 Route yêu cầu đăng nhập
    const ProtectedRoute = ({ children }: { children: JSX.Element }) => {
        return token ? children : <Navigate to="/login" replace />;
    };

    // 👑 Route dành cho Admin
    const AdminRoute = ({ children }: { children: JSX.Element }) => {
        return token && role === "ROLE_ADMIN" ? children : <Navigate to="/login" replace />;
    };

    return (
        <Router>
            <Header />

            <Routes>
                {/* 🔓 Auth routes */}
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />

                {/* 💳 Callback thanh toán MoMo */}
                <Route path="/payment/momo/callback" element={<PaymentMomoCallback />} />

                {/* 🏠 Public routes (ai cũng xem được) */}
                <Route path="/" element={<Home />} />
                <Route path="/products" element={<ProductList />} />
                <Route path="/products/:id" element={<ProductDetail />} />

                {/* 🤖 Chatbot (AI) */}
                <Route path="/chatbot" element={<ChatBot />} />

                {/* 🧾 Review sản phẩm (cần login) */}
                <Route
                    path="/reviews/:id"
                    element={
                        <ProtectedRoute>
                            <ReviewPage />
                        </ProtectedRoute>
                    }
                />

                {/* 👤 Người dùng (cần login) */}
                <Route
                    path="/cart"
                    element={
                        <ProtectedRoute>
                            <CartPage />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/orders"
                    element={
                        <ProtectedRoute>
                            <OrdersPage />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/profile"
                    element={
                        <ProtectedRoute>
                            <ProfilePage />
                        </ProtectedRoute>
                    }
                />

                {/* 👑 Admin (cần quyền ROLE_ADMIN) */}
                <Route
                    path="/admin"
                    element={
                        <AdminRoute>
                            <AdminPage />
                        </AdminRoute>
                    }
                />

                {/* 🚦 404 fallback */}
                <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>

            {/* ⬇️ Thêm Footer hiển thị ở mọi trang */}
            <Footer />
        </Router>
    );
}
