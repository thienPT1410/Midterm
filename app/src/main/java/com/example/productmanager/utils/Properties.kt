package com.example.productmanager.utils

import android.util.Log // Nhớ import thư viện này ở trên cùng
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

fun sendWelcomeEmail(userEmail: String, userName: String) {
    // 1. Cấu hình các thông số SMTP
    val props = Properties().apply {
        put("mail.smtp.auth", "true")
        put("mail.smtp.starttls.enable", "true")
        put("mail.smtp.host", "smtp.gmail.com")
        put("mail.smtp.port", "587")
    }

    // 2. Đăng nhập hệ thống bằng mật khẩu ứng dụng đã tạo
    val username = "thienvahatk@gmail.com" // Email của bạn
    val password = "nbrx nuxe jkga fgzj" // <-- NHỚ ĐIỀN MẬT KHẨU MỚI TẠI ĐÂY

    val session = Session.getInstance(props, object : Authenticator() {
        override fun getPasswordAuthentication(): PasswordAuthentication {
            return PasswordAuthentication(username, password)
        }
    })

    try {
        // 3. Tạo nội dung thư
        val message = MimeMessage(session).apply {
            setFrom(InternetAddress(username))
            setRecipients(Message.RecipientType.TO, InternetAddress.parse(userEmail))
            subject = "Chào mừng bạn đến với App Note!"

            // ---> ĐÃ SỬA LỖI Ở ĐÂY: Chuyển nội dung ra một biến riêng <---
            val noiDungThu = """
                Chào $userName,
                
                Cảm ơn bạn đã đăng ký tài khoản. Dưới đây là các tính năng nổi bật:
                - Quản lý sản phẩm thông minh.
                - Lưu trữ hình ảnh trên Cloud.
                - Truy cập dữ liệu mọi lúc mọi nơi.
                
                Chúc bạn có trải nghiệm tuyệt vời!
            """.trimIndent()

            // Dùng setContent thay vì setText để né lỗi văng app trên Android
            setContent(noiDungThu, "text/plain; charset=utf-8")
        }

        // 4. Gửi mail
        Transport.send(message)
        Log.d("MAIL_TEST", "🎉 Email đã được gửi thành công tới $userEmail!")

    } catch (e: Exception) {
        // In lỗi ra Logcat nếu gửi thất bại
        Log.e("MAIL_TEST", "❌ Lỗi gửi mail: ${e.message}")
        e.printStackTrace()
    }
}