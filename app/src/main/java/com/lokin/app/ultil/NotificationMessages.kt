package com.lokin.app.util

object NotificationMessages {

    // === STREAK — 4 mức độ theo độ gần nửa đêm ===
    val streak = mapOf(
        1 to listOf( // Sáng sớm — nhẹ nhàng
            "Chào buổi sáng! 🌅 Đừng quên nhập dữ liệu hôm nay để giữ chuỗi nhé!",
            "Ngày mới bắt đầu! Hãy duy trì thói quen sức khoẻ của bạn 💪",
            "Một ngày mới, một cơ hội mới để giữ streak! 🔥",
            "Chuỗi ngày của bạn đang chờ được tiếp nối hôm nay!",
            "Bắt đầu ngày mới với một thói quen tốt đi nào! ✨"
        ),
        2 to listOf( // Buổi chiều — vừa phải
            "Giữa ngày rồi! Bạn đã nhập dữ liệu hôm nay chưa? 🤔",
            "Đừng để streak bị gián đoạn! Hãy nhập ngay bây giờ 📱",
            "Nhanh tay nhập dữ liệu trước khi quên nhé! ⏰",
            "Chuỗi ngày của bạn đang chờ! Đừng bỏ lỡ hôm nay 🎯",
            "Hãy dành 2 phút nhập dữ liệu sức khoẻ hôm nay nhé! 💙"
        ),
        3 to listOf( // Buổi tối — khẩn hơn
            "Tối rồi! Nhanh lên vào LokIn để giữ chuỗi ngày nào! 🌙",
            "Còn vài giờ nữa! Đừng để streak bị phá vỡ 😰",
            "Hối hả một chút! Streak của bạn cần được giữ hôm nay 🏃",
            "Đừng để một ngày lười biếng phá vỡ cả hành trình! 💪",
            "Bạn đã gần tới rồi! Chỉ cần điểm danh một chút thôi! 🙏"
        ),
        4 to listOf( // Gần nửa đêm — rất gấp
            "🚨 Nối dài streak của bạn ngay đi!",
            "⚠️ Streak sắp bị phá vỡ! Hãy điểm danh ngay bây giờ!",
            "🆘 Cứu streak của bạn! Vào LokIn thôi!",
            "⏰ Đây là cơ hội cuối cùng! điểm danh ngay kẻo muộn!",
            "🔔 Đừng để streak tan vỡ!"
        )
    )

    fun streakGoodbye(days: Int) =
        "😢 Chia tay với streak $days ngày của bạn. Nhưng đừng nản, hãy bắt đầu lại ngay hôm nay!"

    /** Tính mức độ urgency dựa trên số phút còn đến nửa đêm. */
    fun streakUrgencyLevel(minutesUntilMidnight: Long): Int = when {
        minutesUntilMidnight > 720 -> 1  // >12h
        minutesUntilMidnight > 360 -> 2  // 6–12h
        minutesUntilMidnight > 120 -> 3  // 2–6h
        else                       -> 4  // <2h
    }

    // === NƯỚC ===
    val water = listOf(
        "💧 Nhắc nhở: Đã đến lúc uống nước rồi!",
        "🥤 Cơ thể bạn cần nước! Uống một ly nhé",
        "💦 Đừng quên uống đủ nước hôm nay!",
        "🌊 Giữ cơ thể luôn đủ nước là chìa khoá sức khoẻ!",
        "📱 Nhắc uống nước! Nhập vào LokIn sau khi uống nhé"
    )

    // === VẬN ĐỘNG ===
    val exercise = listOf(
        "🏃 Đã đến giờ vận động! Hãy ra ngoài và vận động nào",
        "💪 Cơ thể cần được vận động! Dành 30 phút cho bài tập nhé",
        "🏋️ Nhắc nhở vận động! Một ít bài tập tốt hơn không có gì",
        "🌟 Hãy vận động! Sức khoẻ là tài sản quý nhất của bạn",
        "📊 Đừng bỏ bữa tập hôm nay! Nhập vào LokIn sau khi tập nhé"
    )

    // === NGỦ ===
    val sleep = listOf(
        "😴 Đã đến giờ đi ngủ! Nghỉ ngơi đầy đủ cho ngày mai nhé",
        "🌙 Giấc ngủ tốt giúp bạn khoẻ hơn! Hãy chuẩn bị nghỉ ngơi",
        "📱 Nhắc giờ ngủ! Đừng quên ghi lại giấc ngủ trong LokIn nhé",
        "💤 Thư giãn và nghỉ ngơi xứng đáng sau một ngày bận rộn",
        "🌛 Đã đến giờ nạp năng lượng cho ngày mai! Ngủ ngon nhé"
    )

    fun random(list: List<String>) = list.random()
}