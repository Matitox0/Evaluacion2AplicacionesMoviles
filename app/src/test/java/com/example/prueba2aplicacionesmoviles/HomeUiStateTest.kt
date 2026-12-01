package com.example.prueba2aplicacionesmoviles

import com.example.prueba2aplicacionesmoviles.ui.home.HomeUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeUiStateTest {

    @Test
    fun primerNombre_tomaSoloElPrimeroSinEspacios() {
        assertEquals("Matias", HomeUiState(nombreUsuario = "  Matias Meza ").primerNombre)
        assertEquals("Alonso", HomeUiState(nombreUsuario = "Alonso").primerNombre)
        assertEquals("", HomeUiState(nombreUsuario = "").primerNombre)
    }
}
