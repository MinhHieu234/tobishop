import axios from "axios";

const api = axios.create({
    baseURL: "http://localhost:8080/api",
    headers: {
        "Content-Type": "application/json",
    },
    withCredentials: false, // ⚠️ Không gửi cookie cross-origin
});

// ✅ Interceptor REQUEST — gắn token và log request
api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem("token");

        if (token) {
            config.headers = config.headers || {};
            config.headers.Authorization = `Bearer ${token}`;
            console.log("🪪 [Axios Interceptor] Gửi token:", token);
        } else {
            console.warn("⚠️ Không tìm thấy token trong localStorage!");
        }

        // 🧩 Log thông tin request gửi đi
        console.log("📤 [Axios Request]", {
            url: config.url,
            method: config.method,
            data: config.data,
            headers: config.headers,
        });

        return config;
    },
    (error) => {
        console.error("❌ [Axios Request Error]", error);
        return Promise.reject(error);
    }
);

// ✅ Interceptor RESPONSE — log kết quả phản hồi
api.interceptors.response.use(
    (response) => {
        console.log("📥 [Axios Response]", {
            url: response.config.url,
            status: response.status,
            data: response.data,
        });
        return response;
    },
    (error) => {
        // ⚠️ Token hết hạn hoặc không hợp lệ
        if (error.response?.status === 401) {
            console.warn("⚠️ Token hết hạn hoặc không hợp lệ. Đang logout...");
            localStorage.removeItem("token");
            window.location.href = "/login";
        }

        // 🧩 Log lỗi chi tiết để debug
        console.error("❌ [Axios Error]", {
            url: error.config?.url,
            status: error.response?.status,
            message: error.message,
            data: error.response?.data,
        });

        return Promise.reject(error);
    }
);

export default api;
