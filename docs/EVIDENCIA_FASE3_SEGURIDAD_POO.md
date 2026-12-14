# Fase 3 — seguridad funcional y evidencia POO

## Seguridad funcional del MVP

- La app solo ofrece el rol `usuario`. El backend protege los recursos privados con HTTP Basic y cada operación de solicitudes busca por la identidad autenticada; la app no tiene pantallas ni navegación administrativa.
- Los formularios de cuenta validan nombre, correo y longitud de contraseña antes de llamar al backend (`validation/AccountValidator.kt`). El formulario de contacto mantiene sus reglas en `ContactoValidator`, fuera de Compose.
- Los estados de cuenta, contacto, solicitudes y Crossref muestran progreso y mensajes de error; un error de catálogo conserva Room como respaldo. Los errores HTTP de autenticación, validación, recurso ausente y conectividad tienen mensajes diferenciados cuando la pantalla lo permite.
- Los flujos de corrutinas propagan `CancellationException` en vez de presentarla como error de red. `runCatchingCancellable` se comparte entre ViewModels.
- Compartir, abrir enlaces HTTPS y redactar correo comprueban la disponibilidad de una app compatible o capturan `ActivityNotFoundException`, y avisan al usuario con `Toast`.
- El perfil `demo` usa datos ficticios y una contraseña conocida exclusivamente para ejecución académica local. No debe desplegarse en producción. Se mantiene explícita la brecha del EFT respecto del mínimo de cuatro roles.

## Conceptos POO para la defensa

| Concepto | Ejemplo concreto | Cómo explicarlo |
|---|---|---|
| Encapsulación | `backend/.../AccountEntity.java`; `data/remote/UserSession.kt` | La entidad mantiene sus campos privados y expone operaciones de actualización; la sesión oculta la contraseña y construye la cabecera de autenticación sin exponerla como propiedad pública. |
| Abstracción | `data/repository/CimRepository.kt`, `ContactoRepository.kt` | Los ViewModels trabajan con operaciones de repositorio y no conocen SQL, Retrofit, entidades Room ni el detalle de transporte HTTP. |
| Polimorfismo | `viewmodel/ContactoViewModel.kt`, `ContactoUiState` | El consumidor observa el contrato común `ContactoUiState` y adapta la UI a sus variantes `Formulario`, `Enviando`, `Error` y `Exito`. En pruebas, repositorios abiertos se sustituyen por implementaciones falsas. |
| Herencia | ViewModels extienden `androidx.lifecycle.ViewModel`; estados implementan `ContactoUiState` | Se reutiliza el ciclo de vida de ViewModel y se agrupan estados relacionados bajo una interfaz sellada, evitando jerarquías artificiales para el dominio. |
| Excepciones | `backend/.../ApiExceptionHandler.java`; `viewmodel/CoroutineResult.kt` | El backend traduce excepciones de dominio/validación a HTTP; la app convierte fallas de transporte a mensajes comprensibles y no consume cancelaciones como errores normales. |
| MVVM | `ui/screens/**`, `viewmodel/**`, `data/repository/**` | Compose renderiza estado y envía eventos; ViewModels coordinan el flujo y publican `StateFlow`; repositorios aíslan persistencia y servicios. |

## Evidencia automatizada

Desde `android/`:

```bash
./gradlew :app:testDebugUnitTest
```

Incluye casos de validación de cuenta, conservación de cancelaciones y feedback visible cuando fallan la red de solicitudes o Crossref, además de los casos existentes del formulario.

Desde `backend/`:

```bash
../android/gradlew test
```

Incluye respuestas controladas para entrada inválida y correo duplicado, autenticación del usuario demo, propiedad de solicitudes y recuperación académica. La medición y meta de cobertura `≥80%` quedan para la Fase 4.
