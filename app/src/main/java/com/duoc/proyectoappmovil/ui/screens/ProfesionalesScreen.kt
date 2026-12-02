package com.duoc.proyectoappmovil.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.proyectoappmovil.data.model.Profesional
import com.duoc.proyectoappmovil.ui.theme.FondoSecundario
import com.duoc.proyectoappmovil.ui.theme.NavyPrincipal
import com.duoc.proyectoappmovil.ui.theme.VerdeContinuidad
import com.duoc.proyectoappmovil.viewmodel.ProfesionalesViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfesionalesScreen(
    viewModel: ProfesionalesViewModel,
    onVolver: () -> Unit
) {
    val profesionales by viewModel.profesionales.collectAsState()
    val citas by viewModel.citas.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    var profesionalSeleccionado by remember { mutableStateOf<Profesional?>(null) }
    var horarioSeleccionado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFEFE))
            .padding(20.dp)
    ) {
        Text(
            text = "← Volver",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NavyPrincipal,
            modifier = Modifier.clickable { onVolver() }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Red de Profesionales", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
        Text(
            "Agenda una sesión de apoyo o acompañamiento (profesionales y citas ficticios)",
            fontSize = 13.sp, color = Color(0xFF536477)
        )
        Spacer(modifier = Modifier.height(12.dp))

        mensaje?.let {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDDF6F0)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(it, fontSize = 13.sp, color = NavyPrincipal, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.limpiarMensaje() }) { Text("OK") }
                    TextButton(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(profesionales) { prof ->
                val esElSeleccionado = profesionalSeleccionado?.id == prof.id
                Card(
                    colors = CardDefaults.cardColors(containerColor = FondoSecundario),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(prof.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NavyPrincipal)
                        Text(prof.especialidad, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = VerdeContinuidad)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("📍 ${prof.modalidad}", fontSize = 12.sp, color = Color(0xFF536477))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Horarios disponibles:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
                        Spacer(modifier = Modifier.height(6.dp))

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            prof.horariosDisponibles.forEach { hor ->
                                FilterChip(
                                    selected = esElSeleccionado && horarioSeleccionado == hor,
                                    onClick = { profesionalSeleccionado = prof; horarioSeleccionado = hor },
                                    label = { Text(hor, fontSize = 11.sp) }
                                )
                            }
                        }

                        if (esElSeleccionado && horarioSeleccionado.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    viewModel.agendar(prof, horarioSeleccionado)
                                    profesionalSeleccionado = null
                                    horarioSeleccionado = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrincipal),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Confirmar Cita para $horarioSeleccionado") }
                        }
                    }
                }
            }

            if (citas.isNotEmpty()) {
                item {
                    Text("Mis citas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyPrincipal)
                }
                items(citas) { cita ->
                    val cancelada = cita.estado == "CANCELADA"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (cancelada) Color(0xFFF2F2F2) else Color(0xFFE1F3FE)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(cita.profesionalNombre, fontWeight = FontWeight.Bold, color = NavyPrincipal)
                            Text("${cita.horario} · ${cita.estado}", fontSize = 12.sp, color = Color(0xFF536477))
                            Row {
                                if (!cancelada) {
                                    TextButton(onClick = { viewModel.cancelar(cita) }) { Text("Cancelar") }
                                }
                                TextButton(onClick = { viewModel.eliminar(cita) }) { Text("Eliminar") }
                            }
                        }
                    }
                }
            }
        }
    }
}
