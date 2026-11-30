package com.lokin.app.util

import com.lokin.app.data.local.entity.StreakEntity

object StreakManager {

    private const val DAY_MS = 24 * 60 * 60 * 1000L

    /**
     * Gọi mỗi khi người dùng log bất kỳ dữ liệu nào trong ngày.
     * Trả về StreakEntity đã cập nhật để lưu lại.
     */
    fun update(current: StreakEntity?, uid: String): StreakEntity {
        val now      = System.currentTimeMillis()
        val todayStart  = DateUtil.todayStart()
        val yesterdayStart = todayStart - DAY_MS

        if (current == null) {
            return StreakEntity(uid = uid, currentStreak = 1, longestStreak = 1, lastActiveDate = todayStart)
        }

        return when {
            // Hôm nay đã được tính rồi → không thay đổi
            current.lastActiveDate >= todayStart -> current

            // Hôm qua là ngày cuối → nối tiếp chuỗi
            current.lastActiveDate >= yesterdayStart -> {
                val newStreak = current.currentStreak + 1
                current.copy(
                    currentStreak = newStreak,
                    longestStreak = maxOf(newStreak, current.longestStreak),
                    lastActiveDate = todayStart
                )
            }

            // Bị gián đoạn → reset về 1
            else -> current.copy(
                currentStreak = 1,
                lastActiveDate = todayStart
            )
        }
    }

    /** Huy hiệu mở khóa theo số ngày streak. */
    fun badges(streak: Int): List<Badge> = BADGES.filter { streak >= it.requiredDays }

    val BADGES = listOf(
        Badge("🔥", "Khởi đầu",     "Ngày đầu tiên",        1),
        Badge("⚡", "Đà tốt",       "3 ngày liên tiếp",      3),
        Badge("🌟", "Tuần đầu",     "7 ngày liên tiếp",      7),
        Badge("💪", "Kiên trì",     "14 ngày liên tiếp",    14),
        Badge("🏅", "Tháng đầu",   "30 ngày liên tiếp",    30),
        Badge("🏆", "Siêu kiên trì","60 ngày liên tiếp",    60),
        Badge("👑", "Huyền thoại", "100 ngày liên tiếp",  100)
    )
}

data class Badge(
    val icon: String,
    val name: String,
    val description: String,
    val requiredDays: Int
)