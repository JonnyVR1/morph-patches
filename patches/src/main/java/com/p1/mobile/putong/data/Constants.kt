package com.p1.mobile.putong.data

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility

/**
 * Actual package name of the installed Tantan app, as reported in its
 * AndroidManifest.xml (`package="com.tantantribe.tribe"`).
 *
 * Note: decompilers (e.g. jadx) rename the real `com.p1` segment to `com.p335p1`
 * to avoid Java identifier collisions with generated code. The actual app package
 * name is `com.tantantribe.tribe`, but the internal dex class names remain
 * `com.p1.mobile.putong.data.*`, which is what must be used for class-name string
 * matching against the target APK's dex files.
 */
internal const val TANTAN_PACKAGE_NAME = "com.tantantribe.tribe"

/** Real dex class name of `Settings`, matching the actual APK bytecode (not the decompiler's renamed package). */
internal const val TANTAN_SETTINGS_CLASS = "Lcom/p1/mobile/putong/data/Settings;"

/** Real dex class name of `User`, matching the actual APK bytecode (not the decompiler's renamed package). */
internal const val TANTAN_USER_CLASS = "Lcom/p1/mobile/putong/data/User;"

/**
 * Dex type of the Rx Observable/Single. Renamed each major refactor:
 * `Lrx/c;` (7.5.4) -> `Ll/vpf;` (7.5.6.1) -> `Ll/zqf;` (7.5.7, 7.5.8) -> `Ll/atf;` (7.5.9).
 * Old names get REUSED for unrelated classes in later releases (zqf is ODiamondFakeMatchAct
 * in 7.5.9), so never trust descriptor presence alone as identity proof.
 */
internal const val RX_TYPE = "Ll/atf;"

/**
 * Dex descriptor of the `CoreLikers.LikersTriggerBy` enum. Stable in 7.5.4, 7.5.7, and 7.5.8;
 * obfuscated to `Ll/kk3;` in 7.5.6.1 (kk3 itself was reused by a synthetic lambda in 7.5.7+).
 * Note the `\$` escape: Kotlin string templates would otherwise swallow `$LikersTriggerBy`.
 */
internal const val LIKERS_TRIGGER = "Lcom/p1/mobile/putong/core/api/CoreLikers\$LikersTriggerBy;"

/**
 * Shared compatibility declaration for all Tantan patches.
 *
 * Targets the specific Tantan version we're currently working with.
 */
internal val tantanCompatibility = Compatibility(
    name = "Tantan",
    packageName = TANTAN_PACKAGE_NAME,
    description = "Tantan - Global Dating App",
    apkFileType = ApkFileType.APK_REQUIRED,
    signatures = setOf(
        "7c5d634c27841a5318a5bf47300e4415bee8011e009c74230b9aebca994d30c7"
    ),
    targets = listOf(
        AppTarget(
            version = "7.5.9",
            versionCode = 2759010,
            description = "Tested on 7.5.9",
        )
    )
)
