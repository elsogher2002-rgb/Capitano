package com.example.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import com.example.viewmodel.GameActions
import com.example.viewmodel.GameViewModel

@Composable
fun TransferNegotiationDialog(
    lang: AppLanguage,
    player: Player,
    career: CareerSaveState,
    vm: GameViewModel,
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    val sellerClub = career.clubs.firstOrNull { it.id == player.clubId }
    val userSquad = career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    val isFreeAgent = player.clubId == "FREE_AGENT"
    val isLegend = player.clubId == "LEGENDS_POOL"

    var stage by remember(player.id) { mutableIntStateOf(if (isFreeAgent) 2 else 1) }
    var isLoan by remember(player.id) { mutableStateOf(false) }
    var loanBack by remember(player.id) { mutableStateOf(false) }
    var swapPlayerId by remember(player.id) { mutableStateOf<String?>(null) }
    var offerFeeText by remember(player.id) { mutableStateOf(player.marketValue.toString()) }
    var agreedFee by remember(player.id) { mutableLongStateOf(if (isFreeAgent) 0L else player.marketValue) }
    var bidOutcome by remember(player.id) { mutableStateOf<GameActions.ClubBidOutcome?>(null) }

    val contractDemand = remember(player.id, career.activeClubId) {
        vm.getPlayerContractDemand(player.id)
    }
    var wageText by remember(player.id) {
        mutableStateOf((contractDemand?.demandedWage ?: player.weeklyWage).toString())
    }
    var years by remember(player.id) { mutableIntStateOf(3) }
    var sellOn by remember(player.id) { mutableIntStateOf(10) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .fillMaxHeight(0.88f)
                .testTag("transfer_negotiation_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = PitchSurface,
            border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Header
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayerAvatarPortrait(
                        player = player,
                        primaryClubHex = sellerClub?.primaryColorHex ?: 0xFF334155,
                        secondaryClubHex = sellerClub?.secondaryColorHex ?: 0xFFF5B82E,
                        size = 50.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${player.name} (${player.position.code} • ${player.overall})", style = MaterialTheme.typography.titleLarge, color = ChalkWhite)
                        Text(
                            when {
                                isFreeAgent -> L10n.text(lang, "لاعب حر — انتقال مجاني $0", "Free Agent — $0 Transfer Fee")
                                isLegend -> L10n.text(lang, "أسطورة عالمية • القيمة ${CareerEngine.formatMoney(player.marketValue)}", "World Legend • Value ${CareerEngine.formatMoney(player.marketValue)}")
                                else -> "${if (lang == AppLanguage.ARABIC) sellerClub?.nameAr ?: "" else sellerClub?.nameEn ?: ""} • ${L10n.text(lang, "القيمة:", "Value:")} ${CareerEngine.formatMoney(player.marketValue)}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChampionshipGold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = ChalkWhite)
                    }
                }

                // 2-Stage Stepper Header
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = if (stage == 1) EmeraldDim else PitchCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (stage == 1) EmeraldFloodlight else PitchBorder)
                    ) {
                        Text(
                            L10n.text(lang, "1. مفاوضات النادي (رسوم الصفقة)", "1. Club-to-Club Bid"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (stage == 1) EmeraldFloodlight else MutedSlate,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = if (stage == 2) EmeraldDim else PitchCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (stage == 2) EmeraldFloodlight else PitchBorder)
                    ) {
                        Text(
                            L10n.text(lang, "2. مفاوضات اللاعب والوكيل (الراتب والعقد)", "2. Player & Agent Contract Talks"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (stage == 2) EmeraldFloodlight else MutedSlate,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Body
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeClub != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricPill(
                                L10n.text(lang, "ميزانية الانتقالات", "Transfer Budget"),
                                CareerEngine.formatMoney(activeClub.transferBudget),
                                EmeraldFloodlight,
                                Modifier.weight(1f)
                            )
                            MetricPill(
                                L10n.text(lang, "ميزانية الأجور/أسبوع", "Wage Budget/w"),
                                CareerEngine.formatMoney(activeClub.wageBudget),
                                ChampionshipGold,
                                Modifier.weight(1f)
                            )
                            MetricPill(
                                L10n.text(lang, "سمعة ناديك", "Club Rep"),
                                "${activeClub.reputation}",
                                SkyCyan,
                                Modifier.weight(0.8f)
                            )
                        }
                    }

                    if (stage == 1) {
                        // Stage 1: Club-to-Club Fee Negotiation
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(
                                selected = !isLoan,
                                onClick = { isLoan = false; bidOutcome = null },
                                label = { Text(L10n.text(lang, "شراء نهائي", "Permanent Transfer")) }
                            )
                            if (!isLegend) {
                                FilterChip(
                                    selected = isLoan,
                                    onClick = { isLoan = true; bidOutcome = null },
                                    label = { Text(L10n.text(lang, "استعارة لموسم", "1-Season Loan")) }
                                )
                            }
                        }

                        if (!isLoan) {
                            OutlinedTextField(
                                value = offerFeeText,
                                onValueChange = { offerFeeText = it.filter(Char::isDigit); bidOutcome = null },
                                label = { Text(L10n.text(lang, "قيمة العرض المالي ($)", "Transfer Bid ($)")) },
                                modifier = Modifier.fillMaxWidth().testTag("bid_fee_input"),
                                singleLine = true
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = {
                                    val base = maxOf(10_000L, (player.marketValue * 0.90).toLong())
                                    offerFeeText = base.toString(); bidOutcome = null
                                }, modifier = Modifier.weight(1f)) { Text("-10%") }
                                OutlinedButton(onClick = {
                                    offerFeeText = player.marketValue.toString(); bidOutcome = null
                                }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "السوق", "Market")) }
                                OutlinedButton(onClick = {
                                    val high = (player.marketValue * 1.15).toLong()
                                    offerFeeText = high.toString(); bidOutcome = null
                                }, modifier = Modifier.weight(1f)) { Text("+15%") }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = loanBack, onCheckedChange = { loanBack = it })
                                Text(L10n.text(lang, "إعارته لناديه الحالي موسماً واحداً بعد الشراء", "Loan back to selling club for 1 season"), color = ChalkWhite)
                            }
                            Text(L10n.text(lang, "صفقة تبادلية اختيارية (تخفيض المبلغ):", "Optional Player Swap (Reduces Cash Fee):"), style = MaterialTheme.typography.labelLarge, color = MutedSlate)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(userSquad.take(8)) { sp ->
                                    FilterChip(
                                        selected = swapPlayerId == sp.id,
                                        onClick = {
                                            swapPlayerId = if (swapPlayerId == sp.id) null else sp.id
                                            bidOutcome = null
                                        },
                                        label = { Text("${sp.name.substringAfterLast(" ")} (${CareerEngine.formatMoney(sp.marketValue)})") }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val feeVal = if (isLoan) 0L else (offerFeeText.toLongOrNull() ?: player.marketValue)
                                val res = vm.evaluateClubBid(player.id, feeVal, if (isLoan) null else swapPlayerId, isLoan)
                                bidOutcome = res
                                if (res is GameActions.ClubBidOutcome.Accepted) {
                                    agreedFee = res.agreedFee
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_club_bid_btn")
                        ) {
                            Text(L10n.text(lang, "تقديم العرض للنادي", "Submit Bid to Selling Club"))
                        }

                        when (val res = bidOutcome) {
                            is GameActions.ClubBidOutcome.Rejected -> {
                                Card(colors = CardDefaults.cardColors(containerColor = CrimsonDim), border = BorderStroke(1.dp, CrimsonRed)) {
                                    Text(
                                        "❌ ${if (lang == AppLanguage.ARABIC) res.reasonAr else res.reasonEn}",
                                        color = Color.White,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is GameActions.ClubBidOutcome.CounterOffer -> {
                                Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), border = BorderStroke(1.dp, ChampionshipGold)) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "🤝 ${if (lang == AppLanguage.ARABIC) res.messageAr else res.messageEn}",
                                            color = ChampionshipGold
                                        )
                                        val canPayCounter = (activeClub?.transferBudget ?: 0L) >= res.demandedFee
                                        Button(
                                            onClick = {
                                                offerFeeText = res.demandedFee.toString()
                                                agreedFee = res.demandedFee
                                                stage = 2
                                            },
                                            enabled = canPayCounter,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                if (canPayCounter) L10n.text(lang, "قبول السعر المطلوب والانتقال للاعب", "Accept Counter & Talk to Player")
                                                else L10n.text(lang, "الميزانية لا تكفي للسعر المطلوب", "Counter Exceeds Budget")
                                            )
                                        }
                                    }
                                }
                            }
                            is GameActions.ClubBidOutcome.Accepted -> {
                                Card(colors = CardDefaults.cardColors(containerColor = EmeraldDim), border = BorderStroke(1.dp, EmeraldFloodlight)) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "✅ ${if (lang == AppLanguage.ARABIC) res.messageAr else res.messageEn}",
                                            color = ChalkWhite
                                        )
                                        Button(
                                            onClick = { stage = 2 },
                                            modifier = Modifier.fillMaxWidth().testTag("proceed_player_talks_btn")
                                        ) {
                                            Text(L10n.text(lang, "التالي: مفاوضة اللاعب على الراتب ←", "Next: Negotiate Player Contract →"))
                                        }
                                    }
                                }
                            }
                            null -> Unit
                        }
                    } else {
                        // Stage 2: Player & Agent Wage + Contract Length Talks
                        val demand = contractDemand
                        Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    L10n.text(
                                        lang,
                                        "متطلبات اللاعب ووكيله (${player.agentName})",
                                        "Player & Agent Demands (${player.agentName})"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampionshipGold
                                )
                                Text(
                                    L10n.text(
                                        lang,
                                        "رسوم النادي المتفق عليها: ${CareerEngine.formatMoney(agreedFee)} • الراتب المطلوب: ${CareerEngine.formatMoney(demand?.demandedWage ?: player.weeklyWage)}/أسبوع",
                                        "Agreed Club Fee: ${CareerEngine.formatMoney(agreedFee)} • Demanded Wage: ${CareerEngine.formatMoney(demand?.demandedWage ?: player.weeklyWage)}/w"
                                    ),
                                    color = EmeraldFloodlight
                                )
                                if (demand != null && (demand.blockerAr != null || demand.blockerEn != null)) {
                                    Surface(color = CrimsonDim, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, CrimsonRed)) {
                                        Text(
                                            "⚠️ ${if (lang == AppLanguage.ARABIC) demand.blockerAr ?: "" else demand.blockerEn ?: ""}",
                                            color = Color.White,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = wageText,
                            onValueChange = { wageText = it.filter(Char::isDigit) },
                            label = { Text(L10n.text(lang, "الراتب الأسبوعي المعروض ($)", "Offered Weekly Wage ($)")) },
                            modifier = Modifier.fillMaxWidth().testTag("player_wage_input"),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val reqWage = demand?.demandedWage ?: player.weeklyWage
                            OutlinedButton(onClick = { wageText = reqWage.toString() }, modifier = Modifier.weight(1f)) {
                                Text(L10n.text(lang, "المطلوب (${CareerEngine.formatMoney(reqWage)})", "Match Demand"))
                            }
                            OutlinedButton(onClick = { wageText = ((reqWage * 1.1).toLong()).toString() }, modifier = Modifier.weight(1f)) {
                                Text("+10%")
                            }
                        }
                        Text(L10n.text(lang, "مدة العقد:", "Contract Length:"), style = MaterialTheme.typography.labelLarge, color = ChalkWhite)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(1, 2, 3, 4, 5).forEach { y ->
                                FilterChip(selected = years == y, onClick = { years = y }, label = { Text("${y}y") })
                            }
                        }
                        Text(L10n.text(lang, "نسبة إعادة البيع للنادي السابق:", "Sell-On Clause %:"), style = MaterialTheme.typography.labelLarge, color = MutedSlate)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0, 10, 15, 20).forEach { pct ->
                                FilterChip(selected = sellOn == pct, onClick = { sellOn = pct }, label = { Text("$pct%") })
                            }
                        }

                        val canSignNow = demand == null || (demand.isReputationOk && demand.isBudgetOk)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!isFreeAgent) {
                                OutlinedButton(onClick = { stage = 1 }, modifier = Modifier.weight(0.7f).height(48.dp)) {
                                    Text(L10n.text(lang, "رجوع", "Back"))
                                }
                            }
                            Button(
                                onClick = {
                                    val wageVal = wageText.toLongOrNull() ?: (demand?.demandedWage ?: player.weeklyWage)
                                    val ok = vm.signPlayer(
                                        playerId = player.id,
                                        fee = agreedFee,
                                        wage = wageVal,
                                        years = years,
                                        sellOn = sellOn,
                                        swapId = if (isLoan) null else swapPlayerId,
                                        isLoan = isLoan,
                                        loanBack = loanBack
                                    )
                                    if (ok) onCompleted()
                                },
                                enabled = canSignNow,
                                modifier = Modifier.weight(1.3f).height(48.dp).testTag("finalize_signing_btn")
                            ) {
                                Text(L10n.text(lang, "توقيع العقد وإتمام الصفقة", "Sign Contract & Complete"))
                            }
                        }
                    }
                }
            }
        }
    }
}
