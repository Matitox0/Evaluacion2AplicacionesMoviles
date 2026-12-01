# Aplicación de Gestión de Documentos (Evaluación Parcial 2 – DSY1105)

Aplicación Android desarrollada con Kotlin y Jetpack Compose, arquitectura MVVM, base de datos local Room y acceso a recursos nativos (selector de archivos y cámara).

## Integrantes
- Matias Meza
- Alonso Muñoz

## Contexto / problemática
Estudiantes y trabajadores necesitan tener a mano documentos importantes (certificados, boletas, cédula, contratos) sin depender de internet. La app permite que cada usuario, con su propia cuenta, digitalice documentos con la cámara o los importe desde el teléfono y los guarde de forma privada en el dispositivo.

## Funcionalidades implementadas
1. **Registro e inicio de sesión** con formularios validados campo a campo: ícono por campo, mensaje de error con ícono rojo, check verde cuando el campo es correcto, indicador animado de seguridad de contraseña y aceptación de términos.
2. **Contraseñas seguras:** se guardan como hash PBKDF2 con sal aleatoria, nunca en texto plano.
3. **Sesión persistente** con `SharedPreferences`: al reabrir la app se entra directo al menú. Cierre de sesión con diálogo de confirmación.
4. **Cargar documento:** formulario validado (archivo obligatorio + nombre de 3 a 60 caracteres). El archivo puede venir del selector del sistema o de la cámara.
5. **Mis documentos:** lista reactiva (Room + `Flow`) que se actualiza sola; tocar un documento lo abre con la app correspondiente (visor PDF, galería) y eliminar pide confirmación.
6. **API externa (mindicador.cl):** el menú muestra UF, dólar, euro y UTM del día consumidos con Retrofit. Si no hay red, muestra valores de respaldo.
7. **Zona de quiz:** preguntas de seguridad digital y cuidado de documentos que entrega el microservicio Spring Boot. Al responder se marca la correcta y se muestra una explicación. Al terminar, el puntaje se guarda en el servidor y se ve el ranking. Si el servidor está apagado, se juega con preguntas locales.

## Microservicio Spring Boot (`microservicio-quiz/`)
Spring Boot 4 + Java 21. Datos en memoria, así que no necesita base de datos.

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/preguntas?cantidad=5` | Preguntas al azar |
| POST | `/api/puntajes` | Guarda `{ "nombre", "aciertos", "total" }`. Responde 400 si los datos no son válidos |
| GET | `/api/puntajes/ranking?limite=5` | Mejores puntajes |

```bash
cd microservicio-quiz
./mvnw spring-boot:run     # levanta en http://localhost:8080
./mvnw test                # pruebas del microservicio
```
La app se conecta a `http://10.0.2.2:8080/`, que es el PC visto desde el emulador (`URL_MICROSERVICIO` en `app/build.gradle.kts`). Para usar un teléfono real hay que poner la IP del PC en esa constante y en `res/xml/network_security_config.xml`.

## Recursos nativos
| Recurso | Implementación | Seguridad |
|---|---|---|
| Almacenamiento / archivos | `ActivityResultContracts.OpenDocument` (Storage Access Framework). El archivo se copia a la carpeta privada de la app. | No requiere permisos de almacenamiento: el usuario elige qué archivo compartir. |
| Cámara | `ActivityResultContracts.TakePicture` + `FileProvider`. La foto se escribe en un archivo temporal y pasa al mismo formulario de carga. | No requiere el permiso `CAMERA` (usa la app de cámara del sistema). Se verifica que el dispositivo tenga cámara y los temporales se borran al salir. |
| Abrir documentos | `Intent.ACTION_VIEW` con `FileProvider` y `FLAG_GRANT_READ_URI_PERMISSION`. | Nunca se expone la ruta real del archivo; el permiso de lectura es temporal y solo para ese archivo. |

## Animaciones
- Transiciones deslizantes entre pantallas (Navigation Compose).
- Entrada escalonada de las tarjetas del menú y de la pantalla de bienvenida.
- Sacudida del formulario cuando se intenta enviar con errores.
- Banner de error y mensajes que aparecen/desaparecen animados.
- Barra de seguridad de contraseña con color y progreso animados.
- Botón que cambia a indicador de carga mientras se procesa.
- Reordenamiento animado de la lista de documentos al agregar o eliminar.

## Arquitectura (MVVM)
```
app/src/main/java/com/example/prueba2aplicacionesmoviles/
├── data/                 Entidades y DAOs de Room (Usuario, Documento) y AppDatabase
│   ├── network/          Clientes Retrofit: api/ (mindicador.cl) y quiz/ (microservicio Spring Boot)
│   ├── repositorio/      Usuario, Documento, Indicador y Quiz (única puerta a los datos)
│   ├── seguridad/        HashPassword (PBKDF2 + sal)
│   └── sesion/           SesionManager (SharedPreferences)
├── di/                   Dependencias: arma repositorios para los ViewModels
├── dominio/validacion/   Validador y ValidadorDocumento: reglas en Kotlin puro, sin Android
├── dominio/quiz/         MotorQuiz y preguntas locales: reglas del quiz en Kotlin puro
├── navegacion/           Rutas y AppNavegacion (NavHost + transiciones)
└── ui/                   Una carpeta por pantalla (Pantalla + ViewModel) y componentes reutilizables
```
- Las **pantallas** solo dibujan el estado (`StateFlow`) y envían eventos al ViewModel.
- Los **ViewModels** aplican las reglas de `dominio/validacion` y llaman a los repositorios.
- Las **validaciones** no dependen de Compose ni de Android, por eso tienen pruebas unitarias en `app/src/test`.

## Pasos para ejecutar
1. Clonar el repositorio y abrirlo en **Android Studio**.
2. Esperar la sincronización de Gradle.
3. Ejecutar la configuración `app` en un emulador o dispositivo con **Android 7.0 (API 24) o superior**.
4. Para probar la cámara en el emulador, usar un AVD con cámara habilitada (Virtual scene o Webcam).

### Pruebas unitarias
```bash
./gradlew test
```
Hay al menos una prueba por cada método de la lógica de la app:
- `ValidadorTest`, `ValidadorDocumentoTest`, `CampoEstadoTest`, `HomeUiStateTest`: validaciones y estado de formularios.
- `IndicadorRepositorioTest`: API externa (éxito, error de red y respuesta vacía).
- `quiz/MotorQuizTest`, `quiz/QuizDtosTest`, `quiz/QuizRepositorioTest`, `quiz/QuizViewModelTest`: reglas del quiz, conversión del JSON, repositorio con un microservicio falso y ViewModel con corrutinas de prueba.
- En `microservicio-quiz/src/test`: servicio, repositorios, modelo y controlador (MockMvc).

## Planificación
- Repositorio GitHub: https://github.com/Matitox0/Evaluacion2AplicacionesMoviles
- Tablero Trello: https://trello.com/invite/b/6ac53337bf0e84d3202fab21/ATTIe631e6e72ee965dd63c8bd535da2d4d848CF8E39/matias-meza-alonso-munoz
