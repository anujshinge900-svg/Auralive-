# AuraLive — AI-Powered Simulated Livestream Studio

AuraLive is a completely original, modern Android application engineered with **Jetpack Compose**, **Kotlin Coroutines**, **Room Database**, **CameraX**, and an intelligent **AI Audience Simulation Engine**.

AuraLive empowers creators, speakers, and rehearsing streamers to practice live broadcasting in a safe, interactive, fictional streaming environment. Virtual AI viewers populate the livestream, asking contextual questions, reacting to streamer voice topics, dropping virtual gifts, and providing live engagement metrics without broadcasting to real social media.

---

## 🌟 Architecture & Key Features

### 1. App Structure & Screens
1. **Splash Screen:** Neon studio pulse animation, instant initialization.
2. **Onboarding:** Interactive 3-step carousel + creator profile setup (Display Name, Handle, Avatar persona).
3. **Home Dashboard:** Hero CTA "START SIMULATED LIVE", simulated follower count, coin balance, Pro status, quick tool cards.
4. **User Profile:** Full profile editor (Bio, Name, Avatar, Simulated Verified Badge), simulated statistics breakdown.
5. **Start Live Setup (Pre-flight):** Audience size (50 to 100K+ or custom), Arrival Speed, Session Duration, Audience Tone, Comment Frequency, Feature toggles, Camera mode.
6. **Live Simulator Screen:**
   - Real-time CameraX front/back preview + Virtual Studio background mode + Camera off mode.
   - Natural organic viewer counter fluctuating realistically (e.g., 1,284 -> 1,296 -> 1,311 -> 1,305...).
   - Animated chat stream with virtual viewer badges, colored avatars, and top fans.
   - Tap-to-like screen interaction (tap anywhere to spawn floating hearts and increment likes).
   - Floating reaction particles rising along the screen edge.
   - Virtual gift announcements with combo multiplier banners (Heart, Fire, Star, Crown, Diamond).
   - Real-time speech-to-text recognition with gradual contextual AI responses.
   - In-stream Audience Controls quick bottom sheet.
   - In-stream Custom Comments burst trigger drawer.
   - Stream end summary modal with peak viewers, total likes, gifts, coins, and local session archiving.
7. **Audience Controls:** Interactive viewer count slider, arrival velocity, persona mood picker, and live trajectory graph.
8. **Custom Comments:** Category manager + custom comment creator (add, edit, delete, delay timing).
9. **Creator Tools:** Goals widget simulator, simulated audience polls, rehearsal tips.
10. **Saved Sessions:** Local archive with video thumbnail cards, dates, duration, peak viewers, delete, and system share intent.
11. **Coin & Rewards Studio:** Fictional studio coins, daily 24h reward spin & claim, tutorial milestones, virtual gifts catalog.
12. **Premium / Pro Section:** Monthly (₹690/mo) and Lifetime (₹2,499 one-time) tiers, feature comparison, and clear simulation disclaimer.
13. **Subscription / Payment Architecture:** Configurable `PAYMENT_UPI_ID = "9137427970@fam"`, generated UPI QR code, copy UPI ID, transaction reference ID entry, server-side payment verification simulation & entitlement activation.
14. **Settings:** Haptic feedback, sound effects, speech recognition, AI engine selector, cache management.
15. **Privacy Policy:** Transparent local-first data storage statement.
16. **Terms of Service:** Clear simulation boundaries and acceptable use guidelines.

---

## 🛠️ Technology Stack
- **Language:** 100% Kotlin
- **UI Toolkit:** Jetpack Compose + Material Design 3 (Dark Mode Studio Aesthetic)
- **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
- **Local Persistence:** Room Database 2.7.0 + Kotlin Symbol Processing (KSP)
- **Camera:** CameraX 1.5.0 (Camera2, Lifecycle, View, Core)
- **Asynchronous Flow:** Kotlin Coroutines & Reactive StateFlow
- **Navigation:** Navigation Compose 2.8.9
- **AI Engine:** Multi-Persona AI Audience Engine with Contextual Offline NLP + Gemini API integration (`gemini-3.5-flash`) via Google AI Studio

---

## 💳 Payment & Entitlement Security Architecture

As mandated by security best practices:
1. **Configurable UPI Merchant ID:** `PAYMENT_UPI_ID = "9137427970@fam"`.
2. **No Client Bypass:** The application never automatically activates Pro features upon button clicks.
3. **Verification Rail:** The user enters their 12-digit UPI UTR / Reference ID after completing the payment in their external UPI app.
4. **Server Verification:** A server-side simulation validates the reference ID against the transaction settlement ledger before creating a user entitlement.
5. **No Credential Storage:** The app never requests or stores bank accounts, UPI PINs, or passwords.

---

## 🔒 Responsible Product Disclosure

> **Transparency Notice:** AuraLive is an artificial intelligence-powered simulation tool designed for content rehearsal, entertainment, and public speaking practice. All viewer counts, comments, gifts, and interactions are synthetic and fictional. No live video is broadcast to public social networks.
