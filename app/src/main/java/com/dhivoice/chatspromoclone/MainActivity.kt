package com.dhivoice.chatspromoclone

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF075E54),
                    secondary = Color(0xFF128C7E),
                    background = Color(0xFFF7F8FA)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChatspromoSuiteApp(this)
                }
            }
        }
    }

}

enum class AppRoute {
    HOME,
    SEND_MESSAGES,
    CAMPAIGNS,
    GROUP_EXTRACTOR,
    ADD_MEMBERS,
    TEMPLATES,
    CONTACTS
}

data class CampaignItem(
    val id: String,
    val title: String,
    val type: String,
    val message: String,
    val recipientCount: Int,
    val status: String
)

private fun loadCampaignHistory(context: Context): List<CampaignItem> {
    val raw = context.getSharedPreferences("ChatspromoPrefs", Context.MODE_PRIVATE)
        .getString("campaign_history_v1", "[]") ?: "[]"
    return runCatching {
        val array = JSONArray(raw)
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            CampaignItem(
                id = item.optString("id"), title = item.optString("title"),
                type = item.optString("type"), message = item.optString("message"),
                recipientCount = item.optInt("recipientCount"), status = item.optString("status")
            )
        }
    }.getOrDefault(emptyList())
}

private fun saveCampaignHistory(context: Context, campaigns: List<CampaignItem>) {
    val array = JSONArray()
    campaigns.forEach { campaign ->
        array.put(JSONObject().apply {
            put("id", campaign.id); put("title", campaign.title); put("type", campaign.type)
            put("message", campaign.message); put("recipientCount", campaign.recipientCount)
            put("status", campaign.status)
        })
    }
    context.getSharedPreferences("ChatspromoPrefs", Context.MODE_PRIVATE)
        .edit().putString("campaign_history_v1", array.toString()).apply()
}

@Composable
fun ChatspromoSuiteApp(context: Context) {
    var currentRoute by remember { mutableStateOf(AppRoute.HOME) }
    val campaigns = remember { mutableStateListOf<CampaignItem>().apply { addAll(loadCampaignHistory(context)) } }

    when (currentRoute) {
        AppRoute.HOME -> HomeDashboard(context, onNavigate = { currentRoute = it })
        AppRoute.SEND_MESSAGES -> SendMessagesScreen(
            context = context,
            onBack = { currentRoute = AppRoute.HOME },
            onCampaignCreated = { camp ->
                campaigns.add(0, camp)
                saveCampaignHistory(context, campaigns)
            }
        )
        AppRoute.CAMPAIGNS -> CampaignsScreen(
            campaigns = campaigns,
            onBack = { currentRoute = AppRoute.HOME },
            onCreateNew = { currentRoute = AppRoute.SEND_MESSAGES },
            onDelete = { campaign ->
                campaigns.removeAll { it.id == campaign.id }
                saveCampaignHistory(context, campaigns)
            }
        )
        AppRoute.GROUP_EXTRACTOR -> GroupExtractorScreen(context, onBack = { currentRoute = AppRoute.HOME })
        AppRoute.ADD_MEMBERS -> AddMembersScreen(context, onBack = { currentRoute = AppRoute.HOME })
        AppRoute.TEMPLATES -> TemplatesScreen(context, onBack = { currentRoute = AppRoute.HOME })
        AppRoute.CONTACTS -> ContactsScreen(context, onBack = { currentRoute = AppRoute.HOME })
    }
}

@Composable
fun HomeDashboard(context: Context, onNavigate: (AppRoute) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = null,
                    tint = Color(0xFF128C7E),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chatspromo",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF075E54)
                )
            }
            IconButton(onClick = {
                val intent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                if (intent != null) context.startActivity(intent)
            }) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF333333))
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A6A5E)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable {
                    val intent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                    if (intent != null) context.startActivity(intent)
                    else Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                }
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Connect WhatsApp", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("Link your number to start using Chatspromo", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Quick Actions & Tools", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF222222))
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Send Messages",
                subtitle = "Send messages to many numbers in bulk.",
                icon = Icons.Default.Send,
                iconBg = Color(0xFFE8F5E9),
                iconTint = Color(0xFF00897B),
                onClick = { onNavigate(AppRoute.SEND_MESSAGES) }
            )
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Campaigns",
                subtitle = "Live Progress and Campaign Status",
                icon = Icons.Default.ShowChart,
                iconBg = Color(0xFFE0F2F1),
                iconTint = Color(0xFF00695C),
                onClick = { onNavigate(AppRoute.CAMPAIGNS) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Group Extractor",
                subtitle = "Share group invite links with members.",
                icon = Icons.Default.CloudDownload,
                iconBg = Color(0xFFE3F2FD),
                iconTint = Color(0xFF1565C0),
                onClick = { onNavigate(AppRoute.GROUP_EXTRACTOR) }
            )
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Add Members",
                subtitle = "Import contacts and prepare group invitations.",
                icon = Icons.Default.GroupAdd,
                iconBg = Color(0xFFF3E5F5),
                iconTint = Color(0xFF6A1B9A),
                onClick = { onNavigate(AppRoute.ADD_MEMBERS) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Templates",
                subtitle = "Save messages & Spintax and reuse anytime.",
                icon = Icons.Default.Description,
                iconBg = Color(0xFFFFF3E0),
                iconTint = Color(0xFFEF6C00),
                onClick = { onNavigate(AppRoute.TEMPLATES) }
            )
            DashboardTile(
                modifier = Modifier.weight(1f),
                title = "Contacts",
                subtitle = "Import, search, multi-select & export contacts.",
                icon = Icons.Default.Contacts,
                iconBg = Color(0xFFE8F5E9),
                iconTint = Color(0xFF2E7D32),
                onClick = { onNavigate(AppRoute.CONTACTS) }
            )
        }
    }
}

@Composable
fun DashboardTile(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(132.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(iconBg, shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, fontSize = 11.sp, color = Color.Gray, maxLines = 2)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMessagesScreen(
    context: Context,
    onBack: () -> Unit,
    onCampaignCreated: (CampaignItem) -> Unit
) {
    var campaignName by remember { mutableStateOf("Bulk Campaign") }
    var messageBody by remember { mutableStateOf("{Hi|Hello|Hey} {name}! Greetings from Dhi Voice.") }
    val availableNumbers = remember { mutableStateListOf<Pair<String, String>>() }
    val selectedForCampaign = remember { mutableStateListOf<Pair<String, String>>() }
    var search by remember { mutableStateOf("") }
    var campaignStarted by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var nextIndex by remember { mutableIntStateOf(0) }
    var openedCount by remember { mutableIntStateOf(0) }

    val contactLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            availableNumbers.clear()
            availableNumbers.addAll(ContactHelper.readPhoneContacts(context))
        } else Toast.makeText(context, "Contacts permission was not granted", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            availableNumbers.clear()
            availableNumbers.addAll(ContactHelper.readPhoneContacts(context))
        }
    }

    val filtered = availableNumbers.filter {
        it.first.contains(search, ignoreCase = true) || it.second.contains(search)
    }

    fun openRecipient(contact: Pair<String, String>) {
        val digits = contact.second.filter { it.isDigit() }
        val personalized = ContactHelper.parseSpintaxAndPlaceholders(messageBody, contact.first)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=${Uri.encode(personalized)}"))
        try {
            context.startActivity(intent)
            openedCount += 1
            nextIndex += 1
        } catch (_: Exception) {
            Toast.makeText(context, "Could not open WhatsApp. Check installation and number format.", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Send Messages") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A6A5E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(value = campaignName, onValueChange = { campaignName = it }, label = { Text("Campaign Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = messageBody, onValueChange = { messageBody = it }, label = { Text("Message ({name}, {Hi|Hello})") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { contactLauncher.launch(Manifest.permission.READ_CONTACTS) }, modifier = Modifier.weight(1f)) {
                    Text("Load Contacts (${availableNumbers.size})")
                }
                OutlinedButton(onClick = {
                    if (selectedForCampaign.size == filtered.size) selectedForCampaign.removeAll(filtered.toSet())
                    else filtered.forEach { if (!selectedForCampaign.contains(it)) selectedForCampaign.add(it) }
                }, modifier = Modifier.weight(1f)) { Text("Select Visible (${filtered.size})") }
            }
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search contacts") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("Selected: ${selectedForCampaign.size} / ${availableNumbers.size}", fontWeight = FontWeight.SemiBold, color = Color(0xFF075E54))
            if (!campaignStarted) {
                Button(
                    onClick = {
                        if (selectedForCampaign.isEmpty()) {
                            Toast.makeText(context, "Select at least one contact", Toast.LENGTH_SHORT).show()
                        } else if (messageBody.isBlank()) {
                            Toast.makeText(context, "Enter a message", Toast.LENGTH_SHORT).show()
                        } else {
                            campaignStarted = true
                            paused = false
                            nextIndex = 0
                            openedCount = 0
                            onCampaignCreated(CampaignItem("CAMP_${System.currentTimeMillis()}", campaignName, "WhatsApp handoff", messageBody, selectedForCampaign.size, "Manual WhatsApp handoff — user confirmation required"))
                            openRecipient(selectedForCampaign.first())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A6A5E))
                ) { Text("Start Campaign (${selectedForCampaign.size})") }
            } else {
                Text("Opened in WhatsApp: $openedCount / ${selectedForCampaign.size}. Complete each message in WhatsApp, return here, then continue.", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { paused = !paused }, modifier = Modifier.weight(1f)) {
                        Text(if (paused) "Resume" else "Pause")
                    }
                    Button(
                        onClick = {
                            if (!paused && nextIndex < selectedForCampaign.size) openRecipient(selectedForCampaign[nextIndex])
                        },
                        enabled = !paused && nextIndex < selectedForCampaign.size,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A6A5E))
                    ) { Text(if (nextIndex >= selectedForCampaign.size) "Queue Complete" else "Open Next (${nextIndex + 1}/${selectedForCampaign.size})") }
                }
                OutlinedButton(onClick = { campaignStarted = false; paused = false; nextIndex = 0; openedCount = 0 }, modifier = Modifier.fillMaxWidth()) {
                    Text("Finish / Create Another Campaign")
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                items(filtered) { contact ->
                    val checked = selectedForCampaign.contains(contact)
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (checked) selectedForCampaign.remove(contact) else selectedForCampaign.add(contact)
                        }.padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { value ->
                            if (value && !selectedForCampaign.contains(contact)) selectedForCampaign.add(contact)
                            if (!value) selectedForCampaign.remove(contact)
                        }, enabled = !campaignStarted)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.first, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text(contact.second, color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                    Divider(color = Color(0xFFECECEC))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignsScreen(campaigns: List<CampaignItem>, onBack: () -> Unit, onCreateNew: () -> Unit, onDelete: (CampaignItem) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Campaigns") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A6A5E), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Button(onClick = onCreateNew, modifier = Modifier.fillMaxWidth()) { Text("Create New Campaign") }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(campaigns) { item ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(item.title, fontWeight = FontWeight.Bold)
                            Text("${item.recipientCount} recipients • ${item.status}", color = Color.Gray, fontSize = 12.sp)
                            Text(item.message, fontSize = 13.sp, maxLines = 3)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { onDelete(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Delete", color = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupExtractorScreen(context: Context, onBack: () -> Unit) {
    var inviteLink by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Group Invites") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1565C0), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Share a WhatsApp group invite", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Create or copy the invite link inside WhatsApp group settings, then paste it here. This app does not secretly scan group participants or collect phone numbers.", color = Color.Gray)
            OutlinedTextField(value = inviteLink, onValueChange = { inviteLink = it.trim() }, label = { Text("WhatsApp group invite link") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                if (inviteLink.startsWith("https://chat.whatsapp.com/")) {
                    val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, inviteLink) }
                    context.startActivity(Intent.createChooser(send, "Share group invite"))
                } else Toast.makeText(context, "Enter a valid WhatsApp group invite link", Toast.LENGTH_SHORT).show()
            }, modifier = Modifier.fillMaxWidth(), enabled = inviteLink.isNotBlank()) { Text("Share Invite Link") }
            OutlinedButton(onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("WhatsApp invite", inviteLink))
                Toast.makeText(context, "Invite link copied", Toast.LENGTH_SHORT).show()
            }, modifier = Modifier.fillMaxWidth(), enabled = inviteLink.isNotBlank()) { Text("Copy Link") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMembersScreen(context: Context, onBack: () -> Unit) {
    var groupInviteLink by remember { mutableStateOf("") }
    var groupCustomTag by remember { mutableStateOf("MyWhatsAppGroup") }
    var inviteMessage by remember { mutableStateOf("Hi {name}! You are invited to join our WhatsApp group:") }
    var searchQuery by remember { mutableStateOf("") }
    var inviteQueueStarted by remember { mutableStateOf(false) }
    var inviteQueueIndex by remember { mutableIntStateOf(0) }

    fun openInviteForMember(index: Int) {
        if (index !in selectedMembers.indices) return
        val member = selectedMembers[index]
        val parsed = ContactHelper.parseSpintaxAndPlaceholders(inviteMessage, member.first)
        val fullText = if (groupInviteLink.isBlank()) parsed else "$parsed\n$groupInviteLink"
        val phone = member.second.filter { it.isDigit() }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=${Uri.encode(fullText)}")
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "WhatsApp could not open this contact", Toast.LENGTH_SHORT).show()
        }
    }

    val loadedCandidatePool = remember { mutableStateListOf<Pair<String, String>>() }
    val selectedMembers = remember { mutableStateListOf<Pair<String, String>>() }

    val phoneContactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val phoneList = ContactHelper.readPhoneContacts(context)
            loadedCandidatePool.clear()
            loadedCandidatePool.addAll(phoneList)
            selectedMembers.clear()
            selectedMembers.addAll(phoneList)
            Toast.makeText(context, "Loaded ${phoneList.size} contacts from Phonebook", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Read contacts permission required", Toast.LENGTH_SHORT).show()
        }
    }

    val fileImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { fileUri: Uri? ->
        if (fileUri != null) {
            val importedList = ContactHelper.importContactsFromUri(context, fileUri)
            if (importedList.isNotEmpty()) {
                loadedCandidatePool.clear()
                loadedCandidatePool.addAll(importedList)
                selectedMembers.clear()
                selectedMembers.addAll(importedList)
                Toast.makeText(context, "Imported ${importedList.size} contacts from selected file!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "No contacts could be read from this file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val writePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val canWrite = perms[Manifest.permission.WRITE_CONTACTS] == true
        if (canWrite && selectedMembers.isNotEmpty()) {
            val savedCount = ContactHelper.bulkSaveUniqueToPhone(context, selectedMembers, groupCustomTag, 1, groupCustomTag).newlySavedCount
            Toast.makeText(context, "$savedCount contacts saved to Phone Contacts with prefix '$groupCustomTag'!", Toast.LENGTH_LONG).show()
        }
    }

    val filteredPool = loadedCandidatePool.filter {
        it.first.contains(searchQuery, ignoreCase = true) || it.second.contains(searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bulk Add Members to Group") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF6A1B9A), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Step 1: Choose Contact Source", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { phoneContactsLauncher.launch(Manifest.permission.READ_CONTACTS) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Phonebook", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { fileImportLauncher.launch("*/*") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import CSV / VCF", fontSize = 11.sp)
                        }
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Step 2: WhatsApp Group Options", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = groupCustomTag,
                        onValueChange = { groupCustomTag = it },
                        label = { Text("Group Tag / Prefix for Contacts") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = groupInviteLink,
                        onValueChange = { groupInviteLink = it },
                        label = { Text("Group Link (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (selectedMembers.isEmpty()) {
                            Toast.makeText(context, "Select contacts to add first!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                            val saved = ContactHelper.bulkSaveUniqueToPhone(context, selectedMembers, groupCustomTag, 1, groupCustomTag).newlySavedCount
                            Toast.makeText(context, "$saved contacts synced to Phonebook! Opening WhatsApp...", Toast.LENGTH_LONG).show()
                            val launchIntent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                            if (launchIntent != null) context.startActivity(launchIntent)
                        } else {
                            writePermissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS))
                        }
                    },
                    modifier = Modifier.weight(1.1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Invite via WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (selectedMembers.isEmpty()) {
                            Toast.makeText(context, "Select contacts first!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (groupInviteLink.isBlank()) {
                            Toast.makeText(context, "Enter the WhatsApp group invite link first", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        inviteQueueStarted = true
                        inviteQueueIndex = 0
                        openInviteForMember(0)
                    },
                    modifier = Modifier.weight(0.9f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))
                ) {
                    Text("Start Invite Queue", fontSize = 10.sp)
                }
            }

            if (inviteQueueStarted) {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6))) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Invite progress: ${minOf(inviteQueueIndex + 1, selectedMembers.size)} / ${selectedMembers.size}", fontWeight = FontWeight.Bold)
                        Text("Complete the message in WhatsApp, return here, then tap Open Next. WhatsApp requires you to confirm each message.", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                if (inviteQueueIndex + 1 < selectedMembers.size) {
                                    inviteQueueIndex += 1
                                    openInviteForMember(inviteQueueIndex)
                                } else {
                                    inviteQueueStarted = false
                                    Toast.makeText(context, "Invite queue finished", Toast.LENGTH_SHORT).show()
                                }
                            }, enabled = inviteQueueIndex < selectedMembers.size, modifier = Modifier.weight(1f)) {
                                Text(if (inviteQueueIndex + 1 >= selectedMembers.size) "Finish Queue" else "Open Next")
                            }
                            OutlinedButton(onClick = { inviteQueueStarted = false }, modifier = Modifier.weight(1f)) { Text("Stop Queue") }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by Name or Number") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = filteredPool.isNotEmpty() && selectedMembers.containsAll(filteredPool),
                        onCheckedChange = { checked ->
                            if (checked) {
                                filteredPool.forEach { if (!selectedMembers.contains(it)) selectedMembers.add(it) }
                            } else {
                                selectedMembers.removeAll(filteredPool.toSet())
                            }
                        }
                    )
                    Text("Select All (${selectedMembers.size}/${filteredPool.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { selectedMembers.clear() }) {
                    Text("Deselect All", fontSize = 12.sp, color = Color.Red)
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredPool) { contact ->
                    val isChecked = selectedMembers.contains(contact)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clickable {
                                if (isChecked) selectedMembers.remove(contact)
                                else selectedMembers.add(contact)
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { c ->
                                    if (c) selectedMembers.add(contact)
                                    else selectedMembers.remove(contact)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.first, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(contact.second, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(context: Context, onBack: () -> Unit) {
    val prefs = context.getSharedPreferences("ChatspromoPrefs", Context.MODE_PRIVATE)
    var templateText by remember { mutableStateOf("{Hi|Hello} {name}! Welcome to Dhi Voice.") }
    var templateName by remember { mutableStateOf("Greeting") }
    var selectedTemplate by remember { mutableStateOf<String?>(null) }
    var savedList by remember {
        mutableStateOf(prefs.getStringSet("templates_v2", emptySet())?.toList()?.sorted() ?: emptyList())
    }

    fun persist(items: List<String>) {
        savedList = items
        prefs.edit().putStringSet("templates_v2", items.toSet()).apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Message Templates") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFEF6C00), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = templateName, onValueChange = { templateName = it }, label = { Text("Template Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = templateText, onValueChange = { templateText = it }, label = { Text("Message: {name}, {greeting}, {Hi|Hello}") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (templateName.isNotBlank() && templateText.isNotBlank()) {
                        val entry = "${templateName.trim()} :: ${templateText.trim()}"
                        val updated = (savedList.filterNot { it == selectedTemplate || it.substringBefore(" :: ") == templateName.trim() } + entry).distinct()
                        persist(updated)
                        selectedTemplate = entry
                        Toast.makeText(context, "Template saved", Toast.LENGTH_SHORT).show()
                    }
                }, modifier = Modifier.weight(1f)) { Text(if (selectedTemplate == null) "Save Template" else "Update Template") }
                OutlinedButton(onClick = {
                    selectedTemplate = null
                    templateName = ""
                    templateText = ""
                }, modifier = Modifier.weight(1f)) { Text("New / Clear") }
            }
            Text("Saved Templates — tap to edit", fontWeight = FontWeight.Bold)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(savedList) { entry ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(modifier = Modifier.fillMaxWidth().clickable {
                            selectedTemplate = entry
                            templateName = entry.substringBefore(" :: ")
                            templateText = entry.substringAfter(" :: ", "")
                        }.padding(start = 12.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.substringBefore(" :: "), fontWeight = FontWeight.Bold)
                                Text(entry.substringAfter(" :: ", ""), fontSize = 12.sp, maxLines = 2, color = Color.Gray)
                            }
                            IconButton(onClick = { persist(savedList.filterNot { it == entry }); if (selectedTemplate == entry) selectedTemplate = null }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete template", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(context: Context, onBack: () -> Unit) {
    val contacts = remember { mutableStateListOf<Pair<String, String>>() }
    var search by remember { mutableStateOf("") }
    var lastSavedPath by remember { mutableStateOf("") }

    val readLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { g ->
        if (g) {
            val list = ContactHelper.readPhoneContacts(context)
            contacts.clear()
            contacts.addAll(list)
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
            contacts.clear()
            contacts.addAll(ContactHelper.readPhoneContacts(context))
        }
    }

    val filtered = contacts.filter { it.first.contains(search, ignoreCase = true) || it.second.contains(search) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contacts Hub") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32), titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Search Contact") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { readLauncher.launch(Manifest.permission.READ_CONTACTS) }, modifier = Modifier.fillMaxWidth()) { Text("Reload Phone Contacts (${contacts.size})") }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (filtered.isNotEmpty()) {
                            val p: String = ContactHelper.saveExcelCSVToDownloads(context, "Phone_Contacts", filtered)
                            if (p.isNotEmpty()) {
                                lastSavedPath = p
                                Toast.makeText(context, "CSV Saved: $p", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Export CSV") }

                OutlinedButton(
                    onClick = {
                        if (filtered.isNotEmpty()) {
                            val p: String = ContactHelper.saveVCFToDownloads(context, "Phone_Contacts", filtered)
                            if (p.isNotEmpty()) {
                                lastSavedPath = p
                                Toast.makeText(context, "VCF Saved: $p", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Export VCF") }
            }

            if (lastSavedPath.isNotEmpty()) {
                Text("Saved: $lastSavedPath", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }

            LazyColumn {
                items(filtered) { c ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.first, fontWeight = FontWeight.Bold)
                            Text(c.second, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}