# Pruebas de carga con Locust

## Instalación
```bash
pip install locust
```

## Ejecución
Con el stack levantado detrás de Nginx (`http://localhost`):
```bash
locust -f load-tests/locustfile.py --host http://localhost
```

Luego abre `http://localhost:8089` en tu navegador para lanzar usuarios concurrentes y ver latencias / RPS.

También puedes lanzarlo sin interfaz web (ej. 20 usuarios durante 30 segundos):
```bash
locust -f load-tests/locustfile.py --host http://localhost --headless -u 20 -r 5 -t 30s
```
