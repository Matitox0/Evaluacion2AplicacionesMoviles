package com.example.prueba2aplicacionesmoviles

import com.example.prueba2aplicacionesmoviles.dominio.validacion.Validador
import com.example.prueba2aplicacionesmoviles.ui.componentes.CampoEstado
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Una prueba por cada método y propiedad de CampoEstado (estado de un campo de formulario).
class CampoEstadoTest {

    @Test
    fun conValor_guardaElTextoYSuError() {
        val campo = CampoEstado().conValor("ab", Validador::validarNombre)

        assertEquals("ab", campo.valor)
        assertEquals("Debe tener al menos 3 caracteres", campo.error)
        assertFalse(campo.tocado)
    }

    @Test
    fun marcarTocado_activaLaBanderaSinCambiarElValor() {
        val campo = CampoEstado(valor = "Ana").marcarTocado()

        assertTrue(campo.tocado)
        assertEquals("Ana", campo.valor)
    }

    @Test
    fun validarAhora_calculaErrorYMarcaTocado() {
        val invalido = CampoEstado(valor = "").validarAhora(Validador::validarCorreo)
        val valido = CampoEstado(valor = "ana@correo.cl").validarAhora(Validador::validarCorreo)

        assertTrue(invalido.tocado)
        assertEquals("El correo es obligatorio", invalido.error)
        assertNull(valido.error)
    }

    @Test
    fun mostrarError_soloSiFueTocadoYTieneError() {
        val conError = CampoEstado().conValor("x", Validador::validarNombre)

        assertFalse(conError.mostrarError)
        assertTrue(conError.marcarTocado().mostrarError)
    }

    @Test
    fun esValido_requiereTextoYSinError() {
        assertFalse(CampoEstado().esValido)
        assertFalse(CampoEstado(valor = "   ").esValido)
        assertTrue(CampoEstado().conValor("José Muñoz", Validador::validarNombre).esValido)
    }
}
