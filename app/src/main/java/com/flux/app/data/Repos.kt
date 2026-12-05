package com.flux.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.flux.app.ui.theme.Accent
import com.flux.app.ui.theme.AppearanceMode
import com.flux.app.ui.theme.Wallpaper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

val Context.fluxStore: DataStore<Preferences> by preferencesDataStore(name = "flux")

class AppContainer(context: Context) {
    val db: FluxDatabase = Room.databaseBuilder(context, FluxDatabase::class.java, "flux.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settings = SettingsRepo(context.fluxStore, scope)
    val chats = ChatRepo(db)
    val session = SessionRepo(db, context.fluxStore, scope, chats)
    val gifts = GiftRepo(db, context, chats)
}

data class UiSettings(
    val language: String = defaultLanguage(),
    val appearance: AppearanceMode = AppearanceMode.Dark,
    val accent: Accent = Accent.Blue,
    val wallpaper: Wallpaper = Wallpaper.Classic,
    val fontSize: Float = 16f,
    val bubbleRadius: Float = 16f,
    val animatedWallpaper: Boolean = true,
    val notifications: Boolean = true,
    val notificationSound: Boolean = true,
    val messagePreview: Boolean = true,
    val haptics: Boolean = true,
    val reduceAnimations: Boolean = false,
    val autoplayMedia: Boolean = true,
    val showFolders: Boolean = true,
    val lastSeenPrivacy: String = "everybody",
    val avatarPrivacy: String = "everybody",
    val forwardPrivacy: String = "everybody",
    val giftPrivacy: String = "everybody",
)

private fun defaultLanguage(): String = when (Locale.getDefault().language) {
    "uk" -> "uk"
    "en" -> "en"
    else -> "ru"
}

class SettingsRepo(private val store: DataStore<Preferences>, private val scope: CoroutineScope) {
    private object K {
        val lang = stringPreferencesKey("settings.language")
        val mode = stringPreferencesKey("settings.appearance")
        val accent = stringPreferencesKey("settings.accent")
        val wall = stringPreferencesKey("settings.wallpaper")
        val font = floatPreferencesKey("settings.fontSize")
        val radius = floatPreferencesKey("settings.bubbleRadius")
        val motion = booleanPreferencesKey("settings.wallpaperMotion")
    }

    val state: StateFlow<UiSettings> = store.data.map { p ->
        val d = UiSettings()
        UiSettings(
            language = p[K.lang] ?: d.language,
            appearance = p[K.mode]?.let { v -> AppearanceMode.entries.firstOrNull { it.name == v } } ?: d.appearance,
            accent = p[K.accent]?.let { v -> Accent.entries.firstOrNull { it.name == v } } ?: d.accent,
            wallpaper = p[K.wall]?.let { v -> Wallpaper.entries.firstOrNull { it.name == v } } ?: d.wallpaper,
            fontSize = p[K.font] ?: d.fontSize,
            bubbleRadius = p[K.radius] ?: d.bubbleRadius,
            animatedWallpaper = p[K.motion] ?: d.animatedWallpaper,
            notifications = p[booleanPreferencesKey("settings.notifications")] ?: true,
            notificationSound = p[booleanPreferencesKey("settings.notificationSound")] ?: true,
            messagePreview = p[booleanPreferencesKey("settings.messagePreview")] ?: true,
            haptics = p[booleanPreferencesKey("settings.haptics")] ?: true,
            reduceAnimations = p[booleanPreferencesKey("settings.reduceAnimations")] ?: false,
            autoplayMedia = p[booleanPreferencesKey("settings.autoplayMedia")] ?: true,
            showFolders = p[booleanPreferencesKey("settings.showFolders")] ?: true,
            lastSeenPrivacy = p[stringPreferencesKey("settings.lastSeenPrivacy")] ?: "everybody",
            avatarPrivacy = p[stringPreferencesKey("settings.avatarPrivacy")] ?: "everybody",
            forwardPrivacy = p[stringPreferencesKey("settings.forwardPrivacy")] ?: "everybody",
            giftPrivacy = p[stringPreferencesKey("settings.giftPrivacy")] ?: "everybody",
        )
    }.stateIn(scope, SharingStarted.Eagerly, UiSettings())

    fun setLanguage(v: String) = put { it[K.lang] = v }
    fun setAppearance(v: AppearanceMode) = put { it[K.mode] = v.name }
    fun setAccent(v: Accent) = put { it[K.accent] = v.name }
    fun setWallpaper(v: Wallpaper) = put { it[K.wall] = v.name }
    fun setFontSize(v: Float) = put { it[K.font] = v }
    fun setBubbleRadius(v: Float) = put { it[K.radius] = v }
    fun setAnimatedWallpaper(v: Boolean) = put { it[K.motion] = v }
    /** Generic toggles / pickers: `name` is the iOS AppSettings property name. */
    fun setFlag(name: String, v: Boolean) = put { it[booleanPreferencesKey("settings.$name")] = v }
    fun setChoice(name: String, v: String) = put { it[stringPreferencesKey("settings.$name")] = v }

    /** iOS "Reset settings": everything back to defaults (language kept). */
    fun resetAll() = put { prefs ->
        val lang = prefs[K.lang]
        prefs.asMap().keys.filter { it.name.startsWith("settings.") }.forEach { prefs.remove(it) }
        if (lang != null) prefs[K.lang] = lang
    }

    fun resetAppearance() = put {
        it.remove(K.mode); it.remove(K.accent); it.remove(K.wall); it.remove(K.font); it.remove(K.radius); it.remove(K.motion)
    }

    private fun put(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        scope.launch { store.edit { block(it) } }
    }
}

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val accountId: String) : SessionState
}

/** Local auth. Error results carry L10n keys, as on iOS. */
class SessionRepo(
    private val db: FluxDatabase,
    private val store: DataStore<Preferences>,
    scope: CoroutineScope,
    private val chats: ChatRepo,
) {
    private val sessionKey = stringPreferencesKey("session.current")
    private fun pwKey(id: String) = stringPreferencesKey("pw.$id")

    val state: StateFlow<SessionState> = store.data.map { p ->
        val id = p[sessionKey]
        if (id.isNullOrEmpty()) SessionState.LoggedOut else SessionState.LoggedIn(id)
    }.stateIn(scope, SharingStarted.Eagerly, SessionState.Loading)

    fun account(id: String): Flow<AccountEntity?> = db.accounts().observe(id)
    fun allAccounts(): Flow<List<AccountEntity>> = db.accounts().all()

    suspend fun signUp(name: String, email: String, username: String, password: String): String? = withContext(Dispatchers.Default) {
        val user = username.trim().removePrefix("@")
        if (name.isBlank() || email.isBlank() || user.isBlank() || password.isEmpty()) return@withContext "fill_all_fields"
        if (!EMAIL.matches(email.trim())) return@withContext "invalid_email"
        if (!USERNAME.matches(user)) return@withContext "invalid_username"
        if (password.length < 8) return@withContext "password_min_8"
        if (db.accounts().byUsername(user) != null) return@withContext "username_taken"
        if (db.accounts().byEmail(email.trim()) != null) return@withContext "email_taken"
        val acc = AccountEntity(UUID.randomUUID().toString(), name.trim(), user, email.trim().lowercase())
        db.accounts().insert(acc)
        val hashed = PasswordHasher.hash(password)
        store.edit { it[pwKey(acc.id)] = KeystoreCipher.encrypt(hashed) }
        chats.ensureSaved(acc)
        store.edit { it[sessionKey] = acc.id }
        null
    }

    suspend fun signIn(email: String, password: String): String? = withContext(Dispatchers.Default) {
        if (email.isBlank() || password.isEmpty()) return@withContext "fill_all_fields"
        val acc = db.accounts().byEmail(email.trim()) ?: return@withContext "account_not_found"
        val stored = store.data.first()[pwKey(acc.id)]?.let { KeystoreCipher.decrypt(it) }
        if (stored == null || !PasswordHasher.verify(password, stored)) return@withContext "wrong_password"
        chats.ensureSaved(acc)
        store.edit { it[sessionKey] = acc.id }
        null
    }

    suspend fun signOut() {
        store.edit { it.remove(sessionKey) }
    }

    suspend fun addStars(id: String, amount: Int) = withContext(Dispatchers.Default) {
        db.accounts().get(id)?.let { db.accounts().update(it.copy(stars = maxOf(0, it.stars + amount))) }
    }

    /** Flux+ for 30 days, paid in stars. Returns an L10n error key or null. */
    suspend fun activatePlus(id: String, price: Int): String? = withContext(Dispatchers.Default) {
        val acc = db.accounts().get(id) ?: return@withContext "save_failed"
        if (acc.stars < price) return@withContext "not_enough_stars"
        val base = maxOf(acc.plusUntil, System.currentTimeMillis())
        db.accounts().update(acc.copy(stars = acc.stars - price, plusUntil = base + 30L * 24 * 3600 * 1000))
        null
    }

    suspend fun accountByUsername(username: String): AccountEntity? =
        db.accounts().byUsername(username.trim().removePrefix("@"))

    suspend fun storageStats(owner: String): Pair<Int, Int> = withContext(Dispatchers.Default) {
        db.chats().count(owner) to db.messages().countForOwner(owner)
    }

    suspend fun updateProfile(id: String, name: String, username: String, bio: String): String? = withContext(Dispatchers.Default) {
        val acc = db.accounts().get(id) ?: return@withContext "save_failed"
        val user = username.trim().removePrefix("@")
        if (name.isBlank()) return@withContext "enter_name"
        if (!USERNAME.matches(user)) return@withContext "invalid_username"
        val other = db.accounts().byUsername(user)
        if (other != null && other.id != id) return@withContext "username_taken"
        db.accounts().update(acc.copy(name = name.trim(), username = user, bio = bio.trim()))
        null
    }

    companion object {
        private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        private val USERNAME = Regex("^[A-Za-z0-9_]{3,32}$")
    }
}

/** Chats are per-owner copies; a direct message is delivered into the peer's own copy (iOS ChatService). */
class ChatRepo(private val db: FluxDatabase) {
    fun chats(owner: String): Flow<List<ChatEntity>> = db.chats().forOwner(owner)
    fun chat(id: String): Flow<ChatEntity?> = db.chats().observe(id)
    fun messages(chatId: String): Flow<List<MessageEntity>> = db.messages().forChat(chatId)

    suspend fun ensureSaved(owner: AccountEntity): ChatEntity {
        db.chats().direct(owner.id, owner.id)?.let { return it }
        val chat = ChatEntity(UUID.randomUUID().toString(), owner.id, "saved", "", peerId = owner.id)
        db.chats().upsert(chat)
        return chat
    }

    suspend fun openDirect(owner: AccountEntity, peer: AccountEntity): ChatEntity {
        if (owner.id == peer.id) return ensureSaved(owner)
        db.chats().direct(owner.id, peer.id)?.let { return it }
        val chat = ChatEntity(UUID.randomUUID().toString(), owner.id, "direct", peer.name, peerId = peer.id)
        db.chats().upsert(chat)
        return chat
    }

    /** Group or channel: one copy per member, linked by a shared key stored in peerId (as iOS shares groupID). */
    suspend fun createGroup(owner: AccountEntity, kind: String, title: String, about: String, memberIds: List<String>): ChatEntity {
        val key = UUID.randomUUID().toString()
        val all = (listOf(owner.id) + memberIds).distinct()
        val now = System.currentTimeMillis()
        var mine: ChatEntity? = null
        for (memberId in all) {
            val chat = ChatEntity(UUID.randomUUID().toString(), memberId, kind, title.trim(), about = about.trim(), peerId = key,
                lastActivity = now, members = all.joinToString(","))
            db.chats().upsert(chat)
            if (memberId == owner.id) mine = chat
        }
        return mine!!
    }

    suspend fun send(chatId: String, sender: AccountEntity, text: String, replyText: String?, replySender: String?) {
        val chat = db.chats().get(chatId) ?: return
        val now = System.currentTimeMillis()
        if ((chat.kind == "group" || chat.kind == "channel") && chat.peerId != null) {
            for (copy in db.chats().groupCopies(chat.peerId)) {
                val mine = copy.ownerId == sender.id
                db.messages().insert(MessageEntity(UUID.randomUUID().toString(), copy.id, sender.id, sender.name, text,
                    status = if (mine) "delivered" else "incoming", createdAt = now, replyText = replyText, replySender = replySender))
                db.chats().upsert(copy.copy(lastMessageText = text, lastActivity = now,
                    unread = if (mine || copy.isMuted) copy.unread else copy.unread + 1, draft = if (mine) "" else copy.draft))
            }
            return
        }
        var delivered = chat.kind != "direct"
        if (chat.kind == "direct" && chat.peerId != null && chat.peerId != sender.id) {
            val peer = db.accounts().get(chat.peerId)
            if (peer != null) {
                val target = openDirect(peer, sender)
                db.messages().insert(MessageEntity(UUID.randomUUID().toString(), target.id, sender.id, sender.name, text,
                    status = "incoming", createdAt = now, replyText = replyText, replySender = replySender))
                db.chats().upsert(target.copy(lastMessageText = text, lastActivity = now,
                    unread = if (target.isMuted) target.unread else target.unread + 1))
                delivered = true
            }
        }
        val status = if (chat.kind == "saved") "read" else if (delivered) "delivered" else "sent"
        db.messages().insert(MessageEntity(UUID.randomUUID().toString(), chat.id, sender.id, sender.name, text,
            status = status, createdAt = now, replyText = replyText, replySender = replySender))
        db.chats().upsert(chat.copy(lastMessageText = text, lastActivity = now, draft = ""))
    }

    /** Opening a chat clears its badge and turns the peer's ticks blue. */
    suspend fun markRead(chatId: String, readerId: String) {
        val chat = db.chats().get(chatId) ?: return
        if (chat.unread > 0) db.chats().upsert(chat.copy(unread = 0))
        val peerId = chat.peerId ?: return
        if (chat.kind != "direct") return
        val peerChat = db.chats().direct(peerId, readerId) ?: return
        db.messages().markRead(peerChat.id, peerId)
    }

    suspend fun togglePin(chat: ChatEntity) = db.chats().upsert(chat.copy(isPinned = !chat.isPinned))
    suspend fun toggleMute(chat: ChatEntity) = db.chats().upsert(chat.copy(isMuted = !chat.isMuted))
    suspend fun markUnread(chat: ChatEntity) = db.chats().upsert(chat.copy(unread = maxOf(1, chat.unread)))
    suspend fun deleteChat(chat: ChatEntity) {
        db.messages().clear(chat.id)
        db.chats().delete(chat.id)
    }

    suspend fun deleteMessage(message: MessageEntity) {
        db.messages().delete(message.id)
        val chat = db.chats().get(message.chatId) ?: return
        val last = db.messages().last(chat.id)
        db.chats().upsert(chat.copy(lastMessageText = last?.text ?: ""))
    }

    suspend fun clearHistory(chat: ChatEntity) {
        db.messages().clear(chat.id)
        db.chats().upsert(chat.copy(lastMessageText = ""))
    }
}
