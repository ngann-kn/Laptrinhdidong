package com.example.usermanagerfirebase

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore

// --- MODEL CHUẨN YÊU CẦU ĐỀ BÀI ---
data class User(
    @DocumentId val id: String = "", // Tự động lấy ID từ document, không lưu lên DB
    val username: String = "",
    val password: String = "",
    val role: String = "user",
    val image: String = ""
)

// --- BẢNG MÀU UI/UX MỚI ---
val ColorPrimary = Color(0xFF2563EB)
val ColorBg = Color(0xFFF8FAFC)
val ColorSurface = Color.White
val ColorTextMain = Color(0xFF0F172A)
val ColorTextSub = Color(0xFF64748B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentScreen by remember { mutableStateOf("LOGIN") }
            var currentUser by remember { mutableStateOf<User?>(null) }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = ColorBg) {
                    AnimatedContent(targetState = currentScreen, label = "ScreenTransition") { screen ->
                        when (screen) {
                            "LOGIN" -> LoginScreen(
                                onLoginSuccess = { user -> currentUser = user; currentScreen = "MAIN" },
                                onGoToRegister = { currentScreen = "REGISTER" }
                            )
                            "REGISTER" -> RegisterScreen(
                                onRegisterSuccess = { currentScreen = "LOGIN" },
                                onBackToLogin = { currentScreen = "LOGIN" }
                            )
                            "MAIN" -> {
                                if (currentUser!!.role == "admin") {
                                    AdminDashboard(
                                        currentUser = currentUser!!,
                                        onLogout = {
                                            // Xử lý khi nhấn nút thoát: Xóa user và quay lại LOGIN
                                            currentUser = null
                                            currentScreen = "LOGIN"
                                        }
                                    )
                                } else {
                                    UserProfileScreen(
                                        currentUser = currentUser!!,
                                        onUpdateSuccess = { updatedUser -> currentUser = updatedUser },
                                        onLogout = {
                                            // Xử lý khi nhấn nút thoát: Xóa user và quay lại LOGIN
                                            currentUser = null
                                            currentScreen = "LOGIN"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 1. MÀN HÌNH ĐĂNG NHẬP ---
@Composable
fun LoginScreen(onLoginSuccess: (User) -> Unit, onGoToRegister: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.weight(0.4f).fillMaxWidth().background(ColorPrimary).padding(32.dp), verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.VpnKey, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Chào mừng\ntrở lại!", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 40.sp)
            Text("Đăng nhập để quản lý hệ thống", fontSize = 16.sp, color = Color.White.copy(alpha = 0.8f), modifier = Modifier.padding(top = 8.dp))
        }

        Surface(modifier = Modifier.weight(0.6f).fillMaxWidth().offset(y = (-30).dp), shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), color = ColorBg) {
            Column(modifier = Modifier.padding(32.dp)) {
                OutlinedTextField(
                    value = user, onValueChange = { user = it }, label = { Text("Tên đăng nhập") },
                    leadingIcon = { Icon(Icons.Outlined.Person, null) },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ColorPrimary)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = pass, onValueChange = { pass = it }, label = { Text("Mật khẩu") },
                    leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ColorPrimary)
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        db.collection("users").whereEqualTo("username", user).whereEqualTo("password", pass).get()
                            .addOnSuccessListener { docs ->
                                if (!docs.isEmpty) onLoginSuccess(docs.documents[0].toObject(User::class.java)!!)
                                else Toast.makeText(context, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show()
                            }
                    },
                    modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary)
                ) { Text("ĐĂNG NHẬP", fontSize = 16.sp, fontWeight = FontWeight.Bold) }

                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Chưa có tài khoản? ", color = ColorTextSub)
                    Text("Đăng ký ngay", color = ColorPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onGoToRegister() })
                }
            }
        }
    }
}

// --- 2. MÀN HÌNH ĐĂNG KÝ ---
@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var img by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }

    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.weight(0.3f).fillMaxWidth().background(ColorPrimary).padding(32.dp), verticalArrangement = Arrangement.Center) {
            Text("Tạo tài\nkhoản mới", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 40.sp)
        }

        Surface(modifier = Modifier.weight(0.7f).fillMaxWidth().offset(y = (-30).dp), shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), color = ColorBg) {
            Column(modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp).fillMaxHeight()) {
                OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("Tên đăng nhập") }, leadingIcon = { Icon(Icons.Outlined.Person, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Mật khẩu") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = img, onValueChange = { img = it }, label = { Text("Link ảnh (Tùy chọn)") }, leadingIcon = { Icon(Icons.Default.Link, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE2E8F0)).padding(4.dp)) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(if(selectedRole == "user") ColorSurface else Color.Transparent).clickable { selectedRole = "user" }, contentAlignment = Alignment.Center) {
                        Text("USER", fontWeight = FontWeight.Bold, color = if(selectedRole == "user") ColorPrimary else ColorTextSub)
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(if(selectedRole == "admin") ColorSurface else Color.Transparent).clickable { selectedRole = "admin" }, contentAlignment = Alignment.Center) {
                        Text("ADMIN", fontWeight = FontWeight.Bold, color = if(selectedRole == "admin") ColorPrimary else ColorTextSub)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = {
                    if (user.isEmpty() || pass.isEmpty()) { Toast.makeText(context, "Nhập đủ thông tin!", Toast.LENGTH_SHORT).show(); return@Button }

                    val newUser = User(username = user, password = pass, role = selectedRole, image = img)
                    db.collection("users").add(newUser).addOnSuccessListener {
                        Toast.makeText(context, "Thành công!", Toast.LENGTH_SHORT).show()
                        onRegisterSuccess()
                    }
                }, modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary)) { Text("ĐĂNG KÝ", fontSize = 16.sp, fontWeight = FontWeight.Bold) }

                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Đã có tài khoản? ", color = ColorTextSub)
                    Text("Đăng nhập", color = ColorPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onBackToLogin() })
                }
            }
        }
    }
}

// --- 3. MÀN HÌNH QUẢN TRỊ VIÊN (CHỈ DÀNH CHO ADMIN) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(currentUser: User, onLogout: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    var userList by remember { mutableStateOf(listOf<User>()) }
    var showDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }; var psw by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("user") }; var url by remember { mutableStateOf("") }
    var editId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        db.collection("users").addSnapshotListener { v, _ -> if (v != null) userList = v.toObjects(User::class.java) }
    }

    Scaffold(
        containerColor = ColorBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editId = null; name = ""; psw = ""; role = "user"; url = ""; showDialog = true },
                containerColor = ColorPrimary, contentColor = Color.White, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(60.dp)
            ) { Icon(Icons.Default.Add, null, modifier = Modifier.size(30.dp)) }
        }
    ) { p ->
        Column(modifier = Modifier.fillMaxSize().padding(p).padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(32.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Danh sách", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = ColorTextMain)
                    Text("Tất cả thành viên", fontSize = 16.sp, color = ColorTextSub)
                }

                // --- ĐÂY LÀ NÚT THOÁT Ở GÓC TRÊN CÙNG BÊN PHẢI ---
                Surface(shape = CircleShape, color = Color(0xFFFEE2E2), modifier = Modifier.clickable { onLogout() }) {
                    Icon(Icons.Default.Logout, null, tint = Color(0xFFDC2626), modifier = Modifier.padding(12.dp))
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 80.dp)) {
                items(userList) { u ->
                    ModernUserCard(
                        user = u,
                        onEdit = { editId = u.id; name = u.username; psw = u.password; role = u.role; url = u.image; showDialog = true },
                        onDelete = { db.collection("users").document(u.id).delete() }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false }, shape = RoundedCornerShape(24.dp), containerColor = ColorSurface,
                title = { Text(if (editId == null) "Thêm Mới" else "Cập Nhật", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Username") }, shape = RoundedCornerShape(12.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = psw, onValueChange = { psw = it }, label = { Text("Password") }, shape = RoundedCornerShape(12.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (admin/user)") }, shape = RoundedCornerShape(12.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Link Image URL") }, shape = RoundedCornerShape(12.dp))
                    }
                },
                confirmButton = { Button(onClick = {
                    val userToSave = User(username = name, password = psw, role = role, image = url)
                    if (editId == null) {
                        db.collection("users").add(userToSave)
                    } else {
                        db.collection("users").document(editId!!).set(userToSave)
                    }
                    showDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary)) { Text("Lưu") } },
                dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Hủy", color = ColorTextSub) } }
            )
        }
    }
}

// --- 4. MÀN HÌNH CÁ NHÂN (CHỈ DÀNH CHO USER) ---
@Composable
fun UserProfileScreen(currentUser: User, onUpdateSuccess: (User) -> Unit, onLogout: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var name by remember { mutableStateOf(currentUser.username) }
    var psw by remember { mutableStateOf(currentUser.password) }
    var url by remember { mutableStateOf(currentUser.image) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(40.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hồ sơ cá nhân", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = ColorTextMain)

            // --- ĐÂY LÀ NÚT THOÁT Ở GÓC TRÊN CÙNG BÊN PHẢI ---
            Surface(shape = CircleShape, color = Color(0xFFFEE2E2), modifier = Modifier.clickable { onLogout() }) {
                Icon(Icons.Default.Logout, null, tint = Color(0xFFDC2626), modifier = Modifier.padding(12.dp))
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        AsyncImage(
            model = if(url.isEmpty()) "https://cdn-icons-png.flaticon.com/512/149/149071.png" else url,
            contentDescription = null,
            modifier = Modifier.size(120.dp).clip(CircleShape).border(4.dp, ColorPrimary, CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(32.dp))

        Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(20.dp)), colors = CardDefaults.cardColors(containerColor = ColorSurface)) {
            Column(modifier = Modifier.padding(24.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên đăng nhập") }, leadingIcon = { Icon(Icons.Outlined.Person, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = psw, onValueChange = { psw = it }, label = { Text("Mật khẩu") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Link ảnh đại diện") }, leadingIcon = { Icon(Icons.Default.Link, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        val updatedUser = User(username = name, password = psw, role = currentUser.role, image = url)
                        db.collection("users").document(currentUser.id).set(updatedUser).addOnSuccessListener {
                            Toast.makeText(context, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                            onUpdateSuccess(updatedUser.copy(id = currentUser.id))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(55.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimary)
                ) { Text("LƯU THAY ĐỔI", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// --- 5. ITEM CARD CHO LIST ADMIN ---
@Composable
fun ModernUserCard(user: User, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = ColorSurface)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = if(user.image.isEmpty()) "https://cdn-icons-png.flaticon.com/512/149/149071.png" else user.image,
                contentDescription = null,
                modifier = Modifier.size(55.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.username, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ColorTextMain)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if(user.role == "admin") Color(0xFFEF4444) else Color(0xFF10B981)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(user.role.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ColorTextSub)
                }
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null, tint = ColorTextSub) }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color(0xFFEF4444)) }
        }
    }
}