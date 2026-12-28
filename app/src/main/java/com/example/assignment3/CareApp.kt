package com.example.assignment3

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Only keep the photo filename here, not the image itself.
private val yiFuBaoCunQi = listSaver<ClothingCard, Any>(
    save = { listOf(it.bianHao, it.mingCheng, it.fenLei, it.yanSe, it.xiDi, it.zuiGaoWenDu,
        it.hongGan, it.yunTang, it.piaoBai, it.danDuXi, it.beiZhu, it.zhaoPian) },
    restore = { ClothingCard(it[0] as String, it[1] as String, it[2] as String,
        it[3] as String, it[4] as String, it[5] as Int, it[6] as String,
        it[7] as String, it[8] as String, it[9] as Boolean, it[10] as String, it[11] as String) }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareApp(shuJu: CareViewModel, fenXiang: (List<ClothingCard>) -> Boolean) {
    var yeMian by rememberSaveable { mutableStateOf("wardrobe") }
    var xiangQingBianHao by rememberSaveable { mutableStateOf("") }
    var zhengZaiBianJi by rememberSaveable { mutableStateOf(false) }
    var caoGao by rememberSaveable(stateSaver = yiFuBaoCunQi) { mutableStateOf(ClothingCard()) }
    var yuanShi by rememberSaveable(stateSaver = yiFuBaoCunQi) { mutableStateOf(ClothingCard()) }
    var fangQi by rememberSaveable { mutableStateOf(false) }
    var yiXuan by rememberSaveable(stateSaver = listSaver<List<String>, String>(save = { it }, restore = { it })) {
        mutableStateOf(emptyList())
    }
    var fenXiangShiBai by remember { mutableStateOf(false) }
    val tiShiTiao = remember { SnackbarHostState() }
    val yeMianZhuangTai = rememberSaveableStateHolder()
    val jiaoDian = LocalFocusManager.current
    val xiangQing = shuJu.yiFuLieBiao.find { it.bianHao == xiangQingBianHao }

    fun leaveEditor() {
        if (caoGao != yuanShi) fangQi = true else zhengZaiBianJi = false
    }
    fun edit(yiFu: ClothingCard) {
        yuanShi = yiFu
        caoGao = yiFu
        zhengZaiBianJi = true
    }
    fun share(yiFuLieBiao: List<ClothingCard>) { fenXiangShiBai = !fenXiang(yiFuLieBiao) }

    BackHandler(enabled = zhengZaiBianJi || xiangQingBianHao.isNotEmpty() || yeMian != "wardrobe" || shuJu.zhengZaiChuLi) {
        if (!shuJu.zhengZaiChuLi) {
            when {
                zhengZaiBianJi -> leaveEditor()
                xiangQingBianHao.isNotEmpty() -> xiangQingBianHao = ""
                else -> yeMian = "wardrobe"
            }
        }
    }
    LaunchedEffect(shuJu.xiaoXi) {
        shuJu.xiaoXi?.let {
            tiShiTiao.showSnackbar(it)
            shuJu.clearMessage()
        }
    }
    
    LaunchedEffect(shuJu.yiBaoCunBianHao) {
        if (shuJu.yiBaoCunBianHao != null) { zhengZaiBianJi = false; shuJu.consumeSave() }
    }
    LaunchedEffect(shuJu.yiShanChuBianHao) {
        if (shuJu.yiShanChuBianHao != null) { xiangQingBianHao = ""; shuJu.consumeDelete() }
    }
    LaunchedEffect(shuJu.yiDaoRuZhaoPian) {
        shuJu.yiDaoRuZhaoPian?.let { caoGao = caoGao.copy(zhaoPian = it); shuJu.consumePhoto() }
    }
    LaunchedEffect(shuJu.yiFuLieBiao, shuJu.yiJiuXu) {
        if (shuJu.yiJiuXu) yiXuan = yiXuan.filter { bianHao -> shuJu.yiFuLieBiao.any { it.bianHao == bianHao } }
    }
    val biaoTi = when {
        zhengZaiBianJi -> if (yuanShi.bianHao.isEmpty()) "Add care card" else "Edit care card"
        xiangQing != null -> "Care card"
        yeMian == "wash" -> "Wash check"
        else -> "Clothes Care"
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(biaoTi, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (zhengZaiBianJi || xiangQing != null) TextButton(enabled = !shuJu.zhengZaiChuLi, onClick = {
                        if (zhengZaiBianJi) leaveEditor() else xiangQingBianHao = ""
                    }) { Text(if (zhengZaiBianJi) "Cancel" else "Back") }
                },
                actions = {
                    if (zhengZaiBianJi) TextButton(
                        enabled = shuJu.yiJiuXu && !shuJu.zhengZaiChuLi && caoGao.mingCheng.isNotBlank(),
                        onClick = { jiaoDian.clearFocus(); shuJu.save(caoGao) }
                    ) { Text("Save", fontWeight = FontWeight.Bold) }
                    else if (xiangQing != null) TextButton(enabled = !shuJu.zhengZaiChuLi, onClick = { edit(xiangQing) }) { Text("Edit") }
                })
        },
        bottomBar = {
            if (!zhengZaiBianJi && xiangQing == null) NavigationBar {
                listOf("wardrobe" to "Wardrobe", "wash" to "Wash check").forEach { (jian, biaoQian) ->
                    NavigationBarItem(selected = yeMian == jian, enabled = !shuJu.zhengZaiChuLi,
                        onClick = { yeMian = jian; xiangQingBianHao = "" },
                        icon = { Text(when (jian) { "wardrobe" -> "▤"; "wash" -> "✓"; else -> "✓" }) },
                        label = { Text(biaoQian) })
                }
            }
        },
        floatingActionButton = {
            if (!zhengZaiBianJi && xiangQing == null && yeMian == "wardrobe" && shuJu.yiJiuXu) {
                ExtendedFloatingActionButton(onClick = { if (!shuJu.zhengZaiChuLi) edit(ClothingCard()) }) { Text("+  Add clothing") }
            }
        },
        snackbarHost = { SnackbarHost(tiShiTiao) }
    ) { neiBianJu ->
        Box(Modifier.fillMaxSize().padding(neiBianJu).imePadding(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                when {
                    !shuJu.yiJiuXu && shuJu.duQuShiBai -> Column(
                        Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Saved cards could not be opened", style = MaterialTheme.typography.titleLarge)
                        Text("Please try again.", Modifier.padding(vertical = 16.dp))
                        Button(enabled = !shuJu.zhengZaiChuLi, onClick = shuJu::reload) { Text("Retry") }
                    }
                    !shuJu.yiJiuXu -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    zhengZaiBianJi -> CardEditor(caoGao, shuJu, { caoGao = it })
                    xiangQing != null -> CardDetails(xiangQing, shuJu, fenXiang = { share(listOf(xiangQing)) })
                    yeMian == "wash" -> WashScreen(shuJu.yiFuLieBiao, shuJu.cunChu, yiXuan,
                        qieHuan = { bianHao -> yiXuan = if (bianHao in yiXuan) yiXuan - bianHao else yiXuan + bianHao },
                        qingKong = { yiXuan = emptyList() }, fenXiang = { share(shuJu.yiFuLieBiao.filter { it.bianHao in yiXuan }) })
                    else -> yeMianZhuangTai.SaveableStateProvider("wardrobe") {
                        WardrobeScreen(shuJu.yiFuLieBiao, shuJu.cunChu, daKai = { xiangQingBianHao = it })
                    }
                }
                if (shuJu.zhengZaiChuLi && shuJu.yiJiuXu) LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
            }
        }
    }
    if (fangQi) AlertDialog(onDismissRequest = { fangQi = false }, title = { Text("Discard changes?") },
        text = { Text("Your unsaved changes will be lost.") },
        confirmButton = { TextButton(onClick = { fangQi = false; zhengZaiBianJi = false }) { Text("Discard") } },
        dismissButton = { TextButton(onClick = { fangQi = false }) { Text("Keep editing") } })
    if (fenXiangShiBai) AlertDialog(onDismissRequest = { fenXiangShiBai = false }, title = { Text("Sharing unavailable") },
        text = { Text("There is no app available to receive this text.") },
        confirmButton = { TextButton(onClick = { fenXiangShiBai = false }) { Text("OK") } })
}

@Composable
private fun WardrobeScreen(yiFuLieBiao: List<ClothingCard>, cunChu: CardStore, daKai: (String) -> Unit) {
    var souSuo by rememberSaveable { mutableStateOf("") }
    var fenLei by rememberSaveable { mutableStateOf("All") }
    var xiHuShaiXuan by rememberSaveable { mutableStateOf("Any care") }
    val xianShiLieBiao = yiFuLieBiao.filter {
        (fenLei == "All" || it.fenLei == fenLei) &&
            (souSuo.isBlank() || "${it.mingCheng} ${it.beiZhu} ${it.fenLei}".contains(souSuo.trim(), ignoreCase = true)) &&
            when (xiHuShaiXuan) {
                "Machine washable" -> it.xiDi == "Machine wash" || it.xiDi == "Gentle machine wash"
                "Hand wash" -> it.xiDi == "Hand wash"
                "Do not wash" -> it.xiDi == "Do not wash"
                "Wash separately" -> it.danDuXi
                else -> true
            }
    }.sortedBy { it.mingCheng.lowercase() }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("${yiFuLieBiao.size} clothes",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            OutlinedTextField(value = souSuo, onValueChange = { souSuo = it.take(100) },
                modifier = Modifier.fillMaxWidth(), label = { Text("Search clothes or notes") }, singleLine = true,
                trailingIcon = { if (souSuo.isNotEmpty()) TextButton(onClick = { souSuo = "" }) { Text("Clear") } })
        }
        item { ChoiceChips(listOf("All") + fenLeiLieBiao, fenLei, { fenLei = it }) }
        item { ChoiceField("Care filter", xiHuShaiXuan,
            listOf("Any care", "Machine washable", "Hand wash", "Do not wash", "Wash separately"), { xiHuShaiXuan = it }) }
        if (xianShiLieBiao.isEmpty()) item {
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (yiFuLieBiao.isEmpty()) "No clothes yet" else "No matching clothes", style = MaterialTheme.typography.titleMedium)
                    Text(if (yiFuLieBiao.isEmpty()) "Tap Add clothing to start."
                        else "Try another search.")
                    if (yiFuLieBiao.isNotEmpty()) TextButton(onClick = { souSuo = ""; fenLei = "All"; xiHuShaiXuan = "Any care" }) { Text("Reset filters") }
                }
            }
        }
        items(xianShiLieBiao, key = { it.bianHao }) { yiFu ->
            Card(onClick = { daKai(yiFu.bianHao) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    GarmentPhoto(yiFu, cunChu, Modifier.size(66.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(yiFu.mingCheng, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${yiFu.fenLei} · ${yiFu.yanSe}", style = MaterialTheme.typography.bodySmall)
                        Text(yiFu.xiDi + if (yiFu.zuiGaoWenDu > 0 && yiFu.xiDi != "Do not wash") " · ≤ ${yiFu.zuiGaoWenDu} °C" else "",
                            style = MaterialTheme.typography.bodyMedium)
                        if (yiFu.danDuXi) Text("Wash separately", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                    }
                    Text("›", style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
    }
}

@Composable
private fun CardEditor(yiFu: ClothingCard, shuJu: CareViewModel, gaiBian: (ClothingCard) -> Unit) {
    val zhaoPianXuanZeQi = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { tuPianDiZhi ->
        if (tuPianDiZhi != null) shuJu.importPhoto(tuPianDiZhi)
    }
    val keYong = !shuJu.zhengZaiChuLi
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            GarmentPhoto(yiFu, shuJu.cunChu, Modifier.size(88.dp))
            Column {
                OutlinedButton(enabled = keYong, onClick = {
                    zhaoPianXuanZeQi.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(if (yiFu.zhaoPian.isEmpty()) "Choose photo" else "Change photo") }
                if (yiFu.zhaoPian.isNotEmpty()) TextButton(enabled = keYong, onClick = { gaiBian(yiFu.copy(zhaoPian = "")) }) { Text("Remove photo") }
            }
        }
        OutlinedTextField(value = yiFu.mingCheng, onValueChange = { if (it.length <= 60) gaiBian(yiFu.copy(mingCheng = it)) },
            label = { Text("Clothing name *") }, placeholder = { Text("e.g. Blue cotton shirt") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = keYong,
            supportingText = { Text("${yiFu.mingCheng.length}/60") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { defaultKeyboardAction(ImeAction.Done) }))
        ChoiceField("Category", yiFu.fenLei, fenLeiLieBiao, { gaiBian(yiFu.copy(fenLei = it)) }, keYong)
        ChoiceField("Colour group", yiFu.yanSe, yanSeLieBiao, { gaiBian(yiFu.copy(yanSe = it)) }, keYong)
        HorizontalDivider()
        Text("Washing", style = MaterialTheme.typography.titleMedium)
        ChoiceField("Water-washing method", yiFu.xiDi, xiDiFangShiLieBiao, { gaiBian(yiFu.copy(xiDi = it)) }, keYong)
        if (yiFu.xiDi != "Do not wash") {
            ChoiceField("Maximum label temperature", temperatureText(yiFu.zuiGaoWenDu), wenDuLieBiao.map(::temperatureText),
                { gaiBian(yiFu.copy(zuiGaoWenDu = wenDuLieBiao[wenDuLieBiao.map(::temperatureText).indexOf(it)])) }, keYong)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Wash separately")
            }
            Switch(checked = yiFu.danDuXi, onCheckedChange = { gaiBian(yiFu.copy(danDuXi = it)) }, enabled = keYong,
                modifier = Modifier.semantics { contentDescription = "Wash separately" })
        }
        HorizontalDivider()
        Text("Drying & finishing", style = MaterialTheme.typography.titleMedium)
        ChoiceField("Tumble drying", yiFu.hongGan, hongGanLieBiao, { gaiBian(yiFu.copy(hongGan = it)) }, keYong)
        ChoiceField("Ironing", yiFu.yunTang, yunTangLieBiao, { gaiBian(yiFu.copy(yunTang = it)) }, keYong)
        ChoiceField("Bleaching", yiFu.piaoBai, piaoBaiLieBiao, { gaiBian(yiFu.copy(piaoBai = it)) }, keYong)
        OutlinedTextField(value = yiFu.beiZhu, onValueChange = { if (it.length <= 500) gaiBian(yiFu.copy(beiZhu = it)) },
            label = { Text("Notes") }, placeholder = { Text("e.g. Dry flat in shade; turn inside out") },
            modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 6, enabled = keYong,
            supportingText = { Text("${yiFu.beiZhu.length}/500") })
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CardDetails(yiFu: ClothingCard, shuJu: CareViewModel, fenXiang: () -> Unit) {
    var queRenShanChu by rememberSaveable(yiFu.bianHao) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            GarmentPhoto(yiFu, shuJu.cunChu, Modifier.size(100.dp))
            Column(Modifier.weight(1f)) {
                Text(yiFu.mingCheng, style = MaterialTheme.typography.headlineSmall)
                Text("${yiFu.fenLei} · ${yiFu.yanSe}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (yiFu.danDuXi) Notice("Wash separately", "Keep this item in its own load.", jingGao = true)
        InfoRow("Water washing", yiFu.xiDi)
        if (yiFu.xiDi != "Do not wash") InfoRow("Maximum water temperature", temperatureText(yiFu.zuiGaoWenDu))
        InfoRow("Tumble drying", yiFu.hongGan)
        InfoRow("Ironing", yiFu.yunTang)
        InfoRow("Bleaching", yiFu.piaoBai)
        if (yiFu.beiZhu.isNotBlank()) InfoRow("Notes", yiFu.beiZhu)
        OutlinedButton(onClick = fenXiang, enabled = !shuJu.zhengZaiChuLi, modifier = Modifier.fillMaxWidth()) { Text("Share care instructions") }
        TextButton(onClick = { queRenShanChu = true }, enabled = !shuJu.zhengZaiChuLi, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete card") }
    }
    if (queRenShanChu) AlertDialog(onDismissRequest = { if (!shuJu.zhengZaiChuLi) queRenShanChu = false },
        title = { Text("Delete this care card?") }, text = { Text("${yiFu.mingCheng} will be removed. This cannot be undone.") },
        confirmButton = { TextButton(enabled = !shuJu.zhengZaiChuLi, onClick = {
            shuJu.delete(yiFu.bianHao)
        }) { Text("Delete") } },
        dismissButton = { TextButton(enabled = !shuJu.zhengZaiChuLi, onClick = { queRenShanChu = false }) { Text("Cancel") } })
}

@Composable
private fun WashScreen(yiFuLieBiao: List<ClothingCard>, cunChu: CardStore, yiXuan: List<String>,
    qieHuan: (String) -> Unit, qingKong: () -> Unit, fenXiang: () -> Unit) {
    val xuanZhongYiFu = yiFuLieBiao.filter { it.bianHao in yiXuan }
    val jieGuo = remember(xuanZhongYiFu) { checkWash(xuanZhongYiFu) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Select at least 2 clothes.", Modifier.padding(top = 4.dp))
        }
        if (xuanZhongYiFu.size >= 2) {
            item {
                when {
                    jieGuo.chongTu.isNotEmpty() -> Notice("Keep these apart", jieGuo.chongTu.joinToString("\n\n"), jingGao = true)
                    jieGuo.queShao.isNotEmpty() -> Notice("More label information needed", jieGuo.queShao.joinToString("\n\n"), jingGao = true)
                    else -> Notice("No recorded wash conflicts",
                        "${xuanZhongYiFu.first().xiDi} · up to ${jieGuo.shuiWen} °C")
                }
            }
            if (jieGuo.chongTu.isNotEmpty() && jieGuo.queShao.isNotEmpty()) item {
                Notice("Also missing", jieGuo.queShao.joinToString("\n\n"), jingGao = true)
            }
            item { Notice("Drying check", jieGuo.hongGanJianYi) }
            item {
                Text("Check the labels and notes before washing.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${xuanZhongYiFu.size} selected", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = qingKong, enabled = xuanZhongYiFu.isNotEmpty()) { Text("Clear selection") }
            }
        }
        if (yiFuLieBiao.isEmpty()) item { Text("Add some clothes first.") }
        items(yiFuLieBiao.sortedBy { it.mingCheng.lowercase() }, key = { it.bianHao }) { yiFu ->
            OutlinedCard(onClick = { qieHuan(yiFu.bianHao) }, modifier = Modifier.fillMaxWidth()) {

                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Checkbox(checked = yiFu.bianHao in yiXuan, onCheckedChange = null)
                    GarmentPhoto(yiFu, cunChu, Modifier.size(44.dp))
                    Column(Modifier.weight(1f)) {
                        Text(yiFu.mingCheng, style = MaterialTheme.typography.titleSmall)
                        Text("${yiFu.yanSe} · ${yiFu.xiDi}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

        }
        if (xuanZhongYiFu.isNotEmpty()) item {
            OutlinedButton(onClick = fenXiang, modifier = Modifier.fillMaxWidth()) { Text("Share selected care cards") }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ChoiceChips(xuanXiangLieBiao: List<String>, yiXuan: String, xuanZe: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        xuanXiangLieBiao.forEach { xuanXiang -> FilterChip(selected = xuanXiang == yiXuan, onClick = { xuanZe(xuanXiang) }, label = { Text(xuanXiang) }) }
    }
}

@Composable
private fun ChoiceField(biaoQian: String, zhi: String, xuanXiangLieBiao: List<String>, xuanZe: (String) -> Unit, keYong: Boolean = true) {
    var zhanKai by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(biaoQian, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(onClick = { zhanKai = true }, enabled = keYong,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = biaoQian },
                shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                Text(zhi, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                Text("▾")
            }
            DropdownMenu(expanded = zhanKai && keYong, onDismissRequest = { zhanKai = false }) {
                xuanXiangLieBiao.forEach { xuanXiang -> DropdownMenuItem(text = { Text(xuanXiang) },
                    onClick = { zhanKai = false; xuanZe(xuanXiang) },
                    trailingIcon = { if (xuanXiang == zhi) Text("✓") }) }
            }
        }
    }
}

@Composable
private fun InfoRow(biaoQian: String, zhi: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(biaoQian, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(zhi, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Notice(biaoTi: String, neiRong: String, jingGao: Boolean = false) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        color = if (jingGao) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(biaoTi, style = MaterialTheme.typography.titleMedium)
            Text(neiRong, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun GarmentPhoto(yiFu: ClothingCard, cunChu: CardStore, xiuShiFu: Modifier) {
    val zhaoPian by produceState<ImageBitmap?>(initialValue = null, yiFu.zhaoPian) {
        value = null
        if (yiFu.zhaoPian.isNotBlank()) value = withContext(Dispatchers.IO) {
            try { cunChu.photoFile(yiFu.zhaoPian)?.let { BitmapFactory.decodeFile(it.path)?.asImageBitmap() } }
            catch (_: Exception) { null }
        }
    }
    Surface(xiuShiFu, shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            if (zhaoPian != null) Image(zhaoPian!!, contentDescription = "Photo of ${yiFu.mingCheng.ifBlank { "clothing" }}",
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Text(yiFu.mingCheng.firstOrNull()?.uppercase() ?: "+", style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}
