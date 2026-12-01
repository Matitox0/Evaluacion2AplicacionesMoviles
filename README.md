# Aplicación de Gestión de Documentos y Zona de Quiz (Evaluación Parcial 4 – DSY1105)

Aplicación Android desarrollada con Kotlin y Jetpack Compose, arquitectura MVVM, base de datos local Room, consumo de API externa, conexión con microservicio Spring Boot propio, pruebas unitarias avanzadas y generación de APK firmado.

## Integrantes
- Matias Meza
- Alonso Muñoz

## Contexto / Problemática
Estudiantes y trabajadores necesitan gestionar de forma segura documentos importantes (certificados, boletas, cédulas, contratos) y además contar con herramientas de evaluación y concientización sobre seguridad digital mediante una **Zona de Quiz** integrada con un microservicio backend.

## Funcionalidades Implementadas
1. **Registro e inicio de sesión** con formularios validados campo a campo y contraseñas seguras cifradas con PBKDF2 y sal aleatoria.
2. **Sesión persistente** (`SharedPreferences`) y cierre de sesión seguro desde el menú principal o barra superior.
3. **Gestión de documentos (Room):** Carga de archivos mediante el selector del sistema o captura fotográfica en tiempo real (**Recurso Nativo 1 y 2: Storage y Cámara**), listado reactivo con `Flow`, apertura de documentos y eliminación con confirmación.
4. **API Externa (mindicador.cl):** Consumo mediante Retrofit de indicadores económicos (UF, Dólar, Euro, UTM) mostrados en la pantalla principal con sistema de respaldo ante fallos de red.
5. **Microservicio Spring Boot (Zona de Quiz):** Conexión con un backend propio desarrollado en Java/Spring Boot para preguntas aleatorias de seguridad digital, envío de puntajes (`POST`) y visualización del ranking global de puntajes (`GET`), con modo de respaldo local si el servidor está apagado.

---

## Endpoints Utilizados

### 1. API Externa (`mindicador.cl`)
- **URL Base:** `https://mindicador.cl/`
- **Endpoint:** `GET /api`
- **Descripción:** Retorna los valores diarios de los principales indicadores económicos de Chile (UF, Dólar observado, Euro, UTM, IPC).

### 2. Microservicio Spring Boot (`microservicio-quiz/`)
Ejecutable en Java 21 / Spring Boot 4 (`http://localhost:8080/` o `http://10.0.2.2:8080/` para emulador Android).

| Método | Endpoint | Descripción |
|---|---|---|
| `GET` | `/api/preguntas?cantidad=5` | Obtiene un conjunto aleatorio de preguntas de quiz. |
| `POST` | `/api/puntajes` | Registra el puntaje de un usuario (`{ "nombre": "...", "aciertos": 4, "total": 5 }`). |
| `GET` | `/api/puntajes/ranking?limite=5` | Retorna el ranking de los mejores puntajes históricos. |

Para iniciar el microservicio localmente:
```bash
cd microservicio-quiz
./mvnw spring-boot:run
```

---

## Recursos Nativos y Seguridad
- **Selector de Archivos (`OpenDocument`):** Permite adjuntar archivos del teléfono de forma segura mediante el Storage Access Framework.
- **Cámara del Dispositivo (`TakePicture` + `FileProvider`):** Captura de fotografías temporales para digitalizar documentos directo a la base de datos local.
- **Visor de Archivos (`Intent.ACTION_VIEW`):** Apertura externa de documentos con permisos temporales seguros (`FLAG_GRANT_READ_URI_PERMISSION`).

---

## Pruebas Unitarias (>80% de Cobertura)
La aplicación cuenta con una amplia suite de pruebas unitarias implementadas con JUnit, corrutinas de prueba y MockMvc:
- **Validaciones y Formularios:** `ValidadorTest`, `ValidadorDocumentoTest`, `CampoEstadoTest`, `HomeUiStateTest`.
- **APIs y Repositorios:** `IndicadorRepositorioTest`, `QuizRepositorioTest`, `QuizViewModelTest`, `MotorQuizTest`.
- **Microservicio Backend:** Pruebas de servicio, repositorios, modelo y controlador (`QuizControladorTest`, `QuizServicioTest`, etc.).

Para ejecutar las pruebas de la app Android:
```bash
./gradlew test
```

Para ejecutar las pruebas del microservicio:
```bash
cd microservicio-quiz
./mvnw test
```

---

## Generación de APK Firmado (`.jks`)
Para cumplir con los estándares de publicación de la Evaluación 4:
1. Se generó un archivo de llave criptográfica keystore (`.jks`) configurado en el proyecto.
2. El archivo `app/build.gradle.kts` incluye el bloque `signingConfigs` para firmar automáticamente la compilación en modo `release`:
   ```kotlin
   signingConfigs {
       create("release") {
           storeFile = file("tu-llave.jks")
           storePassword = "password"
           keyAlias = "keyAlias"
           keyPassword = "password"
       }
   }
   ```
3. El APK firmado resultante se encuentra listo para su distribución y despliegue.

---

## Planificación y Control de Versiones
- **Repositorio GitHub:** [Matitox0/Evaluacion2AplicacionesMoviles](https://github.com/Matitox0/Evaluacion2AplicacionesMoviles)
- **Tablero Trello (Planificación y Tareas):** [Tablero del Equipo](https://trello.com/invite/b/6ac53337bf0e84d3202fab21/ATTIe631e6e72ee965dd63c8bd535da2d4d848CF8E39/matias-meza-alonso-munoz)
