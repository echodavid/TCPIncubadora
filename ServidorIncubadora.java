import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

class ServidorIncubadora {

    private static final int _PUERTO = 1234;
    private static int totalRequests = 0;
    private static long startTime = System.currentTimeMillis();

    // Clase para manejar cada cliente en un hilo separado
    static class ClientHandler implements Runnable {
        private Socket socket;
        private SimpleDateFormat formatter;
        private PrintWriter logWriter;

        ClientHandler(Socket socket, SimpleDateFormat formatter, PrintWriter logWriter) {
            this.socket = socket;
            this.formatter = formatter;
            this.logWriter = logWriter;
        }

        public void run() {
            try {
                // Extraemos los flujos de entrada y salida
                DataInputStream datosEntrada = new DataInputStream(socket.getInputStream());
                DataOutputStream datosSalida = new DataOutputStream(socket.getOutputStream());

                // Dirección de Internet remota
                InetAddress ipRemitente = socket.getInetAddress();
                int puertoRemitente = socket.getPort();

                // Bucle para mantener la conexión abierta
                while (true) {
                    try {
                        // Leemos datos de la petición: temperatura, humedad y oxígeno
                        int temperatura = datosEntrada.readInt();
                        int humedad = datosEntrada.readInt();
                        int oxigeno = datosEntrada.readInt();

                        // Validación básica
                        if (temperatura < 0 || temperatura > 50 || humedad < 0 || humedad > 100 || oxigeno < 0 || oxigeno > 100) {
                            datosSalida.writeUTF("ERROR");
                            datosSalida.writeUTF("Datos inválidos");
                            datosSalida.writeUTF("Datos inválidos");
                            datosSalida.writeUTF("ALERTA");
                            break; // Cerrar conexión en caso de error
                        } else {
                            // Evaluamos los estados
                            String tempStatus = (temperatura < 36) ? "BAJA" : (temperatura <= 38) ? "NORMAL" : "ALTA";
                            String humStatus = (humedad < 50) ? "BAJA" : (humedad <= 70) ? "NORMAL" : "ALTA";
                            String oxStatus = (oxigeno < 60) ? "BAJA" : (oxigeno <= 80) ? "NORMAL" : "ALTA";
                            String overall = (tempStatus.equals("NORMAL") && humStatus.equals("NORMAL") && oxStatus.equals("NORMAL")) ? "ESTABLE" : "ALERTA";

                            // Escribimos la respuesta
                            datosSalida.writeUTF(tempStatus);
                            datosSalida.writeUTF(humStatus);
                            datosSalida.writeUTF(oxStatus);
                            datosSalida.writeUTF(overall);

                            // Registramos en log
                            String logEntry = formatter.format(new Date()) +
                                    " Cliente = " + ipRemitente + ":" + puertoRemitente +
                                    "\tTemp = " + temperatura + " (" + tempStatus + ")" +
                                    "\tHum = " + humedad + " (" + humStatus + ")" +
                                    "\tOx = " + oxigeno + " (" + oxStatus + ")" +
                                    "\tResultado = " + overall;
                            logWriter.println(logEntry);
                            logWriter.flush();
                            System.out.println(logEntry);
                        }
                        totalRequests++;
                    } catch (EOFException e) {
                        // Cliente cerró la conexión
                        break;
                    } catch (IOException e) {
                        // Error en la comunicación
                        break;
                    }
                }

                // Cerramos los flujos
                datosEntrada.close();
                datosSalida.close();
                socket.close();

            } catch (Exception e) {
                System.err.println("Se ha producido la excepción en el hilo: " + e);
            }
        }
    }

    public static void main(String args[]) throws UnknownHostException {

        // Usamos un manejador de formato para el log del servidor
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

        // Archivo de log
        PrintWriter logWriter = null;
        try {
            logWriter = new PrintWriter(new FileWriter("server_log.txt", true));
        } catch (IOException e) {
            System.err.println("Error al abrir el archivo de log: " + e);
            return;
        }

        // Primero indicamos la dirección IP local
        try {
            System.out.println("IP de LocalHost = " + InetAddress.getLocalHost().toString());
            System.out.println("\nEscuchando en puerto: " + _PUERTO);
        } catch (UnknownHostException uhe) {
            System.err.println("No puedo saber la dirección IP local : " + uhe);
        }

        // Abrimos un "Socket de Servidor" TCP en el puerto 1234
        ServerSocket serverSocket = null;

        try {
            serverSocket = new ServerSocket(_PUERTO);
        } catch (IOException ioe) {
            System.err.println("Error al abrir el socket de servidor : " + ioe);
            logWriter.close();
            System.exit(-1);
        }

        // Hilo para mostrar métricas cada 10 segundos
        Thread metricsThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(10000); // 10 segundos
                    long elapsed = System.currentTimeMillis() - startTime;
                    double rate = totalRequests / (elapsed / 1000.0);
                    System.out.println("=== MÉTRICAS ===");
                    System.out.println("Total solicitudes procesadas: " + totalRequests);
                    System.out.println("Tasa de solicitudes/segundo: " + String.format("%.2f", rate));
                    System.out.println("Tiempo transcurrido: " + (elapsed / 1000) + " segundos");
                    System.out.println("================");
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        metricsThread.setDaemon(true);
        metricsThread.start();

        // Bucle infinito
        while (true) {

            try {
                // Esperamos a que alguien se conecte a nuestro Socket
                Socket socketPeticion = serverSocket.accept();

                // Creamos un nuevo hilo para manejar al cliente
                Thread clientThread = new Thread(new ClientHandler(socketPeticion, formatter, logWriter));
                clientThread.start();

            } catch (Exception e) {
                System.err.println("Se ha producido la excepción : " + e);
            }
        }
    }
}