package com.p1.mobile.putong.data

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

private const val ORIGINAL_PACKAGE = "com.tantantribe.tribe"
private const val ORIGINAL_SHA1 = "715BAB0F363395FE34D187684B0EF771A9D400F0"
private const val VENDOR_GROUP_ID = "app.revanced"
private const val VENDOR_GMS_PACKAGE = "$VENDOR_GROUP_ID.android.gms"

private const val RETURN_INT_SUCCESS = """
    const/4 v0, 0x0
    return v0
"""

private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

private fun extractValueRegister(
    instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction,
    headerReg: Int,
): Int? {
    if ((instruction as? ReferenceInstruction)?.reference !is MethodReference) return null
    return when (instruction) {
        is FiveRegisterInstruction -> {
            if (instruction.registerCount < 3) return null
            val regs = listOf(
                instruction.registerC, instruction.registerD,
                instruction.registerE, instruction.registerF, instruction.registerG,
            ).take(instruction.registerCount)
            val headerIdx = regs.indexOf(headerReg)
            if (headerIdx < 0 || headerIdx >= regs.size - 1) null
            else regs[headerIdx + 1]
        }
        is RegisterRangeInstruction -> {
            if (instruction.registerCount < 3) return null
            val offset = headerReg - instruction.startRegister
            if (offset < 0 || offset >= instruction.registerCount - 1) null
            else instruction.startRegister + offset + 1
        }
        else -> null
    }
}

private val manifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element

            val providers = application.getElementsByTagName("provider")
            var alreadyDeclared = false
            for (i in 0 until providers.length) {
                val provider = providers.item(i) as Element
                val name = provider.getAttribute("android:name")
                if (name == "com.p1.mobile.putong.data.extension.signature.SignatureSpoofApplication") {
                    alreadyDeclared = true
                    break
                }
            }

            if (!alreadyDeclared) {
                val provider = document.createElement("provider")
                provider.setAttribute("android:name", "com.p1.mobile.putong.data.extension.signature.SignatureSpoofApplication")
                provider.setAttribute("android:authorities", "com.tantantribe.tribe.signatureSpoof")
                provider.setAttribute("android:exported", "false")
                provider.setAttribute("android:initOrder", "2147483647")
                application.appendChild(provider)
            }

            val metadata = document.createElement("meta-data")
            metadata.setAttribute("android:name", "$VENDOR_GMS_PACKAGE.SPOOFED_PACKAGE_NAME")
            metadata.setAttribute("android:value", TANTAN_PACKAGE_NAME)
            application.appendChild(metadata)

            val signatureMetadata = document.createElement("meta-data")
            signatureMetadata.setAttribute("android:name", "$VENDOR_GMS_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
            signatureMetadata.setAttribute("android:value", "71:5B:AB:0F:36:33:95:FE:34:D1:87:68:4B:0E:F7:71:A9:D4:00:F0")
            application.appendChild(signatureMetadata)

            val microgMetadata = document.createElement("meta-data")
            microgMetadata.setAttribute("android:name", "app.revanced.MICROG_PACKAGE_NAME")
            microgMetadata.setAttribute("android:value", VENDOR_GMS_PACKAGE)
            application.appendChild(microgMetadata)

            // GA4 measurement engine collection off. The obfuscated engine reads
            // firebase_analytics_collection_enabled via Bundle.getBoolean (default false), so a
            // string "false" still yields false while containsKey() is true. The DEX backstop
            // (iiu0.Q -> true in AnalyticsDisable) disables collection regardless.
            val ga4Metadata = document.createElement("meta-data")
            ga4Metadata.setAttribute("android:name", "firebase_analytics_collection_enabled")
            ga4Metadata.setAttribute("android:value", "false")
            application.appendChild(ga4Metadata)

            val ga4AdidMetadata = document.createElement("meta-data")
            ga4AdidMetadata.setAttribute("android:name", "google_analytics_adid_collection_enabled")
            ga4AdidMetadata.setAttribute("android:value", "false")
            application.appendChild(ga4AdidMetadata)

            // Firebase Sessions collection off (LocalOverrideSettings.SESSIONS_ENABLED). The
            // DEX backstop (SessionsSettings.getSessionsEnabled -> false in AnalyticsDisable)
            // is the locally-verifiable path; this meta-data covers the manifest read path.
            val sessionsMetadata = document.createElement("meta-data")
            sessionsMetadata.setAttribute("android:name", "firebase_sessions_enabled")
            sessionsMetadata.setAttribute("android:value", "false")
            application.appendChild(sessionsMetadata)

            val queries = document.getElementsByTagName("queries").item(0)
            if (queries == null) {
                val newQueries = document.createElement("queries")
                val packageElement = document.createElement("package")
                packageElement.setAttribute("android:name", VENDOR_GMS_PACKAGE)
                newQueries.appendChild(packageElement)
                document.documentElement.insertBefore(newQueries, application)
            } else {
                val packageElement = document.createElement("package")
                packageElement.setAttribute("android:name", VENDOR_GMS_PACKAGE)
                queries.appendChild(packageElement)
            }
        }
    }
}

private val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

private val RETURN_NULL = """
    const/4 v0, 0x0
    return-object v0
"""

@Suppress("unused")
@JvmField
val gmsCompatibilityPatch = bytecodePatch(
    name = "GMS Compatibility",
    description = "Makes Google Maps and GMS-dependent features work in re-signed APKs. " +
            "Includes signature spoofing, auth header fixes, MicroG support, and GMS availability bypass.",
    default = true,
) {
    compatibleWith(tantanCompatibility)
    dependsOn(manifestPatch)
    extendWith("extensions/signature.mpe")

    execute {
        // ── Signature spoof initialization: hook Application.attachBaseContext() ──
        // This bypasses the need for the ContentProvider declaration in AndroidManifest.xml,
        // which is silently dropped by morphe's resourcePatch due to an XML-to-binary encoding bug.
        // SignatureSpoofApplication.initialize() hooks the PackageManager to return the original
        // Tantan certificate, allowing Google Maps and other signature-dependent services to work.
        classDefByOrNull("Lcom/p1/mobile/putong/app/TantanApp;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "attachBaseContext" && it.parameterTypes == listOf("Landroid/content/Context;") }
                .forEach { method ->
                    // Find the super.attachBaseContext() call and insert after it
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val superCallIndex = instructions.indexOfFirst { instruction ->
                        instruction is ReferenceInstruction &&
                            instruction.reference is MethodReference &&
                            (instruction.reference as MethodReference).let { ref ->
                                ref.name == "attachBaseContext" &&
                                    (ref.definingClass == "Landroid/app/Application;" ||
                                        ref.definingClass == "Landroid/content/ContextWrapper;")
                            }
                    }
                    val insertIndex = if (superCallIndex >= 0) superCallIndex + 1 else 0
                    method.addInstructions(
                        insertIndex,
                        "invoke-static {p0}, Lcom/p1/mobile/putong/data/extension/signature/SignatureSpoofApplication;->initialize(Landroid/content/Context;)V",
                    )
                }
        }

        classDefByOrNull("Lcom/google/android/gms/common/GooglePlayServicesUtilLight;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "isGooglePlayServicesAvailable" }
                .forEach { it.addInstructions(0, RETURN_INT_SUCCESS) }
        }

        classDefByOrNull("Lcom/google/android/gms/common/GoogleApiAvailabilityLight;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "isGooglePlayServicesAvailable" }
                .forEach { it.addInstructions(0, RETURN_INT_SUCCESS) }
        }

        classDefByOrNull("Lcom/google/android/gms/common/GoogleApiAvailability;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "isGooglePlayServicesAvailable" }
                .forEach { it.addInstructions(0, RETURN_INT_SUCCESS) }
        }

        classDefByOrNull("Lcom/google/android/gms/common/GoogleSignatureVerifier;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name in listOf("isPackageGoogleSigned", "isUidGoogleSigned", "isGooglePublicSignedPackage") }
                .forEach { it.addInstructions(0, RETURN_TRUE) }
        }

        classDefByOrNull("Lcom/cosmos/photon/push/util/AppContext;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "hasGoogleMap" }
                .forEach { it.addInstructions(0, RETURN_TRUE) }
        }

        // ── Block all GMS error resolution intents ──
        // When GMS error codes (1/2/3) surface through connection failures, these methods create
        // intents that open the microG-RE app settings page. Patching them to return null/void
        // prevents the app from navigating away to microG-RE settings.
        // This does NOT break Maps compatibility — Maps works via the isGooglePlayServicesAvailable
        // patches (returning 0/SUCCESS) and signature spoofing, not through error resolution flows.

        // GoogleApiAvailabilityLight: getErrorResolutionIntent() → null, getErrorResolutionPendingIntent() → null
        classDefByOrNull("Lcom/google/android/gms/common/GoogleApiAvailabilityLight;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "getErrorResolutionIntent" && it.returnType == "Landroid/content/Intent;" }
                .forEach { it.addInstructions(0, RETURN_NULL) }
            mutableClassDefBy(classDef).methods
                .filter { it.name == "getErrorResolutionPendingIntent" && it.returnType == "Landroid/app/PendingIntent;" }
                .forEach { it.addInstructions(0, RETURN_NULL) }
        }

        // GoogleApiAvailability: getErrorResolutionIntent() → null, getErrorResolutionPendingIntent() → null, showErrorNotification() → void
        classDefByOrNull("Lcom/google/android/gms/common/GoogleApiAvailability;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "getErrorResolutionIntent" && it.returnType == "Landroid/content/Intent;" }
                .forEach { it.addInstructions(0, RETURN_NULL) }
            mutableClassDefBy(classDef).methods
                .filter { it.name == "getErrorResolutionPendingIntent" && it.returnType == "Landroid/app/PendingIntent;" }
                .forEach { it.addInstructions(0, RETURN_NULL) }
            mutableClassDefBy(classDef).methods
                .filter { it.name == "showErrorNotification" && it.returnType == "V" }
                .forEach { it.addInstructions(0, "return-void") }
        }

        // GooglePlayServicesUtilLight: getGooglePlayServicesAvailabilityRecoveryIntent() → null, getErrorPendingIntent() → null
        classDefByOrNull("Lcom/google/android/gms/common/GooglePlayServicesUtilLight;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "getGooglePlayServicesAvailabilityRecoveryIntent" && it.returnType == "Landroid/content/Intent;" }
                .forEach { it.addInstructions(0, RETURN_NULL) }
            mutableClassDefBy(classDef).methods
                .filter { it.name == "getErrorPendingIntent" && it.returnType == "Landroid/app/PendingIntent;" }
                .forEach { it.addInstructions(0, RETURN_NULL) }
        }

        // ── Broad GMS package rewriting, X-Android-Cert injection, and Google Sign-In/Facebook SDK ──
        // Uses pre-filtered classes from UnifiedClassResolver for performance
        val googleSignInClientId = "218526224262-usliqg20cepnb3ql98amgeum18v8uatv.apps.googleusercontent.com"
        val facebookSdkInit = "The SDK has not been initialized"

        val resolver = getSharedResolver()
        val gmsClasses = resolver.getGmsClasses()
        
        gmsClasses.forEach { classDef ->
            val type = classDef.type
            if (type == "Lcom/google/android/gms/common/internal/zzo;") return@forEach

            val gmsReplacementsByMethod = mutableMapOf<Method, MutableList<Pair<Int, Int>>>()
            val certInjectionsByMethod = mutableMapOf<Method, MutableList<Triple<Int, String, String>>>()
            var hasGoogleSignIn = false
            var hasFacebookSdk = false

            val excludeGmsRewrite = type.startsWith("Lcom/google/firebase/auth/") ||
                type.startsWith("Lcom/google/firebase/installations/") ||
                type.startsWith("Lcom/google/firebase/iid/") ||
                type == "Lcom/google/android/gms/common/internal/zzf;"

            val excludeCertInjection = type.startsWith("Lcom/google/firebase/")

            for (method in classDef.methods) {
                if (method.name == "<init>" || method.name == "<clinit>") continue
                val impl = method.implementation ?: continue
                val instructions = impl.instructions.toList()

                instructions.forEachIndexed { index, instr ->
                    val strRef = (instr as? Instruction21c)?.reference as? StringReference ?: return@forEachIndexed
                    val str = strRef.string

                    when {
                        str == "com.google.android.gms" && !excludeGmsRewrite -> {
                            gmsReplacementsByMethod.getOrPut(method) { mutableListOf() }.add(index to instr.registerA)
                        }
                        (str == "X-Android-Cert" || str == "X-Android-Package") && !excludeCertInjection -> {
                            val replacementValue = if (str == "X-Android-Cert") ORIGINAL_SHA1 else ORIGINAL_PACKAGE
                            val headerReg = instr.registerA

                            for (j in index + 1 until minOf(index + 30, instructions.size)) {
                                val candidate = instructions[j]
                                val valueRegNum = extractValueRegister(candidate, headerReg) ?: continue
                                certInjectionsByMethod.getOrPut(method) { mutableListOf() }.add(Triple(j, "v$valueRegNum", replacementValue))
                                break
                            }
                        }
                        str == googleSignInClientId -> hasGoogleSignIn = true
                        str == facebookSdkInit -> hasFacebookSdk = true
                    }
                }
            }

            if (gmsReplacementsByMethod.isEmpty() && certInjectionsByMethod.isEmpty() && !hasGoogleSignIn && !hasFacebookSdk) {
                return@forEach
            }

            val mutableClass = mutableClassDefBy(classDef)
            val methodMap = classDef.methods.zip(mutableClass.methods).toMap()

            gmsReplacementsByMethod.forEach { (method, replacements) ->
                val mutableMethod = methodMap[method] ?: return@forEach
                replacements.forEach { (index, registerA) ->
                    mutableMethod.replaceInstruction(
                        index,
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            registerA,
                            ImmutableStringReference(VENDOR_GMS_PACKAGE),
                        ),
                    )
                }
            }

            certInjectionsByMethod.forEach { (method, injections) ->
                val mutableMethod = methodMap[method] ?: return@forEach
                injections.sortedByDescending { it.first }.forEach { (index, registerName, value) ->
                    mutableMethod.addInstructions(
                        index,
                        "const-string $registerName, \"$value\"",
                    )
                }
            }

            if (hasGoogleSignIn) {
                mutableClass.methods
                    .filter { it.name != "<init>" && it.name != "<clinit>" && it.returnType == "Z" }
                    .forEach { it.addInstructions(0, RETURN_TRUE) }
            }

            if (hasFacebookSdk) {
                mutableClass.methods
                    .filter {
                        it.name != "<init>" && it.name != "<clinit>" &&
                            it.returnType == "Z" && it.parameterTypes.isEmpty()
                    }
                    .forEach { it.addInstructions(0, RETURN_TRUE) }
            }
        }

        // ── Dynamite/Chimera package-literal rewrite (maps_dynamite fix, 7.5.6.1) ──
        // The maps renderer is loaded from the GMS package via Chimera/DynamiteModule. Since the
        // 7.5.6.1 mass refactor the loader logic lives in Ll/* classes (was the stably-named
        // com.google.android.gms.dynamite.DynamiteModule), which the gmsClasses prefix whitelist
        // never collected — so the exact "com.google.android.gms" literals in the loader's
        // provider-equals gate and createPackageContext call stayed pointed at the real Play
        // Services package, module resolution failed silently (exception swallowed downstream),
        // and SupportMapFragment rendered an empty gray map. The resolver collects these classes
        // relationally (chimera/dynamite marker strings + package literal + provider/context
        // resolution calls), so this survives class renames. We rewrite ONLY the exact package
        // literal; descriptor/authority/binder-interface strings (e.g. "…gms.chimera",
        // "…gms.dynamite.descriptors.", "IDynamiteLoader") are intentionally left alone — the
        // MicroG vendor APK registers those under the same authorities.
        val dynamiteClasses = resolver.getDynamiteClasses()
        if (dynamiteClasses.isEmpty()) {
            System.err.println("ANCHOR DRIFT WARNING: dynamiteClasses resolved 0 classes - maps_dynamite package rewrite is INERT (check Chimera/Dynamite anchors)")
        }
        dynamiteClasses.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            val methodMap = classDef.methods.zip(mutableClass.methods).toMap()
            classDef.methods.forEach { method ->
                if (method.name == "<clinit>") return@forEach
                val impl = method.implementation ?: return@forEach
                val mutableMethod = methodMap[method] ?: return@forEach
                var rewritten = 0
                impl.instructions.forEachIndexed { index, instr ->
                    val stringRef = (instr as? Instruction21c)?.reference as? StringReference ?: return@forEachIndexed
                    if (stringRef.string == "com.google.android.gms") {
                        mutableMethod.replaceInstruction(
                            index,
                            BuilderInstruction21c(
                                Opcode.CONST_STRING,
                                instr.registerA,
                                ImmutableStringReference(VENDOR_GMS_PACKAGE),
                            ),
                        )
                        rewritten++
                    }
                }
                if (rewritten > 0) {
                    println("Dynamite rewrite: $rewritten package literal(s) in ${classDef.type}->${method.name}")
                }
            }
        }

        // ── Google Places API: ensure Places initialization works with re-signed APKs ──
        classDefByOrNull("Lcom/google/android/libraries/places/api/Places;")?.let { classDef ->
            mutableClassDefBy(classDef).methods
                .filter { it.name == "isInitialized" }
                .forEach { it.addInstructions(0, RETURN_TRUE) }
        }

    }
}
