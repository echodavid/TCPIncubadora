#!/bin/bash

# Script para iniciar 100 clientes de incubadora para prueba de carga
echo "Iniciando 100 clientes para prueba de carga..."

for i in {1..100}
do
    echo "Iniciando cliente $i..."
    java ClienteIncubadora localhost &
    sleep 0.1  # Pequeño delay para evitar sobrecarga inicial
done

echo "Todos los clientes iniciados en segundo plano."
echo "Para detener todos: pkill -f 'java ClienteIncubadora'"