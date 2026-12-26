package com.example.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    val userSquad = career.players.filter {
        it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired
    }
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
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 680.dp
            Surface(
                modifier = Modifier
                    .fillMaxWidth(if (isWide) 0.78f else 0.95f)
                    .fillMaxHeight(if (isWide) 0.88f else 0.91f)
                    .testTag("transfer_negotiation_dialog"),
                shape = RoundedCornerShape(24.dp),
                color = PitchSurface,
                border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = PitchCardElevated, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlayerAvatarPortrait(
                                    player = player,
                                    primaryClubHex = sellerClub?.primaryColorHex ?: 0xFF334155,
                                    secondaryClubHex = sellerClub?.secondaryColorHex ?: 0xFFF5B82E,
                                    size = 50.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "${player.name} (${player.position.code} • ${player.overall})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        when {
                                            isFreeAgent -> L10n.text(lang, "لاعب حر — انتقال مجاني $0", "Free Agent — $0 Transfer Fee")
                                            isLegend -> L10n.text(lang, "أسطورة عالمية • ${CareerEngine.formatMoney(player.marketValue)}", "World Legend • ${CareerEngine.formatMoney(player.marketValue)}")
                                            else -> "${if (lang == AppLanguage.ARABIC) sellerClub?.nameAr ?: "" else sellerClub?.nameEn ?: ""} • ${CareerEngine.formatMoney(player.marketValue)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = ChampionshipGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = onDismiss) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ChalkWhite)
                                }
                            }

                            // 2-Stage Stepper Header
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StagePill(
                                    stepNumber = "1",
                                    label = L10n.text(lang, "عرض النادي", "Club Bid"),
                                    active = stage == 1,
                                    completed = stage > 1,
                                    modifier = Modifier.weight(1f)
                                )
                                StagePill(
                                    stepNumber = "2",
                                    label = L10n.text(lang, "عقد اللاعب", "Player Terms"),
                                    active = stage == 2,
                                    completed = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.08f))

                    // Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (activeClub != null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                BudgetStatCard(
                                    label = L10n.text(lang, "الانتقالات", "Transfer"),
                                    value = CareerEngine.formatMoney(activeClub.transferBudget),
                                    color = EmeraldFloodlight,
                                    modifier = Modifier.weight(1f)
                                )
                                BudgetStatCard(
                                    label = L10n.text(lang, "الأجور/أسبوع", "Wages/w"),
                                    value = CareerEngine.formatMoney(activeClub.wageBudget),
                                    color = ChampionshipGold,
                                    modifier = Modifier.weight(1f)
                                )
                                BudgetStatCard(
                                    label = L10n.text(lang, "السمعة", "Rep"),
                                    value = "${activeClub.reputation}",
                                    color = SkyCyan,
                                    modifier = Modifier.weight(0.75f)
                                )
                            }
                        }

                        if (stage == 1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(
                                    selected = !isLoan,
                                    onClick = { isLoan = false; bidOutcome = null },
                                    label = { Text(L10n.text(lang, "شراء نهائي", "Permanent"), maxLines = 1) }
                                )
                                if (!isLegend) {
                                    FilterChip(
                                        selected = isLoan,
                                        onClick = { isLoan = true; bidOutcome = null },
                                        label = { Text(L10n.text(lang, "استعارة موسم", "1-Season Loan"), maxLines = 1) }
                                    )
                                }
                            }

                            if (!isLoan) {
                                OutlinedTextField(
                                    value = offerFeeText,
                                    onValueChange = { offerFeeText = it.filter(Char::isDigit); bidOutcome = null },
                                    label = { Text(L10n.text(lang, "قيمة العرض المالي ($)", "Transfer Bid ($)")) },
                                    modifier = Modifier.fillMaxWidth().testTag("bid_fee_input"),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            offerFeeText = maxOf(10_000L, (player.marketValue * 0.90).toLong()).toString()
                                            bidOutcome = null
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text("-10%", fontFamily = JetBrainsMonoFontFamily) }
                                    OutlinedButton(
                                        onClick = {
                                            offerFeeText = player.marketValue.toString()
                                            bidOutcome = null
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text(L10n.text(lang, "السوق", "Market"), maxLines = 1) }
                                    OutlinedButton(
                                        onClick = {
                                            offerFeeText = ((player.marketValue * 1.15).toLong()).toString()
                                            bidOutcome = null
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text("+15%", fontFamily = JetBrainsMonoFontFamily) }
                                }
                                Surface(
                                    color = PitchCard,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(checked = loanBack, onCheckedChange = { loanBack = it })
                                        Text(
                                            L10n.text(lang, "إعارته لناديه الحالي موسماً واحداً", "Loan back to seller for 1 season"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChalkWhite
                                        )
                                    }
                                }
                                Text(
                                    L10n.text(lang, "صفقة تبادلية اختيارية (تخفيض المبلغ):", "Optional Player Swap (Reduces Fee):"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSlate
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(userSquad.take(10)) { sp ->
                                        FilterChip(
                                            selected = swapPlayerId == sp.id,
                                            onClick = {
                                                swapPlayerId = if (swapPlayerId == sp.id) null else sp.id
                                                bidOutcome = null
                                            },
                                            label = {
                                                Text(
                                                    "${sp.name.substringAfterLast(" ")} (${CareerEngine.formatMoney(sp.marketValue)})",
                                                    maxLines = 1
                                                )
                                            }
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
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_club_bid_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112))
                            ) {
                                Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(L10n.text(lang, "تقديم العرض للنادي", "Submit Bid to Club"), fontWeight = FontWeight.Bold)
                            }

                            when (val res = bidOutcome) {
                                is GameActions.ClubBidOutcome.Rejected -> {
                                    Surface(
                                        color = CrimsonDim,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, CrimsonRed),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            if (lang == AppLanguage.ARABIC) res.reasonAr else res.reasonEn,
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                is GameActions.ClubBidOutcome.CounterOffer -> {
                                    Surface(
                                        color = PitchCardElevated,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.7f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                if (lang == AppLanguage.ARABIC) res.messageAr else res.messageEn,
                                                color = ChampionshipGold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            val canPayCounter = (activeClub?.transferBudget ?: 0L) >= res.demandedFee
                                            Button(
                                                onClick = {
                                                    offerFeeText = res.demandedFee.toString()
                                                    agreedFee = res.demandedFee
                                                    stage = 2
                                                },
                                                enabled = canPayCounter,
                                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    if (canPayCounter) L10n.text(lang, "قبول السعر والانتقال للاعب", "Accept Counter & Continue")
                                                    else L10n.text(lang, "الميزانية لا تكفي", "Counter Exceeds Budget"),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                is GameActions.ClubBidOutcome.Accepted -> {
                                    Surface(
                                        color = EmeraldDim,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, EmeraldFloodlight),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                if (lang == AppLanguage.ARABIC) res.messageAr else res.messageEn,
                                                color = ChalkWhite,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Button(
                                                onClick = { stage = 2 },
                                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("proceed_player_talks_btn"),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(L10n.text(lang, "التالي: التفاوض مع اللاعب", "Next: Player Contract Talks"), fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                null -> Unit
                            }
                        } else {
                            // Stage 2: Player & Agent Terms
                            val demand = contractDemand
                            Surface(
                                color = PitchCardElevated,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        L10n.text(lang, "متطلبات الوكيل: ${player.agentName}", "Agent Demands: ${player.agentName}"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChampionshipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        L10n.text(
                                            lang,
                                            "الرسوم المتفق عليها: ${CareerEngine.formatMoney(agreedFee)} • المطلوب: ${CareerEngine.formatMoney(demand?.demandedWage ?: player.weeklyWage)}/أسبوع",
                                            "Agreed Fee: ${CareerEngine.formatMoney(agreedFee)} • Demand: ${CareerEngine.formatMoney(demand?.demandedWage ?: player.weeklyWage)}/w"
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = EmeraldFloodlight
                                    )
                                    if (demand != null && (demand.blockerAr != null || demand.blockerEn != null)) {
                                        Surface(
                                            color = CrimsonDim,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, CrimsonRed)
                                        ) {
                                            Text(
                                                if (lang == AppLanguage.ARABIC) demand.blockerAr ?: "" else demand.blockerEn ?: "",
                                                color = Color.White,
                                                style = MaterialTheme.typography.bodySmall,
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
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                val reqWage = demand?.demandedWage ?: player.weeklyWage
                                OutlinedButton(
                                    onClick = { wageText = reqWage.toString() },
                                    modifier = Modifier.weight(1.2f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        L10n.text(lang, "المطلوب (${CareerEngine.formatMoney(reqWage)})", "Match (${CareerEngine.formatMoney(reqWage)})"),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { wageText = ((reqWage * 1.1).toLong()).toString() },
                                    modifier = Modifier.weight(0.8f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("+10%", fontFamily = JetBrainsMonoFontFamily)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(L10n.text(lang, "مدة العقد", "Contract Length"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(1, 2, 3, 4, 5)) { y ->
                                        FilterChip(
                                            selected = years == y,
                                            onClick = { years = y },
                                            label = { Text("${y}y", fontFamily = JetBrainsMonoFontFamily) }
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(L10n.text(lang, "نسبة إعادة البيع للنادي السابق", "Sell-On Clause %"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(0, 10, 15, 20)) { pct ->
                                        FilterChip(
                                            selected = sellOn == pct,
                                            onClick = { sellOn = pct },
                                            label = { Text("$pct%", fontFamily = JetBrainsMonoFontFamily) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Sticky footer for Stage 2 signing
                    if (stage == 2) {
                        val demand = contractDemand
                        val canSignNow = demand == null || (demand.isReputationOk && demand.isBudgetOk)
                        HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.08f))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PitchCardElevated)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            if (!isFreeAgent) {
                                OutlinedButton(
                                    onClick = { stage = 1 },
                                    modifier = Modifier.weight(0.65f).height(52.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(L10n.text(lang, "رجوع", "Back"), maxLines = 1)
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
                                modifier = Modifier.weight(1.35f).height(52.dp).testTag("finalize_signing_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112))
                            ) {
                                Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.text(lang, "توقيع العقد وإتمام الصفقة", "Sign & Complete Deal"), fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StagePill(
    stepNumber: String,
    label: String,
    active: Boolean,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = when {
        active -> EmeraldDim
        completed -> GoldContainer
        else -> PitchSurface
    }
    val border = when {
        active -> EmeraldFloodlight
        completed -> ChampionshipGold.copy(alpha = 0.6f)
        else -> Color.White.copy(alpha = 0.08f)
    }
    val tint = when {
        active -> EmeraldFloodlight
        completed -> ChampionshipGold
        else -> MutedSlate
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = tint.copy(alpha = 0.22f),
                shape = CircleShape,
                modifier = Modifier.size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (completed) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                    } else {
                        Text(
                            stepNumber,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = tint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BudgetStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
            Text(
                value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
