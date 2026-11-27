# MPAZ PRO 6.0 - Sistema de Gestión Escolar

Aplicación móvil desarrollada en Android con **Kotlin** y **Jetpack Compose** para la gestión pedagógica, validación de material educativo y seguimiento de evaluaciones entre Docentes, UTP y Estudiantes.

## Integrantes del Equipo
- **Cristian Zavala**
- **Benjamin Soto**

---

## Tecnologías y Arquitectura Integradas

- **UI & Layouts:** Jetpack Compose con **Material 3**.
- **Navegación:** `Navigation Compose` con gestión de rutas y redirección automática según el rol del usuario (`DOCENTE`, `UTP`, `ESTUDIANTE`).
- **Backend y Persistencia en la Nube:** Integración con **Supabase** (PostgreSQL / API REST PostgREST) mediante **Retrofit 2**, **OkHttp** y **Gson**, estructurado bajo el patrón **Repository** (`SupabaseClient`, `SupabaseApiService`, `SupabaseRepository`).
- **Flujo Pedagógico Multi-Rol:**
  - **Docente:** Creación de actividades con límite de intentos configurables, validación y exportación/envío de informe pedagógico en tiempo real.
  - **UTP:** Revisión, aprobación o rechazo de contenidos enviados por docentes con actualización inmediata en la nube.
  - **Estudiante:** Visualización de actividades aprobadas, resolución interactiva con control de intentos y barra de progreso general.
- **Recursos Nativos del Dispositivo:**
  1. **Notificaciones del Sistema:** Alertas locales al aprobar o rechazar material desde el panel UTP.
  2. **Galería de Imágenes:** Selección de foto de perfil en la barra lateral de cada rol mediante `Coil`.
  3. **Compartir / Exportar:** Generación y envío del informe pedagógico validado mediante `Intent.ACTION_SEND`.
- **Formularios y Animaciones:** Registro e inicio de sesión conectados a Supabase con validaciones por campo y transiciones de estado (`animateColorAsState`).

---

## Requisitos para Ejecutar el Proyecto

1. **Android Studio** (versión reciente compatible con AGP 9.4.1 / Compile SDK 37).
2. **SDK Mínimo:** Android 7.0 (API 24) · **Target SDK:** API 37.
3. **Conexión a Internet** activa en el emulador o dispositivo físico para comunicarse con Supabase.

### Pasos de Ejecución
1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/criis43/Proyecto-Mpaz-pro6.git](https://github.com/criis43/Proyecto-Mpaz-pro6.git)
