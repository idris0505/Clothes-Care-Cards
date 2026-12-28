package com.example.assignment3

val fenLeiLieBiao = listOf("Tops", "Bottoms", "Outerwear", "Knitwear", "Other")
val yanSeLieBiao = listOf("Not recorded", "Whites", "Lights", "Darks", "Bright colours")
val xiDiFangShiLieBiao = listOf("Not recorded", "Machine wash", "Gentle machine wash", "Hand wash", "Do not wash")
val wenDuLieBiao = listOf(0, 20, 30, 40, 60, 90)
val hongGanLieBiao = listOf("Not recorded", "Do not tumble dry", "Tumble dry low", "Tumble dry normal")
val yunTangLieBiao = listOf("Not recorded", "Do not iron", "Low heat", "Medium heat", "High heat")
val piaoBaiLieBiao = listOf("Not recorded", "Do not bleach", "Non-chlorine only", "Bleach allowed")

data class ClothingCard(
    val bianHao: String = "",
    val mingCheng: String = "",
    val fenLei: String = "Tops",
    val yanSe: String = "Not recorded",
    val xiDi: String = "Not recorded",
    val zuiGaoWenDu: Int = 0,
    val hongGan: String = "Not recorded",
    val yunTang: String = "Not recorded",
    val piaoBai: String = "Not recorded",
    val danDuXi: Boolean = false,
    val beiZhu: String = "",
    val zhaoPian: String = ""
)

data class WashCheck(
    val chongTu: List<String>,
    val queShao: List<String>,
    val shuiWen: Int?,
    val hongGanJianYi: String
)

fun temperatureText(zhi: Int): String = if (zhi == 0) "Not recorded" else "$zhi °C maximum"

fun checkWash(yiFuLieBiao: List<ClothingCard>): WashCheck {
    val chongTu = mutableListOf<String>()
    val queShao = mutableListOf<String>()
    if (yiFuLieBiao.size < 2) queShao += "Select at least two garments."
    yiFuLieBiao.filter { it.danDuXi }.forEach { chongTu += "${it.mingCheng}: marked wash separately." }
    yiFuLieBiao.filter { it.xiDi == "Do not wash" }.forEach { chongTu += "${it.mingCheng}: label says do not wash." }
    yiFuLieBiao.filter { it.xiDi == "Not recorded" }.forEach { queShao += "${it.mingCheng}: water-washing method is missing." }
    yiFuLieBiao.filter { it.yanSe == "Not recorded" }.forEach { queShao += "${it.mingCheng}: colour group is missing." }
    yiFuLieBiao.filter { it.zuiGaoWenDu == 0 && it.xiDi != "Do not wash" }.forEach {
        queShao += "${it.mingCheng}: maximum water temperature is missing."
    }
    val yiZhiXiFa = yiFuLieBiao.map { it.xiDi }.filter { it != "Not recorded" && it != "Do not wash" }.distinct()
    if (yiZhiXiFa.size > 1) chongTu += "Different wash methods are recorded. Split these into separate loads."
    val yiZhiYanSe = yiFuLieBiao.map { it.yanSe }.filter { it != "Not recorded" }.distinct()
    if (yiZhiYanSe.size > 1) chongTu += "Different colour groups are selected. Keep these loads separate."
    // For one load, use the lowest temperature limit from the selected clothes.
    val shuiWen = if (yiFuLieBiao.size >= 2 && chongTu.isEmpty() && queShao.isEmpty()) {
        yiFuLieBiao.minOf { it.zuiGaoWenDu }
    } else null
    val hongGan = when {
        yiFuLieBiao.any { it.hongGan == "Do not tumble dry" } -> "Do not tumble dry this group."
        yiFuLieBiao.any { it.hongGan == "Not recorded" } -> "Some drying information is missing."
        yiFuLieBiao.isEmpty() -> "Check each garment's drying label."
        yiFuLieBiao.any { it.hongGan == "Tumble dry low" } -> "Tumble dry on low heat."
        else -> "Normal tumble drying is recorded."
    }
    return WashCheck(chongTu, queShao, shuiWen, hongGan)
}

fun shareText(yiFuLieBiao: List<ClothingCard>): String = buildString {
    appendLine("Clothes Care Cards")
    yiFuLieBiao.forEach { yiFu ->
        appendLine()
        appendLine(yiFu.mingCheng)
        appendLine("${yiFu.fenLei} · ${yiFu.yanSe}")
        appendLine("Wash: ${yiFu.xiDi}")
        if (yiFu.xiDi != "Do not wash") appendLine("Water: ${temperatureText(yiFu.zuiGaoWenDu)}")
        appendLine("Dry: ${yiFu.hongGan}")
        appendLine("Iron: ${yiFu.yunTang}")
        appendLine("Bleach: ${yiFu.piaoBai}")
        if (yiFu.danDuXi) appendLine("Wash separately")
        if (yiFu.beiZhu.isNotBlank()) appendLine("Notes: ${yiFu.beiZhu}")
    }
}
