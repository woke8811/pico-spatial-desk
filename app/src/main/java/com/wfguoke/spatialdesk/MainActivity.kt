package com.wfguoke.spatialdesk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF161E36)
private val Panel2 = Color(0xFF1D2747)
private val Accent = Color(0xFF6EE7C8)
private val Accent2 = Color(0xFF8AB4FF)
private val Amber = Color(0xFFFFC46B)
private val TextMain = Color(0xFFF2F5FF)
private val TextDim = Color(0xFF9AA7C7)

data class TaskItem(val title: String, val tag: String, var done: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { SpatialDeskApp() } }
    }
}

@Composable
fun SpatialDeskApp() {
    var focusWindow by remember { mutableStateOf(1) } // 0任务 1专注 2笔记
    val tasks = remember { mutableStateListOf(
        TaskItem("整理今天的三个最重要目标", "目标", true),
        TaskItem("写空间应用演示脚本", "创作"),
        TaskItem("回复重要消息并归档", "沟通"),
        TaskItem("复盘：今天什么最值得继续", "复盘"),
    ) }
    var newTask by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("灵感：把大屏拆成三块——左边管任务，中间管专注，右边随手记。\n在空间里，窗口不是堆叠的，而是围绕人的。") }
    var savedNote by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var sessions by remember { mutableStateOf(0) }
    var clock by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            clock = SimpleDateFormat("HH:mm:ss", Locale.CHINA).format(Date())
            delay(1000)
        }
    }
    LaunchedEffect(running) {
        while (running && secondsLeft > 0) { delay(1000); secondsLeft-- }
        if (running && secondsLeft == 0) { running = false; sessions++; secondsLeft = 25 * 60 }
    }

    val doneCount = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Bg, Color(0xFF101A33), Color(0xFF0A1F24))))) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            // 顶栏
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("空间桌面 SpatialDesk", color = TextMain, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("多窗口空间效率应用 · 任务 / 专注 / 笔记同框", color = TextDim, fontSize = 13.sp)
                }
                Chip("🕐 $clock")
                Spacer(Modifier.width(10.dp))
                Chip("今日完成 $doneCount/${tasks.size}")
                Spacer(Modifier.width(10.dp))
                Chip("专注 $sessions 轮")
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)), color = Accent, trackColor = Panel2)
            Spacer(Modifier.height(14.dp))

            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                // 窗口1 任务
                WindowPanel("📋 任务窗口", "点任务打勾，底部添加新任务", focusWindow == 0, Modifier.weight(1f), { focusWindow = 0 }) {
                    Column {
                        LazyColumn(Modifier.weight(1f)) {
                            itemsIndexed(tasks) { i, t ->
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                    .background(if (t.done) Panel else Panel2)
                                    .clickable { tasks[i] = t.copy(done = !t.done) }
                                    .padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (t.done) "✅" else "⬜", fontSize = 18.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(t.title, color = if (t.done) TextDim else TextMain, fontSize = 15.sp)
                                        Text(t.tag, color = Accent2, fontSize = 11.sp)
                                    }
                                    Text("✕", color = TextDim, modifier = Modifier.clickable { tasks.removeAt(i) }.padding(6.dp))
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(newTask, { newTask = it }, placeholder = { Text("新任务…", color = TextDim) },
                                modifier = Modifier.weight(1f), singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextMain, unfocusedTextColor = TextMain, focusedBorderColor = Accent, unfocusedBorderColor = Panel2))
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = { if (newTask.isNotBlank()) { tasks.add(TaskItem(newTask.trim(), "待办")); newTask = "" } },
                                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)) { Text("添加") }
                        }
                    }
                }
                // 窗口2 专注
                WindowPanel("🎯 专注窗口", "25分钟一轮，结束自动计轮", focusWindow == 1, Modifier.weight(1f), { focusWindow = 1 }) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60),
                            color = if (running) Accent else TextMain, fontSize = 64.sp, fontWeight = FontWeight.Bold)
                        Text(if (running) "专注中，别切窗口" else "准备好就开始", color = TextDim, fontSize = 14.sp)
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Bg)) {
                                Text(if (running) "暂停" else "开始专注")
                            }
                            OutlinedButton(onClick = { running = false; secondsLeft = 25 * 60 }) { Text("重置", color = TextMain) }
                            OutlinedButton(onClick = { secondsLeft = 5 * 60 }) { Text("5分钟", color = Amber) }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("已完成 $sessions 轮 · 每轮结束回到任务窗口勾掉一项", color = TextDim, fontSize = 12.sp)
                    }
                }
                // 窗口3 笔记
                WindowPanel("📝 笔记窗口", "随手记，保存后显示字数", focusWindow == 2, Modifier.weight(1f), { focusWindow = 2 }) {
                    Column {
                        OutlinedTextField(note, { note = it }, modifier = Modifier.weight(1f).fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextMain, unfocusedTextColor = TextMain, focusedBorderColor = Accent2, unfocusedBorderColor = Panel2))
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${note.length} 字", color = TextDim, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Button(onClick = { savedNote = note }, colors = ButtonDefaults.buttonColors(containerColor = Accent2, contentColor = Bg)) { Text("保存笔记") }
                        }
                        if (savedNote.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("✓ 已保存 ${savedNote.length} 字", color = Accent, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Chip(text: String) {
    Box(Modifier.clip(RoundedCornerShape(20.dp)).background(Panel2).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text(text, color = TextMain, fontSize = 13.sp)
    }
}

@Composable
fun WindowPanel(title: String, subtitle: String, focused: Boolean, modifier: Modifier, onFocus: () -> Unit, content: @Composable () -> Unit) {
    // 点击面板任意处聚焦由外层状态记录；这里用边框色区分焦点窗
    Column(modifier.fillMaxHeight().clip(RoundedCornerShape(20.dp))
        .background(if (focused) Panel2 else Panel).clickable { onFocus() }.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(if (focused) "● 焦点窗" else "○", color = if (focused) Accent else TextDim, fontSize = 12.sp)
        }
        Text(subtitle, color = TextDim, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        content()
    }
}
