package com.example.assignment3

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID

class CardStore(private val shangXiaWen: Context, muLu: File = shangXiaWen.filesDir) {
    private val wenJian = AtomicFile(File(muLu, "care_cards.json"))
    private val zhaoPianMuLu = File(muLu, "photos")

    fun load(): List<ClothingCard> {
        val wenBen = try {
            wenJian.openRead().bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (cuoWu: java.io.FileNotFoundException) {
            if (!wenJian.baseFile.exists() && !File(wenJian.baseFile.path + ".bak").exists()) return emptyList()
            throw cuoWu
        }
        val genDuiXiang = JSONObject(wenBen)
        require(genDuiXiang.getInt("version") == 1) { "Unsupported file version" }
        val shuZu = genDuiXiang.getJSONArray("cards")
        val yiFuLieBiao = (0 until shuZu.length()).map { xiaBiao ->
            val xiangMu = shuZu.getJSONObject(xiaBiao)
            ClothingCard(

                bianHao = xiangMu.getString("id"), mingCheng = xiangMu.getString("name"),
                fenLei = xiangMu.getString("category"), yanSe = xiangMu.getString("colour"),

                xiDi = xiangMu.getString("wash"), zuiGaoWenDu = xiangMu.getInt("temperature"),
                hongGan = xiangMu.getString("drying"), yunTang = xiangMu.getString("ironing"),
                piaoBai = xiangMu.getString("bleach"), danDuXi = xiangMu.getBoolean("separately"),
                beiZhu = xiangMu.optString("notes"), zhaoPian = xiangMu.optString("photo")

            )
        }
        require(yiFuLieBiao.map { it.bianHao }.distinct().size == yiFuLieBiao.size) { "Duplicate card IDs" }
        require(yiFuLieBiao.all {
            it.bianHao.isNotBlank() && it.mingCheng.isNotBlank() && it.fenLei in fenLeiLieBiao &&
                it.yanSe in yanSeLieBiao && it.xiDi in xiDiFangShiLieBiao &&
                it.zuiGaoWenDu in wenDuLieBiao && it.hongGan in hongGanLieBiao &&
                it.yunTang in yunTangLieBiao && it.piaoBai in piaoBaiLieBiao &&
                (it.zhaoPian.isEmpty() || validPhotoName(it.zhaoPian))
        }) { "Invalid saved card" }
        
        val yiShiYong = yiFuLieBiao.map { it.zhaoPian }.toSet()
        zhaoPianMuLu.listFiles()?.filter {
            it.name !in yiShiYong && System.currentTimeMillis() - it.lastModified() > 86_400_000L
        }?.forEach { it.delete() }
        return yiFuLieBiao
    }

    fun save(yiFuLieBiao: List<ClothingCard>) {
        val shuZu = JSONArray()
        yiFuLieBiao.forEach { yiFu ->
            shuZu.put(JSONObject().apply {

                put("id", yiFu.bianHao); put("name", yiFu.mingCheng); put("category", yiFu.fenLei)
                put("colour", yiFu.yanSe); put("wash", yiFu.xiDi); put("temperature", yiFu.zuiGaoWenDu)
                put("drying", yiFu.hongGan); put("ironing", yiFu.yunTang); put("bleach", yiFu.piaoBai)

                put("separately", yiFu.danDuXi); put("notes", yiFu.beiZhu); put("photo", yiFu.zhaoPian)

            })
        }
        val ziJie = JSONObject().put("version", 1).put("cards", shuZu).toString().toByteArray(Charsets.UTF_8)
        // First write to a temporary file, so even if the saving process gets interrupted, the original data won't get corrupted.
        val shuChuLiu = wenJian.startWrite()
        try {
            shuChuLiu.write(ziJie)
            wenJian.finishWrite(shuChuLiu)
        } catch (cuoWu: Exception) {
            wenJian.failWrite(shuChuLiu)
            throw cuoWu
        }
    }

    fun importPhoto(tuPianDiZhi: Uri): String {

        // First, check the image size; if it's a big one,  need to shrink it.
        val tuPianDaXiao = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        shangXiaWen.contentResolver.openInputStream(tuPianDiZhi)?.use { BitmapFactory.decodeStream(it, null, tuPianDaXiao) }
        if (tuPianDaXiao.outWidth <= 0 || tuPianDaXiao.outHeight <= 0) throw IOException("Unreadable image")
        var caiYangBeiShu = 1

        while (maxOf(tuPianDaXiao.outWidth / caiYangBeiShu, tuPianDaXiao.outHeight / caiYangBeiShu) > 900) caiYangBeiShu *= 2
        val jieMaTuPian = shangXiaWen.contentResolver.openInputStream(tuPianDiZhi)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = caiYangBeiShu })
        } ?: throw IOException("Unreadable image")


        // Use the photo orientation so pictures from a phone do not appear sideways.
        val fangXiang = try {
            shangXiaWen.contentResolver.openInputStream(tuPianDiZhi)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: IOException) { ExifInterface.ORIENTATION_NORMAL }
        val bianHuan = Matrix().apply {
            when (fangXiang) {

                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(270f); postScale(-1f, 1f) }
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
            }
        }
        val weiTu = if (bianHuan.isIdentity) jieMaTuPian else {
            Bitmap.createBitmap(jieMaTuPian, 0, 0, jieMaTuPian.width, jieMaTuPian.height, bianHuan, true).also { jieMaTuPian.recycle() }
        }
        if (!zhaoPianMuLu.isDirectory && !zhaoPianMuLu.mkdirs()) {
            weiTu.recycle()
            throw IOException("Cannot create photo directory")
        }
        val mingCheng = "${UUID.randomUUID()}.jpg"
        val muBiaoWenJian = File(zhaoPianMuLu, mingCheng)
        try {
            muBiaoWenJian.outputStream().use {
                if (!weiTu.compress(Bitmap.CompressFormat.JPEG, 85, it)) throw IOException("Cannot save image")
            }
        } catch (cuoWu: Exception) {
            muBiaoWenJian.delete()
            throw cuoWu
        } finally { weiTu.recycle() }
        return mingCheng
    }

    fun photoFile(mingCheng: String): File? = if (validPhotoName(mingCheng)) File(zhaoPianMuLu, mingCheng) else null

    private fun validPhotoName(mingCheng: String): Boolean = mingCheng.matches(Regex("[a-fA-F0-9-]{36}\\.jpg"))
}
