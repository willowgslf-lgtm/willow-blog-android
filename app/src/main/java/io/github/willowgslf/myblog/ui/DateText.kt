package io.github.willowgslf.myblog.ui

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val outputFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日")
private val chinaZone = ZoneId.of("Asia/Shanghai")

fun formatBlogDate(isoDate: String): String {
    return runCatching {
        OffsetDateTime.parse(isoDate)
            .atZoneSameInstant(chinaZone)
            .format(outputFormatter)
    }.getOrDefault(isoDate.take(10))
}
