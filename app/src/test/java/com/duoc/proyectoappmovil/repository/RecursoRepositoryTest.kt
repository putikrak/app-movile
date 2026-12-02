package com.duoc.proyectoappmovil.repository

import com.duoc.proyectoappmovil.data.model.RecursoInfo
import com.duoc.proyectoappmovil.data.remote.ExternalApiService
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk

class RecursoRepositoryTest : StringSpec({

    fun recursos(n: Int) = (1..n).map { RecursoInfo(1, it, "Título $it", "Cuerpo $it") }

    "obtenerRecursos devuelve los datos de la API" {
        val api = mockk<ExternalApiService>()
        coEvery { api.getRecursos() } returns recursos(3)

        val result = RecursoRepository(api).obtenerRecursos()

        result shouldHaveSize 3
        result.first().title shouldBe "Título 1"
    }

    "obtenerRecursos respeta el límite" {
        val api = mockk<ExternalApiService>()
        coEvery { api.getRecursos() } returns recursos(50)

        RecursoRepository(api).obtenerRecursos(limite = 10) shouldHaveSize 10
    }

    "obtenerRecursos propaga el error si la API falla" {
        val api = mockk<ExternalApiService>()
        coEvery { api.getRecursos() } throws RuntimeException("sin red")

        shouldThrow<RuntimeException> { RecursoRepository(api).obtenerRecursos() }
    }
})
