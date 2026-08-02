package com.example.laundrygo.screens.customer

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import com.example.laundrygo.data.model.Address
import com.example.laundrygo.data.repository.AddressRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun SavedAddressesScreen(navController: NavController) {

    val repository = remember { AddressRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var addresses by remember { mutableStateOf<List<Address>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedAddress by remember { mutableStateOf<Address?>(null) }

    /* ================= REAL-TIME LISTENER ================= */
    DisposableEffect(Unit) {
        val listener = repository.listenToAddresses {
            addresses = it
        }
        onDispose { listener?.remove() }
    }

    /* Helper function para sa GPS Location Fetching (Coordinates lang ang kukunin) */
    fun fetchCurrentLocation(
        onSuccess: (lat: Double, lng: Double) -> Unit
    ) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(context, "Fetching current location...", Toast.LENGTH_SHORT).show()
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    onSuccess(location.latitude, location.longitude)
                    Toast.makeText(context, "Location captured successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Unable to get location. Please enable GPS.", Toast.LENGTH_LONG).show()
                }
            }.addOnFailureListener {
                Toast.makeText(context, "Failed to get location: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        Column {
            /* ================= HEADER ================= */
            Surface(
                color = PrimaryBlue,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Saved Addresses",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            /* ================= ADDRESS LIST ================= */
            if (addresses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocationOff,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No saved addresses yet",
                            color = Color.Gray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the + button to add a new address.",
                            color = Color.LightGray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(addresses, key = { it.id }) { address ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(4.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(PrimaryBlue.copy(alpha = 0.1f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = PrimaryBlue,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column {
                                            Text(
                                                text = address.label.ifBlank { "Address" },
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }

                                    Row {
                                        IconButton(
                                            onClick = {
                                                selectedAddress = address
                                                showEditDialog = true
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                tint = PrimaryBlue
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    repository.deleteAddress(address.id)
                                                    Toast.makeText(context, "Address deleted", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color(0xFFE53935)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                val mainAddress = when {
                                    address.houseNumber.isNotBlank() -> "${address.houseNumber} ${address.street}"
                                    address.blockLot.isNotBlank() -> "${address.blockLot} ${address.street}"
                                    else -> address.street
                                }

                                Text(
                                    text = "$mainAddress\n${address.barangay}\nBaliwag City, Bulacan",
                                    color = Color.DarkGray,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                if (!address.isDefault) {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                repository.setDefaultAddress(address.id)
                                                Toast.makeText(context, "Default address set", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircleOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Set as Default", fontWeight = FontWeight.SemiBold)
                                    }
                                } else {
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            disabledContainerColor = PrimaryBlue.copy(alpha = 0.12f),
                                            disabledContentColor = PrimaryBlue
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Default Address", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }

        /* ================= FLOATING ADD BUTTON ================= */
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = PrimaryBlue,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Address")
        }
    }

    /* ================= ADD ADDRESS DIALOG ================= */
    if (showAddDialog) {
        AddressFormDialog(
            title = "Add New Address",
            initialLabel = "",
            initialHouseNumber = "",
            initialBlockLot = "",
            initialStreet = "",
            initialBarangay = "",
            initialLat = 0.0,
            initialLng = 0.0,
            onDismiss = { showAddDialog = false },
            onFetchLocation = { onLocationFetched ->
                fetchCurrentLocation { lat, lng ->
                    onLocationFetched(lat, lng)
                }
            },
            onSave = { label, houseNumber, blockLot, street, barangay, lat, lng ->
                scope.launch {
                    repository.addAddress(
                        label = label,
                        houseNumber = houseNumber,
                        blockLot = blockLot,
                        street = street,
                        barangay = barangay,
                        latitude = lat,
                        longitude = lng,
                        isDefault = addresses.isEmpty()
                    )
                    Toast.makeText(context, "Address added!", Toast.LENGTH_SHORT).show()
                    showAddDialog = false
                }
            }
        )
    }

    /* ================= EDIT ADDRESS DIALOG ================= */
    if (showEditDialog && selectedAddress != null) {
        val currentAddr = selectedAddress!!
        AddressFormDialog(
            title = "Edit Address",
            initialLabel = currentAddr.label,
            initialHouseNumber = currentAddr.houseNumber,
            initialBlockLot = currentAddr.blockLot,
            initialStreet = currentAddr.street,
            initialBarangay = currentAddr.barangay,
            initialLat = currentAddr.latitude,
            initialLng = currentAddr.longitude,
            onDismiss = {
                showEditDialog = false
                selectedAddress = null
            },
            onFetchLocation = { onLocationFetched ->
                fetchCurrentLocation { lat, lng ->
                    onLocationFetched(lat, lng)
                }
            },
            onSave = { label, houseNumber, blockLot, street, barangay, lat, lng ->
                scope.launch {
                    repository.updateAddress(
                        id = currentAddr.id,
                        label = label,
                        houseNumber = houseNumber,
                        blockLot = blockLot,
                        street = street,
                        barangay = barangay,
                        latitude = lat,
                        longitude = lng
                    )
                    Toast.makeText(context, "Address updated!", Toast.LENGTH_SHORT).show()
                    showEditDialog = false
                    selectedAddress = null
                }
            }
        )
    }
}

/* ================= REUSABLE FORM DIALOG ================= */
@Composable
private fun AddressFormDialog(
    title: String,
    initialLabel: String,
    initialHouseNumber: String,
    initialBlockLot: String,
    initialStreet: String,
    initialBarangay: String,
    initialLat: Double,
    initialLng: Double,
    onDismiss: () -> Unit,
    onFetchLocation: (onFetched: (lat: Double, lng: Double) -> Unit) -> Unit,
    onSave: (label: String, houseNumber: String, blockLot: String, street: String, barangay: String, lat: Double, lng: Double) -> Unit
) {
    val context = LocalContext.current
    var label by remember { mutableStateOf(initialLabel) }
    var houseNumber by remember { mutableStateOf(initialHouseNumber) }
    var blockLot by remember { mutableStateOf(initialBlockLot) }
    var street by remember { mutableStateOf(initialStreet) }
    var barangay by remember { mutableStateOf(initialBarangay) }
    var latitude by remember { mutableDoubleStateOf(initialLat) }
    var longitude by remember { mutableDoubleStateOf(initialLng) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onFetchLocation { lat, lng ->
                latitude = lat
                longitude = lng
            }
        } else {
            Toast.makeText(context, "Location permission required", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // GPS Location Button
                Button(
                    onClick = {
                        if (ActivityCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            onFetchLocation { lat, lng ->
                                latitude = lat
                                longitude = lng
                            }
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Use Current Location", fontSize = 13.sp)
                }

                if (latitude != 0.0 && longitude != 0.0) {
                    Text(
                        text = "📍 Location captured",
                        fontSize = 12.sp,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (Home, Work, etc.)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = houseNumber,
                    onValueChange = { houseNumber = it },
                    label = { Text("House Number (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = blockLot,
                    onValueChange = { blockLot = it },
                    label = { Text("Block / Lot (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text("Street") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = barangay,
                    onValueChange = { barangay = it },
                    label = { Text("Barangay") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = "Baliwag City, Bulacan",
                    onValueChange = {},
                    enabled = false,
                    label = { Text("City") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.DarkGray,
                        disabledBorderColor = Color.LightGray,
                        disabledLabelColor = Color.Gray
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (label.isBlank() || street.isBlank() || barangay.isBlank()) {
                        Toast.makeText(context, "Please fill in required fields (Label, Street, Barangay)", Toast.LENGTH_SHORT).show()
                    } else {
                        onSave(label, houseNumber, blockLot, street, barangay, latitude, longitude)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}