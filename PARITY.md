# Flux iOS -> Android parity

Source of truth: the iOS project (`Flux/`, SwiftUI). Android: `app/` (Kotlin + Jetpack Compose).
Status: DONE = ported, PARTIAL = ported with gaps (noted), TODO = not yet ported.

## Auth and session
| iOS | Android | Status |
|---|---|---|
| AuthView: sign in / sign up, local accounts | AuthScreen | PARTIAL: single-page sign in and sign up; iOS step-by-step flow with test verification code not ported |
| PasswordHasher (PBKDF2) + Keychain | PasswordHasher (PBKDF2-SHA256 100k) + Android Keystore AES-GCM | DONE |
| SessionStore: session kept between launches | SessionRepo (DataStore) | DONE |
| Change password | - | TODO |
| Avatar photo upload | - | TODO (initials avatar only) |

## Navigation
| iOS | Android | Status |
|---|---|---|
| Floating glass tab bar (Chats, Settings) + compose button | Floating glass tab bar (Chats, Contacts, Settings, Profile) + compose button, Haze blur on API 31+ | DONE |
| Glass compose menu (new contact / group / channel) | Compose dropdown | DONE |
| Push transitions, swipe back | Navigation Compose slide transitions, predictive back enabled | DONE |

## Chat list
| iOS | Android | Status |
|---|---|---|
| Header, search, folder chips with unread counts | ChatListScreen | DONE |
| Rows: avatar, title, last message, time, unread badge, pin, mute | ChatRow | DONE |
| Swipes: pin, read/unread (left); delete, archive, mute (right) | Swipe right = pin, swipe left = delete | PARTIAL: read/unread, archive, mute swipes TODO |
| Archive (separate list) | - | TODO |
| Saved Messages | Saved chat created at sign up | DONE |
| Global search of local accounts | People section in search | DONE |
| New contact / group / channel sheets | NewContactScreen, CreateGroupScreen | DONE |

## Chat
| iOS | Android | Status |
|---|---|---|
| Header: back with unread count, name + status, avatar | Solid capsules | DONE |
| Header menu: info, search, call, mute, clear history | - | TODO |
| ChatInfoSheet | - | TODO |
| Bubbles with tail, grouping, time + ticks inside, reply quote | Bubble + BubbleShape | DONE |
| Sender names in groups | Bubble(showSender) | DONE |
| Day pills, conversation-start pill | Translucent pills | DONE |
| Wallpaper: drifting gradient spots + muted pattern | ChatWallpaper | DONE |
| Input: attach, field with emoji toggle, mic -> send morph | Solid input bar | DONE |
| Emoji panel | EmojiPanel grid | DONE |
| Context menu: reply, copy, delete | DropdownMenu | DONE |
| Photo / file attachments, file export | - | TODO |
| Voice messages (record, play) | - | TODO |
| Gift messages (GiftBubble) | - | TODO (with gifts) |
| Message search in chat | - | TODO |

## Settings
| iOS section | Android | Status |
|---|---|---|
| Header: avatar with gift orbit, name, username, stars | Telegram-style header: avatar + camera badge, name, username, stars pill, QR / search / menu | PARTIAL: gift orbit TODO (with gifts) |
| My profile | MyProfileScreen (also Profile tab) | PARTIAL: gift orbit + grid TODO |
| Edit profile | EditProfileScreen | DONE |
| Notifications (4 toggles) | SectionScreen("notifications") | DONE |
| Privacy (4 pickers + local note) | SectionScreen("privacy") | DONE |
| Appearance (mode, accent, wallpaper, motion, text size, radius, reset, live preview) | AppearanceScreen | DONE |
| Language | LanguageScreen | DONE |
| Folders | SectionScreen("folders") | DONE |
| Power saving | SectionScreen("power") | DONE |
| Storage (counts, clear cache) | SectionScreen("storage") | DONE |
| Devices | SectionScreen("devices") | DONE |
| Advanced (reset settings, data notes) | SectionScreen("advanced") | DONE |
| Stars (balance, top up) | StarsScreen | DONE |
| Flux+ | PlusScreen | DONE |
| Gifts / Send a gift | - | TODO (next stage) |
| Settings search | Search in top bar | DONE |
| Log out | Help card + menu | DONE |

## NFT gifts
| iOS | Android | Status |
|---|---|---|
| Gift shop: collection chips, cards with star price and limits | GiftShopScreen (chips, 3-column lazy grid, static cached previews, collection showcase) | DONE |
| Buy / send gift, star balance | SendGiftSheet + GiftRepo.send (stars, limit, serial, chat message) | DONE |
| Unupgraded gift: transparent model, no backdrop | GiftTile / GiftOrbit | DONE |
| Floating gift card (hero, title + number, Transfer / Wear / Sell, table with rarity badges, visibility row, upgrade button) | GiftCardHost / GiftCard | DONE |
| Upgrade: compact card, model / backdrop / symbol roulette (12 / 16 / 16 steps, iOS intervals), drum values, rarity after stop | GiftCard.startUpgrade + Drum + SlotValue | DONE |
| One salvo of fireworks, full screen, not blocking touches | FireworksLayer | DONE |
| Random result by rarity, number + value saved | NftCollection.roll + GiftRepo.upgrade (Room) | DONE |
| Profile orbit (fixed slots, max 8, bob <= 3 dp), gift grid | GiftOrbit + GiftGrid (My profile, Profile tab, Settings header) | DONE |
| Transfer, wear, sell, pin, hide, copy name | GiftCard menu and actions | DONE |
| Convert to stars (unupgraded) | Sell gives 85% of price, as iOS sellPrice | DONE |
| Gift bubble in chat | Text message "Gift: <name>" | PARTIAL |
| Assets: NFT packs + Plush Pepe | Gradle copyGiftAssets + verifyGiftAssets -> assets/gifts | DONE |

## Design
| Item | Status |
|---|---|
| Roboto fonts, iOS palette tokens (dark + light, 7 accents, 6 wallpapers) | DONE |
| Solid surfaces with thin borders; glass only on tab bar and top round buttons | DONE |
| No rectangular ripple: press = scale in the control's own shape | DONE |
| Repo layout: iOS project moved to `ios/` | TODO |
