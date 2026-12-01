package com.zexo.gymcopilot.ui

import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zexo.gymcopilot.model.SubscriptionPlan
import kotlinx.coroutines.launch

@Composable
fun SubscriptionPlansSharedScreen(
    onBack: () -> Unit,
    plans: List<SubscriptionPlan>,
    onAddPlan: (SubscriptionPlan) -> Unit,
    onDeletePlan: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GymBackgroundGradient)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                        .statusBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = PrimaryTurquoise,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onBack() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Planes de Suscripción",
                        color = TextWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = PrimaryTurquoise,
                    contentColor = Color.Black,
                    shape = CircleShape,
                    modifier = Modifier.padding(bottom = 80.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir Plan", modifier = Modifier.size(32.dp))
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
            ) {
                if (plans.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 64.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp),
                                    tint = TextGray.copy(alpha = 0.3f)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text("No hay planes configurados", color = TextGray, fontSize = 16.sp)
                                Text("Toca el botón + para crear uno", color = TextGray.copy(alpha = 0.6f), fontSize = 14.sp)
                            }
                        }
                    }
                }

                items(plans) { plan ->
                    PlanSharedCard(plan = plan, onDelete = { onDeletePlan(plan.id) })
                }
            }
        }

        if (showAddDialog) {
            AddPlanSharedDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, price, days, desc, totalClasses ->
                    val newPlan = SubscriptionPlan(
                        id = "plan_${(1000..9999).random()}",
                        name = name,
                        price = price,
                        durationDays = days,
                        description = desc,
                        totalClasses = totalClasses
                    )
                    onAddPlan(newPlan)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun PlanSharedCard(
    plan: SubscriptionPlan,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PrimaryTurquoise.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plan.name,
                    color = TextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                val formattedPrice = if (plan.price % 1.0 == 0.0) "$${plan.price.toLong()}" else "$${plan.price}"
                val detailText = if (plan.totalClasses != null && plan.totalClasses!! > 0) {
                    "$formattedPrice • ${plan.totalClasses} Pases (${plan.durationDays} días)"
                } else {
                    "$formattedPrice • ${plan.durationDays} días"
                }
                Text(
                    text = detailText,
                    color = PrimaryTurquoise,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (plan.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = plan.description,
                        color = TextGray,
                        fontSize = 13.sp
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.Red.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlanSharedDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int, String, Int?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("30") }
    var totalClasses by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isCreditMode by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF081C24),
        title = {
            Text(
                "Nuevo Plan",
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Tipo de Modalidad:", color = PrimaryTurquoise, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlanModalityOptionButton(
                        title = "Por Tiempo\n(Días)",
                        icon = Icons.Default.CalendarMonth,
                        isSelected = !isCreditMode,
                        accentColor = PrimaryTurquoise,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        onClick = { isCreditMode = false }
                    )

                    PlanModalityOptionButton(
                        title = "Por Pases /\nCréditos",
                        icon = Icons.Default.ConfirmationNumber,
                        isSelected = isCreditMode,
                        accentColor = PrimaryTurquoise,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        onClick = { isCreditMode = true }
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Plan", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTurquoise,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Precio", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTurquoise,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                AnimatedContent(
                    targetState = isCreditMode,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                    },
                    label = "ModalitySharedFade"
                ) { creditMode ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (creditMode) {
                            Text(
                                "Cada presente descontará 1 crédito/pase. El plan vencerá al agotar los créditos.",
                                color = TextGray,
                                fontSize = 11.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (creditMode) {
                                OutlinedTextField(
                                    value = totalClasses,
                                    onValueChange = { totalClasses = it },
                                    label = { Text("Pases / Créditos", color = TextGray) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryTurquoise,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(60.dp),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = days,
                                    onValueChange = { days = it },
                                    label = { Text("Vencimiento (Días)", color = TextGray) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryTurquoise,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(60.dp),
                                    singleLine = true
                                )
                            } else {
                                OutlinedTextField(
                                    value = days,
                                    onValueChange = { days = it },
                                    label = { Text("Días", color = TextGray) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryTurquoise,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(60.dp),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = totalClasses,
                                    onValueChange = { totalClasses = it },
                                    label = { Text("Clases (opcional)", color = TextGray) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryTurquoise,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(60.dp),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción (opcional)", color = TextGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryTurquoise,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            name,
                            price.toDoubleOrNull() ?: 0.0,
                            days.toIntOrNull() ?: 30,
                            description,
                            totalClasses.toIntOrNull()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryTurquoise),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("CREAR", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR", color = TextWhite, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun PlanModalityOptionButton(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    accentColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accentColor else accentColor.copy(alpha = 0.3f),
                shape = shape
            )
            .clickable { onClick() },
        color = if (isSelected) Color(0xFF002C3A) else Color(0xFF001F29)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (isSelected) accentColor else accentColor.copy(alpha = 0.15f),
                shape = CircleShape,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.Black else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                color = TextWhite,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                lineHeight = 13.sp
            )
        }
    }
}
