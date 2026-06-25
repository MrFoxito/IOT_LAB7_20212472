# Sustentación Teórica - BiciPUCP

### 1. Basándose en los 6 patrones de la Diapositiva 2 de la Clase 12, ¿Qué patrón arquitectónico global está aplicando en la solución de este laboratorio y por qué?

De los 6 patrones presentados en la diapositiva (Monolithic, Controller Worker, Microservice, MVC, Event Driven y Layered), el patrón global que estamos aplicando en esta solución es el patrón **Microservice** (Microservicios).

**¿Por qué?**
Porque en lugar de construir toda la lógica de BiciPUCP en un solo gran bloque centralizado (patrón Monolithic), hemos dividido el backend en proyectos pequeños, independientes y especializados. En nuestra arquitectura, la aplicación móvil de Android (que sería el "User" de la imagen) se comunica directamente con el `orquestador-service`. Este orquestador asume un rol muy similar al del *API Gateway* de la diapositiva: es la puerta de entrada que recibe la solicitud de desbloqueo y, en lugar de procesar las reglas internamente, delega el trabajo comunicándose con otro microservicio totalmente independiente (`pucp-validador-service`) a través de la red (usando RestTemplate y Feign). Todo este ecosistema se mantiene dinámico gracias a Eureka (servidor de descubrimiento), garantizando que el sistema sea modular y escalable.

---

### 2. Explique de qué manera su microservicio validador cumple con la restricción "Stateless" del estándar RESTful.

El microservicio validador (`pucp-validador-service`) cumple a la perfección con la restricción **Stateless** (Sin estado) porque **no guarda ninguna información de sesión, historial ni contexto en la memoria del servidor** entre una petición y otra.

Cada vez que el Orquestador le hace una consulta (ya sea validar el código de un alumno o el PIN de un candado), envía **toda la información necesaria** empaquetada en la misma petición (a través de los parámetros en la URL, por ejemplo: `/validar/alumno/20260018`). El Validador simplemente recibe el dato, ejecuta sus reglas de negocio al instante (verificar que empiece con 20 o 19, o que el PIN no tenga números consecutivos), responde con un simple `true` o `false` y termina la conexión. Se "olvida" por completo de quién le preguntó. Si se hace una nueva consulta un segundo después, el Validador la procesa desde cero, sin depender de nada que haya ocurrido en el pasado.
