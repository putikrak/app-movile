package com.duoc.proyectoappmovil.viewmodel

import com.duoc.proyectoappmovil.data.RegistroEmocional
import com.duoc.proyectoappmovil.repository.RegistroRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun registro(id: Long, nota: String = "n") =
        RegistroEmocional(id = id, nivelAnimo = 4, etiquetaAnimo = "Bien", categoria = "Trabajo", nota = nota, fechaHora = "01/01/2026 10:00")

    "al iniciar carga el historial desde el repositorio" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns listOf(registro(1), registro(2))

        val vm = CheckInViewModel(repo)

        vm.historial.value shouldHaveSize 2
        vm.error.value shouldBe null
    }

    "si el servidor falla al cargar se muestra un error y no se cae" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } throws RuntimeException("sin red")

        val vm = CheckInViewModel(repo)

        vm.historial.value.shouldBeEmpty()
        vm.error.value shouldBe CheckInViewModel.MENSAJE_SIN_CONEXION
    }

    "guardarRegistro agrega el registro creado al inicio y avisa éxito" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns listOf(registro(1))
        coEvery { repo.crear(any()) } returns registro(2, "nuevo")
        val vm = CheckInViewModel(repo)
        var resultado: Boolean? = null

        vm.guardarRegistro(4, "Bien", "Trabajo", " nuevo ") { resultado = it }

        resultado shouldBe true
        vm.historial.value.first().id shouldBe 2
        vm.historial.value shouldHaveSize 2
    }

    "guardarRegistro rechaza un nivel fuera de rango sin llamar al servidor" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns emptyList()
        val vm = CheckInViewModel(repo)
        var resultado: Boolean? = null

        vm.guardarRegistro(9, "Bien", "Trabajo", "x") { resultado = it }

        resultado shouldBe false
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "guardarRegistro rechaza categoría vacía" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns emptyList()
        var resultado: Boolean? = null

        CheckInViewModel(repo).guardarRegistro(3, "Neutro", " ", "x") { resultado = it }

        resultado shouldBe false
    }

    "guardarRegistro avisa fallo si el servidor no responde" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns emptyList()
        coEvery { repo.crear(any()) } throws RuntimeException("sin red")
        val vm = CheckInViewModel(repo)
        var resultado: Boolean? = null

        vm.guardarRegistro(3, "Neutro", "Trabajo", "x") { resultado = it }

        resultado shouldBe false
        vm.error.value shouldBe CheckInViewModel.MENSAJE_SIN_CONEXION
    }

    "editarNota reemplaza el registro en la lista" {
        val repo = mockk<RegistroRepository>()
        val original = registro(1, "vieja")
        coEvery { repo.listar() } returns listOf(original)
        coEvery { repo.actualizar(any()) } returns original.copy(nota = "nueva")
        val vm = CheckInViewModel(repo)

        vm.editarNota(original, "nueva")

        vm.historial.value.first().nota shouldBe "nueva"
    }

    "editarNota muestra error si falla" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns listOf(registro(1))
        coEvery { repo.actualizar(any()) } throws RuntimeException("x")
        val vm = CheckInViewModel(repo)

        vm.editarNota(registro(1), "nueva")

        vm.error.value shouldBe CheckInViewModel.MENSAJE_SIN_CONEXION
    }

    "eliminar quita el registro de la lista" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns listOf(registro(1), registro(2))
        coEvery { repo.eliminar(1) } returns Unit
        val vm = CheckInViewModel(repo)

        vm.eliminar(1)

        vm.historial.value shouldHaveSize 1
        vm.historial.value.first().id shouldBe 2
    }

    "eliminar muestra error si falla y conserva la lista" {
        val repo = mockk<RegistroRepository>()
        coEvery { repo.listar() } returns listOf(registro(1))
        coEvery { repo.eliminar(1) } throws RuntimeException("x")
        val vm = CheckInViewModel(repo)

        vm.eliminar(1)

        vm.historial.value shouldHaveSize 1
        vm.error.value shouldBe CheckInViewModel.MENSAJE_SIN_CONEXION
    }
})
