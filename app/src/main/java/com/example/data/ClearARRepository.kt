package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.defaultSampleInvoices
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.DEFAULT_REF_DATE
import com.example.model.Invoice
import com.example.model.SavedReport
import com.example.model.UserPreferences
import com.example.model.Workspace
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val SAFE_ID_REGEX = Regex("[^a-zA-Z0-9_\\-]")

class ClearARRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your ClearAR data.")

    private fun safeDocId(raw: String): String =
        raw.replace(SAFE_ID_REGEX, "_").take(100).ifBlank { "doc_${System.currentTimeMillis()}" }

    fun observeWorkspaces(uid: String): Flow<List<Workspace>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$uid/workspaces"
        emitAll(
            db.collection("users").document(uid).collection("workspaces")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Workspace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeInvoices(uid: String, workspaceId: String): Flow<List<Invoice>> = flow {
        require(uid.isNotBlank() && workspaceId.isNotBlank()) { "User and workspace IDs are required." }
        val path = "users/$uid/workspaces/$workspaceId/invoices"
        emitAll(
            db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Invoice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeReports(uid: String): Flow<List<SavedReport>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$uid/reports"
        emitAll(
            db.collection("users").document(uid).collection("reports")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePreferences(uid: String): Flow<UserPreferences?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$uid/preferences/settings"
        emitAll(
            db.collection("users").document(uid).collection("preferences").document("settings")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserPreferences::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDefaultWorkspaceSeeded(): Result<String> {
        var path = "users/unknown/workspaces/ws_default"
        return try {
            val uid = requireUserId()
            val wsRef = db.collection("users").document(uid).collection("workspaces").document("ws_default")
            path = wsRef.path
            val existing = db.collection("users").document(uid).collection("workspaces").limit(1).get().await()
            if (!existing.isEmpty) {
                return Result.success(existing.documents.first().id)
            }
            val payload = mapOf(
                "userId" to uid,
                "name" to "Northwind Studio",
                "currency" to "USD",
                "refDate" to DEFAULT_REF_DATE,
                "businessName" to "Northwind Digital Studio LLC",
                "contactName" to (auth.currentUser?.displayName?.take(100) ?: "Morgan Vance"),
                "senderEmail" to (auth.currentUser?.email?.take(150) ?: "billing@yourstudio.example"),
                "senderPhone" to "+1 (512) 555-0194",
                "senderAddress" to "410 Market Street, Suite 200, Austin, TX 78701",
                "paymentLink" to "https://pay.yourstudio.example/invoice",
                "wireInstructions" to "ACH Routing: 021000021 · Account: ****4821",
                "defaultTerms" to "Net 30",
                "annualInterestRate" to 12.0,
                "flatLateFee" to 35.0,
                "gracePeriodDays" to 5,
                "autoCalculateFees" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(wsRef, payload)
            val samples = defaultSampleInvoices("ws_default")
            for (inv in samples) {
                val invId = safeDocId(inv.invoiceCode.lowercase(Locale.ROOT))
                val invRef = wsRef.collection("invoices").document(invId)
                batch.set(invRef, buildInvoiceCreateMap(uid, "ws_default", inv))
            }
            batch.commit().await()
            Result.success("ws_default")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createWorkspace(name: String, currency: String, template: Workspace?): Result<String> {
        var path = "users/unknown/workspaces"
        return try {
            val uid = requireUserId()
            val wsId = "ws_${System.currentTimeMillis()}"
            val ref = db.collection("users").document(uid).collection("workspaces").document(wsId)
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "name" to name.trim().take(80).ifBlank { "New Workspace" },
                "currency" to currency,
                "refDate" to (template?.refDate?.takeIf { it.length == 10 } ?: DEFAULT_REF_DATE),
                "businessName" to (template?.businessName?.take(120) ?: name.trim().take(120)),
                "contactName" to (template?.contactName?.take(100) ?: ""),
                "senderEmail" to (template?.senderEmail?.take(150) ?: ""),
                "senderPhone" to (template?.senderPhone?.take(40) ?: ""),
                "senderAddress" to (template?.senderAddress?.take(220) ?: ""),
                "paymentLink" to (template?.paymentLink?.take(300) ?: ""),
                "wireInstructions" to (template?.wireInstructions?.take(300) ?: ""),
                "defaultTerms" to (template?.defaultTerms?.take(60) ?: "Net 30"),
                "annualInterestRate" to (template?.annualInterestRate ?: 12.0).coerceIn(0.0, 100.0),
                "flatLateFee" to (template?.flatLateFee ?: 35.0).coerceIn(0.0, 100000.0),
                "gracePeriodDays" to (template?.gracePeriodDays ?: 5).coerceIn(0, 365),
                "autoCalculateFees" to (template?.autoCalculateFees ?: true),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(wsId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWorkspace(workspace: Workspace): Result<Unit> {
        var path = "users/unknown/workspaces/${workspace.id}"
        return try {
            val uid = requireUserId()
            require(workspace.id.isNotBlank()) { "Workspace ID cannot be blank." }
            val ref = db.collection("users").document(uid).collection("workspaces").document(workspace.id)
            path = ref.path
            val updates = mapOf(
                "name" to workspace.name.trim().take(80).ifBlank { "Workspace" },
                "currency" to workspace.currency,
                "refDate" to if (workspace.refDate.length == 10) workspace.refDate else DEFAULT_REF_DATE,
                "businessName" to workspace.businessName.take(120),
                "contactName" to workspace.contactName.take(100),
                "senderEmail" to workspace.senderEmail.take(150),
                "senderPhone" to workspace.senderPhone.take(40),
                "senderAddress" to workspace.senderAddress.take(220),
                "paymentLink" to workspace.paymentLink.take(300),
                "wireInstructions" to workspace.wireInstructions.take(300),
                "defaultTerms" to workspace.defaultTerms.take(60),
                "annualInterestRate" to workspace.annualInterestRate.coerceIn(0.0, 100.0),
                "flatLateFee" to workspace.flatLateFee.coerceIn(0.0, 100000.0),
                "gracePeriodDays" to workspace.gracePeriodDays.coerceIn(0, 365),
                "autoCalculateFees" to workspace.autoCalculateFees,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addInvoice(workspaceId: String, invoice: Invoice): Result<Unit> {
        var path = "users/unknown/workspaces/$workspaceId/invoices"
        return try {
            val uid = requireUserId()
            val invId = "inv_${System.currentTimeMillis()}_${(100..999).random()}"
            val ref = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices").document(invId)
            path = ref.path
            ref.set(buildInvoiceCreateMap(uid, workspaceId, invoice)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun importInvoices(workspaceId: String, invoices: List<Invoice>): Result<Int> {
        var path = "users/unknown/workspaces/$workspaceId/invoices"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val colRef = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices")
            path = colRef.path
            invoices.take(50).forEachIndexed { idx, inv ->
                val invId = "csv_${System.currentTimeMillis()}_$idx"
                batch.set(colRef.document(invId), buildInvoiceCreateMap(uid, workspaceId, inv))
            }
            batch.commit().await()
            Result.success(invoices.take(50).size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateInvoice(workspaceId: String, invoice: Invoice): Result<Unit> {
        var path = "users/unknown/workspaces/$workspaceId/invoices/${invoice.id}"
        return try {
            val uid = requireUserId()
            require(invoice.id.isNotBlank()) { "Invoice ID cannot be blank." }
            val ref = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices").document(invoice.id)
            path = ref.path
            val updates = mapOf(
                "invoiceCode" to invoice.invoiceCode.trim().take(60).ifBlank { "INV-001" },
                "clientName" to invoice.clientName.trim().take(120).ifBlank { "Client" },
                "clientEmail" to invoice.clientEmail.take(150),
                "contactName" to invoice.contactName.take(100),
                "issueDate" to invoice.issueDate.take(10),
                "dueDate" to if (invoice.dueDate.length == 10) invoice.dueDate else DEFAULT_REF_DATE,
                "amount" to invoice.amount.coerceIn(0.0, 1_000_000_000.0),
                "status" to invoice.status,
                "stage" to invoice.stage.coerceIn(0, 5),
                "notes" to invoice.notes.take(500),
                "sampleEntry" to invoice.sampleEntry,
                "followUpLogs" to invoice.followUpLogs.take(50),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateInvoiceStatus(workspaceId: String, invoiceId: String, status: String): Result<Unit> {
        var path = "users/unknown/workspaces/$workspaceId/invoices/$invoiceId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices").document(invoiceId)
            path = ref.path
            ref.update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logFollowUp(workspaceId: String, invoice: Invoice, stage: Int, channel: String): Result<Unit> {
        var path = "users/unknown/workspaces/$workspaceId/invoices/${invoice.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices").document(invoice.id)
            path = ref.path
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val newEntry = mapOf<String, Any>(
                "stage" to stage.coerceIn(1, 5),
                "channel" to channel.take(40),
                "timestampIso" to sdf.format(Date())
            )
            val nextLogs = (listOf(newEntry) + invoice.followUpLogs).take(50)
            val nextStage = maxOf(invoice.stage, stage).coerceIn(0, 5)
            val nextStatus = if (invoice.status == "Open") "Escalated" else invoice.status
            ref.update(
                mapOf(
                    "stage" to nextStage,
                    "status" to nextStatus,
                    "followUpLogs" to nextLogs,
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

    suspend fun deleteInvoice(workspaceId: String, invoiceId: String): Result<Unit> {
        var path = "users/unknown/workspaces/$workspaceId/invoices/$invoiceId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices").document(invoiceId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSampleInvoices(workspaceId: String, sampleIds: List<String>): Result<Unit> {
        var path = "users/unknown/workspaces/$workspaceId/invoices"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val col = db.collection("users").document(uid)
                .collection("workspaces").document(workspaceId)
                .collection("invoices")
            path = col.path
            sampleIds.forEach { batch.delete(col.document(it)) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreSampleInvoices(workspaceId: String): Result<Unit> =
        importInvoices(workspaceId, defaultSampleInvoices(workspaceId)).map { }

    suspend fun saveReport(
        workspaceId: String,
        title: String,
        summary: String,
        engineLabel: String,
        chartType: String,
        kpiLabels: List<String>,
        kpiValues: List<String>,
        topInvoiceCodes: List<String>
    ): Result<Unit> {
        var path = "users/unknown/reports"
        return try {
            val uid = requireUserId()
            val repId = "rep_${System.currentTimeMillis()}"
            val ref = db.collection("users").document(uid).collection("reports").document(repId)
            path = ref.path
            val safeChart = if (chartType in listOf("bars", "donut", "none")) chartType else "none"
            val payload = mapOf(
                "userId" to uid,
                "workspaceId" to workspaceId.take(128),
                "title" to title.take(160).ifBlank { "Executive Report" },
                "summary" to summary.take(12000).ifBlank { "Report summary" },
                "engineLabel" to engineLabel.take(80).ifBlank { "Local Verified Math" },
                "chartType" to safeChart,
                "kpiLabels" to kpiLabels.take(8),
                "kpiValues" to kpiValues.take(8),
                "topInvoiceCodes" to topInvoiceCodes.take(10),
                "createdAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReport(reportId: String): Result<Unit> {
        var path = "users/unknown/reports/$reportId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("reports").document(reportId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun savePreferences(
        themeMode: String,
        glassIntensity: String,
        languageCode: String,
        activeWorkspaceId: String
    ): Result<Unit> {
        var path = "users/unknown/preferences/settings"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("preferences").document("settings")
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "themeMode" to if (themeMode == "light") "light" else "dark",
                "glassIntensity" to if (glassIntensity in listOf("CRISP", "BALANCED", "ULTRA")) glassIntensity else "BALANCED",
                "languageCode" to if (languageCode in listOf("en", "es", "fr", "de", "hi", "ar", "ja")) languageCode else "en",
                "activeWorkspaceId" to activeWorkspaceId.take(128),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun buildInvoiceCreateMap(uid: String, workspaceId: String, invoice: Invoice): Map<String, Any> = mapOf(
        "userId" to uid,
        "workspaceId" to workspaceId,
        "invoiceCode" to invoice.invoiceCode.trim().take(60).ifBlank { "INV-001" },
        "clientName" to invoice.clientName.trim().take(120).ifBlank { "Client" },
        "clientEmail" to invoice.clientEmail.take(150),
        "contactName" to invoice.contactName.take(100),
        "issueDate" to invoice.issueDate.take(10),
        "dueDate" to if (invoice.dueDate.length == 10) invoice.dueDate else DEFAULT_REF_DATE,
        "amount" to invoice.amount.coerceIn(0.0, 1_000_000_000.0),
        "status" to invoice.status,
        "stage" to invoice.stage.coerceIn(0, 5),
        "notes" to invoice.notes.take(500),
        "sampleEntry" to invoice.sampleEntry,
        "followUpLogs" to invoice.followUpLogs.take(50),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
