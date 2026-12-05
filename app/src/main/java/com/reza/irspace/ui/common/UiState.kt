package com.reza.irspace.ui.common

import com.reza.irspace.data.repository.BackendApiException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val code: String? = null, val retryAfterSeconds: Int? = null) : UiState<Nothing>
}

fun Throwable.userMessage(): String {
    if (this is BackendApiException) {
        return when (backendCode) {
            "UNAUTHENTICATED" -> "نشست شما منقضی شده است؛ دوباره وارد حساب شوید."
            "INVALID_CREDENTIALS" -> "ایمیل یا رمز عبور درست نیست."
            "INVALID_PASSWORD" -> "رمز عبور باید بین ۱۲ تا ۱۲۸ نویسه باشد."
            "EMAIL_ALREADY_REGISTERED" -> "این ایمیل قبلاً ثبت‌نام کرده است."
            "AUTH_RATE_LIMITED" -> "تعداد تلاش‌های ورود زیاد شده است؛ یک ساعت دیگر دوباره تلاش کنید."
            "CHAT_LIMIT_REACHED" -> "حداکثر ۷ گفتگوی فعال می‌توانید داشته باشید."
            "DAILY_MESSAGE_LIMIT_REACHED" -> "سهمیه روزانه ۴۰ پیام شما تمام شده است."
            "DAILY_IMAGE_LIMIT_REACHED" -> "سهمیه روزانه ۲ تصویر شما تمام شده است."
            "IMAGE_PROVIDER_NOT_CONFIGURED" -> "سرویس تصویر هنوز در بک‌اند فعال نشده است."
            "MESSAGE_TOO_LONG" -> "هر پیام حداکثر ۴۰۰۰ نویسه می‌تواند داشته باشد."
            "MESSAGE_RATE_LIMITED" -> "درخواست‌ها سریع‌تر از حد مجاز ارسال شده‌اند؛ کمی صبر کنید."
            "AI_CAPACITY_BUSY", "AI_UNAVAILABLE" -> "سرویس هوش مصنوعی موقتاً مشغول است؛ کمی بعد دوباره تلاش کنید."
            "REQUEST_IN_PROGRESS" -> "این پیام هنوز در حال پردازش است؛ از ارسال تکراری خودداری کنید."
            "IDEMPOTENCY_KEY_CONFLICT" -> "شناسه درخواست تکراری یا ناسازگار است؛ دوباره تلاش کنید."
            "CHAT_NOT_FOUND" -> "این گفتگو دیگر در سرور وجود ندارد."
            "CSRF_REJECTED", "ORIGIN_NOT_ALLOWED" -> "درخواست از نظر امنیتی پذیرفته نشد."
            else -> message.ifBlank { "درخواست با خطای سرور روبه‌رو شد." }
        }
    }
    val status = (this as? HttpException)?.code()
    return when {
        this is UnknownHostException -> "به اینترنت دسترسی نداریم. اتصال خود را بررسی کنید."
        this is SocketTimeoutException -> "پاسخ‌گویی سرویس بیش از حد طول کشید."
        this is IOException -> message ?: "ارتباط با سرور برقرار نشد."
        status == 401 -> "نشست شما معتبر نیست؛ دوباره وارد حساب شوید."
        status == 403 -> "درخواست از نظر امنیتی پذیرفته نشد."
        status == 404 -> "مورد درخواستی پیدا نشد."
        status == 429 -> "تعداد درخواست‌ها زیاد است؛ کمی صبر کنید."
        status != null && status >= 500 -> "سرویس موقتاً با مشکل روبه‌رو شده است."
        else -> message ?: "مشکلی پیش آمد؛ دوباره تلاش کنید."
    }
}
