import java.io.*;
import java.net.*;
import java.util.Random;

class ClienteIncubadora {
    private static final int _PUERTO = 1234;

    public static void main(String args[]) {

        // Leemos el primer parámetro, donde debe ir la dirección
        // IP del servidor
        if (args.length < 1) {
            System.err.println("Uso: java ClienteIncubadora <IP_servidor>");
            System.exit(-1);
        }

        InetAddress ipServidor = null;

        try {
            ipServidor = InetAddress.getByName(args[0]);
        } catch (UnknownHostException uhe) {
            System.err.println("Host no encontrado : " + uhe);
            System.exit(-1);
        }

        Random rand = new Random();

        // Archivo de log para el cliente
        PrintWriter logWriter = null;
        try {
            logWriter = new PrintWriter(new FileWriter("client_log.txt", true));
        } catch (IOException e) {
            System.err.println("Error al abrir el archivo de log: " + e);
            return;
        }

        Socket socketCliente = null;
        DataInputStream datosRecepcion = null;
        DataOutputStream datosEnvio = null;

        try {
            // Creamos el Socket
            socketCliente = new Socket(ipServidor, _PUERTO);

            // Extraemos los streams de entrada y salida
            datosRecepcion = new DataInputStream(socketCliente.getInputStream());
            datosEnvio = new DataOutputStream(socketCliente.getOutputStream());

            System.out.println("Conexión establecida. Enviando datos cada 2 segundos...");

            // Bucle infinito para mantener la conexión
            while (true) {
                // Generamos valores aleatorios válidos
                int temperatura = rand.nextInt(31) + 20; // 20-50
                int humedad = rand.nextInt(61) + 30; // 30-90
                int oxigeno = rand.nextInt(61) + 40; // 40-100

                // Enviamos temperatura, humedad y oxígeno
                datosEnvio.writeInt(temperatura);
                datosEnvio.writeInt(humedad);
                datosEnvio.writeInt(oxigeno);

                // Leemos la respuesta
                String tempStatus = datosRecepcion.readUTF();
                String humStatus = datosRecepcion.readUTF();
                String oxStatus = datosRecepcion.readUTF();
                String overall = datosRecepcion.readUTF();

                // Mostramos en pantalla
                String output = "Envío: Temp=" + temperatura + ", Hum=" + humedad + ", Ox=" + oxigeno +
                               " -> TempStatus=" + tempStatus + ", HumStatus=" + humStatus + ", OxStatus=" + oxStatus + ", Overall=" + overall;
                System.out.println(output);

                // Guardamos en log
                logWriter.println(new java.util.Date() + " - " + output);
                logWriter.flush();

                // Esperamos 2 segundos
                Thread.sleep(2000);
            }

        } catch (Exception e) {
            System.err.println("Se ha producido la excepción : " + e);
        } finally {
            try {
                if (datosRecepcion != null) datosRecepcion.close();
                if (datosEnvio != null) datosEnvio.close();
                if (socketCliente != null) socketCliente.close();
                if (logWriter != null) logWriter.close();
            } catch (IOException ioe) {
                System.err.println("Error al cerrar recursos : " + ioe);
            }
        }
    }
}