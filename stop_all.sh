#!/bin/bash

# Script para detener todos los procesos de incubadora (servidor y clientes)
echo "Deteniendo servidor..."
pkill -f "java ServidorIncubadora" 2>/dev/null
echo "Deteniendo clientes..."
pkill -f "java ClienteIncubadora" 2>/dev/null
echo "Todos los procesos detenidos."