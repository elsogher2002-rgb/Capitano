package com.example.online

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.world.WorldCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

class OnlineLeagueRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب جوجل لدخول رومات الدوري أونلاين")
    }

    fun observePublicRooms(): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("publicVisible", true)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, "rooms", uid)
                    throw error
                }
        )
    }

    fun observeMyRooms(): Flow<List<OnlineRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, "rooms", uid)
                    throw error
                }
        )
    }

    fun observeRoom(roomId: String): Flow<OnlineRoom?> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId"
        emitAll(
            db.collection("rooms").document(roomId)
                .snapshots()
                .map { snap ->
                    snap.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomTeams(roomId: String, isPublicRoom: Boolean): Flow<List<OnlineRoomTeam>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/teams"
        val query = if (isPublicRoom) {
            db.collection("rooms").document(roomId).collection("teams").whereEqualTo("roomPublic", true)
        } else {
            db.collection("rooms").document(roomId).collection("teams").whereArrayContains("memberUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OnlineRoomTeam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<OnlineRoomTeam> { it.points }
                                .thenByDescending { it.goalDifference }
                                .thenByDescending { it.goalsFor }
                                .thenByDescending { it.overallRating }
                        )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomChat(roomId: String, isPublicRoom: Boolean): Flow<List<OnlineChatMessage>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/chat"
        val query = if (isPublicRoom) {
            db.collection("rooms").document(roomId).collection("chat").whereEqualTo("roomPublic", true)
        } else {
            db.collection("rooms").document(roomId).collection("chat").whereArrayContains("memberUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OnlineChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomTransfers(roomId: String): Flow<List<OnlineTransferOffer>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/transfers"
        emitAll(
            db.collection("rooms").document(roomId).collection("transfers")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineTransferOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomFixtures(roomId: String, isPublicRoom: Boolean): Flow<List<OnlineFixture>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/fixtures"
        val query = if (isPublicRoom) {
            db.collection("rooms").document(roomId).collection("fixtures").whereEqualTo("roomPublic", true)
        } else {
            db.collection("rooms").document(roomId).collection("fixtures").whereArrayContains("memberUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OnlineFixture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<OnlineFixture> { it.cupBracket }.thenBy { it.matchday })
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRoomHistory(roomId: String, isPublicRoom: Boolean): Flow<List<OnlineSeasonHistory>> = flow {
        val uid = requireUserId()
        val path = "rooms/$roomId/history"
        val query = if (isPublicRoom) {
            db.collection("rooms").document(roomId).collection("history").whereEqualTo("roomPublic", true)
        } else {
            db.collection("rooms").document(roomId).collection("history").whereArrayContains("memberUids", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(OnlineSeasonHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.seasonNumber }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeGlobalChampions(): Flow<List<GlobalChampionEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("champions")
                .whereEqualTo("publicVisible", true)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(GlobalChampionEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.championsScore }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, "champions", uid)
                    throw error
                }
        )
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun createRoom(
        leagueId: String,
        roomName: String,
        managerName: String,
        publicVisible: Boolean = true
    ): Result<OnlineRoom> {
        var currentPath = "rooms"
        return try {
            val uid = requireUserId()
            val cleanRoomName = roomName.trim().take(56).ifBlank { "دوري كابيتانو" }
            val cleanManager = managerName.trim().take(45).ifBlank { auth.currentUser?.displayName ?: "مدرب" }
            val tier1Leagues = WorldCatalog.leagues.filter { it.tier == 1 }
            val league = tier1Leagues.firstOrNull { it.id == leagueId } ?: tier1Leagues.first()
            val seededClubs = league.clubs.take(12)
            val totalMatchdays = ((seededClubs.size - 1).coerceAtLeast(1) * 2).toLong()

            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val roomCode = "CAP" + (1..3).map { chars.random() }.joinToString("")
            val roomId = "room_$roomCode"
            currentPath = "rooms/$roomId"

            val roomPayload = mapOf(
                "roomCode" to roomCode,
                "roomName" to cleanRoomName,
                "leagueId" to league.id,
                "leagueNameAr" to league.nameAr,
                "leagueNameEn" to league.nameEn,
                "ownerUid" to uid,
                "ownerName" to cleanManager,
                "memberUids" to listOf(uid),
                "publicVisible" to publicVisible,
                "seasonNumber" to 1L,
                "currentMatchday" to 1L,
                "totalMatchdays" to totalMatchdays,
                "cupStage" to "Quarter-Final",
                "status" to "ACTIVE",
                "championClubName" to "",
                "championManagerName" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rooms").document(roomId).set(roomPayload).await()

            val batch = db.batch()
            seededClubs.forEachIndexed { idx, c ->
                val ovr = (c.rep * 0.72 + 24).toLong().coerceIn(55L, 90L)
                val budget = when {
                    c.rep >= 85 -> 60_000_000L
                    c.rep >= 75 -> 20_000_000L
                    c.rep >= 60 -> 5_000_000L
                    else -> 800_000L
                }
                val topStarName = c.stars.firstOrNull()?.first ?: "${c.short} Captain"
                val teamRef = db.collection("rooms").document(roomId).collection("teams").document(c.id)
                batch.set(
                    teamRef,
                    mapOf(
                        "roomId" to roomId,
                        "clubId" to c.id,
                        "nameAr" to c.nameAr,
                        "nameEn" to c.nameEn,
                        "shortName" to c.short,
                        "primaryColorHex" to c.primary,
                        "secondaryColorHex" to c.secondary,
                        "overallRating" to ovr,
                        "transferBudget" to budget,
                        "claimedByUid" to "",
                        "claimedByName" to "",
                        "played" to 0L,
                        "won" to 0L,
                        "drawn" to 0L,
                        "lost" to 0L,
                        "goalsFor" to 0L,
                        "goalsAgainst" to 0L,
                        "points" to 0L,
                        "cupActive" to true,
                        "topScorerName" to topStarName,
                        "topScorerGoals" to 0L,
                        "roomPublic" to publicVisible,
                        "memberUids" to listOf(uid),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Schedule Round-Robin fixtures (double round)
            val fixtures = buildRoundRobinFixtures(roomId, seededClubs.map { it.id to it.nameAr }, publicVisible, listOf(uid))
            fixtures.forEachIndexed { fIdx, fxMap ->
                val fRef = db.collection("rooms").document(roomId).collection("fixtures").document("fx_s1_${fIdx + 1}")
                batch.set(fRef, fxMap)
            }

            // Initial room chat welcome
            val welcomeRef = db.collection("rooms").document(roomId).collection("chat").document("msg_welcome")
            batch.set(
                welcomeRef,
                mapOf(
                    "roomId" to roomId,
                    "senderUid" to uid,
                    "senderName" to cleanManager,
                    "clubName" to (seededClubs.firstOrNull()?.nameAr ?: cleanRoomName),
                    "message" to "أهلاً بكم في روم $cleanRoomName! الكود: $roomCode",
                    "roomPublic" to publicVisible,
                    "memberUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(
                OnlineRoom(
                    id = roomId,
                    roomCode = roomCode,
                    roomName = cleanRoomName,
                    leagueId = league.id,
                    leagueNameAr = league.nameAr,
                    leagueNameEn = league.nameEn,
                    ownerUid = uid,
                    ownerName = cleanManager,
                    memberUids = listOf(uid),
                    publicVisible = publicVisible,
                    seasonNumber = 1L,
                    currentMatchday = 1L,
                    totalMatchdays = totalMatchdays
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoomByCode(rawCode: String): Result<OnlineRoom> {
        val code = rawCode.trim().uppercase().removePrefix("ROOM_")
        if (code.length < 4) {
            return Result.failure(IllegalArgumentException("أدخل كود الروم الصحيح (مثال: CAP742)"))
        }
        val roomId = "room_$code"
        val path = "rooms/$roomId"
        return try {
            val uid = requireUserId()
            val roomSnap = db.collection("rooms").document(roomId).get().await()
            val room = roomSnap.toObject(OnlineRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("لا توجد غرفة بهذا الكود: $code"))

            if (uid !in room.memberUids) {
                if (room.memberUids.size >= 24) {
                    return Result.failure(IllegalStateException("الغرفة ممتلئة حالياً (الحد الأقصى 24 مدرباً)"))
                }
                db.collection("rooms").document(roomId).update(
                    mapOf(
                        "memberUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                if (!room.publicVisible) {
                    syncMemberUidToSubcollections(roomId, uid)
                }
            }
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncMemberUidToSubcollections(roomId: String, uid: String) {
        val batch = db.batch()
        db.collection("rooms").document(roomId).collection("teams")
            .whereEqualTo("roomPublic", false).get().await().documents.forEach { d ->
                batch.update(d.reference, mapOf("memberUids" to FieldValue.arrayUnion(uid), "updatedAt" to FieldValue.serverTimestamp()))
            }
        db.collection("rooms").document(roomId).collection("fixtures")
            .whereEqualTo("roomPublic", false).get().await().documents.forEach { d ->
                batch.update(d.reference, mapOf("memberUids" to FieldValue.arrayUnion(uid), "updatedAt" to FieldValue.serverTimestamp()))
            }
        batch.commit().await()
    }

    suspend fun claimClub(roomId: String, clubId: String, managerName: String): Result<Unit> {
        val path = "rooms/$roomId/teams/$clubId"
        return try {
            val uid = requireUserId()
            val cleanName = managerName.trim().take(45).ifBlank { auth.currentUser?.displayName ?: "مدرب" }

            // Ensure user is registered in room memberUids first
            val roomRef = db.collection("rooms").document(roomId)
            val roomSnap = roomRef.get().await()
            val currentMembers = (roomSnap.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            if (uid !in currentMembers) {
                roomRef.update(
                    mapOf(
                        "memberUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Prevent a single manager from claiming more than one club in the same room
            val existingUserTeams = db.collection("rooms").document(roomId).collection("teams")
                .whereEqualTo("claimedByUid", uid).get().await()
            if (existingUserTeams.documents.any { it.id != clubId }) {
                return Result.failure(IllegalStateException("لديك نادي محجوز بالفعل في هذا الدوري! فك الحجز أولاً لو تريد التبديل."))
            }

            // Transaction enforces exclusive lock: fails cleanly if another manager just claimed the club
            db.runTransaction { tx ->
                val teamRef = db.collection("rooms").document(roomId).collection("teams").document(clubId)
                val snap = tx.get(teamRef)
                val existingClaim = snap.getString("claimedByUid").orEmpty()
                if (existingClaim.isNotBlank() && existingClaim != uid) {
                    val holder = snap.getString("claimedByName").orEmpty()
                    throw IllegalStateException("هذا النادي محجوز بالفعل للمدرب $holder!")
                }
                if (existingClaim.isBlank()) {
                    tx.update(
                        teamRef,
                        mapOf(
                            "claimedByUid" to uid,
                            "claimedByName" to cleanName,
                            "memberUids" to FieldValue.arrayUnion(uid),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun releaseClub(roomId: String, clubId: String): Result<Unit> {
        val path = "rooms/$roomId/teams/$clubId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("teams").document(clubId)
                .update(
                    mapOf(
                        "claimedByUid" to "",
                        "claimedByName" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        roomId: String,
        senderName: String,
        clubName: String,
        message: String,
        roomPublic: Boolean,
        memberUids: List<String>
    ): Result<Unit> {
        val cleanMsg = message.trim().take(380)
        if (cleanMsg.isBlank()) return Result.failure(IllegalArgumentException("اكتب رسالة أولاً"))
        val msgRef = db.collection("rooms").document(roomId).collection("chat").document()
        return try {
            val uid = requireUserId()
            msgRef.set(
                mapOf(
                    "roomId" to roomId,
                    "senderUid" to uid,
                    "senderName" to senderName.trim().take(45).ifBlank { "مدرب" },
                    "clubName" to clubName.trim().take(50),
                    "message" to cleanMsg,
                    "roomPublic" to roomPublic,
                    "memberUids" to (memberUids + uid).distinct().take(24),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendTransferOffer(
        roomId: String,
        fromClub: OnlineRoomTeam,
        toClub: OnlineRoomTeam,
        fromManagerName: String,
        playerHint: String,
        fee: Long
    ): Result<Unit> {
        val cleanHint = playerHint.trim().take(70).ifBlank { "نجم الفريق الأول" }
        val boundedFee = fee.coerceIn(50_000L, 450_000_000L)
        if (toClub.claimedByUid.isBlank()) {
            return Result.failure(IllegalStateException("لا يمكن التفاوض مباشرة إلا مع نادٍ يقوده مدرب حقيقي في الروم"))
        }
        if (fromClub.transferBudget < boundedFee) {
            return Result.failure(IllegalStateException("ميزانية ناديك لا تكفي لهذا العرض"))
        }
        val offerRef = db.collection("rooms").document(roomId).collection("transfers").document()
        return try {
            val uid = requireUserId()
            if (toClub.claimedByUid == uid) {
                return Result.failure(IllegalStateException("لا يمكنك إرسال عرض لنفسك"))
            }
            val boost = when {
                boundedFee >= 20_000_000L -> 3L
                boundedFee >= 5_000_000L -> 2L
                else -> 1L
            }
            offerRef.set(
                mapOf(
                    "roomId" to roomId,
                    "fromUid" to uid,
                    "fromManagerName" to fromManagerName.trim().take(45).ifBlank { "مدرب" },
                    "fromClubId" to fromClub.clubId,
                    "fromClubName" to fromClub.nameAr,
                    "toUid" to toClub.claimedByUid,
                    "toClubId" to toClub.clubId,
                    "toClubName" to toClub.nameAr,
                    "playerHint" to cleanHint,
                    "fee" to boundedFee,
                    "ovrBoost" to boost,
                    "status" to "PENDING",
                    "participantUids" to listOf(uid, toClub.claimedByUid),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, offerRef.path)
            Result.failure(e)
        }
    }

    suspend fun respondTransferOffer(
        roomId: String,
        offer: OnlineTransferOffer,
        accept: Boolean
    ): Result<Unit> {
        val offerRef = db.collection("rooms").document(roomId).collection("transfers").document(offer.id)
        return try {
            requireUserId()
            val newStatus = if (accept) "ACCEPTED" else "REJECTED"
            val batch = db.batch()
            batch.update(
                offerRef,
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (accept) {
                val buyerRef = db.collection("rooms").document(roomId).collection("teams").document(offer.fromClubId)
                val sellerRef = db.collection("rooms").document(roomId).collection("teams").document(offer.toClubId)
                val buyerSnap = buyerRef.get().await()
                val sellerSnap = sellerRef.get().await()
                val buyerBudget = (buyerSnap.getLong("transferBudget") ?: 0L)
                val buyerOvr = (buyerSnap.getLong("overallRating") ?: 70L)
                val sellerBudget = (sellerSnap.getLong("transferBudget") ?: 0L)
                val sellerOvr = (sellerSnap.getLong("overallRating") ?: 70L)

                if (buyerBudget >= offer.fee) {
                    batch.update(
                        buyerRef,
                        mapOf(
                            "transferBudget" to (buyerBudget - offer.fee).coerceAtLeast(0L),
                            "overallRating" to (buyerOvr + offer.ovrBoost).coerceAtMost(99L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.update(
                        sellerRef,
                        mapOf(
                            "transferBudget" to (sellerBudget + offer.fee).coerceAtMost(1_900_000_000L),
                            "overallRating" to (sellerOvr - 1L).coerceAtLeast(50L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, offerRef.path)
            Result.failure(e)
        }
    }

    suspend fun playOrSimNextMatchday(room: OnlineRoom): Result<String> {
        val roomId = room.id
        val roomRef = db.collection("rooms").document(roomId)
        return try {
            requireUserId()
            val teamQuery = if (room.publicVisible) {
                roomRef.collection("teams").whereEqualTo("roomPublic", true)
            } else {
                roomRef.collection("teams").whereArrayContains("memberUids", requireUserId())
            }
            val fxQuery = if (room.publicVisible) {
                roomRef.collection("fixtures").whereEqualTo("roomPublic", true)
            } else {
                roomRef.collection("fixtures").whereArrayContains("memberUids", requireUserId())
            }

            val teams = teamQuery.get().await()
                .toObjects(OnlineRoomTeam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .associateBy { it.clubId }
                .toMutableMap()
            val allFixtures = fxQuery.get().await()
                .toObjects(OnlineFixture::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            val roundFixtures = allFixtures.filter { !it.cupBracket && !it.matchPlayed && it.matchday == room.currentMatchday }
            if (roundFixtures.isEmpty()) {
                return finishSeasonAndCrownChampions(room, teams.values.toList())
            }

            val rng = Random(System.currentTimeMillis())
            val batch = db.batch()
            val updatedTeams = teams.toMutableMap()
            var highlightSummary = ""

            roundFixtures.forEachIndexed { idx, fx ->
                val home = updatedTeams[fx.homeClubId] ?: return@forEachIndexed
                val away = updatedTeams[fx.awayClubId] ?: return@forEachIndexed
                val diff = (home.overallRating - away.overallRating).toInt() + 2
                val hGoals = ((rng.nextInt(4) + if (diff >= 5 && rng.nextBoolean()) 1 else 0).coerceIn(0, 6)).toLong()
                val aGoals = ((rng.nextInt(4) + if (diff <= -5 && rng.nextBoolean()) 1 else 0).coerceIn(0, 6)).toLong()

                val fxRef = roomRef.collection("fixtures").document(fx.id)
                batch.update(
                    fxRef,
                    mapOf(
                        "homeScore" to hGoals,
                        "awayScore" to aGoals,
                        "matchPlayed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val hPts = when {
                    hGoals > aGoals -> 3L
                    hGoals == aGoals -> 1L
                    else -> 0L
                }
                val aPts = when {
                    aGoals > hGoals -> 3L
                    aGoals == hGoals -> 1L
                    else -> 0L
                }
                updatedTeams[home.clubId] = home.copy(
                    played = home.played + 1,
                    won = home.won + if (hPts == 3L) 1 else 0,
                    drawn = home.drawn + if (hPts == 1L) 1 else 0,
                    lost = home.lost + if (hPts == 0L) 1 else 0,
                    goalsFor = home.goalsFor + hGoals,
                    goalsAgainst = home.goalsAgainst + aGoals,
                    points = home.points + hPts,
                    topScorerGoals = home.topScorerGoals + if (hGoals > 0) 1L else 0L
                )
                updatedTeams[away.clubId] = away.copy(
                    played = away.played + 1,
                    won = away.won + if (aPts == 3L) 1 else 0,
                    drawn = away.drawn + if (aPts == 1L) 1 else 0,
                    lost = away.lost + if (aPts == 0L) 1 else 0,
                    goalsFor = away.goalsFor + aGoals,
                    goalsAgainst = away.goalsAgainst + hGoals,
                    points = away.points + aPts,
                    topScorerGoals = away.topScorerGoals + if (aGoals > 0) 1L else 0L
                )
                if (idx == 0) {
                    highlightSummary = "${home.nameAr} $hGoals-$aGoals ${away.nameAr}"
                }
            }

            // Advance cup knockout stage progressively at matchdays 4, 8, 12
            val nextMd = room.currentMatchday + 1L
            var newCupStage = room.cupStage
            if (room.currentMatchday == 4L && room.cupStage == "Quarter-Final") newCupStage = "Semi-Final"
            else if (room.currentMatchday == 8L && room.cupStage == "Semi-Final") newCupStage = "Final"
            else if (room.currentMatchday >= 12L && room.cupStage == "Final") newCupStage = "Completed"

            if (newCupStage != room.cupStage) {
                val activeCupTeams = updatedTeams.values.filter { it.cupActive }.shuffled(rng)
                val keepCount = (activeCupTeams.size / 2).coerceAtLeast(1)
                activeCupTeams.drop(keepCount).forEach { eliminated ->
                    updatedTeams[eliminated.clubId] = eliminated.copy(cupActive = false)
                }
            }

            updatedTeams.values.forEach { t ->
                batch.update(
                    roomRef.collection("teams").document(t.clubId),
                    mapOf(
                        "played" to t.played,
                        "won" to t.won,
                        "drawn" to t.drawn,
                        "lost" to t.lost,
                        "goalsFor" to t.goalsFor,
                        "goalsAgainst" to t.goalsAgainst,
                        "points" to t.points,
                        "cupActive" to t.cupActive,
                        "topScorerGoals" to t.topScorerGoals,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val isEnd = nextMd > room.totalMatchdays
            batch.update(
                roomRef,
                mapOf(
                    "currentMatchday" to if (isEnd) room.totalMatchdays else nextMd,
                    "cupStage" to newCupStage,
                    "status" to if (isEnd) "SEASON_ENDED" else "ACTIVE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success("تم لعب الجولة ${room.currentMatchday}: $highlightSummary")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun finishSeasonAndCrownChampions(
        room: OnlineRoom,
        currentTeams: List<OnlineRoomTeam>
    ): Result<String> {
        val roomId = room.id
        val roomRef = db.collection("rooms").document(roomId)
        return try {
            val uid = requireUserId()
            val sorted = currentTeams.sortedWith(
                compareByDescending<OnlineRoomTeam> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
            )
            val champ = sorted.firstOrNull()
                ?: return Result.failure(IllegalStateException("لا توجد أندية في الغرفة"))
            val cupWinner = sorted.firstOrNull { it.cupActive } ?: champ
            val topScorer = currentTeams.maxByOrNull { it.topScorerGoals }

            val champManager = champ.claimedByName.ifBlank { "${champ.nameAr} (AI)" }
            val nextSeason = room.seasonNumber + 1L

            val batch = db.batch()
            // 1. Archive Room Season History
            val histRef = roomRef.collection("history").document("season_${room.seasonNumber}")
            batch.set(
                histRef,
                mapOf(
                    "roomId" to roomId,
                    "seasonNumber" to room.seasonNumber,
                    "championClubName" to champ.nameAr,
                    "championManagerName" to champManager,
                    "cupWinnerName" to cupWinner.nameAr,
                    "topScorerName" to "${topScorer?.topScorerName ?: "-"} (${topScorer?.topScorerGoals ?: 0}⚽)",
                    "roomPublic" to room.publicVisible,
                    "memberUids" to (room.memberUids + uid).distinct().take(24),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 2. Crown Champion in Cross-Room "بطل الأبطال" Hall of Winners
            val champDocId = "${roomId}_s${room.seasonNumber}"
            val globalChampRef = db.collection("champions").document(champDocId)
            val champsScore = champ.points * 10L + champ.goalDifference + 100L
            batch.set(
                globalChampRef,
                mapOf(
                    "roomId" to roomId,
                    "roomName" to room.roomName,
                    "leagueNameAr" to room.leagueNameAr,
                    "leagueNameEn" to room.leagueNameEn,
                    "seasonNumber" to room.seasonNumber,
                    "clubNameAr" to champ.nameAr,
                    "clubNameEn" to champ.nameEn,
                    "managerUid" to champ.claimedByUid,
                    "managerName" to champManager,
                    "points" to champ.points,
                    "goalDifference" to champ.goalDifference,
                    "championsScore" to champsScore,
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // 3. Reset standings & reward budgets for Next Season
            currentTeams.forEach { t ->
                val prize = if (t.clubId == champ.clubId) 8_000_000L else 2_000_000L
                batch.update(
                    roomRef.collection("teams").document(t.clubId),
                    mapOf(
                        "transferBudget" to (t.transferBudget + prize).coerceAtMost(1_900_000_000L),
                        "played" to 0L,
                        "won" to 0L,
                        "drawn" to 0L,
                        "lost" to 0L,
                        "goalsFor" to 0L,
                        "goalsAgainst" to 0L,
                        "points" to 0L,
                        "cupActive" to true,
                        "topScorerGoals" to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // 4. Generate fresh schedule for nextSeason
            val freshFixtures = buildRoundRobinFixtures(
                roomId = roomId,
                clubs = currentTeams.map { it.clubId to it.nameAr },
                roomPublic = room.publicVisible,
                memberUids = (room.memberUids + uid).distinct().take(24)
            )
            freshFixtures.forEachIndexed { idx, fxMap ->
                batch.set(
                    roomRef.collection("fixtures").document("fx_s${nextSeason}_${idx + 1}"),
                    fxMap
                )
            }

            // 5. Advance Room Document
            batch.update(
                roomRef,
                mapOf(
                    "seasonNumber" to nextSeason,
                    "currentMatchday" to 1L,
                    "totalMatchdays" to ((currentTeams.size - 1).coerceAtLeast(1) * 2).toLong(),
                    "cupStage" to "Quarter-Final",
                    "status" to "ACTIVE",
                    "championClubName" to champ.nameAr,
                    "championManagerName" to champManager,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success("🏆 بطل الموسم ${room.seasonNumber}: ${champ.nameAr} (${champManager}) وتأهل لدوري بطل الأبطال!")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, roomRef.path)
            Result.failure(e)
        }
    }

    private fun buildRoundRobinFixtures(
        roomId: String,
        clubs: List<Pair<String, String>>,
        roomPublic: Boolean,
        memberUids: List<String>
    ): List<Map<String, Any>> {
        if (clubs.size < 2) return emptyList()
        val list = clubs.toMutableList()
        if (list.size % 2 != 0) list.add("BYE" to "BYE")
        val n = list.size
        val rounds = n - 1
        val out = mutableListOf<Map<String, Any>>()

        val rotating = list.drop(1).toMutableList()
        for (r in 0 until rounds) {
            val paired = mutableListOf<Pair<Pair<String, String>, Pair<String, String>>>()
            paired.add(list[0] to rotating[0])
            for (i in 1 until n / 2) {
                paired.add(rotating[i] to rotating[rotating.size - i])
            }
            val matchday = (r + 1).toLong()
            paired.forEach { (h, a) ->
                if (h.first != "BYE" && a.first != "BYE") {
                    out.add(fixtureMap(roomId, matchday, h, a, roomPublic, memberUids))
                    out.add(fixtureMap(roomId, matchday + rounds, a, h, roomPublic, memberUids))
                }
            }
            val last = rotating.removeAt(rotating.lastIndex)
            rotating.add(0, last)
        }
        return out
    }

    private fun fixtureMap(
        roomId: String,
        matchday: Long,
        home: Pair<String, String>,
        away: Pair<String, String>,
        roomPublic: Boolean,
        memberUids: List<String>
    ): Map<String, Any> = mapOf(
        "roomId" to roomId,
        "matchday" to matchday,
        "homeClubId" to home.first,
        "awayClubId" to away.first,
        "homeName" to home.second,
        "awayName" to away.second,
        "homeScore" to 0L,
        "awayScore" to 0L,
        "matchPlayed" to false,
        "cupBracket" to false,
        "roundLabel" to "الجولة $matchday",
        "roomPublic" to roomPublic,
        "memberUids" to memberUids,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
