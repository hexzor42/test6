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

    LaunchedEffect(searchQ) {
        if (searchQ.length >= 2) try { searchRes = api.searchUsers(searchQ) } catch(_:Exception){} else searchRes = emptyList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isChannel) "Новый канал" else "Новая группа", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = { IconButton(onClick = onBack){ Icon(Icons.Default.ArrowBack, null)} }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (title.trim().length < 2) return@ExtendedFloatingActionButton
                    scope.launch {
                        loading = true
                        try {
                            val res = if (isChannel) api.createChannel(mapOf("title" to title.trim(), "memberIds" to selected.map{it.id}))
                                      else api.createGroup(mapOf("title" to title.trim(), "memberIds" to selected.map{it.id}))
                            onCreated(res["id"]!!)
                        } catch(_:Exception){} finally { loading = false }
                    }
                },
                icon = { Icon(Icons.Default.Check, null) },
                text = { Text(if (loading) "..." else "Создать") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Text("Участники: ${selected.size}", fontSize = 12.sp, color = Color(0xFF7561A8))
            if (selected.isNotEmpty()) {
                Row(Modifier.padding(top=6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selected.take(6).forEach { u ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CaduceiAvatar(url = u.avatarUrl?.let{ ApiFactory.fileUrl(it)}, fallback = u.displayName.take(1), size = 40.dp)
                            Text(u.displayName.take(6), fontSize = 9.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            OutlinedTextField(value = searchQ, onValueChange = { searchQ = it }, placeholder = { Text("Поиск пользователей...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(searchRes) { u ->
                    val isSel = selected.any{ it.id==u.id}
                    ListItem(
                        headlineContent = { Text(u.displayName) },
                        supportingContent = { Text("@${u.username}") },
                        leadingContent = { CaduceiAvatar(url=u.avatarUrl?.let{ApiFactory.fileUrl(it)}, fallback=u.displayName.take(1), size=40.dp) },
                        trailingContent = {
                            FilledTonalButton(onClick = {
                                selected = if (isSel) selected.filter{it.id!=u.id}.toSet() else selected + u
                            }) { Text(if (isSel) "Убрать" else "Добавить") }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}
