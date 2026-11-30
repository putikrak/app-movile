package com.duoc.proyectoappmovil.repository

import com.duoc.proyectoappmovil.data.RegistroEmocional
import com.duoc.proyectoappmovil.data.remote.RegistrosApi
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class RegistroRepositoryTest : StringSpec({

    val r = RegistroEmocional(id = 1, nivelAnimo = 3, etiquetaAnimo = "Neutro", categoria = "Trabajo")

    "listar devuelve lo que entrega la API" {
        val api = mockk<RegistrosApi>()
        coEvery { api.listar() } returns listOf(r)
        RegistroRepository(api).listar() shouldHaveSize 1
    }

    "crear envía el registro a la API" {
        val api = mockk<RegistrosApi>()
        coEvery { api.crear(r) } returns r
        RegistroRepository(api).crear(r) shouldBe r
    }

    "actualizar usa el id del registro" {
        val api = mockk<RegistrosApi>()
        coEvery { api.actualizar(1, r) } returns r
        RegistroRepository(api).actualizar(r) shouldBe r
        coVerify { api.actualizar(1, r) }
    }

    "eliminar llama a la API con el id" {
        val api = mockk<RegistrosApi>()
        coEvery { api.eliminar(1) } returns Unit
        RegistroRepository(api).eliminar(1)
        coVerify { api.eliminar(1) }
    }
})
