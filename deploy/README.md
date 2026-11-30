# Despliegue en AWS (EC2 + Docker + Caddy + DuckDNS)

Guía para publicar GeoGasto en una sola instancia **EC2 t3.small** con HTTPS
gratuito. Pensada para la demo universitaria y para durar varios meses con los
créditos de AWS.

```
Internet → Caddy :80/:443 → Spring Boot :8080 → PostgreSQL
                                  └→ volumen de comprobantes
```

## Costo estimado

| Recurso | Aproximado |
|---|---|
| EC2 `t3.small` encendida 24/7 | ~$15 USD/mes |
| EBS gp3 20 GB | ~$1.6 USD/mes |
| Elastic IP | ~$3.6 USD/mes |
| DuckDNS + Let's Encrypt | $0 |
| **Total** | **~$20 USD/mes** |

Con $85 de crédito alcanza para unos **4 meses encendida 24/7**. Si la apagas
entre clases, el costo baja a ~$5 USD/mes (disco + IP) y el crédito dura mucho
más. Configura alertas de presupuesto antes de empezar.

---

## 1. Elegir el dominio

### Opción A: DuckDNS (subdominio gratis)

1. Entra a <https://www.duckdns.org> e inicia sesión.
2. Crea un subdominio, por ejemplo `geogasto`. Quedará como
   `geogasto.duckdns.org`.
3. Guarda el **token** que aparece en la página.

Todavía no actualices la IP: primero crea la Elastic IP de AWS.

### Opción B: sslip.io (sin registro)

Si no quieres crear cuenta en DuckDNS, usa un nombre que incluya la IP:

```
geogasto.TU_ELASTIC_IP.sslip.io
```

Por ejemplo, si tu Elastic IP es `3.129.180.202`:

```
geogasto.3.129.180.202.sslip.io
```

`sslip.io` resuelve automáticamente al IP indicado, sin token ni registro.
También funciona `nip.io` con el mismo formato. Usa ese nombre como `DOMAIN`
y continúa con el paso 2.

---

## 2. Crear la instancia EC2

En la consola de AWS, región **us-east-1** (Virginia) para minimizar el costo:

1. **EC2 → Launch instance**
   - Nombre: `geogasto`
   - AMI: **Ubuntu Server 24.04 LTS (HVM), SSD Volume Type**, 64-bit x86.
   - Tipo: **t3.small**.
   - Key pair: crea uno nuevo, por ejemplo `geogasto-key`, y descarga el `.pem`.
   - Red: VPC por defecto, subnet pública, **Auto-assign public IP: Enable**.
   - Security group nuevo:
     - SSH `22` → **My IP**.
     - HTTP `80` → `0.0.0.0/0`.
     - HTTPS `443` → `0.0.0.0/0`.
   - Storage: **20 GiB gp3**, cifrado activado.
   - Activa **Termination protection** si quieres evitar borrarla por error.
2. Lanza la instancia y espera a que esté `running`.
3. **Elastic IPs → Allocate Elastic IP address → Allocate**.
4. Selecciona la IP → **Associate Elastic IP address** → elige la instancia
   `geogasto` y su IP privada.
5. Anota la **Elastic IP**.
6. Apunta el dominio a esa IP:
   - **DuckDNS:** actualiza con el token:

```bash
curl "https://www.duckdns.org/update?domains=geogasto&token=TU_TOKEN&ip=TU_ELASTIC_IP"
```

   - **sslip.io:** no hay que hacer nada; `geogasto.TU_ELASTIC_IP.sslip.io`
     ya resuelve a esa IP.

Verifica con:

```bash
dig +short geogasto.duckdns.org
```

o, si usas sslip.io:

```bash
dig +short geogasto.TU_ELASTIC_IP.sslip.io
```

---

## 3. Configurar alertas de gasto

1. Ve a **Billing and Cost Management → Budgets**.
2. Crea un **Monthly cost budget** de **$20 USD**.
3. Agrega alertas al 80 % y al 100 %, a tu correo.
4. Revisa en **Credits** la fecha de expiración de tus $85.

---

## 4. Preparar el servidor

Conéctate por SSH (en Linux/macOS):

```bash
chmod 400 geogasto-key.pem
ssh -i geogasto-key.pem ubuntu@TU_ELASTIC_IP
```

Clona el repositorio e instala Docker:

```bash
sudo apt-get update
sudo apt-get install -y git
git clone https://github.com/diegomorantemz/geogasto.git
cd geogasto
git checkout master

sudo bash deploy/ec2-setup.sh
```

El script instala Docker, Compose y crea 2 GB de swap. Cierra la sesión y vuelve
a entrar para usar Docker sin `sudo`:

```bash
exit
ssh -i geogasto-key.pem ubuntu@TU_ELASTIC_IP
cd geogasto
```

---

## 5. Configurar secretos y desplegar

```bash
cp deploy/.env.example .env
nano .env
```

Completa como mínimo:

```dotenv
DOMAIN=geogasto.duckdns.org
DB_NAME=GeoGasto
DB_USER=geogasto
DB_PASSWORD=una_password_larga_y_unica
JWT_SECRET=una_clave_aleatoria_de_al_menos_32_caracteres
PASSWORD_RESET_EMAIL_ENABLED=false
```

Genera los secretos con:

```bash
openssl rand -hex 32
```

Protege el archivo y levanta los servicios:

```bash
chmod 600 .env
docker compose -f docker-compose.prod.yml up -d --build
```

La primera construcción tarda varios minutos (compila Maven dentro de Docker).
Luego revisa:

```bash
docker compose -f docker-compose.prod.yml ps
docker compose -f docker-compose.prod.yml logs -f app
docker compose -f docker-compose.prod.yml logs -f caddy
```

Cuando `app` esté `healthy` y Caddy obtenga el certificado, abre:

```
https://geogasto.duckdns.org
```

> La primera vez, Let's Encrypt necesita que el puerto 80 esté abierto y que el
> DNS ya apunte a la Elastic IP. Si falla, revisa `docker compose logs caddy`.

---

## 6. Crear la cuenta de la demo

Regístrate desde la web con un correo de prueba y carga datos representativos:
categorías, gastos, un presupuesto, un ingreso, una recurrencia y un comprobante.
Así la presentación no depende de crear datos en vivo.

Opcional: para probar la recuperación de contraseña con Mailtrap, completa las
variables `SPRING_MAIL_*` en `.env`, pon `PASSWORD_RESET_EMAIL_ENABLED=true` y
reinicia:

```bash
docker compose -f docker-compose.prod.yml up -d
```

---

## 7. Actualizar la aplicación

```bash
cd ~/geogasto
git pull
docker compose -f docker-compose.prod.yml up -d --build
```

Flyway aplica las migraciones pendientes al arrancar. Los volúmenes de
PostgreSQL y comprobantes se conservan.

---

## 8. Respaldos

Antes de la presentación, genera un respaldo:

```bash
chmod +x deploy/backup.sh
./deploy/backup.sh
```

El archivo queda en `~/geogasto-backups/`. Para automatizarlo cada día a las
3 a. m.:

```bash
crontab -e
```

Agrega:

```cron
0 3 * * * /home/ubuntu/geogasto/deploy/backup.sh >> /home/ubuntu/geogasto-backups/backup.log 2>&1
```

Restaurar un respaldo (detén la app antes):

```bash
docker compose -f docker-compose.prod.yml stop app
docker compose -f docker-compose.prod.yml exec -T db dropdb -U geogasto --if-exists GeoGasto
docker compose -f docker-compose.prod.yml exec -T db createdb -U geogasto GeoGasto
gunzip -c ~/geogasto-backups/geogasto-AAAAMMDD-HHMMSS.sql.gz \
  | docker compose -f docker-compose.prod.yml exec -T db \
      psql -U geogasto -d GeoGasto
docker compose -f docker-compose.prod.yml start app
```

También puedes crear una **snapshot de EBS** desde la consola antes de la demo.

---

## 9. Apagar y encender

- **Apagar:** EC2 → Instance state → Stop. Se deja de cobrar el cómputo; siguen
  cobrándose el disco y la Elastic IP.
- **Encender:** Start. La Elastic IP y DuckDNS no cambian; Docker reinicia los
  contenedores automáticamente.
- **No termines la instancia** salvo que ya no la vayas a usar: se pierden los
  volúmenes si no tienes snapshot.

---

## Solución de problemas

| Síntoma | Revisión |
|---|---|
| Caddy no obtiene certificado | DNS con `dig`, puertos 80/443 en el Security Group, `docker compose logs caddy` |
| `app` reiniciándose | `docker compose logs app`; suele ser `DB_PASSWORD` o `JWT_SECRET` |
| `502 Bad Gateway` | La app aún no está `healthy`: `docker compose ps` |
| Cambié `DB_PASSWORD` y falla | El volumen conserva la contraseña anterior; restaura el valor o recrea el volumen (pierde datos) |
| Poco espacio | `df -h`; `docker system prune -f` (no borra volúmenes) |
| Poca memoria | `free -h`; la swap de 2 GB ayuda, revisa `docker stats` |
| Quiero ver el enlace de recuperación | `docker compose logs app \| grep reset-password` (modo demo) |

## Seguridad mínima

- SSH solo desde tu IP en el Security Group.
- PostgreSQL no expone puertos al host.
- `.env` con permisos `600` y fuera de Git.
- `SPRING_PROFILES_ACTIVE=prod` desactiva Swagger y los logs SQL.
- Actualiza el sistema ocasionalmente: `sudo apt update && sudo apt upgrade -y`.
