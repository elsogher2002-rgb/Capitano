package com.example.online

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class OnlineRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val roomName: String = "",
    val leagueId: String = "",
    val leagueNameAr: String = "",
    val leagueNameEn: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val memberUids: List<String> = emptyList(),
    val publicVisible: Boolean = true,
    val seasonNumber: Long = 1L,
    val currentMatchday: Long = 1L,
    val totalMatchdays: Long = 14L,
    val cupStage: String = "Quarter-Final",
    val status: String = "ACTIVE",
    val championClubName: String = "",
    val championManagerName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineRoomTeam(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val clubId: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val shortName: String = "",
    val primaryColorHex: Long = 0xFF10B981L,
    val secondaryColorHex: Long = 0xFFFFFFFFL,
    val overallRating: Long = 70L,
    val transferBudget: Long = 5_000_000L,
    val claimedByUid: String = "",
    val claimedByName: String = "",
    val played: Long = 0L,
    val won: Long = 0L,
    val drawn: Long = 0L,
    val lost: Long = 0L,
    val goalsFor: Long = 0L,
    val goalsAgainst: Long = 0L,
    val points: Long = 0L,
    val cupActive: Boolean = true,
    val topScorerName: String = "",
    val topScorerGoals: Long = 0L,
    val roomPublic: Boolean = true,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val goalDifference: Long get() = goalsFor - goalsAgainst
    val claimedFlag: Boolean get() = claimedByUid.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class OnlineChatMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val clubName: String = "",
    val message: String = "",
    val roomPublic: Boolean = true,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineTransferOffer(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val fromUid: String = "",
    val fromManagerName: String = "",
    val fromClubId: String = "",
    val fromClubName: String = "",
    val toUid: String = "",
    val toClubId: String = "",
    val toClubName: String = "",
    val playerHint: String = "",
    val fee: Long = 0L,
    val ovrBoost: Long = 1L,
    val status: String = "PENDING",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineFixture(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val matchday: Long = 1L,
    val homeClubId: String = "",
    val awayClubId: String = "",
    val homeName: String = "",
    val awayName: String = "",
    val homeScore: Long = 0L,
    val awayScore: Long = 0L,
    val matchPlayed: Boolean = false,
    val cupBracket: Boolean = false,
    val roundLabel: String = "",
    val roomPublic: Boolean = true,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineSeasonHistory(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val seasonNumber: Long = 1L,
    val championClubName: String = "",
    val championManagerName: String = "",
    val cupWinnerName: String = "",
    val topScorerName: String = "",
    val roomPublic: Boolean = true,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalChampionEntry(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomName: String = "",
    val leagueNameAr: String = "",
    val leagueNameEn: String = "",
    val seasonNumber: Long = 1L,
    val clubNameAr: String = "",
    val clubNameEn: String = "",
    val managerUid: String = "",
    val managerName: String = "",
    val points: Long = 0L,
    val goalDifference: Long = 0L,
    val championsScore: Long = 0L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
