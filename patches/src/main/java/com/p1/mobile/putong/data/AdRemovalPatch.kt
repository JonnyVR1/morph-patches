package com.p1.mobile.putong.data

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val adInstructionCache = java.util.WeakHashMap<com.android.tools.smali.dexlib2.iface.Method, List<Instruction>>()

private fun com.android.tools.smali.dexlib2.iface.Method.cachedAdInstructions(): List<Instruction> =
    adInstructionCache.getOrPut(this) {
        implementation?.instructions?.toList() ?: emptyList()
    }

private fun com.android.tools.smali.dexlib2.iface.Method.containsString(value: String): Boolean =
    cachedAdInstructions().any { instr ->
        instr is ReferenceInstruction && instr.reference is StringReference &&
        (instr.reference as StringReference).string == value
    }

private fun com.android.tools.smali.dexlib2.iface.Method.accessesFieldNamed(name: String): Boolean =
    cachedAdInstructions().any { instr ->
        instr is ReferenceInstruction && instr.reference is FieldReference &&
        (instr.reference as FieldReference).name == name
    }

private const val RETURN_VOID = "return-void"

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

private val RETURN_NULL_OBSERVABLE = """
    const/4 v0, 0x0
    invoke-static {v0}, $RX_TYPE->just(Ljava/lang/Object;)$RX_TYPE
    move-result-object v0
    return-object v0
"""

private val CONVERSATION_PROMO_FILTER = """
    move-object/from16 v1, p2
    invoke-interface {v1}, Ljava/util/List;->size()I
    move-result v2
    const/4 v3, 0x0
    :morph_scan
    if-ge v3, v2, :morph_end
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v4
    instance-of v0, v4, Lcom/p1/mobile/putong/core/data/Conversation;
    if-eqz v0, :morph_scan_next
    check-cast v4, Lcom/p1/mobile/putong/core/data/Conversation;
    iget-object v0, v4, Lcom/p1/mobile/putong/core/data/Conversation;->id:Ljava/lang/String;
    if-eqz v0, :morph_scan_conv
    const-string v4, "fake_conversation"
    invoke-virtual {v0, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v0
    if-nez v0, :morph_build
    :morph_scan_conv
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v4
    check-cast v4, Lcom/p1/mobile/putong/core/data/Conversation;
    iget-object v4, v4, Lcom/p1/mobile/putong/core/data/Conversation;->convType:Ljava/lang/String;
    if-eqz v4, :morph_scan_next
    const-string v0, "fakeReceiveLikeGuideSVip"
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :morph_build
    const-string v0, "fakeIntlReceiveLikeGuideSVip"
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :morph_build
    const-string v0, "local_instant_chat_guide"
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :morph_build
    const-string v0, "intlSeeChatRequest"
    invoke-virtual {v0, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :morph_build
    :morph_scan_next
    add-int/lit8 v3, v3, 0x1
    goto :morph_scan
    :morph_build
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    const/4 v2, 0x0
    :morph_loop
    invoke-interface {v1}, Ljava/util/List;->size()I
    move-result v4
    if-ge v2, v4, :morph_done
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    instance-of v4, v3, Lcom/p1/mobile/putong/core/data/Conversation;
    if-eqz v4, :morph_add
    check-cast v3, Lcom/p1/mobile/putong/core/data/Conversation;
    iget-object v4, v3, Lcom/p1/mobile/putong/core/data/Conversation;->id:Ljava/lang/String;
    if-eqz v4, :morph_loop_conv
    const-string v3, "fake_conversation"
    invoke-virtual {v4, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v3
    if-nez v3, :morph_skip
    :morph_loop_conv
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Lcom/p1/mobile/putong/core/data/Conversation;
    iget-object v4, v3, Lcom/p1/mobile/putong/core/data/Conversation;->convType:Ljava/lang/String;
    if-eqz v4, :morph_add
    const-string v3, "fakeReceiveLikeGuideSVip"
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-nez v3, :morph_skip
    const-string v3, "fakeIntlReceiveLikeGuideSVip"
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-nez v3, :morph_skip
    const-string v3, "local_instant_chat_guide"
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-nez v3, :morph_skip
    const-string v3, "intlSeeChatRequest"
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-nez v3, :morph_skip
    :morph_add
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;
    move-result-object v3
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :morph_skip
    add-int/lit8 v2, v2, 0x1
    goto :morph_loop
    :morph_done
    move-object/16 p2, v0
    :morph_end
"""

// Generic cell-level suppression for SERVER-DRIVEN promo rows in the messages tab. The display
// names ("cindy lee", "smile", â€¦) are server-supplied User.name values, so we never match on the
// name â€” we key on the two stable, name-independent markers the app itself uses to define a promo
// conversation:
//   1) conversation.id STARTS_WITH "fake_conversation"  â€” the app's own universal fake/promo cell
//      id convention (e03.java query filters NOT_STARTS_WITH("fake_conversation"), h93 cleanup,
//      mc3 filters). Covers anonymous_greeting, oof_pick/enter, profile_featured, profile_like_enter,
//      city_centre_enter, blindbox, surprise_gift_box, live_activities, fold/weaken, marriage,
//      limited_trial_see_fold, team_group, local_instant_chat_conversation, etc. â€” survives a new
//      server promo campaign as long as it keeps the fake_conversation id convention.
//   2) convType == "intlSeeChatRequest" â€” the "She'd/He'd like to chat with you" server chat-request
//      cell; its id is a REAL userId (if2.java:70), so the id-prefix rule can't catch it; it also
//      has NO dedicated view type (renders as a normal type-0 item).
// A DATA-level drop of intlSeeChatRequest in t03.r previously caused "something went wrong" /
// "too many attempts" API errors (commit 4e91530037 revert) because sync/unread logic expects the
// entry, so we suppress at the ROW bind instead: t03.c(int type,int pos,View obj) â€” type 0 only
// (ListView recycles per type). If a recycled row was hidden by us (height==0) restore VISIBLE +
// WRAP_CONTENT; if it matches a promo marker, set GONE + height=0 and return-void. Row occupies no
// space and the tap can't reach the ConversationItemView:488 premium paywall gate. Registers: c
// has regs=24, params v19-v23 single-word (gotcha #9/#19) â€” pN via move-object/from16 into v1/v2,
// working regs v0-v3 only, all redefined by the original prologue [0]-[4] after the fallthrough nop.
private val CONVERSATION_CELL_HIDE = """
    move/from16 v0, p1
    if-nez v0, :morph_cell_done
    move-object/from16 v1, p3
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
    move-result-object v2
    if-eqz v2, :morph_cell_checkconv
    iget v3, v2, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
    if-nez v3, :morph_cell_checkconv
    const/4 v3, -0x2
    iput v3, v2, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
    invoke-virtual {v1, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
    const/4 v3, 0x0
    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V
    :morph_cell_checkconv
    move-object/from16 v2, p4
    if-eqz v2, :morph_cell_done
    check-cast v2, Lcom/p1/mobile/putong/core/data/Conversation;
    iget-object v0, v2, Lcom/p1/mobile/putong/core/data/Conversation;->id:Ljava/lang/String;
    if-eqz v0, :morph_cell_conv
    const-string v3, "fake_conversation"
    invoke-virtual {v0, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v3
    if-nez v3, :morph_cell_hide
    :morph_cell_conv
    iget-object v0, v2, Lcom/p1/mobile/putong/core/data/Conversation;->convType:Ljava/lang/String;
    if-eqz v0, :morph_cell_done
    const-string v3, "intlSeeChatRequest"
    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v3
    if-eqz v3, :morph_cell_done
    :morph_cell_hide
    const/16 v0, 0x8
    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
    move-result-object v0
    if-eqz v0, :morph_cell_done
    const/4 v3, 0x0
    iput v3, v0, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
    invoke-virtual {v1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
    return-void
    :morph_cell_done
    nop
"""

// Town Tales swipe deck card: the exclusive IntlVipCard renderer (verified: only class inflating
// R.layout.core_intl_vip_active_card; other IntlVipCard refs in the tree are switch/dispatch cases,
// not renderers) fires the unique product string "e_intl_vip_churnback" (grep-confirmed cardinality
// 1 across the whole decompiled tree) which we use as the class anchor via intlVipCardRendererFingerprint
// below â€” never hardcode the obfuscated class name (AGENTS Version-Agnostic Fingerprints + gotcha #18;
// the previous hardcoded `Ll/aan;` lookup would silently no-op on the next obfuscation cycle). The
// "Town Tales" cardTitle itself is server-supplied via Active.cardTitle (not in local resources), so
// we can't string-match the individual card; suppressing the whole class is the correct fix since
// every IntlVipCard is a churn-back promo by construction.
// Kill the card in the bind method (View,int,VirtualCardType,FrameLayout)V: set the view GONE and
// return-void. Slot stays in the swipe deck (invisible) so VSwipeStack ordering is preserved â€” the
// tq3/uu3 case-surgery alternative to remove the card from the list is pending per AGENTS Â§20.
// Bind method has regs=9 in 7.5.6.1. HARDENED for 7.5.7 (gotcha #9/#19): ibn.b uses 10+ locals, so
// p1 can map to >=v16 and the 4-bit invoke register field would SILENTLY DROP the instruction.
// move-object/from16 shuttles p1 into v1 first; injected writes stay in v0/v1 (always free: the
// 5 parameters alone reserve the high range).
private val TOWN_TALES_SWIPE_DECK = """
    const/16 v0, 0x8
    move-object/from16 v1, p1
    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V
    return-void
"""

// Class anchor for the IntlVipCard renderer. "e_intl_vip_churnback" appears ONLY in the exclusive
// renderer (grep-verified in tantan-decompiled-7.5.6.1/sources/p002l/aan.java:82 and :111); it is a
// stable analytics event name, immune to obfuscation-cycle renames of the class/method names.
private val intlVipCardRendererFingerprint = Fingerprint(
    filters = listOf(
        string("e_intl_vip_churnback"),
    )
)

private val omsAdCardPipelineFingerprint = Fingerprint(
    filters = listOf(
        string("e_oms_180club"),
        string("literatureCardGuide"),
    ),
)

private val liveActiveGiftPopupFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lcom/p1/mobile/putong/live/external/intl/view/widgets/IntlLiveSquareActiveGiftDialogView;",
            name = "S",
        ),
    ),
)

private val liveVoicePayGuideFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lcom/p1/mobile/putong/live/livingroom/virtual/payGuide/LiveVoicePayGuideBottomDialog;",
            name = "g",
        ),
    ),
)

@Suppress("unused")
@JvmField
val adRemovalPatch = bytecodePatch(
    name = "Ad Removal",
    description = "Removes all ad displays: navigation bar banner, native feed ads, live streaming banner ads, live video feed ads, live square ads, conversation Google ads, marriage guide card, four-select-one card, daily selection card, visitor list ads, likers ads, meet likers ads, meet visitor ads, splash screen ads, profile photo carousel ads, incentive video ads, fake splash view, video ad player, official advert, ad reward dialogs, live streaming ad user, treasure prize ads, Town Tales game entrance + menu fetch, chat request promotional entries",
    default = true,
) {
    compatibleWith(tantanCompatibility)
    execute {
        val resolver = getSharedResolver()

        resolver.getAdClass("navBarAdHelper")?.let { classDef ->
            val mutableClassDef = mutableClassDefBy(classDef)
            val showGates = mutableClassDef.methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" &&
                    it.parameterTypes == listOf("Lkotlin/jvm/functions/Function0;")
            }
            check(showGates.size == 1) { "navBarAdHelper show gate cardinality ${showGates.size}" }
            showGates.forEach {
                it.preflightSmali(RETURN_FALSE, 2)
                it.addInstructions(0, RETURN_FALSE)
            }
            val targetingGates = mutableClassDef.methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" && it.parameterTypes.isEmpty()
            }
            check(targetingGates.size == 2) { "navBarAdHelper targeting gate cardinality ${targetingGates.size}" }
            targetingGates.forEach {
                it.preflightSmali(RETURN_FALSE, 2)
                it.addInstructions(0, RETURN_FALSE)
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/admob/NativeAdViewCard;")?.let { classDef ->
            val mutableClassDef = mutableClassDefBy(classDef)
            val bindMethods = mutableClassDef.methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes == listOf("Lcom/p1/mobile/putong/core/newui/home/NewNewHomeFrag;")
            }
            check(bindMethods.size == 1) { "NativeAdViewCard bind cardinality ${bindMethods.size}" }
            bindMethods.forEach { it.addInstructions(0, RETURN_VOID) }

            val companionType = classDef.fields.firstOrNull { it.name == "Companion" }?.type
            if (companionType != null) {
                val renderMethods = mutableClassDef.methods.filter {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.returnType == "V" && it.parameterTypes.isEmpty() &&
                        it.cachedAdInstructions().any { instr ->
                            instr.opcode == Opcode.INVOKE_STATIC && instr is ReferenceInstruction &&
                                (instr.reference as? MethodReference)?.definingClass == companionType
                        }
                }
                check(renderMethods.size == 1) { "NativeAdViewCard render cardinality ${renderMethods.size}" }
                renderMethods.forEach { it.addInstructions(0, RETURN_VOID) }
            }
        }

        // LiveVideoBannerAdCardView / LiveVideoFeedAdCardView are redundant shells in 7.5.6.1
        // (constructors + trivial onFinishInflate only, zero bind logic) â€” the upstream AdMob-init
        // void is the lever. IntlLiveSquareFeedNativeAdView/BannerAdView holder binds are
        // deliberately NOT voided: that leaves an empty SIZED container in the feed (gotcha #12
        // gap defect), and the old gap-free Y5/Z5 feed-list filters are gone (shared F3 dispatcher).
        // The CoreBusinessServiceIml live-ad preload kill below starves the holders instead.

        classDefByOrNull("Lcom/p1/mobile/putong/core/newui/messages/ConversationItemGoogleAdView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "c" &&
                        method.parameterTypes.size == 2 &&
                        method.parameterTypes[0] == "Lcom/p1/mobile/putong/app/PutongAct;" &&
                        method.parameterTypes[1] == "Z" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/newui/admob/GoogleAdAct;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "initSubscription" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/home/view/MarryAdCardView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "g" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/home/view/FourSelectOneAdCard;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "e" &&
                        method.parameterTypes.size == 1 &&
                        method.parameterTypes[0] == "I" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/home/view/DailySelectionAdCardView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "g" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/intl/visitor/IntlVisitorAdmobItemView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "b" &&
                        method.parameterTypes.size == 1 &&
                        method.parameterTypes[0] == "Landroid/view/View;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/seepage/likers/IntlLikersAdmobItem;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "e" &&
                        method.parameterTypes.size == 1 &&
                        method.parameterTypes[0] == "Landroid/view/View;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/newui/intlmeet/likers/items/IntlMeetLikersAdmobItem;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "e" &&
                        method.parameterTypes.size == 1 &&
                        method.parameterTypes[0] == "Landroid/view/View;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/newui/intlmeet/visitor/IntlMeetVisitorAdmobItemView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "b" &&
                        method.parameterTypes.size == 1 &&
                        method.parameterTypes[0] == "Landroid/view/View;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.name == "onFinishInflate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/newui/main/view/ExpandedSplashLayout;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                if (method.name == "j" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V"
                ) {
                    method.addInstructions(0, RETURN_VOID)
                }
            }
        }

        resolver.getAdClass("profileCarouselAd")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>" || method.name == "<clinit>") return@forEach
                if (method.parameterTypes.size == 2 &&
                    method.parameterTypes[0] == "Lcom/p1/mobile/android/app/Act;" &&
                    method.parameterTypes[1] == "Z" &&
                    method.returnType == RX_TYPE
                ) {
                    method.addInstructions(0, """
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        invoke-static {v0}, $RX_TYPE->just(Ljava/lang/Object;)$RX_TYPE
                        move-result-object v0
                        return-object v0
                    """)
                }
                if (method.parameterTypes.isEmpty() && method.returnType == "Z" &&
                    method.accessesFieldNamed("settingGroups")
                ) {
                    method.addInstructions(0, RETURN_FALSE)
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/ui/splash/FakeSplashView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                if (method.name == "onFinishInflate" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V"
                ) {
                    method.addInstructions(0, RETURN_VOID)
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/advertisingcard/AdvertisPlayVideoView;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "k" &&
                        method.parameterTypes.size == 2 &&
                        method.parameterTypes[0] == "Ljava/lang/String;" &&
                        method.parameterTypes[1] == "F" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/incentivevideo/IncentVideoResultAct;")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>") return@forEach
                when {
                    method.name == "inflateView" &&
                        method.parameterTypes.size == 2 &&
                        method.returnType == "Landroid/view/View;" -> {
                        method.addInstructions(0, """
                            const/4 v0, 0x0
                            return-object v0
                        """)
                    }
                    method.name == "initDataOnCreate" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        resolver.getAdClass("officialAdvert")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>" || method.name == "<clinit>") return@forEach
                when {
                    method.parameterTypes.size == 2 &&
                        method.parameterTypes[0] == "Lcom/p1/mobile/android/app/Act;" &&
                        method.parameterTypes[1] == "Landroid/view/ViewGroup;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.parameterTypes.size == 3 &&
                        method.parameterTypes[0] == "Lcom/p1/mobile/android/app/Act;" &&
                        method.parameterTypes[1] == "Landroid/view/ViewGroup;" &&
                        method.parameterTypes[2] == "Lcom/p1/mobile/putong/core/data/OfficialAdvertData;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                }
            }
        }

        resolver.getAdClass("adRewardDialog")?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>" || method.name == "<clinit>") return@forEach
                when {
                    method.parameterTypes.size == 2 &&
                        method.parameterTypes[0] == "Lcom/p1/mobile/android/app/Act;" &&
                        method.parameterTypes[1] == "Ljava/lang/String;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.parameterTypes.size == 3 &&
                        method.parameterTypes[0] == "Lcom/p1/mobile/android/app/Act;" &&
                        method.parameterTypes[1] == "Ljava/lang/String;" &&
                        method.returnType == "V" -> {
                        method.addInstructions(0, RETURN_VOID)
                    }
                    method.parameterTypes.size == 1 &&
                        method.parameterTypes[0] == "Lcom/p1/mobile/putong/data/AdConfiguration;" &&
                        method.returnType == "Z" -> {
                        method.addInstructions(0, RETURN_FALSE)
                    }
                }
            }
        }

        // AdMob init + UMP GDPR consent form (g80). Force the consent gate j()Z false (natural
        // no-consent path; wrn providers null-safe) and void the (Act,Runnable)V init entries
        // (l/q/u) which run MobileAds.initialize, the consent form, and install-referrer collection.
        val admobInitFingerprint = Fingerprint(filters = listOf(string("intl_admob_init")))
        admobInitFingerprint.matchOrNull()?.classDef?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.name == "<init>" || method.name == "<clinit>") return@forEach
                if (!AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                    method.parameterTypes.isEmpty() &&
                    method.cachedAdInstructions().any { instr ->
                        instr is ReferenceInstruction &&
                            (instr.reference as? MethodReference)?.definingClass == "Lcom/google/android/ump/ConsentInformation;"
                    }
                ) {
                    method.addInstructions(0, RETURN_FALSE)
                }
                if (method.returnType == "V" && method.parameterTypes.size == 2 &&
                    method.parameterTypes[0] == "Lcom/p1/mobile/android/app/Act;" &&
                    method.parameterTypes[1] == "Ljava/lang/Runnable;"
                ) {
                    method.addInstructions(0, RETURN_VOID)
                }
            }
        }

        // showLiveForIntlAdUser (yd7) and treasurePrizeAd surfaces are dead code in the
        // international 7.5.4 build (gated by isVIP / never inserted); their old split-anchor
        // fingerprints resolved nothing. Removed per the ad-stack verdict (AdMob only).

        // Town Tales (casual game menu) promo stack. The floating Me-tab entrance
        // (CasualGameEntranceView, inflated only by ProfileFrag) is fed by uu7, which
        // fetches /intl-live-casualGameMenu at startup, on region-rule updates and on
        // every Me-tab selection. Kill the fetch at its single gate (static (Z)V â€” all
        // fetch overloads delegate to it), force the display gate false, and hide the
        // entrance bind method as a backstop. The layout root defaults to GONE, so with
        // no button data the entrance never shows. sz4 red-dot persistence is only
        // consumed by this view; live-room Sud/octopus games are a separate feature.
        resolver.getAdClass("casualGameManager")?.let { classDef ->
            val fetchGates = mutableClassDefBy(classDef).methods.filter {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes == listOf("Z")
            }
            check(fetchGates.size == 1) { "casualGameManager fetch gate cardinality ${fetchGates.size}" }
            fetchGates.forEach { it.addInstructions(0, RETURN_VOID) }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/casualgame/CasualGameButton;")?.let { classDef ->
            val displayGates = mutableClassDefBy(classDef).methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "Z" && it.parameterTypes.isEmpty()
            }
            check(displayGates.size == 1) { "CasualGameButton display gate cardinality ${displayGates.size}" }
            displayGates.forEach { it.addInstructions(0, RETURN_FALSE) }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/casualgame/CasualGameEntranceView;")?.let { classDef ->
            // Two instance methods take a single CasualGameButton: the bind method (g0)
            // and the icon renderer (Y). Discriminate by the isDisplayable() call, which
            // only the bind method makes.
            val bindMethods = mutableClassDefBy(classDef).methods.filter {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == "V" &&
                    it.parameterTypes == listOf("Lcom/p1/mobile/putong/core/casualgame/CasualGameButton;") &&
                    it.cachedAdInstructions().any { instr ->
                        instr is ReferenceInstruction &&
                            (instr.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Lcom/p1/mobile/putong/core/casualgame/CasualGameButton;" &&
                                    ref.name == "isDisplayable"
                            } == true
                    }
            }
            check(bindMethods.size == 1) { "CasualGameEntranceView bind cardinality ${bindMethods.size}" }
            bindMethods.forEach { method ->
                method.addInstructions(0, """
                    const/16 v0, 0x8
                    move-object/from16 v1, p0
                    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V
                    return-void
                """)
            }
        }

        // 7.5.7 RETIRED: chat-request promo subtitle block (Ll/zx6; m(String)CharSequence).
        // The whole surface is already covered data-level: CONVERSATION_PROMO_FILTER drops
        // intlSeeChatRequest rows (real-userId chat-request cells, rule (b)), y93 kills
        // local_instant_chat_guide CREATION at source, and CONVERSATION_CELL_HIDE is the cell-level
        // backstop — a subtitle kill on a row that never renders was redundant even in 7.5.6.1.
        // zx6 is additionally an UNRELATED class in 7.5.7 (name reuse), so the hardcoded block
        // would have silently no-oped or hijacked the wrong class.

        // Drop fake/bot promo conversations from the Messages display list.
        // 7.5.6.1: ConversationsList.O2(List,Z)List is gone; the display transform moved to
        // the adapter setter t03.r(I,List,Z)V, which stores the list param into t03.e and
        // reads List.size() from the same register â€” rewriting p2 propagates. Resolve the
        // adapter type dynamically from the stable getConversationsAdapter() getter (never
        // hardcode the obfuscated adapter/setter names), then match the setter by signature
        // (cardinality 1). Predicate (GENERIC, name-agnostic â€” display names like "cindy lee"/
        // "smile" are server-supplied User.name values and are never matched): drop a row if
        // (a) conversation.id STARTS_WITH "fake_conversation" â€” the app's own universal fake-cell
        // id convention (e03 queries / h93 cleanup / mc3 filters all key on it), covering the
        // whole greeting/oof/blindbox/surprise-gift/profile/live-activities/marriage/instant-chat
        // family including server-pushed cells that carry generic convType="default"; or
        // (b) convType is EXACTLY "fakeReceiveLikeGuideSVip", "fakeIntlReceiveLikeGuideSVip",
        // "local_instant_chat_guide", or "intlSeeChatRequest" (the chat-request rows carry a REAL
        // userId as id, so rule (a) can't see them). KEEP fake_one_side / fake_one_side_no_match
        // (REAL one-sided chats: PremiumUnlock forces isSVIP=true so the teaser gate is bypassed
        // and they render as normal conversations; their ids are NOT fake_conversation-prefixed).
        // New-match placeholders use convType="default" with real ids (kept). Do NOT filter on
        // isFake/fake_id_ alone â€” the earlier startsWith("fake") drop emptied inboxes dominated
        // by one-sided chats -> "It's quiet in here" empty state. r has 9 regs (this=v5, i=v6,
        // p2=list=v7, z=v8): working regs v0-v4 ONLY, p2 shuttled via /from16 + /16, v5/v6/v8
        // preserved; the original prologue redefines v0-v4 before reading them (gotcha #9/#10).
        // Two-pass: scan for any promo cell, then rebuild the ArrayList. NOTE: a prior
        // single-pass/lazy rewrite (47d8117) used v5 as scratch â€” that CLOBBERS `this` (p0=v5)
        // and crashed the messages tab on display; reverted. Do NOT reintroduce any v5+ scratch.
        // HISTORY: commit 4e91530037 dropped intlSeeChatRequest here and blamed the resulting
        // "something went wrong"/"too many attempts" errors on the DROP itself â€” but the removed
        // code wrote `const-string v3` inside the scan pass where v3 is the LOOP INDEX, corrupting
        // the rebuild. The drop is safe when done with the v0/v4 scratch pattern above (the
        // app's own "conversations_without_fake" query excludes these rows server-sync-side).
        // BACKUP: cell-level guard in t03.c (CONVERSATION_CELL_HIDE) also collapses any promo row
        // that bypasses r() via database-observer refreshes â€” but on a ListView a GONE row still
        // advances the layout cursor (blank gap), so the DATA-level drop is the primary fix.
        classDefByOrNull("Lcom/p1/mobile/putong/core/newui/messages/ConversationsList;")?.let { classDef ->
            val adapterGetters = classDef.methods.filter {
                it.name == "getConversationsAdapter" && it.parameterTypes.isEmpty()
            }
            check(adapterGetters.size == 1) { "getConversationsAdapter cardinality ${adapterGetters.size}" }
            classDefByOrNull(adapterGetters[0].returnType)?.let { adapterClass ->
                val targets = mutableClassDefBy(adapterClass).methods.filter { method ->
                    method.parameterTypes == listOf("I", "Ljava/util/List;", "Z") &&
                        method.returnType == "V"
                }
                check(targets.size == 1) { "conversations adapter setter cardinality ${targets.size}" }
                targets.forEach { method ->
                    method.preflightSmali(CONVERSATION_PROMO_FILTER, 83)
                    method.addInstructions(0, CONVERSATION_PROMO_FILTER)
                }
                // Cell-level hide for intlSeeChatRequest promos (see CONVERSATION_CELL_HIDE for
                // why data-level drop is unsafe here â€” commit 4e91530037 error history).
                val bindTargets = mutableClassDefBy(adapterClass).methods.filter { method ->
                    method.name == "c" &&
                        method.parameterTypes == listOf("I", "I", "Landroid/view/View;", "Ljava/lang/Object;") &&
                        method.returnType == "V"
                }
                check(bindTargets.size == 1) { "conversation bind cardinality ${bindTargets.size}" }
                bindTargets.forEach { method ->
                    method.preflightSmali(CONVERSATION_CELL_HIDE, 38)
                    method.addInstructions(0, CONVERSATION_CELL_HIDE)
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/ui/messages/imoperation/ImOperationEntryView;")?.let { classDef ->
            val mutableClassDef = mutableClassDefBy(classDef)
            val setPositionsMethods = mutableClassDef.methods.filter {
                it.name == "setPositions" && it.returnType == "V"
            }
            check(setPositionsMethods.size == 1) { "ImOperationEntryView setPositions cardinality ${setPositionsMethods.size}" }
            setPositionsMethods.forEach { it.addInstructions(0, RETURN_VOID) }
        }

        // Kill the "smile/She'd like to chat with you" instant chat guide promo at the source.
        // The synthetic lambda creates a local_instant_chat_guide conversation in its call() method's
        // default case (b=1). Case 0 (b=0) updates messages — preserve it.
        // Resolved relationally via instantChatGuide key (4-part anchor: both strings +
        // Conversation.new_() call + convType field reference — distinguishes creator from deleter).
        resolver.getAdClass("instantChatGuide")?.let { classDef ->
            val callMethod = mutableClassDefBy(classDef).methods.firstOrNull {
                it.name == "call" && it.parameterTypes.isEmpty() && it.returnType == "V"
            }
            if (callMethod != null) {
                val caseField = classDef.fields.firstOrNull { it.name == "b" && it.type == "I" }
                if (caseField != null) {
                    callMethod.addInstructions(0, """
                        iget v0, p0, ${classDef.type}->b:I
                        if-eqz v0, :morph_instant_chat_continue
                        return-void
                        :morph_instant_chat_continue
                        nop
                    """)
                } else println("ANCHOR DRIFT WARNING: instantChatGuide ${classDef.type} has no int b field")
            } else println("ANCHOR DRIFT WARNING: instantChatGuide ${classDef.type} has no call()V method")
        } ?: println("ANCHOR DRIFT WARNING: instantChatGuide resolved 0 classes")

        // â”€â”€ Swipe deck virtual-card insertion filters â”€â”€
        // Every ad/promo card in the swipe deck is a "virtual card" (id == "VirtualCard").


        // OMS operational ad cards (tagCard/literatureCardGuide/180club): kill the batch
        // pipeline entry invoked on every deck update. Do NOT touch CoreSuggested.w6 â€”
        // it also inserts LiveMultipleCard.
        omsAdCardPipelineFingerprint.matchOrNull()?.classDef?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (method.returnType == "V" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0] == "Lcom/p1/mobile/putong/core/data/PartialListOpt;" &&
                    AccessFlags.STATIC.isSet(method.accessFlags)
                ) {
                    method.addInstructions(0, RETURN_VOID)
                }
            }
        }

        classDefByOrNull("Lcom/p1/mobile/putong/core/module/CoreBusinessServiceIml;")?.let { classDef ->
            val targets = mutableClassDefBy(classDef).methods.filter { method ->
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == RX_TYPE &&
                    method.parameterTypes == listOf("Lcom/p1/mobile/android/app/Act;") &&
                    method.containsString("female") &&
                    method.cachedAdInstructions().any { instr ->
                        instr is ReferenceInstruction &&
                            (instr.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Lcom/p1/mobile/putong/ab/IntlCountryCodeController;" &&
                                    ref.name == "f"
                            } == true
                    }
            }
            check(targets.size == 2) { "live ad preload cardinality ${targets.size}" }
            targets.forEach { method ->
                method.preflightSmali(RETURN_NULL_OBSERVABLE, 4)
                method.addInstructions(0, RETURN_NULL_OBSERVABLE)
            }
        }

        // Live-square active-gift purchase popup creator (rrn.d3(Bean)V): void the
        // creator, not IntlLiveSquareActiveGiftDialogView.S (frame already shown, gotcha #11).
        liveActiveGiftPopupFingerprint.matchOrNull()?.classDef?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "V" && method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].endsWith("LiveSquareActiveGiftBean;")
                ) {
                    method.addInstructions(0, RETURN_VOID)
                }
            }
        }

        // Voice-room server-pushed pay-guide popups (ciq0.j4/k4/l4 enqueue): void the
        // enqueue choke points; the dialogs show() before bind (gotcha #11).
        liveVoicePayGuideFingerprint.matchOrNull()?.classDef?.let { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                if (!AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.returnType == "V" && method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].contains("PayGuide") &&
                    method.parameterTypes[0].endsWith("PopUp;")
                ) {
                    method.addInstructions(0, RETURN_VOID)
                }
            }
        }

        // Repeat suggested card (uu3) is handled by the DialogCleanupPatch deck-insert filter,
        // which gates ONLY virtual cards (isVirtualCard) at method entry. The previous
        // check-cast-heuristic return-void here blocked ALL case-0 inserts (real user cards
        // too) and was removed.

        // â”€â”€ Swipe-home affiliate discount banner (IntlDiscountEntryBannerView host) â”€â”€
        // The banner slot (intl_home_swipe_discount_banner_slot, wdf.g) is set VISIBLE at inflate
        // (wdf:1516). The ONLY class adding views to it is xh9.b(FrameLayout,F,F)V â€” voiding it
        // leaves the slot childless (wrap_content â†’ 0 height, no gap). oh3.S is already forced false
        // by PremiumUnlockPatch, but the banner may bypass e() via server-driven campaigns; voiding
        // the add-method is the definitive kill. xh9.e() reads oh3.S at [27], if-nez at [29] â€” false
        // falls through to d() which hides, but voiding b() prevents the view from ever being added.
        // Resolver: class with (FrameLayout,F,F)V method calling IntlDiscountEntryBannerView;<init>
        // (cardinality 1 â€” 14 constructor sites across 8 classes, only xh9 has the add shape).
        resolver.getAdClass("homeBannerHost")?.let { classDef ->
            val addMethods = mutableClassDefBy(classDef).methods.filter { m ->
                m.returnType == "V" &&
                    m.parameterTypes == listOf(
                        "Landroid/widget/FrameLayout;",
                        "F",
                        "F",
                    )
            }
            check(addMethods.size == 1) { "homeBannerHost add-method cardinality ${addMethods.size}" }
            addMethods.forEach { it.addInstructions(0, RETURN_VOID) }
        }

        // â”€â”€ Two-line "X people liked you / X people are online" see_tips pill â”€â”€
        // Floating promo pill above the swipe deck (see_tips VLinear in new_main.xml, holder Ll/saf;).
        // Stream-level kills CANNOT cover it: two feeds reach the same sink Ll/naf;->g0 â€” the
        // kbf(28)-guarded bcj feed (ddf:3596) AND the yk9(25) RAW CoreLikers.Q() bypass (ddf:3541 â†’
        // tcf(5)=ddf.L0, which checks count>0 but NEVER the trigger enum â†’ zcf(11)=ddf.V â†’ wdf.f0).
        // Line 2 is server-driven text (FigureMessage.template rendered at naf:607-640), so the kill
        // must sit at the client sink to be generic. g0 is the ONLY code that flips the pill VISIBLE
        // (XML default is gone; saf's own f/h/i methods only touch bottom-bar badges), and it also
        // animates the see_like heart (saf.h) â€” same promo surface, suppressed together by design.
        // Navigation is relational (update-resilient, Â§20 anchoring): seeTipsFunnel (wdf, stable
        // field-TYPE combo) â†’ its unique f0 shape â†’ the sole Figure-taking void callee OUTSIDE wdf
        // (naf.g0, both call sites wdf:1282/1395) â†’ resolve by descriptor â†’ return-void at index 0.
        // return-void is zero-register: safe at index 0 regardless of g0's registerCount (gotcha #9).
        resolver.getAdClass("seeTipsFunnel")?.let { funnel ->
            val funnels = mutableClassDefBy(funnel).methods.filter { m ->
                m.returnType == "V" &&
                    m.parameterTypes.size == 8 &&
                    m.parameterTypes.take(7) == listOf(
                        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
                        "I", "I", "Lcom/p1/mobile/putong/core/data/Figure;", "D",
                    )
            }
            check(funnels.size == 1) { "seeTipsFunnel f0 cardinality ${funnels.size}" }
            val sinkRefs = funnels[0].cachedAdInstructions()
                .filterIsInstance<ReferenceInstruction>()
                .mapNotNull { it.reference as? MethodReference }
                .filter { ref ->
                    ref.returnType == "V" &&
                        ref.parameterTypes.contains("Lcom/p1/mobile/putong/core/data/Figure;") &&
                        ref.definingClass.toString() != funnel.type
                }
                .distinctBy { "${it.definingClass}->${it.name}" }
            check(sinkRefs.size == 1) { "seeTips pill-sink cardinality ${sinkRefs.size}" }
            val sink = sinkRefs.first()
            val sinkClassDef = classDefByOrNull(sink.definingClass.toString())
            if (sinkClassDef == null) {
                println("ANCHOR DRIFT WARNING: seeTips pill sink ${sink.definingClass} unresolved")
            } else {
                val targets = mutableClassDefBy(sinkClassDef).methods.filter { m ->
                    m.name == sink.name &&
                        m.returnType == "V" &&
                        m.parameterTypes == sink.parameterTypes
                }
                check(targets.size == 1) { "seeTips pill-sink method cardinality ${targets.size}" }
                targets.forEach { it.addInstructions(0, RETURN_VOID) }
            }
        }

        // â”€â”€ Floating Popup Blocker (Dec 2026) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        // Kill EVERY floating promo popup at its display machinery, independent of server
        // campaign. The see_tips sink kill was not enough: a full DEX inventory of
        // android/widget/PopupWindow->showAtLocation call sites (37) shows growth-push (c22
        // case 1, the "X liked you / online" server campaign), the sgj pop-queue family (zng),
        // the matched-text float (db0 case 11, 3800ms), the open-app "person like you" float
        // (ddf.d0, 2500ms), the match-notification poster (nr6.f â†’ j32) and the online-match
        // animation (hm2 default branch) all show PopupWindows WITHOUT passing through the
        // pill sink. Shared dispatchers get case-level guards (gotcha #20 â€” never
        // prepend-void them); dedicated methods get zero-register return-void (gotcha #9).
        // Guards shuttle p0 through a from16 move so they stay valid when registerCount > 16.
        // Functional hosts stay untouched by construction: the sweep only ever touches
        // non-switch run() bodies inside the obfuscated app packages, never activity
        // onWindowFocusChanged IME tricks, live pushers, keyboard popups or click tooltips.

        // 1) popQueue (zng): void its static enqueue entries (sgj)V and (sgj,Z)V â€” kills the
        //    entire MagicBubble/sgj float family (see-anim, inner-push, quick-chat, VIP tips,
        //    match-send bubbles). Filter: static void whose first param is an app-internal
        //    reference type (skips f(String,sgj) and instance methods).
        resolver.getAdClass("popQueue")?.let { classDef ->
            val enqueues = mutableClassDefBy(classDef).methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.isNotEmpty() &&
                    m.parameterTypes[0].startsWith("L") &&
                    !m.parameterTypes[0].startsWith("Ljava") &&
                    !m.parameterTypes[0].startsWith("Landroid") &&
                    (m.parameterTypes.size == 1 ||
                        (m.parameterTypes.size == 2 && m.parameterTypes[1] == "Z"))
            }
            check(enqueues.isNotEmpty()) { "popQueue enqueue cardinality 0" }
            enqueues.forEach { it.addInstructions(0, RETURN_VOID) }
            println("FloatingPopupBlocker: popQueue ${classDef.type} enqueues voided (${enqueues.size})")
        } ?: println("ANCHOR DRIFT WARNING: FloatingPopupBlocker popQueue (zng) unresolved")

        // 2) growthPushRunner (c22): case-1 guard â€” the server growth-push "pop"/"tip" popup
        //    (two-line liked-you/online banner from GrowthPushConfig). Other cases fall through.
        resolver.getAdClass("growthPushRunner")?.let { classDef ->
            val caseField = classDef.fields
                .firstOrNull { it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }?.name ?: "b"
            val runner = mutableClassDefBy(classDef).methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty() &&
                    !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            val rc = classDef.methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty()
            }?.implementation?.registerCount ?: 0
            if (runner == null || rc < 3) {
                println("ANCHOR DRIFT WARNING: FloatingPopupBlocker growthPushRunner run() unusable (rc=$rc)")
            } else {
                val guard = """
                    move-object/from16 v0, p0
                    iget v0, v0, ${classDef.type}->$caseField:I
                    const/4 v1, 0x1
                    if-ne v0, v1, :fpb_c22_skip
                    return-void
                    :fpb_c22_skip
                    nop
                """.trimIndent()
                runner.preflightSmali(guard, 6)
                runner.addInstructions(0, guard)
                println("FloatingPopupBlocker: growthPushRunner ${classDef.type}->${runner.name} case 1 guarded ($caseField)")
            }
        } ?: println("ANCHOR DRIFT WARNING: FloatingPopupBlocker growthPushRunner (c22) unresolved")

        // 3) matchedPopRunner (db0): case-11 guard â€” the 3800ms matched-text float (zad).
        resolver.getAdClass("matchedPopRunner")?.let { classDef ->
            val caseField = classDef.fields
                .firstOrNull { it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }?.name ?: "b"
            val runner = mutableClassDefBy(classDef).methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty() &&
                    !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            val rc = classDef.methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty()
            }?.implementation?.registerCount ?: 0
            if (runner == null || rc < 3) {
                println("ANCHOR DRIFT WARNING: FloatingPopupBlocker matchedPopRunner run() unusable (rc=$rc)")
            } else {
                val guard = """
                    move-object/from16 v0, p0
                    iget v0, v0, ${classDef.type}->$caseField:I
                    const/16 v1, 0xb
                    if-ne v0, v1, :fpb_db0_skip
                    return-void
                    :fpb_db0_skip
                    nop
                """.trimIndent()
                runner.preflightSmali(guard, 6)
                runner.addInstructions(0, guard)
                println("FloatingPopupBlocker: matchedPopRunner ${classDef.type}->${runner.name} case 11 guarded ($caseField)")
            }
        } ?: println("ANCHOR DRIFT WARNING: FloatingPopupBlocker matchedPopRunner (db0) unresolved")

        // 4) homeCoordinator (ddf): void the static d0(ddf, X)V showing the 2500ms
        //    "person like you, swipe your card" float â€” identified by shape plus the
        //    2500L wide literal, never by method name.
        resolver.getAdClass("homeCoordinator")?.let { classDef ->
            val targets = mutableClassDefBy(classDef).methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0] == classDef.type &&
                    m.parameterTypes[1].startsWith("L") && !m.parameterTypes[1].startsWith("Ljava") &&
                    m.cachedAdInstructions().any { instr ->
                        (instr.opcode == Opcode.CONST_WIDE_16 ||
                            instr.opcode == Opcode.CONST_WIDE_32 ||
                            instr.opcode == Opcode.CONST_WIDE) &&
                            instr is WideLiteralInstruction && instr.wideLiteral == 2500L
                    }
            }
            check(targets.size <= 1) { "ddf.d0 cardinality ${targets.size}" }
            targets.forEach { it.addInstructions(0, RETURN_VOID) }
            println("FloatingPopupBlocker: homeCoordinator ${classDef.type} voided (${targets.size})")
        } ?: println("ANCHOR DRIFT WARNING: FloatingPopupBlocker homeCoordinator (ddf) unresolved")

        // 5) matchFloatPoster (nr6): void f(Act,User,I,Z)V â€” the sole poster of the j32
        //    "X liked you" match-notification float. Stable signature, cardinality-checked.
        resolver.getAdClass("matchFloatPoster")?.let { classDef ->
            val targets = mutableClassDefBy(classDef).methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes == listOf(
                        "Lcom/p1/mobile/android/app/Act;",
                        "Lcom/p1/mobile/putong/data/User;", "I", "Z",
                    )
            }
            check(targets.size == 1) { "nr6.f cardinality ${targets.size}" }
            targets.forEach { it.addInstructions(0, RETURN_VOID) }
            println("FloatingPopupBlocker: matchFloatPoster ${classDef.type}->${targets.first().name} voided")
        } ?: println("ANCHOR DRIFT WARNING: FloatingPopupBlocker matchFloatPoster (nr6) unresolved")

        // 6) matchFloatRunner (hm2): the online-match animation float lives in the DEFAULT
        //    branch of a 3-case Runnable (0-2 = media picker, KEEP). Guard: skip when case >= 3.
        resolver.getAdClass("matchFloatRunner")?.let { classDef ->
            val caseField = classDef.fields
                .firstOrNull { it.type == "I" && !AccessFlags.STATIC.isSet(it.accessFlags) }?.name ?: "b"
            val runner = mutableClassDefBy(classDef).methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty() &&
                    !AccessFlags.STATIC.isSet(it.accessFlags)
            }
            val rc = classDef.methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty()
            }?.implementation?.registerCount ?: 0
            if (runner != null && rc >= 3) {
                val guard = """
                    move-object/from16 v0, p0
                    iget v0, v0, ${classDef.type}->$caseField:I
                    const/4 v1, 0x3
                    if-lt v0, v1, :fpb_hm2_skip
                    return-void
                    :fpb_hm2_skip
                    nop
                """.trimIndent()
                runner.preflightSmali(guard, 6)
                runner.addInstructions(0, guard)
                println("FloatingPopupBlocker: matchFloatRunner ${classDef.type}->${runner.name} case>=3 guarded ($caseField)")
            }
        } ?: println("ANCHOR DRIFT WARNING: FloatingPopupBlocker matchFloatRunner (hm2) unresolved")

        // 7) Generic sweep: any remaining obfuscated class whose run() shows a PopupWindow
        //    with NO switch inside (dedicated float poster) is voided wholesale. Switch
        //    dispatchers, coroutine continuations, the ad SDK and readable app packages are
        //    skipped here â€” dispatchers are only ever touched by the explicit case guards
        //    above, keeping the shared-dispatcher rule (gotcha #20) intact.
        val handled = setOfNotNull(
            "popQueue", "growthPushRunner", "matchedPopRunner",
            "homeCoordinator", "matchFloatPoster", "matchFloatRunner",
        ).mapNotNull { resolver.getAdClass(it)?.type }
        var swept = 0
        resolver.getPopupShowClasses().forEach { classDef ->
            if (classDef.type in handled) return@forEach
            val t = classDef.type
            if (!t.startsWith("Ll/") &&
                !(t.length <= 6 && t.startsWith("L") && t.endsWith(";") &&
                    t.substring(1, t.length - 1).all { c -> c.isLowerCase() || c.isDigit() })) {
                return@forEach
            }
            classDef.methods.any { it.name == "invokeSuspend" || it.name == "resumeWith" }
                .let { if (it) return@forEach }
            val runner = classDef.methods.firstOrNull {
                it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty() &&
                    !AccessFlags.STATIC.isSet(it.accessFlags)
            } ?: return@forEach
            // Opcode.getName() returns the lowercase dex mnemonic ("packed-switch"), so compare
            // the enum constants directly — `.name.startsWith(...)` would never match.
            val instrs = runner.cachedAdInstructions()
            if (instrs.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }) {
                return@forEach
            }
            mutableClassDefBy(classDef).methods
                .firstOrNull { it.name == "run" && it.returnType == "V" && it.parameterTypes.isEmpty() }
                ?.addInstructions(0, RETURN_VOID)
            swept++
            println("FloatingPopupBlocker sweep: voided $t run()")
        }
        if (swept > 0) println("FloatingPopupBlocker: sweep voided $swept dedicated float runner(s)")

        // â”€â”€ Town Tales swipe deck promo card (IntlVipCard renderer) â”€â”€
        // Class resolved by stable string anchor "e_intl_vip_churnback" (fingerprint declared at top
        // of this file) â€” NEVER by the obfuscated class name (AGENTS Version-Agnostic Fingerprints +
        // gotcha #18; the previous `classDefByOrNull("Ll/aan;")` lookup would silently no-op on the
        // next obfuscation cycle, reintroducing the card exactly like the uu7/ih9/ytb/zw3 name-reuse
        // incidents). Bind method selected by SIGNATURE ONLY: the (View,int,VirtualCardType,
        // FrameLayout)V tuple is unique on the renderer (verified against decompiled aan.java method
        // list â€” no other method carries this shape). Dropping the `m.name == "b"` filter removes a
        // second silent-failure surface if the interface method is renamed in a future cycle.
        // Cardinality check mirrors the CONVERSATION_PROMO_FILTER pattern earlier in this patch.
        intlVipCardRendererFingerprint.matchOrNull()?.classDef?.let { classDef ->
            val candidates = mutableClassDefBy(classDef).methods.filter { m ->
                m.returnType == "V" &&
                    m.parameterTypes == listOf(
                        "Landroid/view/View;",
                        "I",
                        "Lcom/p1/mobile/putong/core/data/VirtualCardType;",
                        "Landroid/widget/FrameLayout;",
                    )
            }
            check(candidates.size == 1) { "IntlVipCard bind signature cardinality ${candidates.size}" }
            candidates.forEach { bind ->
                bind.preflightSmali(TOWN_TALES_SWIPE_DECK, 4)
                bind.addInstructions(0, TOWN_TALES_SWIPE_DECK)
                println("TownTales OK: IntlVipCard bind ${classDef.type}->${bind.name} regs=${bind.implementation?.registerCount}")
            }
        } ?: println("ANCHOR DRIFT WARNING: Town Tales intlVipCardRenderer (e_intl_vip_churnback) resolved 0 classes")

        // ── Promo-surface audit kills (Dec 2026) ──────────────────────────────────────────
        // Resolved relationally in PatchUtils (officialAdvertRenderer/cu0FloatHost + reuse of
        // popQueue). All anchors are stable product strings / STABLE parameter-type shapes.
        // (The see-purchase-guide rcf case-1 dialog is handled in DialogCleanupPatch — do NOT
        // duplicate it here; gotcha #7.)

        // official_advert banner (hqf.b): renders the server campaign from CoreModule.c.i1.C
        // (ddf scheduled("official_advert") → re3 case9 → j5 → mh3.C). Void the slot fill
        // b(Act,ViewGroup)V at index 0 — no advert view is inflated/added and the advert_ok_
        // report never fires. Selected by the STABLE (Act,ViewGroup) void shape, never the name.
        resolver.getAdClass("officialAdvertRenderer")?.let { classDef ->
            val targets = mutableClassDefBy(classDef).methods.filter { m ->
                m.returnType == "V" &&
                    m.parameterTypes == listOf("Lcom/p1/mobile/android/app/Act;", "Landroid/view/ViewGroup;") &&
                    !AccessFlags.STATIC.isSet(m.accessFlags)
            }
            check(targets.size <= 1) { "hqf.b render cardinality ${targets.size}" }
            targets.forEach { it.addInstructions(0, RETURN_VOID) }
            println("PromoAudit: officialAdvert render ${classDef.type}->${targets.firstOrNull()?.name} voided (${targets.size})")
        } ?: println("ANCHOR DRIFT WARNING: officialAdvertRenderer (hqf) unresolved")

        // cu0 decor-banner float family: all promo banners (g50/gaf/mc4/tw3/CoreBusinessServiceIml
        // via cu0.b().d(tt0); ddf.d0 already dead at homeCoordinator) converge on the single
        // ViewGroup.addView render site cu0.e. Void THAT method (zero-register return-void, safe at
        // index 0 per gotcha #9) rather than each poster. Shape: instance void, one app-internal
        // ref param (the tt0 descriptor, obfuscated — matched only by position, never by name),
        // body calls android.view.ViewGroup.addView.
        resolver.getAdClass("cu0FloatHost")?.let { classDef ->
            val render = mutableClassDefBy(classDef).methods.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].startsWith("L") &&
                    !m.parameterTypes[0].startsWith("Ljava") &&
                    !m.parameterTypes[0].startsWith("Landroid") &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.cachedAdInstructions().any { instr ->
                        instr is ReferenceInstruction &&
                            (instr.reference as? MethodReference)?.let {
                                it.definingClass.toString() == "Landroid/view/ViewGroup;" && it.name == "addView"
                            } == true
                    }
            }
            if (render == null) {
                println("ANCHOR DRIFT WARNING: cu0FloatHost addView render method not found")
            } else {
                render.addInstructions(0, RETURN_VOID)
                println("PromoAudit: banner float render ${classDef.type}->${render.name} voided")
            }
        } ?: println("ANCHOR DRIFT WARNING: cu0FloatHost (cu0) unresolved")

        // pop-queue BYPASS KILL: zng.o (voided in block 1) is only ONE of many enqueue routes —
        // c4l/dhe/e10/nj7/o6h/oe7/v2l/wlf/NewMainBaseAct/CoreProviderImpl and bubble.e all call
        // y0h.a.f(x0h.a(...)) directly, and the whole sgj/MagicBubble family renders through the
        // SINGLE display gate zng.m(sgj,Z) (reached via sgj.h → dwh.a.m, where dwh.a IS zng).
        // z0h.f (the queue) is a MIXED functional/promo manager and must NOT be voided wholesale, so
        // the kill goes one level down at m: return false = "did not show" → z0h.e skips it and
        // drains the queue (z0h.g polls, no infinite loop). Shape: instance Z-returning 2-param
        // [app-ref, boolean]; sgj descriptor matched by position, never by name. Same class as the
        // n/o void, so this adds no new changed-class.
        resolver.getAdClass("popQueue")?.let { classDef ->
            val gate = mutableClassDefBy(classDef).methods.filter { m ->
                m.returnType == "Z" && m.parameterTypes.size == 2 &&
                    m.parameterTypes[1] == "Z" &&
                    m.parameterTypes[0].startsWith("L") &&
                    !m.parameterTypes[0].startsWith("Ljava") &&
                    !m.parameterTypes[0].startsWith("Landroid") &&
                    !AccessFlags.STATIC.isSet(m.accessFlags)
            }
            check(gate.size <= 1) { "popQueue sgj display-gate cardinality ${gate.size}" }
            gate.forEach { it.addInstructions(0, RETURN_FALSE) }
            println("PromoAudit: popQueue ${classDef.type} display gate ${gate.firstOrNull()?.name}(${gate.firstOrNull()?.parameterTypes?.joinToString(",")}) return-false (${gate.size})")
        } ?: println("ANCHOR DRIFT WARNING: popQueue display gate (zng) unresolved")

        // ── Deck virtual-card filter (homeCoordinator populate) ──
        // The static populate method (hef.z0 in 7.5.8, lgf.y0 in 7.5.9) populates the card
        // ArrayList via a44.r (was x34.r in 7.5.8), then copies it to the deck adapter before
        // notifyDataSetChanged. Two blank-card classes must be removed at the DATA level, because
        // every deck item is a UserProfileExpandedCardRoot with a visible card background
        // (core_home_expanded_card_bg) — hiding/voiding the renderer leaves the empty shell:
        //  a) Virtual cards with NO renderer in the ahf switch table (Unknown, SeeSuggestCard,
        //     FreeBoostIntroCard, FakeTimeLimit, OnlineMatchChatBootCard, OneMatchGuideCard,
        //     GreetGuideCard) — bff.s() returns null, VirtualCard.setAdapter(null) inflates
        //     nothing, yet the shell stays. Removed via ahf.a[ordinal] == 0.
        //  b) Promo cards whose renderer/bind IS voided by this patchset — IntlVipCard (Town
        //     Tales churn-back, TOWN_TALES_SWIPE_DECK GONE), NativeAdViewCard, MarryAdCard,
        //     FourSelectOneAdCard, DailySelectionAdCard. These ARE mapped in ahf (so (a) keeps
        //     them) but render empty after our kills → the reported blank card. Removed by
        //     STABLE enum-field identity (sget-object VirtualCardType-><CONST>), never ordinals
        //     (enum order churns between releases; field names are Gson/valueOf-stable).
        // Filter the list right after a44.r populates it: iterate with an Iterator, remove items
        // matching (a) or (b). Uses v3/v4/v8/v9/v10 as scratch (all free at injection point;
        // v5 is the target list, v0/v1/v2/v6/v7/v11/v12 are live — DEX-verified on lgf.y0
        // regs=13, a44.r at instr[26]). 32 instructions, preflight-checked. Injected at
        // index populateIdx+1 (after a44.r, before any list consumer).
        // RESOLUTION: obfuscation-immune — resolved by shape (static void 2-param) + behavioral
        // anchor (a44.r call in body), never by obfuscated method name (gotcha #17).
        resolver.getAdClass("homeCoordinator")?.let { classDef ->
            val mutableClassDef = mutableClassDefBy(classDef)
            val populateMethod = mutableClassDef.methods.firstOrNull { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0] == classDef.type &&
                    m.parameterTypes[1].startsWith("L") &&
                    !m.parameterTypes[1].startsWith("Ljava") &&
                    !m.parameterTypes[1].startsWith("Landroid") &&
                    m.cachedAdInstructions().any { instr ->
                        instr is ReferenceInstruction &&
                            (instr.reference as? MethodReference)?.let { ref ->
                                ref.definingClass == "Ll/a44;" && ref.name == "r"
                            } == true
                    }
            }
            if (populateMethod != null) {
                val instructions = populateMethod.implementation?.instructions?.toList() ?: emptyList()
                val populateIdx = instructions.indexOfFirst { instr ->
                    instr is ReferenceInstruction &&
                        (instr.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Ll/a44;" && ref.name == "r"
                        } == true
                }
                if (populateIdx >= 0) {
                    val deckFilter = """
                        invoke-virtual {v5}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
                        move-result-object v3
                        :vcf_loop
                        invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z
                        move-result v4
                        if-eqz v4, :vcf_done
                        invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                        move-result-object v8
                        check-cast v8, Lcom/p1/mobile/putong/core/api/CoreSuggested${'$'}UserInfo;
                        iget-object v9, v8, Lcom/p1/mobile/putong/core/api/CoreSuggested${'$'}UserInfo;->virtualCardType:Lcom/p1/mobile/putong/core/data/VirtualCardType;
                        if-eqz v9, :vcf_next
                        sget-object v10, Lcom/p1/mobile/putong/core/data/VirtualCardType;->IntlVipCard:Lcom/p1/mobile/putong/core/data/VirtualCardType;
                        if-eq v9, v10, :vcf_remove
                        sget-object v10, Lcom/p1/mobile/putong/core/data/VirtualCardType;->NativeAdViewCard:Lcom/p1/mobile/putong/core/data/VirtualCardType;
                        if-eq v9, v10, :vcf_remove
                        sget-object v10, Lcom/p1/mobile/putong/core/data/VirtualCardType;->MarryAdCard:Lcom/p1/mobile/putong/core/data/VirtualCardType;
                        if-eq v9, v10, :vcf_remove
                        sget-object v10, Lcom/p1/mobile/putong/core/data/VirtualCardType;->FourSelectOneAdCard:Lcom/p1/mobile/putong/core/data/VirtualCardType;
                        if-eq v9, v10, :vcf_remove
                        sget-object v10, Lcom/p1/mobile/putong/core/data/VirtualCardType;->DailySelectionAdCard:Lcom/p1/mobile/putong/core/data/VirtualCardType;
                        if-eq v9, v10, :vcf_remove
                        invoke-virtual {v9}, Lcom/p1/mobile/putong/core/data/VirtualCardType;->ordinal()I
                        move-result v4
                        sget-object v10, Ll/ahf;->a:[I
                        array-length v8, v10
                        if-lt v4, v8, :vcf_check
                        :vcf_remove
                        invoke-interface {v3}, Ljava/util/Iterator;->remove()V
                        goto :vcf_next
                        :vcf_check
                        aget v8, v10, v4
                        if-nez v8, :vcf_next
                        invoke-interface {v3}, Ljava/util/Iterator;->remove()V
                        :vcf_next
                        goto :vcf_loop
                        :vcf_done
                        nop
                    """
                    populateMethod.preflightSmali(deckFilter, 32)
                    populateMethod.addInstructions(populateIdx + 1, deckFilter)
                    println("DeckVirtualCardFilter: injected at index ${populateIdx + 1} in ${classDef.type}->${populateMethod.name} (regs=${populateMethod.implementation?.registerCount})")
                } else {
                    println("ANCHOR DRIFT WARNING: deckVirtualCardFilter a44.r call not found in ${populateMethod.name}")
                }
            } else {
                println("ANCHOR DRIFT WARNING: deckVirtualCardFilter populate method not found in ${classDef.type}")
            }
        } ?: println("ANCHOR DRIFT WARNING: deckVirtualCardFilter homeCoordinator unresolved")

    }
}
