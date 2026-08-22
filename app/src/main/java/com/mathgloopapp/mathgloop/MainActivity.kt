package com.mathgloopapp.mathgloop

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mathgloopapp.mathgloop.ui.theme.MathgloopTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MathViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathgloopTheme {
                MathApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathApp(viewModel: MathViewModel) {
    var query by remember { mutableStateOf("") }
    var showHelp by remember { mutableStateOf(false) }
    
    val categories = listOf(
        MathCategory("Aritmética", listOf("5 + 5", "10 * (2 + 3)", "2^10")),
        MathCategory("Álgebra", listOf("solve 2x + 5 = 15", "factorize x^2 - 1")),
        MathCategory("Matrices", listOf("[[1,2],[3,4]] + [[5,6],[7,8]]", "det([[1,0],[0,1]])")),
        MathCategory("Física", listOf("velocidad(100m, 10s)", "fuerza(10kg, 9.8m/s^2)"))
    )

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    if (showHelp) {
        HelpDialog(onDismiss = { showHelp = false })
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color(0xFFF2F4F7), // Un gris azulado muy suave para el fondo general
        topBar = {
            MathTopBar(scrollBehavior) { showHelp = true }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                InputSection(
                    query = query,
                    onQueryChange = { query = it },
                    onSolve = { if (query.isNotBlank()) viewModel.solve(query) },
                    onClear = { query = "" },
                    onSymbolClick = { query += it },
                    isLoading = viewModel.state is MathState.Loading
                )
            }

            item {
                ResultSection(viewModel.state) {
                    if (query.isNotBlank()) viewModel.solve(query)
                }
            }

            item {
                Text(
                    "Categorías y Ejemplos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(categories) { category ->
                CategoryItem(category) { example ->
                    query = example
                    viewModel.solve(example)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathTopBar(scrollBehavior: TopAppBarScrollBehavior, onHelpClick: () -> Unit) {
    TopAppBar(
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFFF2F4F7), // Mismo fondo que el Scaffold
            scrolledContainerColor = Color.White.copy(alpha = 0.95f)
        ),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE0E7FF), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_logo),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF6366F1)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Mathgloop",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        "Inteligencia Matemática",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                }
            }
        },
        actions = {
            Surface(
                shape = CircleShape,
                color = Color(0xFFE0E7FF),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(36.dp),
                onClick = onHelpClick
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFF6366F1)
                    )
                }
            }
        }
    )
}

@Composable
fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Entendido", color = Color(0xFF6366F1), fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFF6366F1))
                Spacer(modifier = Modifier.width(12.dp))
                Text("¿Cómo usar Mathgloop?", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    HelpStep(
                        "1. Ingresa tu problema",
                        "Escribe directamente o usa los símbolos del teclado rápido."
                    )
                }
                item {
                    HelpStep(
                        "2. Presiona 'Resolver ahora'",
                        "Nuestra IA analizará y clasificará el área (Álgebra, Física, etc.)."
                    )
                }
                item {
                    HelpStep(
                        "3. Revisa la solución",
                        "Verás el resultado destacado y los pasos lógicos seguidos."
                    )
                }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF5F7FF), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            "Ejemplo de Matrices:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6366F1)
                        )
                        Text(
                            "[[1,2],[3,4]] + [[5,6],[7,8]]",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}

@Composable
fun HelpStep(title: String, description: String) {
    Column {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
        Text(description, fontSize = 13.sp, color = Color.Gray)
    }
}

@Composable
fun InputSection(
    query: String,
    onQueryChange: (String) -> Unit,
    onSolve: () -> Unit,
    onClear: () -> Unit,
    onSymbolClick: (String) -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFDFD)), // Blanco roto/suave para las tarjetas
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Ingresa tu problema",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black.copy(alpha = 0.7f),
                letterSpacing = 0.5.sp
            )
            
            TextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, Color(0xFFF0F0F0), RoundedCornerShape(12.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFFBFBFB),
                    unfocusedContainerColor = Color(0xFFFBFBFB),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                minLines = 2,
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                ),
                placeholder = { Text("velocidad(100m, 10s)", color = Color.LightGray) }
            )

            MathSymbolRow(onSymbolClick)

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onSolve,
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366F1),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF6366F1).copy(alpha = 0.6f)
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Default.AutoAwesome, 
                            contentDescription = null, 
                            modifier = Modifier.size(20.dp),
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isLoading) "Procesando..." else "Resolver ahora", 
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }

                FilledTonalButton(
                    onClick = onClear,
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(0.7f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFFF5F5F5),
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun MathSymbolRow(onSymbolClick: (String) -> Unit) {
    val symbols = listOf("x", "y", "z", "^", "√", "π", "(", ")", "[", "]", ",", "=", "+", "-", "*", "/")
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(symbols) { symbol ->
            Surface(
                onClick = { onSymbolClick(symbol) },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF5F7FA), // Botones de símbolos ligeramente grises
                border = BorderStroke(1.dp, Color(0xFFEEEEEE))
            ) {
                Text(
                    text = symbol,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun ResultSection(state: MathState, onRetry: () -> Unit) {
    if (state is MathState.Idle) return
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFDFD)), // Blanco roto/suave para las tarjetas
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFF5F5F5),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "SOLUCIÓN INTELIGENTE",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                }
                
                TextButton(onClick = { 
                    if (state is MathState.Success) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("Resultado Mathgloop", state.result)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "Copiado al portapapeles", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copiar", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (state) {
                is MathState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF6366F1))
                    }
                }
                is MathState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            "RESULTADO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF6366F1),
                            letterSpacing = 1.sp
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF5F7FF))
                                .padding(20.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                state.result,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF1F2937),
                                lineHeight = 34.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFF0F0F0),
                            thickness = 1.dp
                        )
                        Text(
                            "PASOS DE SOLUCIÓN",
                            modifier = Modifier.padding(horizontal = 12.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFF0F0F0),
                            thickness = 1.dp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (state.steps.isNotEmpty()) {
                        state.steps.forEachIndexed { index, step ->
                            SolutionStep(
                                number = index + 1,
                                text = step,
                                icon = when {
                                    step.contains("IA") || step.contains("conocimiento") -> Icons.Default.AutoAwesome
                                    step.contains("Similitud") -> Icons.Default.QueryStats
                                    else -> Icons.Default.CheckCircle
                                }
                            )
                        }
                    } else {
                        SolutionStep(1, "Problema procesado", Icons.Default.CheckCircle)
                    }
                }
                is MathState.Error -> {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = onRetry, 
                        modifier = Modifier.padding(top = 16.dp), 
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) {
                        Text("Reintentar")
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun SolutionStep(number: Int, text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color(0xFFEEEEEE)),
            contentAlignment = Alignment.Center
        ) {
            Text(number.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 14.sp, color = Color.DarkGray)
    }
}

data class MathCategory(val name: String, val examples: List<String>)

@Composable
fun CategoryItem(category: MathCategory, onExampleClick: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFDFD)), // Blanco roto para tarjetas de categoría
        border = BorderStroke(1.dp, Color(0xFFF0F0F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Functions, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(category.name, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                category.examples.forEach { example ->
                    Surface(
                        onClick = { onExampleClick(example) },
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF9F9F9),
                        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
                    ) {
                        Text(
                            text = example,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
