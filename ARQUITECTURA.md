# ARQUITECTURA.md

## Sustentación Teórica

1. **Basándose en los 6 patrones de la Diapositiva 2 de la Clase 12, ¿Qué patrón arquitectónico global está aplicando en la solución de este laboratorio y por qué?**

El patrón arquitectónico que estamos aplicando es la **Arquitectura de Microservicios**. La aplicación no es monolítica; está dividida en servicios pequeños y autónomos (eureka-server, pucp-validador-service, orquestador-service) que colaboran entre sí para llevar a cabo una gran tarea. Este enfoque incluye componentes clave de la arquitectura de microservicios discutidos en clase, como el **Registro y auto-descubrimiento de servicios** (implementado mediante Eureka). Esto proporciona independencia de la ubicación lógica o física, permitiendo que el orquestador descubra y se comunique con el validador de forma ágil y con facilidades de balanceo y tolerancia a fallos.

2. **Explique de qué manera su microservicio validador cumple con la restricción "Stateless" del estándar RESTful.**

El microservicio validador (`pucp-validador-service`) cumple con la restricción "Stateless" porque no guarda ninguna información de sesión sobre el cliente entre solicitudes (es decir, cada solicitud es completamente independiente). Toda la información necesaria para realizar la validación del código del alumno o del PIN del candado viaja en la misma petición (a través del parámetro en la URL, ej: `/validar/alumno/{codigo}`). El servidor no necesita recordar el estado anterior del cliente para responder correctamente; procesa la solicitud con los datos que recibe en el momento y devuelve la respuesta `true` o `false`.
