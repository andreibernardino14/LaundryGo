package com.example.laundrygo.screens.owner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

private val PrimaryBlue = Color(0xFF0795D9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessInformationScreen(navController: NavController) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance()
    val uid = auth.currentUser?.uid ?: return

    var submitMethod by remember { mutableStateOf("Submit Now") }
    var entityType by remember { mutableStateOf("Sole proprietorship") }
    var agreeToTerms by remember { mutableStateOf(false) }

    var primaryDocUri by remember { mutableStateOf<Uri?>(null) }
    var govFrontUri by remember { mutableStateOf<Uri?>(null) }
    var govBackUri by remember { mutableStateOf<Uri?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingStatus by remember { mutableStateOf(true) }

    // ----------------------------------------------------------------
    // 1. AUTOMATIC CHECK: KUNG APPROVED O PENDING NA ANG SHOP STATUS
    // ----------------------------------------------------------------
    LaunchedEffect(uid) {
        firestore.collection("shops")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                isCheckingStatus = false
                if (document.exists()) {
                    val status = document.getString("verificationStatus") ?: ""
                    when (status) {
                        "approved" -> {
                            // Pag approved na, rekta agad sa Owner Dashboard
                            navController.navigate("owner_dashboard") {
                                popUpTo("business_info") { inclusive = true }
                            }
                        }
                        "pending" -> {
                            // Pag pending pa at binuksan uli ang app, diretso agad sa Pending screen
                            navController.navigate("owner_pending") {
                                popUpTo("business_info") { inclusive = true }
                            }
                        }
                    }
                }
            }
            .addOnFailureListener {
                isCheckingStatus = false
            }
    }

    val primaryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { primaryDocUri = it }

    val frontLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { govFrontUri = it }

    val backLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { govBackUri = it }

    fun uploadFile(uri: Uri, path: String, onSuccess: (String) -> Unit) {
        val ref = storage.reference.child(path)

        ref.putFile(uri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload failed")
                }
                ref.downloadUrl
            }
            .addOnSuccessListener { downloadUrl ->
                onSuccess(downloadUrl.toString())
            }
            .addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Upload failed: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
    }

    fun submitBusinessInfo() {
        if (primaryDocUri == null || govFrontUri == null || govBackUri == null) {
            Toast.makeText(context, "Please upload all 3 required documents", Toast.LENGTH_SHORT).show()
            return
        }

        if (!agreeToTerms) {
            Toast.makeText(context, "Please agree to the Terms and Privacy Policy", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading = true

        uploadFile(primaryDocUri!!, "shop_docs/$uid/primary.jpg") { primaryUrl ->
            uploadFile(govFrontUri!!, "shop_docs/$uid/front.jpg") { frontUrl ->
                uploadFile(govBackUri!!, "shop_docs/$uid/back.jpg") { backUrl ->

                    val updateData = hashMapOf<String, Any>(
                        "entityType" to entityType,
                        "primaryDocumentUrl" to primaryUrl,
                        "govFrontUrl" to frontUrl,
                        "govBackUrl" to backUrl,
                        "verificationStatus" to "pending"
                    )

                    firestore.collection("shops")
                        .document(uid)
                        .update(updateData)
                        .addOnSuccessListener {
                            isLoading = false
                            Toast.makeText(context, "Submitted for verification!", Toast.LENGTH_LONG).show()

                            navController.navigate("owner_pending") {
                                popUpTo("business_info") { inclusive = true }
                            }
                        }
                        .addOnFailureListener { e ->
                            isLoading = false
                            Toast.makeText(context, "Submission failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        }
    }

    // Habang chine-check pa ang status sa Firestore, magpakita muna ng loading screen
    if (isCheckingStatus) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryBlue)
        }
        return
    }

    Scaffold(
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Back", color = Color.Gray)
                    }

                    Button(
                        onClick = { submitBusinessInfo() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Submit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Business Verification",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Submit documents to verify your laundry business.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            /* ---------------- BUSINESS ENTITY CARD ---------------- */
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Submit Method",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = submitMethod == "Submit Now",
                            onClick = { submitMethod = "Submit Now" }
                        )
                        Text("Submit Now")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = submitMethod == "Phone Number",
                            onClick = { submitMethod = "Phone Number" }
                        )
                        Text("Phone Number")
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Business Entity",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    listOf(
                        "Sole proprietorship",
                        "Corporation / Partnership / Cooperative",
                        "One Person Corporation"
                    ).forEach { type ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = entityType == type,
                                onClick = { entityType = type }
                            )
                            Text(type, fontSize = 14.sp)
                        }
                    }
                }
            }

            /* ---------------- REQUIRED DOCUMENTS WITH PREVIEW ---------------- */
            Text(
                text = "Required Documents",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            DocumentUploadBox(
                label = "Primary Business Document (Permit/DTI)",
                imageUri = primaryDocUri,
                onClick = { primaryLauncher.launch("image/*") }
            )

            DocumentUploadBox(
                label = "Government ID (Front)",
                imageUri = govFrontUri,
                onClick = { frontLauncher.launch("image/*") }
            )

            DocumentUploadBox(
                label = "Government ID (Back)",
                imageUri = govBackUri,
                onClick = { backLauncher.launch("image/*") }
            )

            /* ---------------- TERMS AND CONDITIONS ---------------- */
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Checkbox(
                    checked = agreeToTerms,
                    onCheckedChange = { agreeToTerms = it }
                )

                val annotatedText = buildAnnotatedString {
                    append("I agree to the ")
                    pushStringAnnotation("TERMS", "terms")
                    withStyle(
                        SpanStyle(
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("Terms")
                    }
                    pop()

                    append(" and ")

                    pushStringAnnotation("PRIVACY", "privacy")
                    withStyle(
                        SpanStyle(
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("Privacy Policy")
                    }
                    pop()
                }

                Spacer(modifier = Modifier.width(4.dp))

                ClickableText(
                    text = annotatedText,
                    onClick = { offset ->
                        annotatedText
                            .getStringAnnotations(offset, offset)
                            .firstOrNull()
                            ?.let { annotation ->
                                when (annotation.tag) {
                                    "TERMS" -> Toast.makeText(context, "Open Terms", Toast.LENGTH_SHORT).show()
                                    "PRIVACY" -> Toast.makeText(context, "Open Privacy Policy", Toast.LENGTH_SHORT).show()
                                }
                            }
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/**
 * Custom Composable para sa Upload Box na may kasamang Real-Time Picture Preview
 */
@Composable
fun DocumentUploadBox(
    label: String,
    imageUri: Uri?,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF1F5F9))
                .border(1.dp, if (imageUri != null) PrimaryBlue else Color.LightGray, RoundedCornerShape(12.dp))
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                // Pinapakita ang napiling Larawan sa Screen
                AsyncImage(
                    model = imageUri,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Overlay Status Icon na pwedeng palitan
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = Color.Green,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(24.dp)
                    )
                }
            } else {
                // Placeholder Design pag wala pang larawan
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap to upload image",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}