# Morph - Tantan Android Patch Project

## Overview
This repository contains patches and tools for the Tantan Android APK (international version, v7.5.8 / versionCode 2758010). The project includes 16 patchsets covering premium feature unlocking, privacy protection, analytics disabling, messaging enhancements, dialog cleanup, ad removal, root/emulator detection bypass, live streaming features, UI cleanup, Google Maps compatibility, remote config overrides, A/B-test overrides, search/discovery enhancements, location enhancement, push-notification filtering, and opt-in experimental unlocks.

**Target:** International version only. China-specific features (WeChat Pay, Alipay, QQ login, Huawei services) are dead code in the international APK and should NOT be patched.

> **7.5.9 migration (Dec 2026):** the target was upgraded from 7.5.8 (2758010) to 7.5.9 (2759010). 7.5.8 is NO LONGER supported. 7.5.9 is a **mass-rename release** — 20 of 22 obfuscated class names from 7.5.8 were reused for unrelated classes. RX_TYPE `Ll/zqf;` → `Ll/atf;`. Badge R.id `0x7f0a1b75` → `0x7f0a1b87`. Signature UNCHANGED (`7c5d634c…`). All relational anchors auto-adapted; only hardcoded embedded refs needed manual update. See §23 for full rename map and verification record.

> **7.5.8 migration (Dec 2026):** the target was upgraded from 7.5.7 (2757010) to 7.5.8 (2758010). 7.5.7 is NO LONGER supported. 7.5.8 is a **stable release** — no systemic renames: Rx type stays `Ll/zqf;`, LikersTriggerBy enum stays at its stable DEX name, badge R.id `0x7f0a1b75` unchanged. 21 of 22 checked obfuscated classes are same-functionality from 7.5.7. See §22 for the full rename map and verification record. The signing certificate is UNCHANGED (SHA-256 `7c5d634c…`), so GMS signature spoofing constants remain valid. **Target APK = `tantan-7.5.8-universal.apk` (merged splits)** — the split base has zero `lib/` entries; patching it alone ships a broken app.

> **7.5.7 migration (Dec 2026) — HISTORICAL:** see §21. 7.5.7 is NO LONGER supported.

> **7.5.6.1 migration (Nov 2026) — HISTORICAL:** see §20. 7.5.6.1 is NO LONGER supported.

## Files
- `patches/` - Individual bypass patch implementations
- `patches-list.json` - Auto-generated patch metadata
- `patches-bundle.json` - Bundle configuration
- `tantan-decompiled-7.5.9/` - Decompiled Tantan 7.5.9 APK source (authoritative RE reference; jadx keeps `com/p1/...` verbatim, obfuscated `Ll/` appears as `p002l/`)
- `tantan-7.5.9-universal.apk` - The 7.5.9 target APK (versionCode 2759010, merged universal, unsigned) used by `patchApk` and tests
- `tantan-decompiled-7.5.8/` - Retained ONLY as historical old-version reference for anchor mapping; not a build target
- `tantan-7.5.8-universal.apk` - Retained ONLY as historical old-version reference for anchor mapping; not a build target
- `tantan-decompiled-7.5.7/` / `tantan-7.5.7-universal.apk` - Retained ONLY as historical old-version reference for anchor mapping; not a build target
- `tantan-decompiled-7.5.6.1/` / `tantan-7.5.6.1.apk` - Retained ONLY as historical old-version reference for anchor mapping; not a build target
- `tantan-decompiled-7.5.4/` / `tantan-7.5.4.apk` - Retained ONLY as historical old-version reference for anchor mapping (obfuscated `Ll/` appears as `p001l/`); not a build target
- `tools/inspect.bat` - dexlib2 DEX inspector for local verification (`--heads <class> <method> ...` batch mode for first-instruction checks); `tools/gradle.bat` - gradle wrapper (creds + offline)

## Build and Release Commands

### Build Patches
```bash
# Build the patch bundle with DEX bytecode and metadata (RECOMMENDED)
./gradlew :patches:repackMppWithPatchList
```
**Important:** Always use `:patches:repackMppWithPatchList` — it ensures the .mpp contains both `classes.dex` and `patches-list.json`. `:patches:buildAndroid`/`:patches:build` alone produces an incomplete .mpp.

**Verification:** `unzip -l patches/build/libs/patches-0.0.1-dev8.mpp | grep -E "classes.dex|patches-list.json"` — should show both files.

**Build-order trap:** `:patches:patchApk` depends on `jar`, which REGENERATES the .mpp as a plain class jar. Always run `:patches:repackMppWithPatchList` LAST (after `patchApk`), with `--rerun-tasks` if needed.

### Local Patch Test
```bash
./gradlew :patches:patchApk
```
Output: `tantan-premium-unlocked.apk` in repo root (~55 MB, signed, installable). **Do NOT call `ApkMerger.merge()` after `applyTo()`** — see Gotcha #2.

### Upload to GitHub Release
**MANDATORY per release:** refresh `patches-bundle.json` `created_at` to current local time (`yyyy-MM-ddTHH:mm:ss`, no offset) and update `description`. Morph Manager flags stale `created_at` as outdated.
1. Edit `patches-bundle.json` (`created_at` = now, description current)
2. `tools\gradle.bat :patches:repackMppWithPatchList --rerun-tasks`
3. Re-upload the three files via `uploads.github.com` (not `api.github.com`):
```bash
curl -s -X POST -H "Authorization: token $GITHUB_TOKEN" -H "Content-Type: application/octet-stream" \
  --data-binary @patches/build/libs/patches-0.0.1-dev8.mpp \
  "https://uploads.github.com/repos/JonnyVR1/morph-patches/releases/<RELEASE_ID>/assets?name=patches-0.0.1-dev8.mpp"
# Repeat for patches-list.json and patches-bundle.json (Content-Type: application/json)
```
Expected .mpp size: ~880 KB (~40 KB means `buildAndroid` was not run).

## Patch Architecture

10 patches registered in `PatchRegistry.kt`. All files in `patches/src/main/java/com/p1/mobile/putong/data/`:

| Patch | Key Targets | Resolver Keys |
|-------|-------------|---------------|
| PremiumUnlock | Tier status, privilege gates, subscription validation, daily limits, ad removal, boost count, search filters, VIP badge, O-Diamond, purchase gate, swipe rate limit | `xma`, `u59`, `src0`, `sb90`, `n3b0`, `sja`, `pib`, `gra` |
| PrivacyControls | `hide_me_from_nearby`, `visitor_hide_footprint`, `mysterious_mode`, `nearby_people` privileges | — |
| Messaging | Message limits, pin chat, voice/video calls, typing indicator, visitor limits, conversation entry, buzz toggles, telepathy reply-length, voice 60s cap | `telepathyReplyLimit`, `voiceRecord`, `voiceRecordInner` |
| AnalyticsDisable | FoxStatistics, Fox uploaders, OAID, GAID, OneID, GA4, FB auto-events, push tracking, xlog, Beatles/xlog, Firebase Sessions, AppsFlyer, CleverTap | `coreEventLogger`, `foxUploader`, `oaidHelper`, `ga4Collection`, `fbAutoEvents`, `pushTracker`, `xlogPull`, `beatles`, `xlogUploader` |
| DialogCleanup | OMS gate, creator-level backstops, recall-match popup, UX questionnaire, post-swipe suggesters | `recallMatchPopup`, `uxQuestionnaire` |
| GmsCompatibility | Signature spoofing via ContentProvider, Maps auth header injection, MicroG support, GMS availability bypass | — |
| AdRemoval | Nav bar banners, native feed ads, live streaming ads, live square ads, Town Tales casual-game promo manager + swipe-deck `IntlVipCard`, conversation-list fake promo cells (incl. `local_instant_chat_guide`), home see_tips 2-line liked-you/online pill (sink-void), all floating promo popups (FloatingPopupBlocker, Dec 2026) | `casualGameManager`, `seeTipsFunnel`, `popQueue`, `growthPushRunner`, `matchedPopRunner`, `homeCoordinator`, `matchFloatPoster`, `matchFloatRunner`, `officialAdvertRenderer`, `cu0FloatHost` |
| PrivacyEnhancement | Root/emulator detection bypass, ShuMeng SDK block, package enumeration prevention, screenshot warning, contacts upload block, clipboard invite reads, MK bridge app enumeration, WebView mixed-content hardening | `screenshotWarning`, `contactsSync`, `clipboardInvite`, `mkBridge` |
| LocationEnhancement | Distance gate (500.0→1.0), GPS re-fetch throttle, mock-location flag zero | `mockLocationFlag` |
| PushNotificationFilter | Single posting choke point (d9l.f), keep/block lists by intent | `pushPoster` |
| ExperimentalUnlock (OPT-IN) | Voice-to-text flag, buzz prolong count, AI chat companion gate, fake-GPS blacklist | `buzzProlong` |
| UiCleanup | Guides, banners, stickers, decorations, AI prompts, superlike upsell bubbles, 2-line likers-float banner ("X people liked you" / "X online"), see-anim avatar bubble | `superlikeBubble`, `likersFloatDispatcher` |
| ABTestOverride | A/B bucket overrides via `q.t` (j0 map), single-scratch injection pattern | — |
| RemoteConfigOverride | Config overrides via provider hooks (ngi k/c/i/h + pq2.e) | — |

**Note:** nullCheck() methods are NOT patched (see Gotcha #8). All tier overrides MUST use `isMe()` guards.

### Region Detection
**Master Switch:** `IntlCountryCodeController.m29114k()` returns `TextUtils.equals("hms", "gms")` = **ALWAYS FALSE** in international APK → all China-only code is dead.

**DO NOT PATCH:** WeChat Pay/Alipay/Huabei/JD Pay, WeChat/QQ login, Weibo sharing, Huawei push/services, `nightclub_config`, `LiveRegionTag.mainland`, Chinese locale features.

**SAFE TO PATCH:** All `intl_` prefix features, Google Play Billing, Facebook/Google login, Firebase push, all premium features, all `d79` flags.

## Version-Agnostic Fingerprints

Patches MUST survive obfuscation churn. **Never match obfuscated names like `Lp001l/xma;`**. Use `string()`, `methodCall()`, `fieldAccess()`, `opcode()` filters anchored against stable product strings:

| Class | Anchor |
|-------|--------|
| `User` | CamelCase stable (`com/p1/mobile/putong/data/User`) |
| `xma` | `string("/summarized-privileges?with=diamond")` |
| `sb90` Companion | `fieldAccess(localRelationship)` + `string("matched")` + `methodCall(isSupremePartnerOpenMystery)` |
| `u59` | `methodCall("Lcom/.../IntlCountryCodeController;", "k")` + `string("intl_instantmatch_open_user")` |
| `src0` | `string("recall_dlg_show")` + `string("reauto_duration")` + `string("reauto_product")` + `string("if_auto_order")` |
| `th5` | `string("vas_commercial_card_right_slide_strategy")` |
| `h6a` | `string("ttt_membership_price_diff")` |
| `qgl0` | `string("暂未激活黑金会员")` |
| `pib` | `string("users/{userId}")` (server refresh) |
| `n3b0` | `fieldAccess(likersLimit)` + `fieldAccess(boostLimits)` |
| `sja` | `string("picks")` + `string("seeWhoLikedMe")` |
| `h0/l1/m1` | Stable CamelCase (`com/p1/mobile/putong/core/newui/home/base/impl/swipe/`) |
| `NavigationBarAdmobHelper` | `string("intl_ad_show_bottom_banner")` + `string("ttt_tab_bar_bottom_banner")` |
| `NavigationBarAdView` | `string("ca-app-pub-6567608331519569/1242795139")` |
| `NativeAdViewCard` | `string("ca-app-pub-6567608331519569/7831936718")` |
| `Settings` | CamelCase stable (`com/p1/mobile/putong/data/Settings`) |
| `BoostRemainingCountView` | CamelCase stable |
| `HiddenNearByView` | CamelCase stable + `string("hide_me_from_nearby")` |
| `MyVisitorsItemView` | CamelCase stable + `string("visitor_hide_footprint")` |
| `PrivilegeContentDlgItemView` | CamelCase stable + `string("mysterious_mode")` |
| `ChatPartnerConfig` | `fieldAccess(messageLimit)` + `fieldAccess(perday)` |
| `PlatinumPinChat` | `fieldAccess(expireTime)` |
| `LoveBuzzData` | Consolidated single-pass: `fieldAccess(LoveBuzzData.remainingVoiceBuzz/TextBuzz/VideoBuzz/MemojiBuzz)` via `classDefForEach` pre-filter |
| Typing indicator | `fieldAccess(KeepConnection.chatTypingOpen)` + `fieldAccess(KeepConnection.chatTypingInterval)` + `methodCall(interval)` |
| FoxStatistics facade (`ofh0`) | `DefaultEnvironment.j()` call + ≥1 static-void method (resolver `coreEventLogger`) |
| Fox uploaders (`f970`/`g2f0`) | endpoint `report.tantanapp.com/v1/online/android` / `sc-report...` + static `(String,I)V` shape |
| AppsFlyer | `string("dmfeSDkpVxP8m6Ys6yJCpn")` (dev key) |
| CleverTap | `string("CleverTap SDK initialized with accountId")` |
| Facebook AppEvents | `string("facebook-core_release")` |
| Facebook auto-events (`k50`) | `string("com.facebook.appevents.internal.ActivityLifecycleTracker")` |
| Beatles APM | `string("com.tantanapp.beatles")` |
| OAID helper (`z810`) | `string("miit_oaid")` (resolver `oaidHelper`) |
| GAID (`AdvertisingIdClient`) | stable descriptor `getAdvertisingIdInfo(Context)` → empty Info |
| OneID (`ui30`/`ls60`) | createid endpoint + `(J,*)V` shape; storage via callers of `ui30.e` |
| GA4 collection (`iiu0`) | `string("firebase_analytics_collection_deactivated")` → `Q()Z` true |
| Ad-click substitution (`qm60`) | `string("ANDROIDID")` + `string("OAID")` + regex `\[(.*?)]` → `F(String)` passthrough |
| Root detection (`jmd0`) | `string("/system/app/Superuser.apk")` + `string("/system/xbin/daemonsu")` |
| Root detection (`mmd0`) | `string("/system/bin/cufsdosck")` + `string("/system/bin/conbb")` |
| Emulator detection (`ert0`) | `string("ranchu")` + `string("generic")` + `string("emulator")` |
| Emulator detection (`DeviceUtil`) | `string("goldfish")` + `string("Genymotion")` + `string("vbox86p")` |
| ShuMeng SDK (`r8f0`) | `string("shumeng_init")` + `string("shuzilm")` |
| Package enumeration (`o0e`) | `string("getInstalledPackages")` + `string("firstInstallTime")` |
| Live streaming banner ad | CamelCase stable (`LiveVideoBannerAdCardView`) |
| Live square native ad | CamelCase stable (`IntlLiveSquareFeedNativeAdView`) |
| Live square banner ad | CamelCase stable (`IntlLiveSquareFeedBannerAdView`) |
| CounterSecretCrushLimit | `fieldAccess(remaining)` + `fieldAccess(total)` |
| BoostLimit | `fieldAccess(remaining)` + `fieldAccess(duration)` |
| LiveChatLimit | `fieldAccess(remaining)` + `fieldAccess(total)` |
| ODiamondVisitorMessageGuideConfig | `fieldAccess(total_limit_daily)` + `fieldAccess(user_limit_daily)` |
| PrologueConfig | `fieldAccess(enter_conv_limit)` + `fieldAccess(untalked_daily_show_count)` |
| RemoteConfig | CamelCase stable — override `s()` (boolean), `y()`/`z()` (int), `A()`/`B()` (long), `F()` (string) for specific config keys |
| ItemMessageBase recall gate | stable CamelCase + `(Message,Z)Z` signature (cardinality 1) + class string `recall_config` |
| Telepathy reply gate (`o3k0`) | `fieldAccess(TpTelepathyConv.replyLengthLimit)` + static `(TpTelepathyConv)Z` carrying that field |
| Screenshot warning (`pnf0`) | `string("p_get_screenshoot_warning")` + static `()Z` shape |
| Recall-match popup (`ih9`) | `string("p_recall_match_popup")` + `string("p_match_invitation_popup")` in ONE `(Act,GrowthPushConfig,*)V` method |
| UX questionnaire (`ytb`) | `string("/experience-questionnaire?scene=")` in a `(QuestionnaireScene,QuestionnaireStrategy)Lrx/c;` method |
| **Liked-you popups (7.5.6.1; auto-adapts in 7.5.7 — anchors are popup-key strings, class names re-assign each cycle)** | `Ll/c9f;` gate `b(hu8)Z` (new-like notification, anchored on `p_new_like_notification_popup`); `Ll/ej7;` creator `a(hu8)Ljava/lang/Object;` default case (offline popup, case 3, anchored on `p_offline_popup` + `LikersDialogView`); `Ll/z6l;` gate `b(hu8)Z` (SVIP see-recover, anchored on `p_see_popup_expired_svip` + `SVipSeeRecoverDlg`) — all voided to suppress popups via relational anchoring (Gotcha #17 compliant) |
| **FloatingPopupBlocker (Dec 2026)** | pop-queue `Ll/zng;` (`Ll/cpg;` 7.5.7) = ONLY class with a body const-string STARTING `realShowBubble` (literal is CONCATENATED `"realShowBubble realshow "` — exact-equality silently misses); growth-push dispatcher `Ll/c22;` (`Ll/e22;` 7.5.7) = string `e_recall_match_big_confirm` (also in x2d OnClickListener — disambiguate via `run()V` + instance int field); matched-float dispatcher `Ll/db0;` (`Ll/fb0;` 7.5.7) = unique STABLE-TYPE method `d(I,Ljava/io/IOException;,[B,Ljava/util/Map;)V` + run()V + int field (its case 11 shows the zad float); home coordinator `Ll/ddf;` (`Ll/hef;` 7.5.7 — ddf is VerifyCode now) = string `query-night-club-config` (cardinality 1) → void static `d0(this,X)V` found via const-wide **2500** literal (never by name); match poster `Ll/nr6;` (`Ll/qr6;` 7.5.7) = unique static `f(Act,User,I,Z)V` (cardinality 1); match-anim `Ll/hm2;` (`Ll/jm2;` 7.5.7) = int+Act+User instance fields + showAtLocation call → `if-lt v0,v1,:skip` guard case>=3 (KEEP media-picker cases 0-2). Generic sweep: all classes calling `Landroid/widget/PopupWindow;->showAtLocation` (framework descriptor — obfuscation-proof); void `run()` ONLY when the body has no switch AND the class has no invokeSuspend/resumeWith (coroutine) AND type is Ll/-or-short-obfuscated (AppCompat submenu t80, IME `onWindowFocusChanged` hosts, jsa keyboard, live pushers, or6 match celebration stay functional). PITFALLS hit during build: `Opcode` has `getName()` returning the LOWERCASE dex mnemonic — `.name.startsWith("PACKED_SWITCH")` never matches, compare enum constants; Morphe MutableMethod exposes NO `registerCount` — read `implementation?.registerCount` from the ORIGINAL iface.Method; `preflightSmali(smali, N)`'s N = expected compiled instruction count, NOT registers |
| **PromoAudit (dev5, Dec 2026)** | official-advert renderer `Ll/hqf;` (`Ll/lrf;` 7.5.7) = ONLY class with const-string `"advert_ok_"` (cardinality 1), render voided at STABLE shape `(Act,ViewGroup)V` instance (NOT by override name); cu0 decor-banner float manager `Ll/cu0;` (`Ll/eu0;` 7.5.7) = combination `"_"-banner literal + static no-arg method returning OWN type (singleton) + calls ViewGroup.addView` (literal alone NOT unique — ~70 classes contain `_banner_`), render sink = instance void (app-ref)V whose body calls ViewGroup.addView → return-void kills ALL poster sites (g50/gaf/mc4/tw3/CoreBusinessServiceIml) at once; pop-queue display gate = same zng class (popQueue key), instance `Z`-returning 2-param (app-ref,boolean) method → return-false (kills 11 DIRECT y0h.a.f() bypass enqueuers that skipped the n/o voids; z0h.f queue must NOT be voided — mixed functional items, false-return drains it); see-purchase-guide = rcf class (`Ll/vdf;` 7.5.7) ALREADY resolves in resolveDialogs (anchor `p_no_match_see_purchase_guide_view`, card 2 with OmsDialog), case-1 guard via standard index-0 template in DialogCleanupPatch (old check-cast-scan detection was the §20 pending failure — DELETED, do not restore) |
| Push poster (`c0j0`) | `string("bundle_from_notification")` + static `(PushMessage,PendingIntent,Intent,Action,Action)V` shape |
| Buzz prolong (`i4x`) | `string("buzzProlong")` in a `()I` method (INLINED constant — gotcha #18, not fieldAccess) |
| Mock-location flag (`nr5`) | UNIQUE `methodCall(Location.isFromMockProvider()Z)`; resolved pre-gate |
| Location upload gate | stable `core/api/c` `(Location)V` + `location/a.f(DDDDDD)D` call + `const-wide 500.0` |
| GPS throttle / fake-GPS blacklist | stable `location/a` `(J,Z)V`+`currentTimeMillis` / `(Location)Z`+`const-wide 30.0`+`104.0` |
| Voice-to-text flag | `ItemMessageBase` method w/ `e_chat_message_convert_to_text_hold_press_button` → `invokeinterface ()Z` names → const-false default in `CoreBusinessServiceIml.interfaces` |
| AI companion gate | reuse `xma` resolver; `string("aiChatCompanion")` in a public static `()Z` |
| Contacts sync (`zf6`) | `string("checkContacts")` + `string("contacts_new")` + `()Z` carrying READ_CONTACTS |
| Clipboard invite (`eev`/`zq4`) | regex `tantan:.*邀请码：[A-Z|1-9]{4,}` in a `()String` method; MULTI-CLASS collector |
| MK bridge (`zv3`) | `string("checkAppInstalled")` + `(JSONObject)V` shape (`pkg_android` is in inner `zv3$c`) |
| Push tracker (`rtc0`) | `string("https://client-monitor.tantanapp.com/push?")` + static `(PushTrackData)V` |
| Xlog pull handler (`u53$d`) | inlined `string("xlog.upload")` + `(String,String,PushMessage,PushTrackData)Z` shape |
| Superlike bubbles (`ihi0`) | `string("bubble_superlike_bubble")` + `string("superlike_promotion_config")` + J-shape |
| Voice recorder (`a310`) | `RecordAnimLayout.setRecordStartTime` call + `<init>(MessagesAct)` (excludes telepathy twin `mal0`) |
| Mixed-content WebViews | ALL `WebSettings.setMixedContentMode` callers collected pre-gate; const-0 feeds forced to 1 |
| Beatles facade (`h53`) | `string("[init] context of init() is null, check it.")` + 5-param static install shape |
| Xlog uploader (`luw`) | `string("marsxlog")` + instance `(Date,String,J,*)V` shape |
| Town Tales manager (`uu7` in 7.5.4 → `Ll/p63;` in 7.5.6.1) | pre-gate shape: `fieldAccess(CasualGameButton)` + static `(Z)V` method (7.5.4 anchor was `string("/intl-live-casualGameMenu")` co-located with static `(Z)V` — string moved to shared dispatcher `c03` case 25 in 7.5.6.1; the name `uu7` was REUSED for an unrelated live-push handler, so the old class lookup silently no-ops) |
| Town Tales swipe-deck card renderer (`Ll/aan;` in 7.5.6.1 → `Ll/ibn;` in 7.5.7) | `string("e_intl_vip_churnback")` (grep-verified cardinality 1; analytics event = stable, obfuscation-immune). Kill in bind method `(View,int,VirtualCardType,FrameLayout)V` (unique signature on the class; do NOT gate by obfuscated method name). `view.setVisibility(GONE) + return-void`; 7.5.7 template is register-hardened (`const/16 v0,8; move-object/from16 v1,p1; invoke {v1,v0}; return-void` — ibn.b uses 10+ locals, p1 can exceed v15; gotcha #9). **Do NOT patch the constructor**: reading `this.b` at index 0 always returns null (field assigned at instr[4]); constructor writes at index 0 are overwritten. See Gotcha #13b. |
| 2-line likers-float banner dispatcher (`Ll/kbf;` in 7.5.6.1; 7.5.4 standalone static `O3` method GONE) | **RETIRED in 7.5.7** (§21): predicate inlined into the CoreLikers successor, resolver key removed, pill coverage at the sink below. 7.5.6.1 recipe kept for reference: instance `call(Ljava/lang/Object;)Ljava/lang/Object;` reading BOTH `CoreLikers$LikersTriggerBy.home_total_liker_float` AND `home_new_liker_float` enum `sget-object` field refs (cardinality 1). Inject case-level guard `if(this.b == 28) return Boolean.valueOf(false)` at index 0 — NEVER prepend-void the shared dispatcher (Gotcha #20: breaks other cases; `new kbf(28)` wired at `ddf:3596`). **Dec 2026 correction: this guard alone does NOT hide the pill** — see see_tips pill row. |
| **see_tips 2-line pill ("X people liked you" / "X people are online")** | relational call-edge (no obfuscated names): resolve the funnel as the ONLY class declaring fields of BOTH stable types `ProfileCardStackOpt` AND `HomeViewUSLayout` (`Ll/wdf;` in 7.5.6.1, `Ll/bff;` in 7.5.7); its unique `f0(String,String,String,I,I,Figure,D,*)V`; from that method body the sole void callee whose parameterTypes contain `Lcom/p1/mobile/putong/core/data/Figure;` outside the funnel = pill sink (`Ll/naf;->g0` 7.5.6.1, `Ll/sbf;->f0(CharSequence,String,Figure,String,D,ul)V` 7.5.7; regs=36 → ZERO-register `return-void` only, gotcha #9) → void at index 0. The sink is the ONLY code that flips the pill VISIBLE and ALL feeds converge on it — stream-level kills can't cover it; line 2 is server `FigureMessage.template` text. In `AdRemovalPatch.kt` (`seeTipsFunnel` resolver key). |
| See-anim avatar bubble (`upf0` 7.5.4 → `Ll/bcj;` 7.5.6.1 → `Ll/gdj;` 7.5.7) | 7.5.7: resolved by pre-gate anchor `seeAnimBubble` = the ONLY class field-referencing stable `MagicBubble.SEE_ANIM` (exclude MagicBubble itself — its <clinit> loads SEE_ANIM; card 1 verified). Duration method `o()I` (5000ms literal, selected by shape not name) → `const/4 v0, 0x0; return v0`. Hardcoded name lookups silently no-op every cycle (bcj is an unrelated class in 7.5.7). |

For byte-identical overloaded methods, fingerprint as one cluster. Use **bounded** `matchAll(classDef, expectedRange)` to assert expected cardinalities.

## Morphe Patcher Gotchas

Critical behaviors of Morphe v2.4.0 + plugin v2.1.0.

### 1. Fingerprint caching — never resolve inside `classDefForEach`
`matchOrNull(classDef)` caches per classDef per instance; inside a loop it returns the first cached result every iteration. **Fix:** 2-pass structure — Pass 1 iterates stable CamelCase classes only; Pass 2 resolves obfuscated fingerprints once at top-level.

### 1b. `matchOrNull(method)` cache — same trap at method granularity
First call caches; subsequent calls return the cached Match for different methods. **Fix:** once narrowed by class descriptor, skip the fingerprint and patch methods directly via `mutableClassDefBy(classDef).methods.filter { ... }.forEach { it.addInstructions(0, ...) }`.

### 2. `ApkMerger` is for App Bundles, not standalone APKs
`ApkMerger.merge()` filters by `.apk` extension and throws on standalone APKs. `PatcherResult.applyTo(apkFile)` already produces a valid patched APK in-place. Just sign after that.

### 3. jadx naming traps
- jadx renames `com.p1` → `com.p335p1`. **Always use real `com/p1/mobile/putong/...` descriptors.**
- jadx renames `Ll/<obf>;` → `Lp001l/<obf>;`. **Real DEX descriptors are `Ll/<obf>;`. Never use `p001l`.**

### 4. Class fingerprints resolve at the patcher-class level
`classFingerprint = parentFingerprint { ... }` must be a top-level `val`, not inside a function.

### 5. Performance: UnifiedClassResolver for single-pass iteration
`classDefForEach` iterates ALL ~50,000 classes. `UnifiedClassResolver` consolidates scanning into one O(n) pass. Use `classDefByOrNull` for stable CamelCase classes (O(1) via class index).

### 6. Performance: cache instruction iteration with WeakHashMap
`implementation?.instructions` iterates bytecode each time. Cache with `WeakHashMap<Method, List<Instruction>>` to prevent redundant iteration.

### 7. Performance: avoid cross-patch redundancy
Before adding a patch, check if another patchset already covers the same class/method. Common overlaps: ad removal, root detection, package enumeration, dialog suppression.

### 8. Never patch nullCheck() methods
`nullCheck()` methods cause `VerifyError` when patched — no expected register allocation; prepending breaks jump targets. **Fix:** Remove all nullCheck() patches; patch the calling code instead.

### 9. Injected smali: high parameter registers are SILENTLY DROPPED
4-bit register fields (`invoke-* {vN}`, `iget/iput` destination) only accept v0–v15. `pN` maps to high numbers in methods with many registers; Morphe silently drops the instruction → VerifyError at runtime.

**Fix:** shuttle `pN` into a low register first:
```smali
move-object/from16 v0, p2          # object param
iget-object v0, v0, Ll/ii70;->b:Ljava/lang/Object;
invoke-virtual {v0}, ...           # v0 is low → OK
```
- Internal labels only resolve at index 0. Always inject at index 0.
- Methods with `registerCount == paramCount` have NO free scratch registers. Save/restore clobbered params from fields.
- **Verify:** disassemble target method in patched APK with `tools\inspect.bat`.

### 10. Messages list cells — filter at the data level, not the view
`ConversationItemView.x0` is only dispatched for type-13 header cells — injecting GONE there is dead code for normal rows. **Fix:** filter display data at `ConversationsList.O2(List, Z)List`. Drop ONLY `fakeReceiveLikeGuideSVip` and `fakeIntlReceiveChatRequest` by EXACT convType. KEEP `fake_one_side`/`fake_one_side_no_match` and `intlSeeChatRequest`. Do NOT filter on `isFake`/`fake_id_` alone or `startsWith("fake")`.

### 11. Swipe-tab promo popups — patch the dialog CREATOR, not the content view
Likers promo dialogs built by static void methods in one obfuscated class. **Fix:** patch creators to `return-void` (match by popup-key string literal, static+void filter). Patching only the content view leaves an empty dialog frame. OMS `M()` gate alone fails in `__control` AB bucket which bypasses it.

### 12. Swipe-deck promo CARDS — filter at the consumer, not just insert points
Insert-point filters leak cards from the server-loaded list. **Fix:** consumer-side filter at `home/c.y(List)List` — the FINAL deck render transform. Rebuild list dropping `UserInfo.isVirtualCard()`. Register trap: only 5 registers — save/restore `this` and shuttle params.

### 13. Top-of-swipe-screen likers-float banner — kill the `O3` filter
Banner pipeline: `CoreLikers.P6()` → `filter(O3)` → banner view. **7.5.4 fix:** force `O3` (static, returns boxed `Boolean`) to `Boolean.FALSE`. Fingerprint traps: enum constants are `sget-object` FIELD accesses (use `fieldAccess(name=...)`); `O3`/`J7`/`K7` return boxed `Ljava/lang/Boolean;` — select by `AccessFlags.STATIC` + `returnType=="Ljava/lang/Boolean;"`.

**7.5.6.1 reality:** the standalone `O3` static method no longer exists. The predicate was folded into the SHARED `Ll/kbf;` lambda dispatcher as `call(Object)Object` packed-switch case 28 (`new kbf(28)` wired at `ddf:3596` on `CoreLikers.Q().filter(...)`). **Do NOT prepend-void the dispatcher** (Gotcha #20: breaks all other cases). **Fix:** resolve `kbf` by method+enum-field shape (instance `call(Object)Object` whose body carries `sget-object` refs to BOTH `home_total_liker_float` AND `home_new_liker_float`), inject a case-level guard at index 0: `iget v0,p0,this.b; const/16 v1,28; if-ne v0,v1, :fallthrough; return Boolean.valueOf(false); :fallthrough; nop`. All other cases fall through to the untouched original switch. See `UiCleanupPatch.kt` block starting `resolver.getUiCleanupClass("likersFloatDispatcher")`. **Dec 2026 correction:** the case-28 guard was verified encoded correctly (kbf.call regs=7, `iget v0,v5` 4-bit safe) yet the pill PERSISTED — the two-line see_tips pill has a SECOND filterless feed (`yk9(25)` raw `CoreLikers.Q()` at `ddf:3541` → `ddf.L0` count-gate without trigger check → `ddf.V` → `wdf.f0` → `Ll/naf;->g0`). The only generic kill is the SINK: void `naf.g0` (see Version-Agnostic Fingerprints see_tips row; implemented in `AdRemovalPatch.kt` via `seeTipsFunnel` call-edge navigation). **7.5.7:** the kbf dispatcher and the whole `likersFloatDispatcher` block are RETIRED (predicate inlined; `kbf` is an unrelated class now) — coverage is ONLY the sink void (`Ll/sbf;->f0`), which kills both feeds (§21).

### 13b. Reading an instance field at index 0 of `<init>` is a SILENT NO-OP
Prepending a `this.<field>` gate to a constructor is always wrong: the field is null until its `iput-object pN, p0, X->field:...` runs (typically AFTER `invoke-direct {p0}, Ljava/lang/Object;-><init>()V`). Worse: even if the guard fired and null'd the field, the constructor body immediately reassigns it, undoing the write. Real-world case: Town Tales card (`Ll/aan;`) constructor-patch silently no-op'd because `this.b` (the `Active`) is only set at instr[4]; the DEX-verify pass on the constructor looked fine (patch present) but had no effect on the rendered card. **Fix:** patch a NON-consumer method — the bind/use site — or inject AFTER the specific `iput-object` by iterating the constructor body. When a class has a single bind/render method (e.g., `Ll/aan;->b(View,int,VirtualCardType,FrameLayout)V`), use view-level suppression (`setVisibility(GONE) + return-void`) rather than field mutation.

### 14. UnifiedClassResolver early-exit cap silently dropped late-DEX classes
Early-exit at `resolvedClasses.size >= totalTargets` skipped classes late in DEX order. **Fix:** remove the early-exit; always complete the single O(n) pass. ALWAYS DEX-verify a known method in the patched APK.

### 15. `Fingerprint(filters=...)` anchors must co-occur in ONE method
Anchors in different methods → `matchOrNull()` returns null (silent no-op). **Fix:** single unique anchor → resolve class then iterate methods class-wide; or class-wide resolver combining `foundStrings` + `methodCallFull`. RemoteConfig F/s no-scratch override: delegate to provider returned by `u()` (has free scratch).

### 16. Patcher 2.4.0 / plugin 2.1.0 upgrade notes
- `Patch` is non-generic now (`Set<Patch>`, not `Set<Patch<*>>`)
- `PatcherConfig` signature changed (no `aaptBinaryPath`/`frameworkFileDirectory`/`useArsclib`)
- arsclib fork rename: `setValueAsString` → `setDataAsString`
- Signing is v2-only library-side; add `implementation("com.google.guava:guava:33.6.0-jre")`; Windows STRIP_FAST safe.

### 17. Resolver conditions must NOT embed obfuscated names
Stale obfuscated names in resolver `methodCallFull` checks = silent no-ops. **Rule:** never put an obfuscated class/method name in a resolver condition; anchor on stable strings/fields/shapes only.

**OMS "morph" server promos:** text absent from local resources = server-configured morph campaign; `M()` gate bypassed. **Fix:** void `OmsPageAct.b2()` AND `c2()` so fields stay null. Do NOT void `hn60.n` wholesale (routes verification).

### 18. Compatibility waves — APK versions, safe matching, inner-class hijacks
- `tantan-7.5.7-universal.apk` = 7.5.7 (AUTHORITATIVE — merged universal; NEVER the split base). `tantan-7.5.6.1.apk` / `tantan-7.5.4.apk` = historical reference only.
- Apply-only test passes on silent no-ops. ALWAYS DEX-verify each target method's first instructions in the patched APK.
- `match.method` THROWS; use `matchAllOrNull(classDef).orEmpty().forEach`.
- Inner-class hijack: const-string lives in both outer class and inner Runnable. Pair string anchor with target-method SHAPE check. For inner-class prefix matching: `type.removeSuffix(";") + "$"`.
- Enum constants are FIELD accesses, not method calls; compile-time String constants are INLINED to `const-string`.
- `BuilderInstruction20t` takes a `Label`, not an Int offset. Read target `Label` from mutable builder instruction.
- Build needs GitHub creds + offline: `tools\gradle.bat <task>` with `GITHUB_ACTOR`/`GITHUB_TOKEN` and `--offline`.

### 19. InlineSmaliCompiler `pN` aliases mis-count WIDE parameters
`pN`→`vN` mapping ignores that `J`/`D` occupy 2 registers; bug bites `p1+` after a wide param. **Fix:** compute ABSOLUTE registers from `registerCount` and param signature for wide-parameter methods; `pN` safe ONLY when every parameter is single-word. `preflightSmali` count assertion does NOT catch this — only post-build DEX inspection reveals wrong source register.

## 20. 7.5.6.1 migration notes — HISTORICAL (7.5.6.1 no longer supported) — mass-refactor release

7.5.6.1 (2756110) is NOT ordinary obfuscation churn. Three systemic changes:

### Systemic changes
1. **`rx.c` (RxJava Observable) was obfuscated to `Ll/vpf;`.** `rx/c.java` no longer exists. Use `Ll/vpf;->empty()Ll/vpf;` and `Ll/vpf;->just(Object)Ll/vpf;`.

2. **Previously-stable outer classes were obfuscated or deleted.** Key renames (7.5.4 → 7.5.6.1):

| old | new | note |
|-----|-----|------|
| `remote_config/RemoteConfig` | `Ll/ngi;` | getters F→k/c/s/i/h/y; long B → provider `Ll/pq2;.e(String,J)J` |
| `ab/ABManager` (api/) | `Ll/q;` | bucket read j0→`q.t(String)String` |
| `core/api/CoreProduct` | `Ll/is3;` | purchase gate Q4→`is3.S(PurchaseType)Z` static |
| `core/api/CoreLikers` | `Ll/lk3;` | `CoreLikers$a`→`Ll/kk3;`; `S6()` removed |
| `core/api/CoreSuggested` | `Ll/yom;` | only `CoreSuggested$UserInfo` keeps the name |
| `core/api/CoreIntlAffiliatePromotions` | `Ll/oh3;` | M3→`oh3.S(IntlAffiliateDiscountEntryTab)Z` |
| `home/b` | `Ll/naf;` | `home/c` gone (deck transform relocated) |
| Fox facade `ofh0` | `Ll/l7k;` | init `c(TantanApp,String)V` (exempt!) |
| Fox sender `m3m0.b` | `Ll/mmm.b(String,JsonArray,I)Z` | force true |
| GA4 `iiu0.Q()Z` | `Ll/dyq.g()I` | force 1 |
| Beatles `h53`/`luw` | `Ll/c41;` | upload `f(List,String,J,lmm)V` + push entry `a(J,String,String)V` |
| OAID `z810` | `Ll/f8e;` | init `b(TantanApp)V` |
| AppsFlyerLib | `com/appsflyer/internal/AFb1tSDK` | abstract base, concrete impl |
| FetchedAppSettingsManager | `Ll/ru6;` | fetch `a()JSONObject` static no-arg |
| AppEventsLogger | `Ll/na0;` | activateApp `b(Application,String)V` (not final) |
| AdvertisingIdClient$Info | `Ll/st;` | derive Info type from `getAdvertisingIdInfo` returnType dynamically |
| OMS gate `em60` | `Ll/ssf;` | M→`n(String,Z)Z` |
| morph router `hn60` | `Ll/btf;` | `c(Act,OMSDialogInfo)Z` |
| likers quota `gjc0` | `Ll/oth;` | quota `c()Z`, expiry `a()/b()J` |
| roaming gate `bun0` | `Ll/yan;` | `a(Act,String,String)Z` (param order changed) |
| location upload `core/api/c` | `Ll/a33;` | gate in `call(Object)V` lambda |
| location throttle `location/a.v(J,Z)V` | `location/a.h(J)V` | Z param removed |
| push poster `c0j0` | `Ll/d9l;` | `c(PushMessage,PendingIntent,Intent,Action,Action)V` |
| push tracker `rtc0` | `Ll/mb0;` | tracking Runnable `run()V` |
| telepathy gate `o3k0` | `Ll/x3r;` | `b(g6m)Z` reads TpTelepathyConv.replyLengthLimit |
| privilege `o3b` (xma) | `Ll/cs3;` | core gates survive; counts moved to `fv2.g(...)` |
| **see-anim bubble `upf0`** | `Ll/bcj;` | method `B()I` → `o()I` (duration ms — force 0). Prior `classDefByOrNull("Ll/upf0;")` was a silent no-op in 7.5.6.1. |
| **2-line likers-float `O3` static predicate** | `Ll/kbf;` case 28 (shared dispatcher; `new kbf(28)` wired at `ddf:3596`) | Standalone static method GONE; must do case-level guard (return Boolean.FALSE for `b==28`) at index 0 of `call(Object)Object`. Never prepend-void the dispatcher (Gotcha #20). Guard only starves the bcj feed — the pill itself dies at the sink `Ll/naf;->g0` (AdRemovalPatch seeTipsFunnel; the second feed `yk9(25)`→`ddf.L0` has no trigger check). |
| **Town Tales card renderer (new class, was implicit in 7.5.4)** | `Ll/aan;` | Anchor on stable `string("e_intl_vip_churnback")`. Kill in bind method, NOT the constructor — see Gotcha #13b. |
| **maps loader `DynamiteModule`** | `Ll/s15;` (was stable `com/google/android/gms/dynamite/DynamiteModule`) | **EMPTY-MAP BREAK (Nov 2026 fix):** loader obfuscated, so the gmsClasses prefix whitelist (`resolveGms` in `PatchUtils.kt`) never collected it and its two `"com.google.android.gms"` package literals (provider-equals gate `s15.e(Context)Z` instr ~33; `createPackageContext` in `s15.h(Context)Ll/jar;` instr ~10) stayed pointed at the real Play Services package → `maps_dynamite` resolution fails, exception swallowed downstream → gray map, no crash. New collector `resolveDynamite(foundStrings, methodCallFull, classDef)` (relational: exact `"com.google.android.gms"` literal + a `chimera`/`dynamite` marker string + `.resolveContentProvider`/`.createPackageContext` call) feeds `getDynamiteClasses()`; `gmsCompatibilityPatch` rewrites ONLY the exact package literal (authority `com.google.android.gms.chimera`, descriptor/binder-interface strings like `IDynamiteLoader` and class names like `DynamiteLoaderImpl` are intentionally NOT rewritten — MicroG registers those under the same names). `dynamiteClasses` anchors added to `gmsTargetStrings`. Prints `ANCHOR DRIFT WARNING` if 0 classes resolve (§20.4). DEX-verified: `Ll/s15;->e` and `Ll/s15;->h` both contain `const-string "app.revanced.android.gms"` in the patched APK. |

3. **Method bodies extracted into shared synthetic lambda dispatchers** (`ej7`, `tq3`, `uu3`, `kbf`, `sga`, `c03`, `edf`, `lrd`, `c22`, `h0e`, `z31`, `zic`, `a14`, `z0`, `te3`, `m1`…). These multiplex UNRELATED features via `packed-switch`/`call(Object)` cases. **Never prepend-void a shared dispatcher** — it breaks other cases. Re-anchor on the dedicated downstream method or do case-level surgery.

### Name-reuse hazard
`zw3, ih9, ytb, o71, hcj, rrn, liq, rcp, uu7, zx6, j5k` STILL EXIST in 7.5.6.1 but are UNRELATED classes. Hardcoded `classDefByOrNull` on them silently no-ops. Always resolve by anchor + shape.

**Verified identity corrections:** `yom` is NOT CoreSuggested; real successor is **`ev3`** (`CoreModule.c.U`). `tbg` is NOT `ii70` — generic **Pair**. `ae9` is EMPTY (Ultra upgrade is **`zi3`**); `ysa` is Google **Tink protobuf** (dead upstream). `CoreSuggested$UserInfo` and `CoreLikers$LikersTriggerBy` enum are STABLE.

### Restored & pending (summary)
**Restored:** RemoteConfig, ABTest, Analytics, Location, Premium purchase gate, roaming gate, theme unlock, Privacy, Messaging telepathy gate, OMS morph router, Push Filter, Search Discovery, GMS, Live Streaming, Premium tier/privilege core, Settings, counters, fake-conversation filter, persistence choke, likers/banner/bubble, premium secondary, ad binds, typing, voice 60s cap, loveBuzz, buzzProlong/pinChat/aiChatAdvice, see-anim bubble, icebreak limit, Town Tales swipe-deck card (`Ll/aan;` via `e_intl_vip_churnback` anchor, killed in bind method per Gotcha #13b), 2-line likers-float banner (`Ll/kbf;` case-28 dispatcher guard per Gotcha #13 + SINK-void `Ll/naf;->g0` via `seeTipsFunnel` call-edge in AdRemovalPatch — guard alone was insufficient), conversation promo filter for `local_instant_chat_guide` "smile / She'd like to chat with you" item, messages-tab `intlSeeChatRequest` display fix (kept — was being dropped), **PromoAudit dev5: see-purchase-guide `rcf` case-1 guard (DialogCleanup; replaces deleted broken check-cast scan), official-advert `Ll/hqf;->b` void, decor-banner float `Ll/cu0;->e` void (kills all cu0 posters), pop-queue display gate `Ll/zng;->m` return-false (kills 11 direct-enqueue bypasses)**.

**Pending (deferred — shared-dispatcher case surgery HIGH risk or un-restorable upstream):**
- Deck insert filters (`tq3`/`uu3` shared cases): `tq3.a(Object)` merges real users and promo cards in one loop — no safe stable sink; case-guard would break deck refresh. Old consumer backstop GONE. STILL PENDING by decision (swipe-function risk).
- aiChatCompanion (`j4e.o`): count branch targets TOAST/failure path; recipe inapplicable.
- Experimental voice-to-text 7a: anchor string GONE; no client-side gate found (server-gated).
- Experimental voice-to-text 7a: anchor string GONE; no client-side gate found (server-gated).
- Already dead in 7.5.4: meetEntranceBanner, suggestedUsersBanner, meetNewLikersData, serverDataFlagSetter/newLikesFlagSetter, mb90, coreData, secretCrush; ChatPartnerConfig messageLimit + PlatinumPinChat getLevel removed upstream.

### In-place branch recipe correction
`if-gtz`/`if-lez` are SINGLE-register conditions = format **21t** (`BuilderInstruction21t`), NOT 22t. 22t is two-register `if-lt`/`if-gt`. Casting if-gtz to `BuilderInstruction22t` silently fails → 0 edits. Use `BuilderInstruction21t.target` + `replaceInstruction(i, BuilderInstruction20t(Opcode.GOTO_16, target))`.

### Update-resilient anchoring
Mass-refactor fragility is fixed by making anchors **relational** (follow call edges) not **co-locational**:
1. **Reverse-call-graph navigation** — index callee→callers, BFS from stable sink to gating method.
2. **Instruction-filter chains with OR + allowed gaps** — tolerates insertion/reordering.
3. **Framework-superclass / manifest / resource seeds** as stable entry points.
4. **CI zero-match reporting** — run resolver per new APK, flag anchors resolving 0 matches.
5. **Shared dispatchers:** anchor on unique downstream callee or call-site discriminator, never the shared class.

**Verification rule:** the apply-only test passes on silent no-ops. ALWAYS DEX-verify each target method's first instructions in `tantan-premium-unlocked.apk` (`tools\inspect.bat`). Modified-class count: **625** (final wave).

## 21. 7.5.7 migration notes (Dec 2026) — HISTORICAL (7.5.7 no longer supported)

dev6 ports every patchset 7.5.6.1 (2756110) → 7.5.7 (2757010). Target APK is `tantan-7.5.7-universal.apk` (merged via `:patches:mergeSplits` — the split base has **zero lib/ entries**, patching it alone ships a broken app). Signing cert unchanged (`7c5d634c…`), GMS spoof constants still valid.

### Systemic renames (named constants in `Constants.kt`)
1. **Rx Observable `Ll/vpf;` → `Ll/zqf;`** — all sites use `RX_TYPE` (smali templates interpolate `$RX_TYPE`, which ALREADY ends in `;` — writing `$RX_TYPE;->just` produces `;;` and the InlineSmaliCompiler throws lexer errors). `Ll/vpf;` in 7.5.7 is a **Jetty/SLF4J HTTP helper** — descriptor presence ≠ identity.
2. **`CoreLikers$LikersTriggerBy` reverted to its stable DEX name** — `LIKERS_TRIGGER` constant (`Lcom/p1/mobile/putong/core/api/CoreLikers\$LikersTriggerBy;` — the `\$` escape is mandatory in Kotlin literals). Was `Ll/kk3;` in 7.5.6.1; `kk3` is now a synthetic lambda. The enum NESTED name is stable even though the OUTER CoreLikers class remains obfuscated (no `core/api/CoreLikers.java` in the 7.5.7 tree).
3. Bubble base `Ll/sgj;` → `Ll/whj;` (documentation only — every kill is shape-anchored).

### Verified rename map (relational anchors; ALL DEX-verified in the dev6 build)
| Feature | 7.5.6.1 | 7.5.7 | Kill |
|---|---|---|---|
| pop-queue | `zng` | `Ll/cpg;` | enqueues m/o → return-void; display gate **j(whj,Z)Z** → return-false |
| growth-push runner | `c22` | `Ll/e22;` | run() case-1 guard (regs=17, /from16 p0 shuttle) |
| matched-text float | `db0` | `Ll/fb0;` | run() case-11 guard (0xb) |
| home coordinator | `ddf` | `Ll/hef;` | static d0(hef,xcg)V → return-void (2500ms float; const-wide literal anchor, not name) |
| match-float poster | `nr6` | `Ll/qr6;` | f(Act,User,I,Z)V → return-void |
| match-anim runner | `hm2` | `Ll/jm2;` | run() case>=3 guard (KEEP media-picker cases 0-2) |
| sweep anon Runnable | `mg9` | `Ll/ng9;` | run() → return-void (anonymous `new Runnable` inside og9; jadx gives it NO .java file but it exists in DEX — grep the tree alone will miss it) |
| official-advert renderer | `hqf` | `Ll/lrf;` | b(Act,ViewGroup)V → return-void (calls super.mh9.b) |
| decor-banner float host | `cu0` | `Ll/eu0;` | e(vt0)V addView render → return-void (relational collector — cu0 never identified by name; println the resolved type in logs) |
| see-purchase-guide dispatcher | `rcf` | `Ll/vdf;` | call() case-1 guard (case constants 1/11/≥3 UNCHANGED in 7.5.7) |
| Dynamite loader | `s15` | `Ll/u15;` | e(Context)Z + h(Context) package literals rewritten (chimera/IDynamiteLoader strings intentionally kept) |
| seeTips funnel | `wdf` | `Ll/bff;` | seeTipsFunnel resolver (dual stable field types) |
| pill sink | `naf.g0` | `Ll/sbf;->f0` | return-void index 0 (regs=36 → zero-register return only) |
| see-anim bubble | `bcj` | `Ll/gdj;` | o()I duration → const/4 0; NEW pre-gate anchor `seeAnimBubble` = the ONLY class field-referencing `MagicBubble.SEE_ANIM` (card 1 — MUST exclude MagicBubble itself, its <clinit> loads SEE_ANIM and wins first-match otherwise; a duration-method drift warning catches the rest) |
| fake-match page | `p9d` | `Ll/wad;` | void ONLY the PRIVATE a(Object)V helper — `call(Object)V` carries the anchor string but is a 945-instruction packed-switch dispatcher (gotcha #20); never string-co-locate the method pick |
| NewMeet 99+ badge | `zxe` | `Ll/dze;` | badge GONE injected before BOTH NewMeetTabItemView check-casts in l(TabLayout$a,I)V; **R.id.num_badge_tv = 0x7f0a1b75** (0x7f0a1b5a in 7.5.6.1 — resource ids shift every version, re-derive from `resources/res/values/public.xml`) |
| see-entry card | `a0a` | `Ll/x0a;` | ()CharSequence getters → "" via NEW pre-gate anchor `seeEntryCard` = unique (int,int,User)→Pair + >=2 CharSequence getters (stable types; a0a is BottomSheetBehavior.a in 7.5.7) |
| Town Tales renderer | `aan` | `Ll/ibn;` | bind b(View,int,VirtualCardType,FrameLayout)V → GONE+return; template now register-hardened (`move-object/from16 v1, p1` shuttle, 4 instructions, preflight count 4) |
| premium xma/src0/qgl0 | `cs3`/`uii old`/`tbn old` | `Ll/fs3;`/`Ll/uii;`/`Ll/tbn;` | stable-string anchors, resolver picks the rename |

### Descriptor-reuse traps (present in 7.5.7 DEX as STRINGS but unrelated classes)
`vpf` (Jetty), `kk3`/`lk3`/`e03` (synthetic lambdas), `ddf` (VerifyCode), `a0a` (BottomSheetBehavior.a), `zxe` (view extends x8n), `s15` (3-int struct), `bcj`/`p9d`/`zx6`/`kbf` (retired features' old names now hijacked). Raw DEX string probes MISLEAD — verify by anchor string/method shape in `tantan-decompiled-7.5.7/` before trusting any name swap.

### Blocks RETIRED in 7.5.7 (with reasons)
- **likersFloatDispatcher / kbf case-28 guard** + resolver key: predicate inlined into the CoreLikers successor; pill coverage entirely at the `sbf.f0` sink (kills BOTH feeds incl. the raw Q() bypass).
- **seeAnimBubbleV / seeAnimBubbleM1** resolvers + both UiCleanup blocks: hef exposes NO (LikersTriggerBy)-parameter builder (INTL_SEE_ANIM_BUBBLE appears only as inline `gdjVar.h = CorePopLevel.INTL_SEE_ANIM_BUBBLE` assignments); covered by gdj.o→0 + cpg voids.
- **PremiumUnlock ddf.m1 (TriggerBy)Z block**: same (ddf is VerifyCode; no builder).
- **AdRemoval zx6 subtitle kill**: redundant — the rows never render (CONVERSATION_PROMO_FILTER drops intlSeeChatRequest + fake_conversation ids; y93 kills local_instant_chat_guide creation at source; CONVERSATION_CELL_HIDE backstop).
- Deck-insert filters (`tq3`/`uu3`) remain **PENDING** per §20 (swipe-break risk); Town Tales handled by the renderer GONE-kill.

### Tooling notes (dev6)
- `tools\inspect.bat --heads <class> <method> [<class> <method> ...]`: single-load batch dump of the first 6 instructions per pair — use for full kill sweeps. The positional `"" 0` empty-filter mode dumps only the FIRST TWO methods.
- jadx 1.5.6 (`jadx-1.5.6/bin/jadx.bat`): `--no-input-for-variables` is NOT a valid flag; plain `-d <out> <apk>` reproduces the `sources/` + `resources/` convention; nonzero exit whenever any class errors (366 errors normal, output complete).
- Rebuild after ANY resolver change and check the log for `ANCHOR DRIFT WARNING` lines — every re-anchored block now prints one on 0-resolution (AGENTS §20.4 reporting rule); several silent no-ops were caught this way during dev6 (e.g. MagicBubble self-match, wad dispatcher co-location).

**Verification record (dev6):** 16/16 patches OK, **643** changed classes (the 646→643 delta = 3 hijacked-name classes the retired blocks used to no-op-patch), zero ANCHOR DRIFT; every kill above confirmed first-instruction in the patched DEX.

## 22. 7.5.8 migration notes (Dec 2026) — 7.5.8 = only supported version

dev7 ports every patchset 7.5.7 (2757010) → 7.5.8 (2758010). Target APK is `tantan-7.5.8-universal.apk` (merged via `:patches:mergeSplits` — the split base has **zero lib/ entries**, patching it alone ships a broken app). Signing cert unchanged (`7c5d634c…`), GMS spoof constants still valid.

### Stability summary
7.5.8 is a **stable release** with NO systemic renames. This is the simplest migration since the project began — every obfuscated class name, anchor string, case constant, resource ID, and register count from 7.5.7 carried forward unchanged.

### Named constants (unchanged)
- `RX_TYPE` = `"Ll/zqf;"` — still Rx Observable (vpf continues to drift: Jetty helper in 7.5.7 → Alibaba OSS utility in 7.5.8)
- `LIKERS_TRIGGER` = `"Lcom/p1/mobile/putong/core/api/CoreLikers\$LikersTriggerBy;"` — stable nested enum name, 8 constants unchanged
- Signature hash `7c5d634c27841a5318a5bf47300e4415bee8011e009c74230b9aebca994d30c7` — unchanged
- Badge `R.id.num_badge_tv` = `0x7f0a1b75` — unchanged from 7.5.7

### Verified rename map (ALL DEX-verified in the dev7 build)
| Feature | 7.5.7 | 7.5.8 | Status |
|---|---|---|---|
| pop-queue | `Ll/cpg;` | `Ll/cpg;` | SAME |
| growth-push runner | `Ll/e22;` | `Ll/e22;` | SAME |
| matched-float dispatcher | `Ll/fb0;` | `Ll/fb0;` | SAME (expanded to 28 cases; case-11 guard still valid) |
| home coordinator | `Ll/hef;` | `Ll/hef;` | SAME |
| match-float poster | `Ll/qr6;` | `Ll/qr6;` | SAME |
| match-anim runner | `Ll/jm2;` | `Ll/jm2;` | SAME |
| sweep anon Runnable | `Ll/ng9;` | `Ll/ng9;` | SAME (anonymous inner class in og9; jadx inlines it) |
| official-advert renderer | `Ll/lrf;` | `Ll/lrf;` | SAME |
| decor-banner float host | `Ll/eu0;` | `Ll/eu0;` | SAME |
| see-purchase-guide dispatcher | `Ll/vdf;` | `Ll/vdf;` | SAME |
| Dynamite loader | `Ll/u15;` | `Ll/u15;` | SAME |
| pill sink | `Ll/sbf;` | `Ll/sbf;` | SAME |
| seeTips funnel | `Ll/bff;` | `Ll/bff;` | SAME |
| see-anim bubble | `Ll/gdj;` | `Ll/gdj;` | SAME |
| fake-match page | `Ll/wad;` | `Ll/wad;` | SAME |
| NewMeet badge binder | `Ll/dze;` | `Ll/dze;` | SAME (relational resolver; badge GONE at 2 cast sites) |
| see-entry card | `Ll/x0a;` | `Ll/x0a;` | SAME |
| Town Tales renderer | `Ll/ibn;` | `Ll/ibn;` | SAME |
| premium xma | `Ll/fs3;` | `Ll/fs3;` | SAME |
| premium src0 | `Ll/uii;` | `Ll/uii;` | SAME |
| premium qgl0 | `Ll/tbn;` | `Ll/tbn;` | SAME |

### Case constants (all unchanged)
- Growth-push runner (`e22.run`): case 1 guard
- Matched-float dispatcher (`fb0.run`): case 11 (0xb) guard
- Match-anim runner (`jm2.run`): case >= 3 guard
- See-purchase-guide dispatcher (`vdf.call`): case 1 guard

### Anchor strings (all 13 verified present at expected cardinalities)
All anchor strings from §21 verified present in 7.5.8. Notable: `realShowBubble` remains a concatenated literal (`"realShowBubble realshow "`), `bubble_superlike_bubble` has cardinality 7 (resolved by compound anchor with `superlike_promotion_config` + J-shape).

### Pending blocks (carried forward, unchanged)
- Deck-insert filters (`tq3`/`uu3`): **PARTIALLY RESOLVED** — empty virtual card filter implemented at `hef.z0` (instruction [28], 21 smali instructions). Filters 7 unmapped VirtualCardTypes (Unknown, SeeSuggestCard, FreeBoostIntroCard, FakeTimeLimit, OnlineMatchChatBootCard, OneMatchGuideCard, GreetGuideCard) that render as empty FrameLayouts. Full deck-insert filter (tq3/uu3 case surgery) still PENDING due to swipe-break risk.
- aiChatCompanion: still unresolvable
- Experimental voice-to-text: still server-gated

### Tooling notes (dev7)
- jadx 1.5.6: 365 decompile errors (normal, output complete)
- `tools\inspect.bat --heads`: batch first-instruction dump works identically

**Verification record (dev7):** 16/16 patches OK, **643** changed classes, zero ANCHOR DRIFT; every kill confirmed first-instruction in the patched DEX.

## Performance Optimizations

Runtime and patch-time performance fixes landed in commit `47d8117`. Keep these invariants when editing the affected files.

1. **Conversation list promo filter** (`AdRemovalPatch.kt`, `CONVERSATION_PROMO_FILTER`): single pass with lazy `ArrayList` allocation; cached `List.size()` before the loop; eliminated redundant `List.get()` (2×→1×) and string comparisons. ~40-50% less overhead when promo cells present. Do not revert to eager allocation or repeated `get()`.

2. **Messaging refresh intervals** (`MessagingPatch.kt`): `conversationRefreshObsInterval` 5s→30s (`RETURN_INT_30`), `conversationListRefreshInterval` 10s→60s (`RETURN_INT_60`). Reduces main-thread jank, battery drain, network usage. Keep these constants; do not restore the 5s/10s values.

3. **UnifiedClassResolver collection reuse** (`PatchUtils.kt`): 7 mutable sets moved to instance fields, `clear()` each iteration — eliminates ~350,000 `HashSet` allocations per resolution pass. Patch-time only (not runtime). Reuse the instance fields; do not re-declare locals inside the loop.

4. **Anchor gate position** (`PatchUtils.kt`): the anchor gate (`if foundStrings.isEmpty() && foundFields.isEmpty() && foundMethods.isEmpty() && !hasCoreEventLoggerRef return@classDefForEach`) MUST run AFTER all pre-gate checks (mixed-content ~line 326, location-upload ~line 334, `voiceRecord` ~line 363, `typingIndicator`, `beatlesUpload`, `typingSink`, `meTabPager`, `affiliatePromotions`). Pre-gate checks resolve anchorless classes (no anchor strings) that would otherwise be dropped. Moving the gate before them causes silent no-ops (`PatchVerificationTest` catches this as "patched 0" failures).

5. **Swipe deck filter**: confirmed already optimal — O(1) per card via `uu3` case-0 surgery, no allocation. No change needed; do not add per-card allocation.

## Fable Method
Before any non-trivial backend task, apply the fable-method loop; for tasks that will run unattended or fan out subagents, use fable-loop. After completing substantive work, or whenever any agent/tool claims work is done, run a fable-judge pass before presenting it as finished.

## 23. 7.5.9 migration notes (Dec 2026) — 7.5.9 = only supported version

dev8 ports every patchset 7.5.8 (2758010) → 7.5.9 (2759010). Target APK is `tantan-7.5.9-universal.apk` (merged via `:patches:mergeSplits` — the split base has **zero lib/ entries**, patching it alone ships a broken app). Signing cert unchanged (`7c5d634c…`), GMS spoof constants still valid.

### Stability summary
7.5.9 is a **mass-rename release** — 20 of 22 obfuscated class names from 7.5.8 were reused for unrelated classes. All relational anchors (stable strings, field types, method shapes) auto-adapted via the UnifiedClassResolver. Only hardcoded embedded references required manual update.

### Named constants (changed)
- `RX_TYPE` = `"Ll/atf;"` (was `"Ll/zqf;"` in 7.5.8 — zqf is now ODiamondFakeMatchAct)
- `LIKERS_TRIGGER` = `"Lcom/p1/mobile/putong/core/api/CoreLikers\$LikersTriggerBy;"` — UNCHANGED
- Signature hash `7c5d634c27841a5318a5bf47300e4415bee8011e009c74230b9aebca994d30c7` — UNCHANGED
- Badge `R.id.num_badge_tv` = `0x7f0a1b87` (was `0x7f0a1b75` in 7.5.8, shifted +0x12)

### Verified rename map (ALL DEX-verified in the dev8 build)
| Feature | 7.5.8 | 7.5.9 | Status |
|---|---|---|---|
| pop-queue | `Ll/cpg;` | `Ll/crg;` | RENAMED |
| growth-push runner | `Ll/e22;` | `Ll/e22;` | SAME |
| matched-float dispatcher | `Ll/fb0;` | `Ll/eb0;` | RENAMED |
| home coordinator | `Ll/hef;` | `Ll/lgf;` | RENAMED |
| match-float poster | `Ll/qr6;` | `Ll/gt6;` | RENAMED |
| match-anim runner | `Ll/jm2;` | `Ll/mm2;` | RENAMED |
| sweep anon Runnable | `Ll/ng9;` | `Ll/ci9;` | RENAMED (generic sweep) |
| official-advert renderer | `Ll/lrf;` | `Ll/ltf;` | RENAMED |
| decor-banner float host | `Ll/eu0;` | `Ll/fu0;` | RENAMED |
| see-purchase-guide dispatcher | `Ll/vdf;` | `Ll/xff;` | RENAMED |
| Dynamite loader | `Ll/u15;` | `Ll/x15;` | RENAMED |
| pill sink | `Ll/sbf;` | `Ll/rdf;` | RENAMED |
| seeTips funnel | `Ll/bff;` | `Ll/dhf;` | RENAMED |
| see-anim bubble | `Ll/gdj;` | `Ll/mfj;` | RENAMED |
| fake-match page | `Ll/wad;` | `Ll/tcd;` | RENAMED |
| NewMeet badge binder | `Ll/dze;` | `Ll/wxe;` | RENAMED |
| see-entry card | `Ll/x0a;` | `Ll/n2a;` | RENAMED |
| Town Tales renderer | `Ll/ibn;` | `Ll/edn;` | RENAMED |
| premium xma | `Ll/fs3;` | `Ll/js3;` | RENAMED |
| premium src0 | `Ll/uii;` | `Ll/uki;` | RENAMED |
| premium qgl0 | `Ll/tbn;` | `Ll/pdn;` | RENAMED |

### Embedded code reference updates
| Reference | 7.5.8 | 7.5.9 | File |
|---|---|---|---|
| RX_TYPE | `Ll/zqf;` | `Ll/atf;` | Constants.kt:31 |
| VirtualCardType int-map | `Ll/yef;->a:[I` | `Ll/ahf;->a:[I` | AdRemovalPatch.kt:1295 |
| deck populate call edge | `Ll/x34;->r` | `Ll/x34;->r` | AdRemovalPatch.kt:1277 (SAME) |
| repeatSuggestedCard template | `Ll/uu3;->b:I`/`->f` | `Ll/uu3;->b:I`/`->f` | DialogCleanupPatch.kt:309-311 (SAME) |
| premiumAnchorMethods | `hkd0.b/d/e/j`, `mv6.S0`, `gxe0.G` | `mv6.a` (hkd0/gxe0 removed) | PatchUtils.kt:222-223 |
| badge R.id | `0x7f0a1b75` | `0x7f0a1b87` | UiCleanupPatch.kt:810 |

### Liked-you popup renames
| Popup | 7.5.8 | 7.5.9 |
|---|---|---|
| new-like notification gate | `Ll/c9f;` | `Ll/fcf;` |
| offline popup creator | `Ll/ej7;` | `Ll/wk7;` |
| SVIP see-recover gate | `Ll/z6l;` | `Ll/hal;` |

### Anchor string verification
45 of 47 anchor strings verified present at expected cardinalities. 2 strings MISSING (already dead — removed from active patches in 7.3.3):
- `if_auto_order` — was in src0 premium; removed in 7.3.3
- `users/{userId}` — was in pib server refresh; removed in 7.3.3 (URL format changed to concatenation)

### Case constants (all unchanged)
- Growth-push runner (`e22.run`): case 1 guard
- Matched-float dispatcher (`eb0.run`): case 11 (0xb) guard
- Match-anim runner (`mm2.run`): case >= 3 guard
- See-purchase-guide dispatcher (`xff.call`): case 1 guard

### Pending blocks (carried forward, unchanged)
- Deck-insert filters (`tq3`/`uu3`): PARTIALLY RESOLVED — empty virtual card filter at `hef.z0` in 7.5.8; z0 method not found in `lgf` (7.5.9 home coordinator). 1 expected ANCHOR DRIFT WARNING.
- aiChatCompanion: still unresolvable
- Experimental voice-to-text: still server-gated

**Verification record (dev8):** 16/16 patches OK, **643** changed classes, 1 expected drift warning (deckVirtualCardFilter z0), all kills DEX-confirmed first-instruction in the patched APK.