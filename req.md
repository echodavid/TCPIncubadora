Actividad
A3 - Sockets TCP

Detalle
Inicia:

02/mar/2026 - 00:00 hrs

Termina:

08/mar/2026 - 23:45 hrs

Valor:

0

Prerrequisitos

---

Descripción
Propósito de la práctica
Aplicar los fundamentos de programación con sockets TCP en Java mediante la ejecución de un sistema cliente–servidor base y su posterior adaptación a un escenario aplicado de monitoreo de una incubadora.



PARTE I. Ejecución del ejemplo base
Instrucciones
Crear un proyecto en Java.

Copiar exactamente el código del servidor y del cliente proporcionado en el PDF en dos archivos independientes:

ServidorTCP.java

ClienteTCP.java

Verificar el manejo del package (si existe) y ajustar la estructura de carpetas en consecuencia.

Compilar ambos archivos.

Ejecutar primero el servidor.

Ejecutar posteriormente el cliente indicando:

Dirección IP del servidor.

Valores numéricos como parámetros.

Verificar que:

El servidor acepte conexiones.

El cliente envíe los datos correctamente.

El servidor procese la información y regrese una respuesta.

El cliente muestre el resultado recibido.

Ejecutar varias pruebas con distintos valores.

Documentar el comportamiento observado en consola.

Evidencia solicitada
Capturas de pantalla del servidor en ejecución.

Capturas del cliente mostrando resultados.

Breve explicación del flujo de comunicación (máximo una cuartilla).


PARTE II. Desarrollo del caso aplicado: Incubadora inteligente
Escenario
Se desea desarrollar un sistema de monitoreo para una incubadora que mantiene condiciones ambientales controladas para la incubación de huevos o cultivo biológico.

El sistema estará compuesto por:

Un Servidor Central que representa el módulo de control de la incubadora.

Uno o varios Clientes que simulan sensores ambientales


Requerimientos funcionales
El sistema deberá cumplir lo siguiente:

El cliente enviará al servidor:

Temperatura (entero)

Humedad (entero)

El servidor evaluará los valores recibidos y determinará el estado de la incubadora según las siguientes reglas:

Temperatura

Menor a 36 → Estado: BAJA

Entre 36 y 38 → Estado: NORMAL

Mayor a 38 → Estado: ALTA

Humedad

Menor a 50 → Estado: BAJA

Entre 50 y 70 → Estado: NORMAL

Mayor a 70 → Estado: ALTA

El servidor deberá responder al cliente con un mensaje que indique:

Estado de temperatura

Estado de humedad

Resultado general (ESTABLE o ALERTA)

El servidor deberá registrar en consola:

Dirección IP del cliente

Valores recibidos

Estado calculado

Marca de tiempo

El cliente deberá:

Simular al menos 5 envíos consecutivos.

Mostrar en pantalla la respuesta del servidor.


Requerimientos técnicos
Utilizar TCP.

Mantener el modelo cliente–servidor del ejemplo base.

Manejar adecuadamente el cierre de streams y sockets.

Controlar posibles excepciones.

No utilizar librerías externas.


Extensión opcional (valor adicional)
Permitir múltiples clientes simultáneos mediante hilos.

Agregar un tercer parámetro (nivel de oxígeno).

Diseñar un pequeño protocolo estructurado para enviar múltiples datos.

Implementar validación de datos.

Entregables
Código fuente organizado.

Documento técnico (máximo 3 cuartillas) que incluya:

Descripción del diseño.

Explicación del flujo de comunicación.

Decisiones técnicas adoptadas.

Evidencias de ejecución.

Conclusiones individuales del equipo.


Reflexión final
¿Qué limitaciones tiene el modelo actual?

¿Qué ocurre si múltiples sensores se conectan al mismo tiempo?

¿Qué ventajas tiene TCP en este escenario?

¿Cómo evolucionaría este sistema hacia una arquitectura IoT real?

Rúbrica de evaluación
Criterio	Descripción	Ponderación
Funcionamiento del ejemplo base	El código del PDF fue correctamente ejecutado y comprendido	20%
Implementación del escenario incubadora	Cumple con todos los requerimientos funcionales	30%
Correcto uso de sockets y flujos	Comunicación adecuada, envío y recepción correctos	15%
Diseño lógico y validaciones	Evaluación correcta de rangos y estados	10%
Manejo de excepciones	Control adecuado de errores y cierre de recursos	10%
Documentación técnica	Claridad, coherencia y precisión técnica	10%
Trabajo colaborativo	Organización del equipo y reparto de responsabilidades	5%
Total: 100%

