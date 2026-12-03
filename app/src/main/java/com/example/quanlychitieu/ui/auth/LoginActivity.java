package com.example.quanlychitieu.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.data.db.DBHelper;
import com.example.quanlychitieu.data.model.User;
import com.example.quanlychitieu.ui.activity.MainActivity;
import com.example.quanlychitieu.util.Session;
import com.example.quanlychitieu.util.Utils;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

/**
 * MÀN HÌNH ĐĂNG NHẬP (LOGIN ACTIVITY)
 * Người thực hiện: Trương Vy
 * 
 * Chức năng:
 * - Đăng nhập cục bộ (Offline) bằng Email/Username + Mật khẩu mã hóa SHA-256.
 * - Đăng nhập Cloud bằng Google Sign-In SDK & Firebase Authentication.
 * - Đồng bộ tự động tài khoản Google vào CSDL SQLite local.
 * - Chuyển hướng sang Màn hình Quên Mật Khẩu OTP / Màn hình Đăng ký.
 */
public class LoginActivity extends AppCompatActivity {
    // Khai báo các View giao diện
    private TextInputLayout tilUser, tilPass;
    private TextInputEditText edtUser, edtPass;
    private DBHelper db;

    // Các thành phần xử lý Google Sign-In
    private GoogleSignInClient googleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Áp dụng cấu hình chế độ giao diện sáng/tối (Dark Mode) đã lưu trong Session
        AppCompatDelegate.setDefaultNightMode(Session.getThemeMode(this));

        // Kiểm tra tự động: Nếu đã đăng nhập từ trước thì vào thẳng Màn hình chính (Bỏ qua Login)
        if (Session.isLoggedIn(this) && DBHelper.get(this).getUser(Session.userId(this)) != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        db = DBHelper.get(this);

        // Ánh xạ các View từ file giao diện activity_login.xml
        tilUser = findViewById(R.id.tilUser);
        tilPass = findViewById(R.id.tilPass);
        edtUser = findViewById(R.id.edtUser);
        edtPass = findViewById(R.id.edtPass);

        // Đăng ký các sự kiện Click
        findViewById(R.id.btnLogin).setOnClickListener(v -> doLogin());
        findViewById(R.id.btnGoogle).setOnClickListener(v -> doGoogleSignIn());
        findViewById(R.id.tvForgotPassword).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
        findViewById(R.id.tvGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // Cấu hình Google Sign-In SDK
        setupGoogleSignIn();
    }

    /**
     * Cấu hình Google Sign-In Client và Bộ lắng nghe kết quả từ Google SDK
     */
    private void setupGoogleSignIn() {
        // Đăng ký Launcher lắng nghe kết quả chọn tài khoản Google
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                        try {
                            // Lấy thông tin tài khoản Google thành công
                            GoogleSignInAccount account = task.getResult(ApiException.class);
                            if (account != null) {
                                // Gửi Token đến Firebase Auth để xác thực
                                firebaseAuthWithGoogle(account.getIdToken(), account);
                            }
                        } catch (ApiException e) {
                            showGoogleError("Đăng nhập Google thất bại (Mã lỗi: " + e.getStatusCode() + ")");
                        }
                    }
                }
        );

        try {
            // Lấy Client ID tự động từ file google-services.json
            int resId = getResources().getIdentifier("default_web_client_id", "string", getPackageName());
            String webClientId = resId != 0 ? getString(resId) : null;

            GoogleSignInOptions.Builder builder = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestEmail();

            if (webClientId != null && !webClientId.isEmpty()) {
                builder.requestIdToken(webClientId);
            }

            googleSignInClient = GoogleSignIn.getClient(this, builder.build());
        } catch (Exception e) {
            googleSignInClient = null;
        }
    }

    /**
     * Thực thi mở màn hình chọn tài khoản Google của hệ thống Android
     */
    private void doGoogleSignIn() {
        if (googleSignInClient == null) {
            showConfigGuide();
            return;
        }
        try {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        } catch (Exception e) {
            showConfigGuide();
        }
    }

    /**
     * Xác thực Token Google với Firebase Auth và đồng bộ thông tin vào SQLite
     */
    private void firebaseAuthWithGoogle(String idToken, GoogleSignInAccount account) {
        if (idToken == null) {
            // Chế độ tương thích/thử nghiệm khi chưa kết nối Web Client ID
            String email = account.getEmail();
            String name = account.getDisplayName();
            String id = account.getId();

            User u = db.syncFirebaseUser(name, email, id);
            Session.login(this, u.id);
            Utils.toast(this, "Đăng nhập Google thành công!");
            navigateToHome();
            return;
        }

        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
            auth.signInWithCredential(credential)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            // Đăng nhập Firebase Cloud thành công
                            FirebaseUser fbUser = auth.getCurrentUser();
                            if (fbUser != null) {
                                String email = fbUser.getEmail();
                                String name = fbUser.getDisplayName();
                                String uid = fbUser.getUid();

                                // Đồng bộ tài khoản Google vào CSDL SQLite local để quản lý giao dịch
                                User u = db.syncFirebaseUser(name, email, uid);
                                Session.login(this, u.id);
                                Utils.toast(this, "Đăng nhập Google thành công!");
                                navigateToHome();
                            }
                        } else {
                            String err = task.getException() != null ? task.getException().getMessage() : "Lỗi xác thực Firebase";
                            showGoogleError(err);
                        }
                    });
        } catch (Exception e) {
            // Fallback xử lý offline/chế độ dự phòng
            String email = account.getEmail();
            String name = account.getDisplayName();
            String id = account.getId();

            User u = db.syncFirebaseUser(name, email, id);
            Session.login(this, u.id);
            Utils.toast(this, "Đăng nhập Google thành công (Chế độ tương thích)");
            navigateToHome();
        }
    }

    /**
     * Hiển thị thông báo lỗi Đăng nhập Google
     */
    private void showGoogleError(String errorMsg) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Đăng nhập Google không thành công")
                .setMessage(errorMsg + "\n\nLưu ý: Để đăng nhập Google thực tế, bạn cần thêm mã SHA-1 của máy tính vào Firebase Console và tải file google-services.json vào thư mục app/.")
                .setPositiveButton("Xem hướng dẫn", (d, w) -> showConfigGuide())
                .setNegativeButton("Đóng", null)
                .show();
    }

    /**
     * Hướng dẫn người dùng cách cấu hình Firebase khi cần
     */
    private void showConfigGuide() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Cấu hình Firebase")
                .setMessage("Để sử dụng đầy đủ tính năng Đăng nhập Google & Firebase Auth:\n\n1. Mở file HUONG_DAN_CAU_HINH_FIREBASE.md trong project.\n2. Thêm SHA-1 và tải file google-services.json từ Firebase Console vào thư mục app/.\n\nHiện tại bạn có thể đăng nhập hoặc đăng ký tài khoản cục bộ thông thường.")
                .setPositiveButton("Đã hiểu", null)
                .show();
    }

    /**
     * Hàm xử lý Đăng nhập Cục bộ (Offline qua SQLite)
     */
    private void doLogin() {
        tilUser.setError(null);
        tilPass.setError(null);
        String user = edtUser.getText() != null ? edtUser.getText().toString().trim() : "";
        String pass = edtPass.getText() != null ? edtPass.getText().toString() : "";

        boolean ok = true;
        if (user.isEmpty()) {
            tilUser.setError("Vui lòng nhập email hoặc tên đăng nhập");
            ok = false;
        }
        if (pass.isEmpty()) {
            tilPass.setError("Vui lòng nhập mật khẩu");
            ok = false;
        }
        if (!ok) return;

        // Gọi CSDL SQLite kiểm tra Tên/Email và Mật khẩu (đã được băm SHA-256)
        User u = db.login(user, pass);
        if (u == null) {
            tilPass.setError("Sai tài khoản hoặc mật khẩu");
            Utils.toast(this, "Đăng nhập thất bại: Tài khoản hoặc mật khẩu không chính xác");
            return;
        }

        // Lưu ID người dùng vào Session và chuyển sang Màn hình chính
        Session.login(this, u.id);
        Utils.toast(this, "Đăng nhập thành công! Chào mừng " + u.name);
        navigateToHome();
    }

    /**
     * Mở Màn hình chính (MainActivity)
     */
    private void navigateToHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
