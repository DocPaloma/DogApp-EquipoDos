# Arquitectura Técnica — DogApp v2.0

## 1. Patrón Arquitectónico (MVVM + Repository + Dagger Hilt)
La aplicación sigue una arquitectura **Model-View-ViewModel (MVVM)** con capa **Repository** e inyección de dependencias mediante **Dagger Hilt**:

- **View (`Fragment` / `MainActivity` con `@AndroidEntryPoint`):** Observa `LiveData` usando `viewLifecycleOwner` y delega las acciones al `ViewModel`. No accede directamente a Firebase ni a Retrofit.
- **ViewModel (`@HiltViewModel`):** Recibe interfaces de repositorio por constructor, gestiona estado reactivo con `LiveData` y ejecuta tareas asíncronas en `viewModelScope.launch`.
- **Repository (`AuthRepository` y `AppointmentRepository`):** Abstracciones vinculadas en `di/RepositoryModule.kt` hacia `FirebaseAuthRepository` y `FirestoreAppointmentRepository`.

## 2. Inyección de Dependencias (`di/`)
- **`DogAppApplication` (`@HiltAndroidApp`):** Inicializa el grafo de dependencias de Hilt en toda la aplicación.
- **`NetworkModule`:** Provee `HttpLoggingInterceptor`, `OkHttpClient`, `Retrofit` (`https://dog.ceo/api/`) y `DogApiService`.
- **`FirebaseModule`:** Provee las instancias singleton de `FirebaseAuth` y `FirebaseFirestore`.
- **`RepositoryModule`:** Vincula con `@Binds @Singleton` `AuthRepository -> FirebaseAuthRepository` y `AppointmentRepository -> FirestoreAppointmentRepository`.

## 3. Firebase Authentication y Cloud Firestore
- **Autenticación (`FirebaseAuthRepository`):** Expone `login(email, password)` y `register(email, password)` sobre `FirebaseAuth` usando `kotlinx-coroutines-play-services` (`.await()`).
- **Base de datos (`FirestoreAppointmentRepository`):**
  - Colección `appointments`: almacena documentos mapeados al modelo `Appointment` (`id`, `turnNumber`, `petName`, `breed`, `ownerName`, `phone`, `symptom`, `imageUrl`, `createdAt`).
  - Colección `counters/appointments`: transacción atómica que incrementa `lastTurn` al crear una cita para asignar turnos secuenciales (`#1`, `#2`, `#3`, ...).
  - Lectura en tiempo real en Home mediante `callbackFlow` con `addSnapshotListener` ordenado por `turnNumber`.

## 4. Cliente HTTP (Retrofit — Dog CEO API)
- **Base URL:** `https://dog.ceo/api/`
- **Endpoints (`DogApiService`):**
  - `GET breeds/list/all`: Obtiene el listado completo de razas y subrazas para el `AutoCompleteTextView`.
  - `GET breed/{breed}/images/random` y `GET breed/{breed}/{subBreed}/images/random`: Obtiene imagen aleatoria por raza/subraza.
  - `GET breeds/image/random`: Fallback si la raza ingresada no coincide exactamente.

## 5. Navegación (`nav_graph.xml`)
- **Single Activity:** `MainActivity` aloja `NavHostFragment`, aplica `WindowInsetsCompat.Type.systemBars()` y adapta el color de la barra de estado según el destino (`dog_splash_dark_blue` en Splash, `dog_dark_gray` en el resto) con `statusBarColor` y, desde Android 15, con la vista `statusBarBackground`.
- **Destino inicial:** `splashFragment`.

| Acción | Origen → Destino | Comportamiento de la pila |
|---|---|---|
| `action_splashFragment_to_loginFragment` | Splash → Login | `popUpTo splashFragment` inclusive: el botón atrás en Login cierra la app al escritorio. |
| `action_loginFragment_to_homeFragment` | Login → Home | `popUpTo nav_graph` inclusive: el Login sale de la pila y atrás en Home sale al escritorio. |
| `action_homeFragment_to_newAppointmentFragment` | Home → Nueva Cita | Tras guardar o volver: `popBackStack()`. |
| `action_homeFragment_to_detailAppointmentFragment` | Home → Detalle | Pasa `"appointmentId"` y `"appointmentFirestore"` (`Appointment`). |
| `action_detailAppointmentFragment_to_editAppointmentFragment` | Detalle → Editar | Pasa `"appointmentId"` y `"appointmentFirestore"`. |
| `action_editAppointmentFragment_to_homeFragment` | Editar → Home | `popUpTo homeFragment` inclusive: limpia Detalle y Editar de la pila. |

## 6. Pruebas Unitarias
Las pruebas unitarias (`app/src/test/`) usan **JUnit 4**, **Mockito** (`mockito-kotlin`), `InstantTaskExecutorRule` y `MainDispatcherRule` (`UnconfinedTestDispatcher`) para validar de forma aislada los 5 `ViewModel` y la lógica de `FirestoreAppointmentRepository`.
