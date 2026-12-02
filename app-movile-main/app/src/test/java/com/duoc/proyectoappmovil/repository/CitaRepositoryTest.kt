package com.duoc.proyectoappmovil.repository

import com.duoc.proyectoappmovil.data.model.Cita
import com.duoc.proyectoappmovil.data.model.Profesional
import com.duoc.proyectoappmovil.data.remote.CitasApi
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class CitaRepositoryTest : StringSpec({

    val prof = Profesional(1, "Dra. Silva", "Psicología", "Online", listOf("Mañana 10:00 hrs"))
    val cita = Cita(id = 5, profesionalId = 1, profesionalNombre = "Dra. Silva", horario = "Mañana 10:00 hrs")

    "profesionales y citas vienen de la API" {
        val api = mockk<CitasApi>()
        coEvery { api.profesionales() } returns listOf(prof)
        coEvery { api.listarCitas() } returns listOf(cita)
        val repo = CitaRepository(api)

        repo.profesionales() shouldHaveSize 1
        repo.citas() shouldHaveSize 1
    }

    "agendar crea una Cita con el id del profesional y el horario" {
        val api = mockk<CitasApi>()
        coEvery { api.crearCita(Cita(profesionalId = 1, horario = "Mañana 10:00 hrs")) } returns cita

        CitaRepository(api).agendar(prof, "Mañana 10:00 hrs") shouldBe cita
    }

    "cancelar envía la cita con estado CANCELADA" {
        val api = mockk<CitasApi>()
        coEvery { api.actualizarCita(5, cita.copy(estado = "CANCELADA")) } returns cita.copy(estado = "CANCELADA")

        CitaRepository(api).cancelar(cita).estado shouldBe "CANCELADA"
    }

    "eliminar llama a la API con el id" {
        val api = mockk<CitasApi>()
        coEvery { api.eliminarCita(5) } returns Unit
        CitaRepository(api).eliminar(5)
        coVerify { api.eliminarCita(5) }
    }
})
