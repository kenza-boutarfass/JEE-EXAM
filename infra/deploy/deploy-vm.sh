#!/usr/bin/env bash
# Bonus: Idempotent Cloud/VM deployment script for Ubuntu 24.04 (Oracle Cloud Free Tier / AWS / VPS).
set -euo pipefail

APP_DIR="${APP_DIR:-/opt/bankcore}"
REPO_URL="${REPO_URL:-https://github.com/kenza-boutarfass/JEE-EXAM.git}"
IMAGE_TAG="${IMAGE_TAG:-v1.0.0}"
GHCR_OWNER="${GHCR_OWNER:-kenza-boutarfass}"

echo "[1/5] Installing Docker & Compose plugin if missing..."
if ! command -v docker >/dev/null 2>&1; then
  sudo apt-get update -y
  sudo apt-get install -y ca-certificates curl gnupg git ufw
  curl -fsSL https://get.docker.com | sudo sh
  sudo usermod -aG docker "$USER" || true
fi

echo "[2/5] Configuring UFW firewall (SSH 22, Gateway HTTPS 8443, Portal 8083)..."
if command -v ufw >/dev/null 2>&1; then
  sudo ufw allow 22/tcp
  sudo ufw allow 8443/tcp
  sudo ufw allow 8083/tcp
  sudo ufw --force enable
fi

echo "[3/5] Cloning / updating BankCore repository in ${APP_DIR}..."
if [ ! -d "${APP_DIR}/.git" ]; then
  sudo mkdir -p "${APP_DIR}"
  sudo chown "$USER":"$USER" "${APP_DIR}"
  git clone "${REPO_URL}" "${APP_DIR}"
else
  git -C "${APP_DIR}" pull --ff-only
fi

cd "${APP_DIR}"
if [ ! -f .env ]; then
  cp .env.example .env
  echo "WARNING: Please edit ${APP_DIR}/.env with strong production secrets before exposing publicly."
fi

echo "[4/5] Pulling published GHCR images (${IMAGE_TAG}) and starting BankCore stack..."
export IMAGE_TAG GHCR_OWNER
docker compose -f docker-compose.yml -f docker-compose.prod.yml -f docker-compose.bonus.yml pull
docker compose -f docker-compose.yml -f docker-compose.prod.yml -f docker-compose.bonus.yml up -d

echo "[5/5] Deployment status:"
docker compose -f docker-compose.yml -f docker-compose.prod.yml -f docker-compose.bonus.yml ps
echo "BankCore deployed! Gateway HTTPS: https://<VM_IP>:8443 | Portal: http://<VM_IP>:8083/portal-web/dashboard"
