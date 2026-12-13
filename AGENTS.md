# AGENTS.md — Reglas Técnicas del Proyecto DogApp v2.0

Este archivo define las reglas de arquitectura, diseño e implementación obligatorias para el equipo de desarrollo en **DogApp (Miniproyecto 2 - Sprint 1, Universidad del Valle)**, basadas en las Historias de Usuario (HU 0.1 a HU 5.0) y la rúbrica oficial del curso.

## 1. Arquitectura y Stack Obligatorio (RA-1 — 60%)
- **Patrón MVVM + Repository estricto con Dagger Hilt:**
  - `Fragment` / `Activity` (`@AndroidEntryPoint`): observa `LiveData` usando `viewLifecycleOwner` y delega eventos al `ViewModel`. **PROHIBIDO** acceder directamente a `FirebaseAuth`, `FirebaseFirestore` o `Retrofit` desde un `Fragment` o `Activity`.
  - `ViewModel` (`@HiltViewModel`): recibe repositorios por inyección de dependencias (`@Inject constructor`), ejecuta tareas asíncronas con **Corrutinas** (`viewModelScope.launch`) y expone estado reactivo mediante `LiveData`.
  - `Repository`: interfaces (`AuthRepository`, `AppointmentRepository`) vinculadas mediante `@Binds` en `di/RepositoryModule.kt` hacia sus implementaciones (`FirebaseAuthRepository`, `FirestoreAppointmentRepository`).
- **Inyección de Dependencias (Dagger Hilt `2.59.2` + KSP):**
  - `DogAppApplication` anotado con `@HiltAndroidApp`.
  - Módulos en `di/`: `NetworkModule`, `FirebaseModule`, `RepositoryModule`.
- **Single Activity + Fragments + Navigation Component:**
  - Una única `MainActivity` (`AppCompatActivity` + `@AndroidEntryPoint`) que aloja `NavHostFragment` conectado a `nav_graph.xml` (con `startDestination="@id/splashFragment"`).
  - Pantallas: `SplashFragment`, `LoginFragment`, `HomeFragment`, `NewAppointmentFragment`, `DetailAppointmentFragment`, `EditAppointmentFragment`.
- **Autenticación y Persistencia en la Nube (Firebase):**
  - **Firebase Authentication:** login y registro con Email/Password (`FirebaseAuthRepository`). No usar biometría.
  - **Cloud Firestore:** colección `appointments` y contador transaccional `counters/appointments` para generar turnos secuenciales (`#1`, `#2`, etc.). No usar Room ni SQLite.
  - **Archivo `app/google-services.json`:** ignorado en `.gitignore` por seguridad; usar `app/google-services.json.example` como referencia de estructura.
- **Consumo de API REST (Retrofit — Dog CEO API):**
  - Listado de razas para autocompletado: `https://dog.ceo/api/breeds/list/all`.
  - Imagen aleatoria alusiva a la raza seleccionada: `https://dog.ceo/api/breed/{breed}/images/random`, `https://dog.ceo/api/breed/{breed}/{subBreed}/images/random` y fallback `https://dog.ceo/api/breeds/image/random`.
- **Pruebas Unitarias (JUnit 4 + Mockito):**
  - Cubrir al menos el **50%** de los métodos de los `ViewModel` usando JUnit, Mockito (`mockito-kotlin`), `InstantTaskExecutorRule` y `MainDispatcherRule`.

## 2. Interfaz de Usuario y Experiencia (RA-2 — 20%)
- **Vistas tradicionales en XML (PROHIBIDO Jetpack Compose):**
  - Usar layouts XML, `ViewBinding` y Material Components.
- **Indicadores de carga (`loading`):**
  - Incluir `ProgressBar` en operaciones asíncronas de red, autenticación y Firestore.
- **Lineamientos por Historia de Usuario:**
  - **HU 0.1 (Splash):** Fondo azul oscuro (`#1C252E`), sin toolbar, animación Lottie centrada (`dog_splash_anim.json`) + `"DogApp"` blanco bold debajo, duración de **5 segundos** y transición a Login (botón atrás desde Login sale al escritorio).
  - **HU 1.0 (Login y Registro):** Fondo gris oscuro, sin toolbar, cabeza de perro transparente arriba a la derecha, `"DogApp"` blanco bold (`@font/fredoka_bold`), campos `Email` (máx. 40 chars) y `Password` (solo números, máx. 6 dígitos) con hints/bordes blancos en foco, botones `"Login"` (naranja/coral redondeado, blanco bold al habilitarse) y `"Regístrate"` (inactivos mientras falte algún campo), Toast `"Login incorrecto"` / `"Error en el registro"`, e ícono con nombre exacto **`dogApp`**.
  - **HU 2.0 (Home):** Fondo blanco, header gris oscuro con esquina inferior izquierda curvada (`"Administrador de citas"` + `"DogApp"`), `RecyclerView` desde Firestore (foto circular, nombre, síntoma, `#turnNumber`), FAB rosado `#F05861` hacia Nueva Cita, y botón atrás al escritorio.
  - **HU 3.0 (Nueva Cita):** Toolbar gris oscuro curvada, flecha atrás rosada; campos `TextInputLayout` (`15`/`30`/`10`, autocomplete desde 2 letras vía Retrofit, borde morado en foco), selector con 6 síntomas fijos + Toast `"Selecciona un síntoma"`, botón `"Guardar Cita"` (`#F05861`, blanco bold al habilitarse) que guarda en Firestore y vuelve a Home.
  - **HU 4.0 (Detalle de la Cita):** Carga desde Firestore, tarjetas superpuestas con `#turno`, raza bold, síntoma, línea rosada, `Propietario`, `Teléfono`, FAB rosado izquierdo (elimina en Firestore y vuelve a Home) y FAB azul oscuro derecho (Editar Cita).
  - **HU 5.0 (Editar Cita):** Precarga desde Detalle/Firestore, mismas validaciones (`15`/`30`/`10`, autocomplete desde 2 letras), actualiza en Firestore (recalculando imagen si cambia la raza) y regresa a Home.

## 3. Trabajo Colaborativo y Calidad de Código (RA-3 — 20%)
- **Código limpio:** Eliminar cualquier código muerto o residual del Proyecto 1 (sin Room, Compose ni Biometría).
- **Documentación del proyecto:** Mantener actualizados `PROJECT_DOCUMENTATION.md` y `docs/`.
- **Guía de estudio local:** Si existe el archivo local `STUDY_DEFENSE_GUIDE.md` (ignorado en `.gitignore`), mantenerlo actualizado localmente sin subirlo a GitHub.
