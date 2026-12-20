package com.campusstay.newcampusstay.data

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.campusstay.newcampusstay.ui.theme.CS
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * Everything that talks to Firebase. If the app was built without google-services.json,
 * [ready] is false and the app keeps using its built-in sample data.
 */
object Cloud {
    private const val TAG = "CampusStayCloud"
    var ready = false
        private set
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()
    private val listeners = mutableListOf<ListenerRegistration>()
    private val messageListeners = mutableMapOf<String, ListenerRegistration>()
    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    fun init(context: Context) {
        ready = FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
        Log.i(TAG, "Firebase ready = $ready")
    }

    val uid: String? get() = if (ready) auth.currentUser?.uid else null
    val signedIn: Boolean get() = uid != null
    val displayName: String? get() = if (ready) auth.currentUser?.displayName?.takeIf { it.isNotBlank() } else null

    // ---------------- Sign-in ----------------

    /** Google sign-in through Android's Credential Manager, then into Firebase. */
    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = runCatching<Unit> {
        val clientIdRes = activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
        require(clientIdRes != 0) { "Google sign-in isn't set up in google-services.json yet" }
        Log.i(TAG, "Starting Google sign-in")
        // The full "Sign in with Google" screen: lists accounts on the phone and lets the user add one.
        val option = GetSignInWithGoogleOption.Builder(activity.getString(clientIdRes)).build()
        val result = CredentialManager.create(activity).getCredential(activity, GetCredentialRequest(listOf(option)))
        val cred = result.credential
        require(cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) { "That isn't a Google account" }
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        Unit
    }

    /** Sends the SMS code (or uses a test number set in the Firebase console). */
    fun startPhoneSignIn(activity: Activity, digits: String, onCodeSent: () -> Unit, onSignedIn: () -> Unit, onError: (String) -> Unit) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Android read the SMS by itself.
                auth.signInWithCredential(credential).addOnSuccessListener { onSignedIn() }.addOnFailureListener { onError(friendly(it)) }
            }
            override fun onVerificationFailed(e: FirebaseException) { onError(friendly(e)) }
            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                verificationId = id; resendToken = token; onCodeSent()
            }
        }
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber("+254$digits")
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .apply { resendToken?.let { setForceResendingToken(it) } }
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun confirmCode(code: String): Boolean {
        val id = verificationId ?: return false
        return runCatching { auth.signInWithCredential(PhoneAuthProvider.getCredential(id, code)).await() }.isSuccess
    }

    fun signOut() {
        if (!ready) return
        stopListening()
        auth.signOut()
    }

    private fun friendly(e: Exception): String {
        val m = e.message.orEmpty()
        return when {
            "OPERATION_NOT_ALLOWED" in m || "not enabled" in m -> "Phone sign-in isn't switched on for this app yet. Use Google for now."
            "BILLING_NOT_ENABLED" in m || "billing" in m.lowercase() -> "Real SMS codes need Firebase's paid plan. Use a test number or Google."
            "network" in m.lowercase() -> "No internet connection. Try again."
            "invalid" in m.lowercase() && "phone" in m.lowercase() -> "That phone number doesn't look right."
            else -> "Couldn't sign in: ${m.take(120)}"
        }
    }

    // ---------------- Live data ----------------

    /** Starts listening to listings (everyone) and, when signed in, to your chats and bookings. */
    fun startListening(state: AppState) {
        if (!ready) return
        stopListening()
        listeners += db.collection("listings").addSnapshotListener { snap, e ->
            if (e != null) { Log.w(TAG, "listings", e); return@addSnapshotListener }
            if (snap == null) return@addSnapshotListener
            val me = uid
            if (snap.isEmpty) { if (me != null) seedSampleListings(me); return@addSnapshotListener }
            val live = snap.documents.filter { it.getString("status") == "live" }.mapNotNull { it.toRoom() }.sortedBy { it.id }
            if (live.isNotEmpty()) { SampleData.rooms.clear(); SampleData.rooms.addAll(live) }
            if (me != null) {
                val mine = snap.documents.filter { it.getString("ownerId") == me }.mapNotNull { it.toListing() }
                state.landlord.listings.clear(); state.landlord.listings.addAll(mine)
            }
        }
        val me = uid ?: return

        // Student: my bookings.
        listeners += db.collection("bookings").whereEqualTo("studentId", me).addSnapshotListener { snap, e ->
            if (e != null) { Log.w(TAG, "my bookings", e); return@addSnapshotListener }
            val list = snap?.documents?.mapNotNull { it.toDraft() }?.sortedByDescending { it.ref } ?: return@addSnapshotListener
            state.newBookings.clear(); state.newBookings.addAll(list)
        }
        // Landlord: requests for my properties.
        listeners += db.collection("bookings").whereEqualTo("ownerId", me).addSnapshotListener { snap, e ->
            if (e != null) { Log.w(TAG, "requests", e); return@addSnapshotListener }
            val list = snap?.documents?.mapNotNull { it.toRequest() } ?: return@addSnapshotListener
            state.landlord.requests.clear(); state.landlord.requests.addAll(list)
        }
        // Chats where I'm the student.
        listeners += db.collection("chats").whereEqualTo("studentId", me).addSnapshotListener { snap, e ->
            if (e != null) { Log.w(TAG, "chats", e); return@addSnapshotListener }
            val threads = snap?.documents?.map { it.toThread(asStudent = true, existing = state.chats) } ?: return@addSnapshotListener
            val support = state.chats.filter { it.cloudId == null && it.name == "Campus Stay Support" }
            state.chats.clear(); state.chats.addAll(threads + support)
        }
        // Chats where I'm the landlord.
        listeners += db.collection("chats").whereEqualTo("ownerId", me).addSnapshotListener { snap, e ->
            if (e != null) { Log.w(TAG, "landlord chats", e); return@addSnapshotListener }
            val threads = snap?.documents?.map { it.toThread(asStudent = false, existing = state.landlord.landlordChats) } ?: return@addSnapshotListener
            state.landlord.landlordChats.clear(); state.landlord.landlordChats.addAll(threads)
        }
    }

    fun stopListening() {
        listeners.forEach { it.remove() }; listeners.clear()
        messageListeners.values.forEach { it.remove() }; messageListeners.clear()
    }

    /** First signed-in user on an empty database: copy the sample rooms online so phones share them. */
    private fun seedSampleListings(owner: String) {
        val batch = db.batch()
        SampleData.rooms.filter { it.ownerId.isEmpty() }.forEach { r ->
            batch.set(db.collection("listings").document(r.id.toString()), r.toMap(owner))
        }
        batch.commit().addOnFailureListener { Log.w(TAG, "seed", it) }
    }

    // ---------------- Writes ----------------

    fun publishListing(l: Listing, landlordName: String) {
        val me = uid ?: return
        db.collection("listings").document(l.id.toString()).set(
            mapOf(
                "id" to l.id, "name" to l.name, "type" to l.type.name, "area" to l.area, "rent" to l.rent,
                "walkMinutes" to 5, "rating" to 5.0, "amenities" to l.amenities.map { it.name },
                "photos" to l.photos.filter { it.startsWith("http") }.ifEmpty { listOf(Photos.bedsitter) },
                "landlord" to landlordName, "ownerId" to me, "isNew" to true,
                "roomsFree" to l.roomsFree, "total" to l.total, "status" to "review", "views" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        )
    }

    fun updateListing(l: Listing) {
        if (uid == null || l.docId.isEmpty()) return
        val status = when (l.status) { ListingStatus.Live -> "live"; ListingStatus.Paused -> "paused"; ListingStatus.Review -> "review" }
        db.collection("listings").document(l.docId).update(mapOf("roomsFree" to l.roomsFree, "status" to status))
    }

    fun createBooking(d: BookingDraft, studentName: String) {
        val me = uid ?: return
        val room = d.room
        if (room.ownerId.isEmpty()) return
        db.collection("bookings").add(
            mapOf(
                "listingId" to room.id, "listingName" to room.name, "ownerId" to room.ownerId,
                "studentId" to me, "studentName" to studentName,
                "viewing" to d.viewingFirst, "moveIn" to d.moveIn, "months" to d.months, "slot" to d.viewingSlot,
                "total" to d.total, "paid" to d.paid, "method" to d.method, "ref" to d.ref,
                "status" to "Pending", "createdAt" to FieldValue.serverTimestamp(),
            ),
        )
    }

    fun setRequestStatus(r: TenantRequest) {
        if (uid == null || r.docId.isEmpty()) return
        db.collection("bookings").document(r.docId).update("status", r.status.name)
    }

    /** Opens (or creates) the chat between me and the landlord of [room]. */
    fun openChat(room: Room, state: AppState, myName: String): ChatThread? {
        val me = uid ?: return null
        if (room.ownerId.isEmpty() || room.ownerId == me) return null
        val id = "${room.id}_$me"
        db.collection("chats").document(id).set(
            mapOf(
                "members" to listOf(me, room.ownerId), "studentId" to me, "ownerId" to room.ownerId,
                "studentName" to myName, "landlordName" to room.landlord, "about" to room.name,
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            SetOptions.merge(),
        )
        return state.chats.firstOrNull { it.cloudId == id }
            ?: ChatThread(abs(id.hashCode()), room.landlord, room.name, CS.Violet, "Now", 0, emptyList()).also { it.cloudId = id; state.chats.add(0, it) }
    }

    /** Keeps [thread]'s messages in sync while the app runs. */
    fun watchMessages(thread: ChatThread) {
        val id = thread.cloudId ?: return
        if (!ready || messageListeners.containsKey(id)) return
        messageListeners[id] = db.collection("chats").document(id).collection("messages").orderBy("at", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, e ->
                if (e != null) { Log.w(TAG, "messages", e); return@addSnapshotListener }
                val me = uid
                val msgs = snap?.documents?.map { ChatMessage(it.getString("from") == me, it.getString("text").orEmpty()) } ?: return@addSnapshotListener
                thread.messages.clear(); thread.messages.addAll(msgs)
            }
    }

    fun sendMessage(thread: ChatThread, text: String) {
        val id = thread.cloudId ?: return
        val me = uid ?: return
        val chat = db.collection("chats").document(id)
        chat.collection("messages").add(mapOf("from" to me, "text" to text, "at" to FieldValue.serverTimestamp()))
        chat.update(mapOf("lastText" to text, "lastFrom" to me, "updatedAt" to FieldValue.serverTimestamp()))
    }

    // ---------------- Mapping ----------------

    private fun Room.toMap(owner: String) = mapOf(
        "id" to id, "name" to name, "type" to type.name, "area" to area, "rent" to rent, "walkMinutes" to walkMinutes,
        "rating" to rating, "amenities" to amenities.map { it.name }, "photos" to photos, "landlord" to landlord,
        "ownerId" to owner, "isNew" to isNew, "roomsFree" to roomsFree, "total" to roomsFree + 4, "status" to "live", "views" to 0,
    )

    private fun DocumentSnapshot.int(field: String, default: Int = 0) = getLong(field)?.toInt() ?: default
    private fun DocumentSnapshot.strings(field: String) = (get(field) as? List<*>)?.filterIsInstance<String>().orEmpty()

    private fun DocumentSnapshot.toRoom(): Room? = runCatching {
        Room(
            id = int("id", abs(id.hashCode() % 100000)), name = getString("name")!!, type = RoomType.valueOf(getString("type") ?: "Bedsitter"),
            area = getString("area").orEmpty(), rent = int("rent"), walkMinutes = int("walkMinutes", 5), rating = getDouble("rating") ?: 4.5,
            amenities = strings("amenities").mapNotNull { a -> runCatching { Amenity.valueOf(a) }.getOrNull() },
            photos = strings("photos").ifEmpty { listOf(Photos.bright) }, landlord = getString("landlord") ?: "Landlord",
            isNew = getBoolean("isNew") ?: false, roomsFree = int("roomsFree", 1), ownerId = getString("ownerId").orEmpty(),
        )
    }.getOrNull()

    private fun DocumentSnapshot.toListing(): Listing? = runCatching {
        val status = when (getString("status")) { "live" -> ListingStatus.Live; "paused" -> ListingStatus.Paused; else -> ListingStatus.Review }
        Listing(
            int("id"), getString("name")!!, RoomType.valueOf(getString("type") ?: "Bedsitter"), int("rent"),
            strings("photos").firstOrNull() ?: Photos.bright, int("roomsFree", 1), int("total", int("roomsFree", 1)), status, int("views"),
            docId = id, area = getString("area").orEmpty(),
        )
    }.getOrNull()

    private fun DocumentSnapshot.toDraft(): BookingDraft? = runCatching {
        BookingDraft(int("listingId"), getBoolean("viewing") ?: false, getString("moveIn").orEmpty(), int("months", 4), getString("slot").orEmpty(),
            getString("method") ?: "M-Pesa", getString("ref").orEmpty(), int("paid"))
    }.getOrNull()

    private val palette = listOf(CS.VioletSoft, CS.CoralSoft, CS.Sky, CS.Mint, CS.Sun)
    private fun colorFor(s: String): Color = palette[abs(s.hashCode()) % palette.size]

    private fun DocumentSnapshot.toRequest(): TenantRequest? = runCatching {
        val viewing = getBoolean("viewing") ?: false
        val name = getString("studentName") ?: "Student"
        TenantRequest(
            abs(id.hashCode()), name, colorFor(name), getString("listingName").orEmpty(), viewing,
            if (viewing) getString("slot").orEmpty() else "From ${getString("moveIn").orEmpty()}", int("months"),
            if (viewing) "Booked a viewing and paid KES ${int("paid", 500)}." else "Booked and paid KES ${int("paid")} (ref ${getString("ref")}).",
            "Verified phone · Campus Stay student", docId = id,
        ).also { r -> r.status = runCatching { RequestStatus.valueOf(getString("status") ?: "Pending") }.getOrDefault(RequestStatus.Pending) }
    }.getOrNull()

    private fun DocumentSnapshot.toThread(asStudent: Boolean, existing: List<ChatThread>): ChatThread {
        val name = (if (asStudent) getString("landlordName") else getString("studentName")) ?: "Campus Stay user"
        val last = getString("lastText")
        val unread = if (last != null && getString("lastFrom") != uid) 1 else 0
        val old = existing.firstOrNull { it.cloudId == id }
        return (old ?: ChatThread(abs(id.hashCode()), name, if (asStudent) getString("about").orEmpty() else "Enquiry · ${getString("about").orEmpty()}",
            colorFor(name), "Now", unread, listOfNotNull(last?.let { ChatMessage(getString("lastFrom") == uid, it) })).also { it.cloudId = id })
    }
}
