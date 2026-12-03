package com.example.quanlychitieu.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.data.db.DBHelper;
import com.example.quanlychitieu.ui.activity.MainActivity;
import com.example.quanlychitieu.util.Session;
import com.example.quanlychitieu.util.Utils;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

/**
 * MÀN HÌNH ĐĂNG KÝ TÀI KHOẢN CỤC BỘ (REGISTER ACTIVITY)
 * Người thực hiện: Trương Vy
 * 
 * Chức năng:
 * - Kiểm tra hợp lệ dữ liệu người dùng nhập (Tên, Email, Mật khẩu >= 6 ký tự).
 * - Mã hóa mật khẩu SHA-256 và lưu tài khoản vào cơ sở dữ liệu SQLite local.
 * - Tự động đăng nhập (Lưu Session) và chuyển hướng vào Trang chủ sau khi đăng ký.
 */
public class RegisterActivity extends AppCompatActivity {
    // Khai báo các thành phần giao diện Input
    private TextInputLayout tilName, tilEmail, tilPass, tilConfirm;
    private TextInputEditText edtName, edtEmail, edtPass, edtConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Ánh xạ các ô nhập liệu từ file giao diện activity_register.xml
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPass = findViewById(R.id.tilPass);
        tilConfirm = findViewById(R.id.tilConfirm);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPass = findViewById(R.id.edtPass);
        edtConfirm = findViewById(R.id.edtConfirm);

        // Đăng ký sự kiện click nút Quay lại / Chuyển sang Đăng nhập
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvGoLogin).setOnClickListener(v -> finish());

        // Bắt sự kiện người dùng bấm nút "Đăng ký"
        findViewById(R.id.btnRegister).setOnClickListener(v -> doRegister());
    }

    /**
     * Hàm xử lý Đăng ký tài khoản
     */
    private void doRegister() {
        // Bước 1: Xóa thông báo lỗi cũ trên các ô nhập
        tilName.setError(null); 
        tilEmail.setError(null);
        tilPass.setError(null); 
        tilConfirm.setError(null);

        // Bước 2: Lấy dữ liệu người dùng nhập vào
        String name = edtName.getText() != null ? edtName.getText().toString().trim() : "";
        String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim() : "";
        String pass = edtPass.getText() != null ? edtPass.getText().toString() : "";
        String confirm = edtConfirm.getText() != null ? edtConfirm.getText().toString() : "";

        // Bước 3: Kiểm tra tính hợp lệ của dữ liệu (Validation)
        boolean ok = true;
        if (name.isEmpty()) { 
            tilName.setError("Vui lòng nhập họ và tên"); 
            ok = false; 
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { 
            tilEmail.setError("Email không hợp lệ"); 
            ok = false; 
        }
        if (pass.length() < 6) { 
            tilPass.setError("Mật khẩu phải có ít nhất 6 ký tự"); 
            ok = false; 
        }
        if (!pass.equals(confirm)) { 
            tilConfirm.setError("Mật khẩu xác nhận không khớp"); 
            ok = false; 
        }
        if (!ok) return; // Nếu có lỗi thì dừng lại, không tiếp tục lưu

        // Bước 4: Gọi DBHelper để mã hóa SHA-256 mật khẩu và thêm tài khoản vào CSDL SQLite
        long id = DBHelper.get(this).register(name, email, pass);
        if (id == -1) {
            tilEmail.setError("Email này đã được đăng ký trong hệ thống");
            Utils.toast(this, "Đăng ký thất bại: Email đã tồn tại");
            return;
        }

        // Bước 5 (Tùy chọn): Đăng ký đồng bộ với Firebase Auth
        try {
            FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(email, pass);
        } catch (Exception ignored) {}

        // Bước 6: Lưu phiên làm việc (Session) và chuyển sang Màn hình chính
        Session.login(this, id);
        Utils.toast(this, "Đăng ký thành công! Chào mừng " + name);
        
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
