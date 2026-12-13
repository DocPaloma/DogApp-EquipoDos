# DogApp v2.0 — Agenda de Citas para Mascotas

**Universidad del Valle** — Escuela de Ingeniería de Sistemas y Computación (Sede Cali)  
**Asignatura:** Desarrollo de Aplicaciones para Dispositivos Móviles  
**Proyecto:** Miniproyecto 2 — Sprint 1  

---

## 1. Descripción General
**DogApp v2.0** evoluciona la aplicación nativa Android en Kotlin hacia una arquitectura escalable basada en inyección de dependencias con **Dagger Hilt**, autenticación de usuarios con **Firebase Authentication**, persistencia en la nube con **Cloud Firestore**, consumo de API REST con **Retrofit**, pantalla **Splash** animada y cobertura de pruebas unitarias con **JUnit 4 y Mockito**.

### Historias de Usuario Implementadas
- **HU 0.1 — Ventana Splash:** Pantalla inicial sin toolbars con fondo azul oscuro (`#1C252E`), animación Lottie centrada y título `"DogApp"` durante 5 segundos antes de pasar a Login.
- **HU 1.0 — Ventana Login y Registro:** Autenticación y registro con correo y contraseña numérica (máx. 6 dígitos) sobre **Firebase Authentication**, con validaciones de campos, estados reactivos de botones y mensajes `Toast` (`"Login incorrecto"` / `"Error en el registro"`). Al presionar Atrás en Login se sale al escritorio del teléfono.
- **HU 2.0 — Home Administrador de Citas:** Listado en tiempo real desde **Cloud Firestore** con foto circular de la raza (Coil), nombre, síntoma y turno secuencial (`#turnNumber`).
- **HU 3.0 — Ventana Nueva Cita:** Formulario con validaciones (`15`/`30`/`10` caracteres), `AutoCompleteTextView` de razas desde 2 letras (Dog CEO API vía Retrofit), 6 síntomas fijos, obtención de imagen aleatoria por raza y guardado en Firestore con turno atómico.
- **HU 4.0 — Ventana Detalle de la Cita:** Consulta en Firestore, visualización con tarjetas superpuestas, eliminación inmediata en Firestore (FAB rosado izquierdo) y navegación a Editar (FAB azul derecho).
- **HU 5.0 — Ventana Editar Cita:** Precarga de datos desde Firestore/Detalle, autocompletado de razas, actualización del documento en Firestore (refrescando imagen solo si cambia la raza) y retorno a Home.

---

## 2. Arquitectura y Stack Tecnológico

### Arquitectura
- **UI (View):** `MainActivity` (`@AndroidEntryPoint`) + 6 `Fragment` (`Splash`, `Login`, `Home`, `NewAppointment`, `DetailAppointment`, `EditAppointment`) con XML tradicional, `ViewBinding` y **Navigation Component** (`nav_graph.xml`).
- **ViewModel (`@HiltViewModel`):** Gestión reactiva con `LiveData`, Corrutinas (`viewModelScope`) e inyección por constructor de las interfaces de repositorio.
- **Repository:** `AuthRepository` (`FirebaseAuthRepository`) y `AppointmentRepository` (`FirestoreAppointmentRepository`), vinculados en `di/RepositoryModule.kt`.
- **Data Sources:**
  - **Firebase Authentication:** Inicio de sesión y registro con Email/Password.
  - **Cloud Firestore:** Colección `appointments` + documento contador `counters/appointments` con transacciones atómicas para los turnos `#1, #2, ...`.
  - **Dog CEO API (Retrofit + Gson):** Catálogo de razas (`breeds/list/all`) e imágenes por raza/subraza.

### Stack Tecnológico
- **Lenguaje:** Kotlin (`2.2.10`) / AGP `9.3.3` / KSP `2.2.10-2.0.2`
- **Inyección de Dependencias:** Dagger Hilt `2.59.2`
- **Backend as a Service:** Firebase BoM `34.12.0` (`firebase-auth`, `firebase-firestore`) + Google Services `4.6.0`
- **Interfaz:** XML Layouts, Material Components, `RecyclerView`, `ConstraintLayout`, Lottie `6.6.2`, Coil `2.7.0`
- **Red y Asincronía:** Retrofit `2.11.0`, OkHttp Logging `4.12.0`, Kotlin Coroutines `1.10.1`
- **Pruebas Unitarias:** JUnit `4.13.2`, Mockito Core `5.14.2`, Mockito Kotlin `5.4.0`, `androidx.arch.core:core-testing:2.2.0`, `kotlinx-coroutines-test`

---

## 3. Estructura de Paquetes (`com.example.dogapp`)

```text
com.example.dogapp/
├── data/
│   ├── model/
│   │   └── Appointment.kt
│   ├── remote/
│   │   ├── DogApiService.kt
│   │   └── model/
│   │       ├── BreedsResponse.kt
│   │       └── DogImageResponse.kt
│   └── repository/
│       ├── AppointmentRepository.kt
│       ├── AuthRepository.kt
│       ├── FirebaseAuthRepository.kt
│       └── FirestoreAppointmentRepository.kt
├── di/
│   ├── FirebaseModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
├── view/
│   ├── create/NewAppointmentFragment.kt
│   ├── detail/DetailAppointmentFragment.kt
│   ├── edit/EditAppointmentFragment.kt
│   ├── home/
│   │   ├── AppointmentAdapter.kt
│   │   └── HomeFragment.kt
│   ├── login/LoginFragment.kt
│   └── splash/SplashFragment.kt
├── viewmodel/
│   ├── DetailAppointmentViewModel.kt
│   ├── EditAppointmentViewModel.kt
│   ├── HomeViewModel.kt
│   ├── LoginViewModel.kt
│   └── NewAppointmentViewModel.kt
├── DogAppApplication.kt
└── MainActivity.kt
```

---

## 4. Pruebas Unitarias (`app/src/test/`)
Se implementaron **29 pruebas unitarias** con JUnit 4 y Mockito cubriendo >85% de los métodos públicos de todos los `ViewModel` y la lógica de razas/imágenes del repositorio:
- `LoginViewModelTest` (7 tests)
- `HomeViewModelTest` (3 tests)
- `NewAppointmentViewModelTest` (6 tests)
- `DetailAppointmentViewModelTest` (5 tests)
- `EditAppointmentViewModelTest` (5 tests)
- `AppointmentRepositoryTest` (2 tests)
- `ExampleUnitTest` (1 test)

---

## 5. Datos de Entrega del Equipo (Plantilla para Informe PDF)

> **Instrucciones de entrega:** Subir el PDF con el nombre del equipo antes del **17 de diciembre de 2026 a las 6:00 p.m.**

- **Nombre del Equipo:** `equipoDos`
- **Integrantes (Nombres y Apellidos):**
  1. Ricardo de Jesús Zapata Cruz
  2. Brandon Jiménez
  3. Alejandro Medina
  4. William Anderson Capera
- **Enlace al Repositorio de GitHub:** `https://github.com/DocPaloma/DogApp-EquipoDos`
- **Enlace al Tablero de Gestión (Taiga):** `[Completar con el enlace público del tablero Taiga del equipo]`
