package com.duoc.proyectoappmovil.viewmodel

import com.duoc.proyectoappmovil.data.model.RecursoInfo
import com.duoc.proyectoappmovil.repository.RecursoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecursosViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "estado Exito cuando el repositorio responde" {
        val repo = mockk<RecursoRepository>()
        val datos = listOf(RecursoInfo(1, 1, "T1", "B1"))
        coEvery { repo.obtenerRecursos(any()) } returns datos

        val vm = RecursosViewModel(repo)

        vm.estado.value shouldBe RecursosUiState.Exito(datos)
    }

    "estado Error cuando el repositorio falla" {
        val repo = mockk<RecursoRepository>()
        coEvery { repo.obtenerRecursos(any()) } throws RuntimeException("sin red")

        val vm = RecursosViewModel(repo)

        vm.estado.value.shouldBeInstanceOf<RecursosUiState.Error>()
    }

    "cargar() permite reintentar tras un error" {
        val repo = mockk<RecursoRepository>()
        coEvery { repo.obtenerRecursos(any()) } throws RuntimeException("sin red")
        val vm = RecursosViewModel(repo)

        val datos = listOf(RecursoInfo(1, 1, "T1", "B1"))
        coEvery { repo.obtenerRecursos(any()) } returns datos
        vm.cargar()

        vm.estado.value shouldBe RecursosUiState.Exito(datos)
    }
})
