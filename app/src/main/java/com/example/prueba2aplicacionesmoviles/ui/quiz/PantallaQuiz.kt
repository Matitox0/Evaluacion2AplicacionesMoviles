package com.example.prueba2aplicacionesmoviles.ui.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.prueba2aplicacionesmoviles.dominio.quiz.EstadoQuiz
import com.example.prueba2aplicacionesmoviles.ui.theme.VerdeExito

// Zona de quiz: preguntas del microservicio (o locales sin conexión), resultado y ranking.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaQuiz(
    viewModel: QuizViewModel,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Zona de quiz") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                estado.cargando -> Cargando()
                estado.quiz.preguntas.isEmpty() -> SinPreguntas(onReintentar = viewModel::cargar)
                estado.quiz.terminado -> Resultado(
                    estado = estado,
                    onJugarDeNuevo = viewModel::cargar,
                    onVolver = onVolver
                )
                else -> Juego(
                    quiz = estado.quiz,
                    desdeServidor = estado.desdeServidor,
                    onResponder = viewModel::responder,
                    onSiguiente = viewModel::siguiente
                )
            }
        }
    }
}

@Composable
private fun Cargando() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text("Cargando preguntas…", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SinPreguntas(onReintentar: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No hay preguntas disponibles", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
private fun Juego(
    quiz: EstadoQuiz,
    desdeServidor: Boolean,
    onResponder: (Int) -> Unit,
    onSiguiente: () -> Unit
) {
    val progreso by animateFloatAsState(
        targetValue = (quiz.indiceActual + 1f) / quiz.total,
        label = "progresoQuiz"
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!desdeServidor) {
            AssistChip(
                onClick = {},
                label = { Text("Sin conexión al servidor: preguntas locales") },
                leadingIcon = { Icon(Icons.Filled.CloudOff, contentDescription = null) }
            )
        }

        Text(
            "Pregunta ${quiz.indiceActual + 1} de ${quiz.total}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth())

        // Cada pregunta nueva entra deslizándose desde la derecha.
        AnimatedContent(
            targetState = quiz.indiceActual,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
            },
            label = "preguntaQuiz"
        ) { indice ->
            val pregunta = quiz.preguntas.getOrNull(indice) ?: return@AnimatedContent
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(pregunta.enunciado, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                pregunta.opciones.forEachIndexed { i, opcion ->
                    OpcionRespuesta(
                        texto = opcion,
                        esCorrecta = i == pregunta.indiceCorrecto,
                        fueElegida = i == quiz.respuestaElegida,
                        respondida = quiz.respondida && indice == quiz.indiceActual,
                        onClick = { onResponder(i) }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = quiz.respondida,
            enter = fadeIn() + expandVertically()
        ) {
            Retroalimentacion(acerto = quiz.acerto, explicacion = quiz.preguntaActual?.explicacion.orEmpty())
        }

        Button(
            onClick = onSiguiente,
            enabled = quiz.respondida,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(if (quiz.esUltima) "Ver resultado" else "Siguiente")
        }
    }
}

// Después de responder: la correcta se pinta verde y la elegida incorrecta, roja.
@Composable
private fun OpcionRespuesta(
    texto: String,
    esCorrecta: Boolean,
    fueElegida: Boolean,
    respondida: Boolean,
    onClick: () -> Unit
) {
    val colorObjetivo = when {
        !respondida -> MaterialTheme.colorScheme.surface
        esCorrecta -> VerdeExito.copy(alpha = 0.18f)
        fueElegida -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val fondo by animateColorAsState(colorObjetivo, label = "fondoOpcion")

    OutlinedCard(
        onClick = onClick,
        enabled = !respondida,
        colors = CardDefaults.outlinedCardColors(
            containerColor = fondo,
            disabledContainerColor = fondo,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            if (respondida && esCorrecta) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Correcta", tint = VerdeExito)
            } else if (respondida && fueElegida) {
                Icon(Icons.Filled.Cancel, contentDescription = "Incorrecta", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun Retroalimentacion(acerto: Boolean, explicacion: String) {
    val color = if (acerto) VerdeExito else MaterialTheme.colorScheme.error
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                if (acerto) "¡Correcto!" else "Incorrecto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            if (explicacion.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(explicacion, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun Resultado(
    estado: QuizUiState,
    onJugarDeNuevo: () -> Unit,
    onVolver: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
        Text(
            "${estado.quiz.aciertos} / ${estado.quiz.total}",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold
        )
        Text("${estado.porcentaje}% de respuestas correctas", style = MaterialTheme.typography.titleMedium)
        Text(
            estado.mensajeFinal,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        EstadoGuardado(guardando = estado.guardando, guardado = estado.puntajeGuardado)

        if (estado.ranking.isNotEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Ranking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    estado.ranking.forEachIndexed { i, puntaje ->
                        if (i > 0) HorizontalDivider(Modifier.padding(vertical = 6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${i + 1}.", fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                            Text(puntaje.nombre, modifier = Modifier.weight(1f))
                            Text("${puntaje.aciertos}/${puntaje.total} · ${puntaje.porcentaje}%")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(onClick = onJugarDeNuevo, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Jugar de nuevo")
        }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Volver al menú")
        }
    }
}

@Composable
private fun EstadoGuardado(guardando: Boolean, guardado: Boolean?) {
    AnimatedContent(targetState = guardando to guardado, label = "estadoGuardado") { (enCurso, ok) ->
        when {
            enCurso -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Guardando puntaje…")
            }
            ok == true -> Text("Puntaje guardado en el servidor", color = VerdeExito)
            ok == false -> Text(
                "No se pudo guardar el puntaje: el servidor no está disponible",
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            else -> Text("", color = Color.Transparent)
        }
    }
}
