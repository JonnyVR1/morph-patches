# Morph Patches

## Overview
Custom Morphe bytecode patches for Tantan Android (international version). Patches are bundled as `.mpp` files and applied directly to the APK via [Morphe Manager](https://github.com/MorpheApp).

## Installation (Morphe Manager)
Add this repo as a patch bundle source in Morphe Manager using:
```
https://raw.githubusercontent.com/JonnyVR1/morph-patches/main/patches-bundle.json
```

## Version Compatibility
| App | Package | Version | Version Code |
|-----|---------|---------|-------------|
| Tantan | `com.tantantribe.tribe` | 7.5.9 | 2759010 |

## Patches (16 total)

| Patch | Description |
|-------|-------------|
| Premium Unlock | Tier status, privilege gates, subscription validation, daily limits, ad removal, boost count, search filters, VIP badge, O-Diamond, purchase gate, swipe rate limit |
| Privacy Controls | Hide from nearby, visitor footprint, mysterious mode, nearby people privileges |
| Messaging Enhancement | Message limits, pin chat, voice/video calls, typing indicator, visitor limits, buzz toggles, telepathy reply-length, voice 60s cap |
| Analytics Disable | FoxStatistics, Fox uploaders, OAID, GAID, OneID, GA4, FB auto-events, push tracking, xlog, Beatles, Firebase Sessions, AppsFlyer, CleverTap |
| Dialog Cleanup | OMS gate, creator-level backstops, recall-match popup, UX questionnaire, post-swipe suggesters |
| GMS Compatibility | Signature spoofing, Maps auth header injection, Morph MicroG 8.x (`app.morphe.android.gms`) support, GMS availability bypass |
| Ad Removal | Nav bar banners, native feed ads, live streaming ads, floating promo popups, Town Tales casual-game promo, conversation-list fake promo cells, 2-line liked-you pill, official-advert, decor-banner floats |
| Privacy Enhancement | Root/emulator detection bypass, ShuMeng SDK block, package enumeration prevention, screenshot warning, contacts upload block, clipboard invite reads, MK bridge app enumeration, WebView mixed-content hardening |
| Location Enhancement | Distance gate, GPS re-fetch throttle, mock-location flag zero |
| Push Notification Filter | Single posting choke point, keep/block lists by intent |
| Experimental Unlock (OPT-IN) | Voice-to-text flag, buzz prolong count, AI chat companion gate, fake-GPS blacklist |
| UI Cleanup | Guides, banners, stickers, decorations, AI prompts, superlike upsell bubbles, 2-line likers-float banner, see-anim avatar bubble, NewMeet 99+ badge |
| AB Test Override | A/B bucket overrides via q.t j0 map |
| Remote Config Override | Config overrides via provider hooks |
| Search Discovery | Search/discovery enhancements |
| Live Streaming | Live streaming features |

> A full, authoritative patch listing is auto-generated in [`patches-list.json`](./patches-list.json).

## Building

### Prerequisites
- Java 17+
- GitHub credentials (for offline Gradle cache)

### Build Commands
```bash
# Build the patch bundle with DEX bytecode and metadata (RECOMMENDED)
tools\gradle.bat :patches:repackMppWithPatchList

# Local patch test (applies patches to target APK)
tools\gradle.bat :patches:patchApk
# Output: tantan-premium-unlocked.apk

# Run tests
tools\gradle.bat :patches:test
```

### Target APK
The target is `tantan-7.5.9-universal.apk` (merged universal from splits). The split base alone has no `lib/` entries — patching it alone ships a broken app. Merge with:
```bash
tools\gradle.bat :patches:mergeSplits -PmergeIn=tantan-7.5.9-splits -PmergeOut=tantan-7.5.9-universal.apk
```

## Project Structure
```
morph-patches/
├── patches/
│   ├── src/main/java/
│   │   ├── app/morphe/
│   │   │   ├── PatcherMain.kt        # CLI entry point
│   │   │   └── PatchRegistry.kt      # Patch collection (16 patches)
│   │   └── com/p1/mobile/putong/data/   # Tantan patches
│   │       ├── Constants.kt          # Version targets, type constants
│   │       ├── PatchUtils.kt         # Unified class resolver
│   │       ├── PremiumUnlockPatch.kt
│   │       ├── AdRemovalPatch.kt
│   │       ├── UiCleanupPatch.kt
│   │       └── ...                   # 13 more patch files
│   └── build.gradle.kts
├── patches-bundle.json               # Morphe Manager bundle metadata
├── patches-list.json                 # Auto-generated patch listing
├── AGENTS.md                         # Technical reference (anchors, gotchas)
└── README.md
```
