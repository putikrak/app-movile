package com.duoc.proyectoappmovil

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.duoc.proyectoappmovil.data.model.RecursoInfo
import com.duoc.proyectoappmovil.data.remote.ExternalApiService
import com.duoc.proyectoappmovil.repository.RecursoRepository
import com.duoc.proyectoappmovil.ui.screens.RecursosScreen
import com.duoc.proyectoappmovil.viewmodel.RecursosViewModel
import org.junit.Rule
import org.junit.Test

class RecursosScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    // API falsa a mano (sin MockK) para no depender de red en el test de UI
    private val apiFalsa = object : ExternalApiService {
        override suspend fun getRecursos() = listOf(
            RecursoInfo(1, 1, "Título 1", "Cuerpo 1"),
            RecursoInfo(1, 2, "Título 2", "Cuerpo 2")
        )
    }

    @Test
    fun los_titulos_de_los_recursos_aparecen_en_pantalla() {
        val vm = RecursosViewModel(RecursoRepository(apiFalsa))
        composeRule.setContent { RecursosScreen(viewModel = vm, onVolver = {}) }

        composeRule.onNodeWithText("Título 1").assertIsDisplayed()
        composeRule.onNodeWithText("Título 2").assertIsDisplayed()
    }

    @Test
    fun se_muestra_el_aviso_de_que_no_reemplaza_atencion_profesional() {
        val vm = RecursosViewModel(RecursoRepository(apiFalsa))
        composeRule.setContent { RecursosScreen(viewModel = vm, onVolver = {}) }

        composeRule.onNodeWithText("Contenido de prueba. No reemplaza la atención profesional.").assertIsDisplayed()
    }
}
