package io.vahuaer.word.data

import java.util.Locale

data class Quote(
    val text: String,
    val source: String,
    val author: String,
    val fetchedAt: Long = System.currentTimeMillis()
) {
    /** "—— 苏轼《临江仙》"; falls back gracefully when the API has no author/source. */
    fun attribution(): String = buildString {
        val cleanAuthor = author.trim()
        val cleanSource = source.trim().trim('《', '》')
        if (cleanAuthor.isNotEmpty()) append("—— ").append(cleanAuthor)
        if (cleanSource.isNotEmpty()) {
            if (isNotEmpty()) append("  ")
            append('《').append(cleanSource).append('》')
        }
    }.ifBlank { "—— 朝暮笺" }

    fun shareText(): String = buildString {
        append('“').append(text).append('”')
        append("\n\n")
        append(attribution())
        append("\n\n来自「朝暮笺」")
    }

    companion object {
        private val fallbacks = listOf(
            Quote("山有木兮木有枝，心悦君兮君不知。", "越人歌", "", 0L),
            Quote("人生如逆旅，我亦是行人。", "临江仙", "苏轼", 0L),
            Quote("且将新火试新茶，诗酒趁年华。", "望江南", "苏轼", 0L),
            Quote("此心安处是吾乡。", "定风波", "苏轼", 0L),
            Quote("路漫漫其修远兮，吾将上下而求索。", "离骚", "屈原", 0L),
            Quote("长风破浪会有时，直挂云帆济沧海。", "行路难", "李白", 0L),
            Quote("海内存知己，天涯若比邻。", "送杜少府之任蜀州", "王勃", 0L),
            Quote("纸上得来终觉浅，绝知此事要躬行。", "冬夜读书示子聿", "陆游", 0L),
            Quote("不畏浮云遮望眼，自缘身在最高层。", "登飞来峰", "王安石", 0L),
            Quote("明月松间照，清泉石上流。", "山居秋暝", "王维", 0L),
            Quote("知之为知之，不知为不知，是知也。", "论语", "", 0L),
            Quote("上善若水，水善利万物而不争。", "道德经", "", 0L),
            Quote("山中何事？松花酿酒，春水煎茶。", "人月圆·山中书事", "张可久", 0L),
            Quote("落花人独立，微雨燕双飞。", "临江仙", "晏几道", 0L)
        )

        fun fallback(): Quote = fallbacks.random()
    }
}

enum class QuoteAlignment(val label: String) {
    START("靠左"),
    CENTER("居中"),
    END("靠右")
}

data class WidgetSettings(
    val intervalMinutes: Int = 180,
    val categories: Set<String> = setOf("d", "i", "k"),
    val showSource: Boolean = true,
    val showDate: Boolean = true,
    val transparentTextColor: Int = 0xFFFFFFFF.toInt(),
    val quoteAlignment: QuoteAlignment = QuoteAlignment.START,
    val quoteTextSizeSp: Int = 0,
    val metaTextSizeSp: Int = 0,
    val textShadow: Boolean = true,
    val syncWidgets: Boolean = true
) {
    companion object {
        val intervalOptions = listOf(15, 30, 60, 180, 360, 720, 1440)

        fun intervalLabel(minutes: Int): String = when (minutes) {
            15 -> "15 分钟"
            30 -> "30 分钟"
            60 -> "1 小时"
            180 -> "3 小时"
            360 -> "6 小时"
            720 -> "12 小时"
            1440 -> "24 小时"
            else -> "$minutes 分钟"
        }
    }
}

data class QuoteCategory(val code: String, val label: String)

val quoteCategories = listOf(
    QuoteCategory("d", "文学"),
    QuoteCategory("i", "诗词"),
    QuoteCategory("k", "哲学"),
    QuoteCategory("h", "影视"),
    QuoteCategory("j", "网易云"),
    QuoteCategory("a", "动画"),
    QuoteCategory("c", "游戏"),
    QuoteCategory("f", "网络")
)

fun intervalToWorkMinutes(minutes: Int): Long = minutes.coerceAtLeast(15).toLong()

fun formatRefreshTime(timestamp: Long): String {
    if (timestamp <= 0L) return "尚未刷新"
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameDay = now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR) &&
        now.get(java.util.Calendar.DAY_OF_YEAR) == then.get(java.util.Calendar.DAY_OF_YEAR)
    val pattern = if (sameDay) "HH:mm" else "M月d日 HH:mm"
    return java.text.SimpleDateFormat(pattern, Locale.getDefault())
        .format(java.util.Date(timestamp))
}
