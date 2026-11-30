#!/usr/bin/env bash
# Preparación inicial de una instancia EC2 Ubuntu 24.04 para GeoGasto.
# Ejecutar como root:
#   sudo bash deploy/ec2-setup.sh
set -euo pipefail

if [[ "${EUID}" -ne 0 ]]; then
  echo "Ejecuta este script con sudo: sudo bash deploy/ec2-setup.sh" >&2
  exit 1
fi

USUARIO="${SUDO_USER:-ubuntu}"

echo "==> Creando swap de 2 GB (útil para compilar y para picos de memoria)"
if ! swapon --show | grep -q '/swapfile'; then
  fallocate -l 2G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  grep -q '^/swapfile ' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

echo "==> Instalando Docker Engine y Compose"
apt-get update
apt-get install -y ca-certificates curl gnupg git

install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
chmod a+r /etc/apt/keyrings/docker.asc

. /etc/os-release
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu ${VERSION_CODENAME} stable" \
  > /etc/apt/sources.list.d/docker.list

apt-get update
apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

echo "==> Limitando el tamaño de los logs de Docker"
if [[ ! -f /etc/docker/daemon.json ]]; then
  cat > /etc/docker/daemon.json <<'JSON'
{
  "log-driver": "json-file",
  "log-opts": {
    "max-size": "10m",
    "max-file": "3"
  }
}
JSON
fi

systemctl enable --now docker

if id "${USUARIO}" >/dev/null 2>&1; then
  usermod -aG docker "${USUARIO}"
fi

echo
echo "Listo. Cierra la sesión SSH y vuelve a entrar para usar Docker sin sudo."
echo "Siguiente paso:"
echo "  1. cd ~/geogasto"
echo "  2. cp deploy/.env.example .env && nano .env"
echo "  3. docker compose -f docker-compose.prod.yml up -d --build"
