#!/bin/bash

# Script para compilar e iniciar el servidor de incubadora
echo "Deteniendo servidores anteriores..."
pkill -f "java ServidorIncubadora" 2>/dev/null
sleep 1  # Esperar un segundo para liberar el puerto

echo "Compilando archivos Java..."
javac ServidorIncubadora.java ClienteIncubadora.java
if [ $? -ne 0 ]; then
    echo "Error en la compilación. Abortando."
    exit 1
fi
echo "Compilación exitosa."

echo "Iniciando ServidorIncubadora en primer plano..."
java ServidorIncubadora