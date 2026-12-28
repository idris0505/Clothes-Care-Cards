package com.example.assignment3

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class CareViewModel(yingYong: Application) : AndroidViewModel(yingYong) {
    val cunChu = CardStore(yingYong)
    var yiFuLieBiao by mutableStateOf<List<ClothingCard>>(emptyList())
        private set
    var zhengZaiChuLi by mutableStateOf(false)
        private set
    var yiJiuXu by mutableStateOf(false)
        private set
    var duQuShiBai by mutableStateOf(false)
        private set
    var xiaoXi by mutableStateOf<String?>(null)
        private set
    var yiBaoCunBianHao by mutableStateOf<String?>(null)
        private set
    var yiShanChuBianHao by mutableStateOf<String?>(null)
        private set
    var yiDaoRuZhaoPian by mutableStateOf<String?>(null)
        private set

    init { reload() }
    fun clearMessage() { xiaoXi = null }
    fun consumeSave() { yiBaoCunBianHao = null }
    fun consumeDelete() { yiShanChuBianHao = null }
    fun consumePhoto() { yiDaoRuZhaoPian = null }

    fun reload() {
        if (zhengZaiChuLi) return
        zhengZaiChuLi = true
        viewModelScope.launch {
            try {
                yiFuLieBiao = withContext(Dispatchers.IO) { cunChu.load() }
                yiJiuXu = true
                duQuShiBai = false
            } catch (cuoWu: CancellationException) { throw cuoWu
            } catch (cuoWu: Exception) {
                duQuShiBai = true
                xiaoXi = "Could not load cards. Please retry."
            } finally { zhengZaiChuLi = false }
        }
    }

    fun save(yiFu: ClothingCard) {
        if (zhengZaiChuLi || !yiJiuXu) return
        val zhengLiHou = yiFu.copy(
            bianHao = yiFu.bianHao.ifBlank { UUID.randomUUID().toString() },
            mingCheng = yiFu.mingCheng.trim(), beiZhu = yiFu.beiZhu.trim(),
            zuiGaoWenDu = if (yiFu.xiDi == "Do not wash") 0 else yiFu.zuiGaoWenDu
        )
        if (zhengLiHou.mingCheng.isBlank() || zhengLiHou.mingCheng.length > 60 || zhengLiHou.beiZhu.length > 500) {
            xiaoXi = "Use a name of 1–60 characters and notes of up to 500 characters."
            return
        }
        val xinLieBiao = if (yiFuLieBiao.any { it.bianHao == zhengLiHou.bianHao }) yiFuLieBiao.map { if (it.bianHao == zhengLiHou.bianHao) zhengLiHou else it }
            else yiFuLieBiao + zhengLiHou
        persist(xinLieBiao, "Card saved.") { yiBaoCunBianHao = zhengLiHou.bianHao }
    }

    fun delete(bianHao: String) {
        if (zhengZaiChuLi || !yiJiuXu) return
        persist(yiFuLieBiao.filterNot { it.bianHao == bianHao }, "Card deleted.") { yiShanChuBianHao = bianHao }
    }

    private fun persist(xinLieBiao: List<ClothingCard>, chengGongTiShi: String, wanCheng: () -> Unit) {
        zhengZaiChuLi = true
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { cunChu.save(xinLieBiao) }
                // Update the list after saving the file. Keep the old list if saving fails.
                yiFuLieBiao = xinLieBiao
                wanCheng()
                xiaoXi = chengGongTiShi
            } catch (cuoWu: CancellationException) { throw cuoWu
            } catch (cuoWu: Exception) {
                xiaoXi = "Save failed. Please retry."
            } finally { zhengZaiChuLi = false }
        }
    }

    fun importPhoto(tuPianDiZhi: Uri) {
        if (zhengZaiChuLi || !yiJiuXu) return
        zhengZaiChuLi = true
        viewModelScope.launch {
            try {
                val mingCheng = withContext(Dispatchers.IO) { cunChu.importPhoto(tuPianDiZhi) }
                yiDaoRuZhaoPian = mingCheng
            } catch (cuoWu: CancellationException) { throw cuoWu
            } catch (cuoWu: Exception) {
                xiaoXi = "Could not open this photo."
            } finally { zhengZaiChuLi = false }
        }
    }
}
