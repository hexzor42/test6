package com.messenger.app.ui.groups

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.messenger.app.data.remote.ApiFactory
import com.messenger.app.data.remote.ApiService
import com.messenger.app.data.remote.CreateChatRequest
import com.messenger.app.ui.components.CaduceiAvatar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupCreateScreen(api: ApiService, isChannel: Boolean = false, onBack: () -> Unit, onCreated: (Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var searchQ by remember { mutableStateOf("") }
    var searchRes by remember { mutableStateOf<List<com.messenger.app.data.remote.dto.UserDto>>(emptyList()) }
    var selected by remember { mutableStateOf(setOf<com.messenger.app.data.remote.dto.UserDto>()) }
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(searchQ) {
        if (searchQ.length >= 2) try { searchRes = api.searchUsers(searchQ) } catch(_:Exception){} else searchRes = emptyList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isChannel) "Новый канал" else "Новая группа", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                navigationIcon = { IconButton(onClick = onBack){ Icon(Icons.Default.ArrowBack, null)} },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (title.trim().length < 2) { errorMsg = "Название минимум 2 символа"; return@ExtendedFloatingActionButton }
                    scope.launch {
                        loading = true; errorMsg = null
                        try {
                            val res = if (isChannel) api.createChannel(CreateChatRequest(title.trim(), selected.map{it.id}))
                                      else api.createGroup(CreateChatRequest(title.trim(), selected.map{it.id}))
                            val newId = res["id"] ?: res["chatId"] ?: res.values.firstOrNull()
                            if (newId != null) onCreated(newId) else { errorMsg = "Сервер не вернул id: $res" }
                        } catch(e: Exception){ errorMsg = e.message ?: "Ошибка создания: проверь интернет" } finally { loading = false }
                    }
                },
                icon = { Icon(Icons.Default.Check, null) },
                text = { Text(if (loading) "Создание..." else "Создать", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(value = title, onValueChange = { title = it; errorMsg = null }, label = { Text("Название", fontWeight = FontWeight.Medium) }, singleLine = true, modifier = Modifier.fillMaxWidth(), textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
            Spacer(Modifier.height(12.dp))
            if (errorMsg != null) {
                Surface(color = Color(0xFFFFE9E9), shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(errorMsg!!, color = Color(0xFFB96467), fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(10.dp))
                }
                Spacer(Modifier.height(8.dp))
            }
            Text("Участники: ${selected.size}", fontSize = 13.sp, color = Color(0xFF7561A8), fontWeight = FontWeight.SemiBold)
            if (selected.isNotEmpty()) {
                Row(Modifier.padding(top=6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selected.take(8).forEach { u ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CaduceiAvatar(url = u.avatarUrl?.let{ ApiFactory.fileUrl(it)}, fallback = u.displayName.take(1), size = 40.dp)
                            Text(u.displayName.take(7), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            OutlinedTextField(value = searchQ, onValueChange = { searchQ = it }, placeholder = { Text("Поиск пользователей...", fontSize = 13.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth(), textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium), shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(searchRes) { u ->
                    val isSel = selected.any{ it.id==u.id}
                    ListItem(
                        headlineContent = { Text(u.displayName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text("@${u.username}", fontSize = 12.sp) },
                        leadingContent = { CaduceiAvatar(url=u.avatarUrl?.let{ApiFactory.fileUrl(it)}, fallback=u.displayName.take(1), size=42.dp) },
                        trailingContent = {
                            FilledTonalButton(onClick = {
                                selected = if (isSel) selected.filter{it.id!=u.id}.toSet() else selected + u
                            }) { Text(if (isSel) "Убрать" else "Добавить", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}
