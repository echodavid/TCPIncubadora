# Sistema de Monitoreo de Incubadora Inteligente

## Descripción
Este proyecto implementa un sistema cliente-servidor TCP para monitorear una incubadora inteligente. Los clientes simulan sensores que envían temperatura, humedad y oxígeno al servidor, el cual evalúa el estado y responde con diagnósticos.

### Características
- **Conexiones persistentes**: Los clientes mantienen la conexión abierta y envían datos cada 2 segundos.
- **Multihilo**: El servidor maneja múltiples clientes simultáneamente.
- **Validación de datos**: Verifica rangos razonables de entrada.
- **Logging**: Registra todas las transacciones en archivos.
- **Métricas**: Muestra estadísticas de rendimiento cada 10 segundos.
- **Pruebas de carga**: Scripts para iniciar múltiples clientes.

## Requisitos
- Java 8 o superior
- Sistema operativo con soporte para bash (Linux/Mac)

## Estructura del Proyecto
```
activity2/
├── ServidorIncubadora.java      # Servidor multihilo
├── ClienteIncubadora.java       # Cliente persistente
├── init_server.sh              # Inicia el servidor
├── init_client.sh               # Inicia un cliente
├── init_load_test.sh            # Inicia 100 clientes para carga
├── stop_all.sh                  # Detiene todos los procesos
├── server_log.txt               # Logs del servidor
├── client_log.txt               # Logs del cliente
└── req.md                       # Requisitos originales
```

## Instalación y Compilación
1. Clona o descarga los archivos en una carpeta.
2. Compila los archivos Java:
   ```bash
   javac ServidorIncubadora.java ClienteIncubadora.java
   ```
3. Haz ejecutables los scripts:
   ```bash
   chmod +x *.sh
   ```

## Uso

### Iniciar el Servidor
```bash
./init_server.sh
```
- Compila, detiene servidores anteriores y ejecuta en primer plano.
- Muestra logs de conexiones y métricas cada 10 segundos.
- Presiona Ctrl+C para detener.

### Iniciar un Cliente
```bash
./init_client.sh
```
- Inicia un cliente que se conecta persistentemente y envía datos cada 2 segundos.
- Muestra respuestas en consola y guarda logs en `client_log.txt`.

### Prueba de Carga
```bash
./init_load_test.sh
```
- Inicia 100 clientes en segundo plano para simular alta carga.
- Útil para probar el rendimiento del servidor.

### Detener Todo
```bash
./stop_all.sh
```
- Mata todos los procesos de servidor y clientes.

## Reglas de Evaluación
- **Temperatura**: <36 BAJA, 36-38 NORMAL, >38 ALTA
- **Humedad**: <50 BAJA, 50-70 NORMAL, >70 ALTA
- **Oxígeno**: <60 BAJA, 60-80 NORMAL, >80 ALTA
- **Estado General**: ESTABLE si todos NORMAL, ALERTA otherwise

## Logs y Métricas
- **server_log.txt**: Registra cada solicitud con timestamp, IP, valores y estados.
- **client_log.txt**: Registra envíos y respuestas del cliente.
- **Métricas en consola**: Cada 10 segundos muestra total de solicitudes, tasa por segundo y tiempo transcurrido.

## Ejemplo de Salida
### Servidor
```
IP de LocalHost = MacBook-Air-de-David.local/10.50.14.41
Escuchando en puerto: 1234
03-03-2026 09:26:37 Cliente = /127.0.0.1:xxxxx Temp = 37 (NORMAL) Hum = 60 (NORMAL) Ox = 75 (NORMAL) Resultado = ESTABLE
=== MÉTRICAS ===
Total solicitudes procesadas: 50
Tasa de solicitudes/segundo: 5.00
Tiempo transcurrido: 10 segundos
================
```

### Cliente
```
Conexión establecida. Enviando datos cada 2 segundos...
Envío: Temp=37, Hum=60, Ox=75 -> TempStatus=NORMAL, HumStatus=NORMAL, OxStatus=NORMAL, Overall=ESTABLE
```

## Funcionamiento del Protocolo

### Arquitectura Cliente-Servidor
- **Cliente**: Simula un sensor ambiental. Se conecta al servidor y mantiene una conexión TCP persistente, enviando datos periódicamente.
- **Servidor**: Escucha en el puerto 1234, acepta conexiones y procesa solicitudes en hilos separados para manejar múltiples clientes simultáneamente.

### Protocolo de Comunicación
El protocolo utiliza TCP para garantizar entrega confiable de datos. Los mensajes se estructuran de la siguiente manera:

#### Mensaje del Cliente al Servidor
- **Formato**: 3 enteros (int) enviados secuencialmente.
  - Temperatura (int): Valor en grados Celsius.
  - Humedad (int): Valor en porcentaje.
  - Oxígeno (int): Valor en porcentaje.
- **Ejemplo**: Cliente envía `37` (temp), `60` (hum), `75` (ox).

#### Mensaje del Servidor al Cliente
- **Formato**: 4 cadenas (String UTF) enviadas secuencialmente.
  - Estado de temperatura: "BAJA", "NORMAL" o "ALTA".
  - Estado de humedad: "BAJA", "NORMAL" o "ALTA".
  - Estado de oxígeno: "BAJA", "NORMAL" o "ALTA".
  - Estado general: "ESTABLE" o "ALERTA".
- **Ejemplo**: Servidor responde `"NORMAL"`, `"NORMAL"`, `"NORMAL"`, `"ESTABLE"`.

### Secuencia de Comunicación
1. **Establecimiento**: Cliente inicia conexión TCP al puerto 1234 del servidor (Three-Way Handshake).
2. **Envío de Datos**: Cliente envía 3 int cada 2 segundos.
3. **Procesamiento**: Servidor lee los datos, valida rangos, evalúa estados y calcula resultado general.
4. **Respuesta**: Servidor envía 4 String de vuelta.
5. **Logging**: Ambos lados registran la transacción.
6. **Repetición**: El ciclo continúa hasta que el cliente se desconecta (EOF o error).
7. **Cierre**: Conexión TCP se cierra al finalizar.

### Características Técnicas
- **Persistencia**: Conexiones abiertas indefinidamente, a diferencia de HTTP que cierra después de cada respuesta.
- **Multihilo**: Cada cliente tiene su propio hilo en el servidor, permitiendo concurrencia.
- **Validación**: Datos inválidos (fuera de rango) generan respuesta de error y cierran la conexión.
- **Métricas**: Contador global de solicitudes y tasa de procesamiento.
- **Logging**: Archivos de texto con timestamps para auditoría.

### Ventajas del Protocolo
- **Confiabilidad**: TCP asegura entrega ordenada y sin pérdidas.
- **Eficiencia**: Conexiones persistentes reducen overhead de establecimiento.
- **Escalabilidad**: Hilos permiten manejar cientos de clientes.
- **Simplicidad**: Formato binario (ints y UTF) es ligero y fácil de parsear.

### Limitaciones
- **Latencia**: TCP introduce overhead comparado con UDP.
- **Recursos**: Cada conexión consume memoria y CPU en el servidor.
- **Escalabilidad**: Para miles de clientes, se necesitaría optimizaciones como pools de hilos.

## Notas Técnicas
- **Protocolo**: Cliente envía 3 int (temp, hum, ox), servidor responde 4 String (statuses + overall).
- **Persistencia**: Conexiones TCP abiertas indefinidamente hasta desconexión.
- **Hilos**: Un hilo por cliente en el servidor.
- **Validación**: Datos fuera de rango (temp 0-50, hum 0-100, ox 0-100) generan error.

## Troubleshooting
- **Puerto ocupado**: Ejecuta `./stop_all.sh` para liberar el puerto 1234.
- **Errores de compilación**: Asegúrate de tener Java instalado y los archivos en la misma carpeta.
- **Clientes no conectan**: Verifica que el servidor esté corriendo y el puerto no bloqueado.

## Contribución
Este proyecto cumple con los requisitos de la Actividad 3 de Sistemas en Red, incluyendo extensiones opcionales como multihilo, tercer parámetro y pruebas de carga.

Para más información, consulta `req.md`.</content>
<parameter name="filePath">/Volumes/david/UV/Semestres/6to/Sistemas en red/Actividades/A3/activity2/README.md