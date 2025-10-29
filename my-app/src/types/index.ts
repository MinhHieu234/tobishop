// ===============================
// 🧾 Kiểu dữ liệu dùng chung (chuẩn Spring Boot + tương thích TypeScript)
// ===============================

// 👤 Người dùng hoặc khách hàng (cả 2 đều có thể được trả về trong đơn hàng)
export interface Person {
    id?: number;
    fullName?: string;     // camelCase - chuẩn React
    full_name?: string;    // snake_case - fallback nếu backend trả raw JSON
    email?: string;
    address?: string;
    phone?: string;
}

// ✅ Giữ tương thích ngược với code cũ
export type Customer = Person;

// 🛍️ Sản phẩm trong đơn hàng
export interface OrderItem {
    id?: number;
    productName?: string;   // camelCase
    product_name?: string;  // fallback snake_case
    size?: string;
    quantity: number;
    price: number;
}

// 🧾 Đơn hàng
export interface Order {
    id: number;
    status: string;         // 'PENDING' | 'PAID' | ...
    totalPrice: number;
    total_price?: number;   // fallback nếu backend trả snake_case

    createdAt?: string;
    created_at?: string;
    updatedAt?: string;
    updated_at?: string;

    // người mua
    customer?: Customer;
    user?: Customer;        // trường hợp backend dùng user thay vì customer

    items?: OrderItem[];
}

// 🧩 Danh mục sản phẩm
export interface Category {
    id: number;
    name: string;
    description?: string;
}

// 👕 Sản phẩm
export interface Product {
    id: number;
    name: string;
    price: number;
    stock: number;
    size?: string;
    color?: string;
    description?: string;

    imageUrl?: string;     // camelCase chuẩn frontend
    image_url?: string;    // fallback từ backend

    categoryId?: number;
    category_id?: number;
    category?: Category;
}
