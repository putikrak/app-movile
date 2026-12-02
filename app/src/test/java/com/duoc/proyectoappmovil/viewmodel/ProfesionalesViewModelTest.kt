package com.duoc.proyectoappmovil.viewmodel

import com.duoc.proyectoappmovil.data.model.Cita
import com.duoc.proyectoappmovil.data.model.Profesional
import com.duoc.proyectoappmovil.repository.CitaRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ProfesionalesViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val prof = Profesional(1, "Dra. Silva", "Psicología", "Online", listOf("Mañana 10:00 hrs"))
    val cita = Cita(id = 5, profesionalId = 1, profesionalNombre = "Dra. Silva", horario = "Mañana 10:00 hrs")

    fun repoBase(): CitaRepository {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.citas() } returns emptyList()
        return repo
    }

    "al iniciar carga profesionales y citas" {
        val vm = ProfesionalesViewModel(repoBase())
        vm.profesionales.value shouldHaveSize 1
        vm.citas.value shouldHaveSize 0
    }

    "si falla la carga muestra mensaje de conexión" {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } throws RuntimeException("x")
        val vm = ProfesionalesViewModel(repo)
        vm.mensaje.value shouldBe ProfesionalesViewModel.SIN_CONEXION
    }

    "agendar agrega la cita y confirma al usuario" {
        val repo = repoBase()
        coEvery { repo.agendar(prof, "Mañana 10:00 hrs") } returns cita
        val vm = ProfesionalesViewModel(repo)

        vm.agendar(prof, "Mañana 10:00 hrs")

        vm.citas.value shouldHaveSize 1
        vm.mensaje.value!! shouldContain "Cita agendada"
    }

    "agendar un horario tomado (HTTP 409) avisa que ya fue tomado" {
        val repo = repoBase()
        coEvery { repo.agendar(any(), any()) } throws
            HttpException(Response.error<Any>(409, "".toResponseBody(null)))
        val vm = ProfesionalesViewModel(repo)

        vm.agendar(prof, "Mañana 10:00 hrs")

        vm.mensaje.value!! shouldContain "ya fue tomado"
        vm.citas.value shouldHaveSize 0
    }

    "agendar con otro error HTTP muestra mensaje de conexión" {
        val repo = repoBase()
        coEvery { repo.agendar(any(), any()) } throws
            HttpException(Response.error<Any>(500, "".toResponseBody(null)))
        val vm = ProfesionalesViewModel(repo)

        vm.agendar(prof, "Mañana 10:00 hrs")

        vm.mensaje.value shouldBe ProfesionalesViewModel.SIN_CONEXION
    }

    "agendar con falla de red muestra mensaje de conexión" {
        val repo = repoBase()
        coEvery { repo.agendar(any(), any()) } throws RuntimeException("x")
        val vm = ProfesionalesViewModel(repo)

        vm.agendar(prof, "Mañana 10:00 hrs")

        vm.mensaje.value shouldBe ProfesionalesViewModel.SIN_CONEXION
    }

    "cancelar actualiza el estado de la cita" {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.citas() } returns listOf(cita)
        coEvery { repo.cancelar(cita) } returns cita.copy(estado = "CANCELADA")
        val vm = ProfesionalesViewModel(repo)

        vm.cancelar(cita)

        vm.citas.value.first().estado shouldBe "CANCELADA"
    }

    "cancelar con falla muestra mensaje de conexión" {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.citas() } returns listOf(cita)
        coEvery { repo.cancelar(any()) } throws RuntimeException("x")
        val vm = ProfesionalesViewModel(repo)

        vm.cancelar(cita)

        vm.mensaje.value shouldBe ProfesionalesViewModel.SIN_CONEXION
    }

    "eliminar quita la cita de la lista" {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.citas() } returns listOf(cita)
        coEvery { repo.eliminar(5) } returns Unit
        val vm = ProfesionalesViewModel(repo)

        vm.eliminar(cita)

        vm.citas.value shouldHaveSize 0
    }

    "eliminar con falla muestra mensaje de conexión" {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.citas() } returns listOf(cita)
        coEvery { repo.eliminar(any()) } throws RuntimeException("x")
        val vm = ProfesionalesViewModel(repo)

        vm.eliminar(cita)

        vm.citas.value shouldHaveSize 1
        vm.mensaje.value shouldBe ProfesionalesViewModel.SIN_CONEXION
    }

    "limpiarMensaje borra el mensaje" {
        val repo = mockk<CitaRepository>()
        coEvery { repo.profesionales() } throws RuntimeException("x")
        val vm = ProfesionalesViewModel(repo)

        vm.limpiarMensaje()

        vm.mensaje.value shouldBe null
    }
})
