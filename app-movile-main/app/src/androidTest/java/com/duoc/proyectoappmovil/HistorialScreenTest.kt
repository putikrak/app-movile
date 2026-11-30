package com.duoc.proyectoappmovil

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.duoc.proyectoappmovil.data.RegistroEmocional
import com.duoc.proyectoappmovil.ui.screens.HistorialScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HistorialScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val registro = RegistroEmocional(
        id = 7, nivelAnimo = 4, etiquetaAnimo = "Bien",
        categoria = "Trabajo", nota = "Buen día", fechaHora = "01/01/2026 10:00"
    )

    @Test
    fun muestra_el_registro_y_permite_eliminarlo() {
        var eliminado = -1L
        composeRule.setContent {
            HistorialScreen(
                historial = listOf(registro), error = null, onReintentar = {},
                onEditarNota = { _, _ -> }, onEliminar = { eliminado = it }, onVolver = {}
            )
        }

        composeRule.onNodeWithText("Bien").assertIsDisplayed()
        composeRule.onNodeWithText("Eliminar").performClick()
        assertEquals(7L, eliminado)
    }

    @Test
    fun muestra_el_error_de_conexion() {
        composeRule.setContent {
            HistorialScreen(
                historial = emptyList(), error = "Sin conexión", onReintentar = {},
                onEditarNota = { _, _ -> }, onEliminar = {}, onVolver = {}
            )
        }
        composeRule.onNodeWithText("Sin conexión").assertIsDisplayed()
    }
}
