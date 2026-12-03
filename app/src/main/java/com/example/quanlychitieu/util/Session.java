package com.example.quanlychitieu.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * QUẢN LÝ PHIÊN ĐĂNG NHẬP VÀ CÀI ĐẶT ỨNG DỤNG (SESSION MANAGEMENT)
 * Người thực hiện: Trương Vy
 * 
 * Lớp này sử dụng SharedPreferences để lưu trữ bộ nhớ nhẹ cục bộ:
 * 1. Duy trì trạng thái đã đăng nhập (UID) để khi mở lại app không bị quay về màn Login.
 * 2. Cấu hình ngân sách tháng và chế độ giao diện sáng/tối (Dark Mode).
 */
public class Session {
    public static final String KEY_THEME = "app_theme_mode";
    public static final int THEME_SYSTEM = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM; // Chế độ mặc định theo hệ thống
    public static final int THEME_LIGHT = AppCompatDelegate.MODE_NIGHT_NO;             // Chế độ sáng
    public static final int THEME_DARK = AppCompatDelegate.MODE_NIGHT_YES;            // Chế độ tối

    // Khởi tạo đối tượng SharedPreferences có tên file lưu trữ là "session"
    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    // 1. Đăng nhập: Lưu ID người dùng (userId) vào bộ nhớ SharedPreferences
    public static void login(Context c, long userId) { 
        sp(c).edit().putLong("uid", userId).apply(); 
    }

    // 2. Lấy ID người dùng đang đăng nhập (Mặc định trả về -1 nếu chưa đăng nhập)
    public static long userId(Context c) { 
        return sp(c).getLong("uid", -1); 
    }

    // 3. Kiểm tra xem người dùng đã đăng nhập hay chưa (Trả về true nếu UID khác -1)
    public static boolean isLoggedIn(Context c) { 
        return userId(c) != -1; 
    }

    // 4. Đăng xuất: Xóa UID khỏi bộ nhớ SharedPreferences
    public static void logout(Context c) { 
        sp(c).edit().remove("uid").apply(); 
    }

    // Lấy hạn mức ngân sách tháng mặc định (5,000,000đ)
    public static long budget(Context c) { 
        return sp(c).getLong("budget", 5000000L); 
    }

    // Cập nhật ngân sách tháng
    public static void setBudget(Context c, long v) { 
        sp(c).edit().putLong("budget", v).apply(); 
    }

    // Lấy chế độ giao diện hiện tại
    public static int getThemeMode(Context c) {
        return sp(c).getInt(KEY_THEME, THEME_SYSTEM);
    }

    // Lưu và áp dụng chế độ giao diện (Dark Mode / Light Mode)
    public static void setThemeMode(Context c, int mode) {
        sp(c).edit().putInt(KEY_THEME, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
