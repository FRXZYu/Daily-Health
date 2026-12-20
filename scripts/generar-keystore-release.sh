#!/usr/bin/env bash
set -euo pipefail

# Genera un keystore oficial de release con alias "upload" (requerido por app/build.gradle.kts)
# sin guardar contraseñas ni la llave dentro del repositorio Git.

KEYSTORE_FILE="my-upload-key.jks"
BASE64_FILE="keystore-base64.txt"

if [ -f "$KEYSTORE_FILE" ]; then
  echo "Ya existe $KEYSTORE_FILE. Muévelo o elimínalo antes de generar uno nuevo."
  exit 1
fi

echo "=== Generador de Keystore Oficial - Mi Salud Diaria ==="
read -rsp "Crea tu STORE_PASSWORD (mínimo 6 caracteres): " STORE_PASSWORD
echo ""
read -rsp "Repite tu STORE_PASSWORD: " STORE_PASSWORD_CONFIRM
echo ""

if [ "$STORE_PASSWORD" != "$STORE_PASSWORD_CONFIRM" ] || [ ${#STORE_PASSWORD} -lt 6 ]; then
  echo "Las contraseñas no coinciden o tienen menos de 6 caracteres."
  exit 1
fi

read -rsp "Crea tu KEY_PASSWORD (puedes usar la misma): " KEY_PASSWORD
echo ""
if [ -z "$KEY_PASSWORD" ]; then
  KEY_PASSWORD="$STORE_PASSWORD"
fi

keytool -genkeypair -v \
  -keystore "$KEYSTORE_FILE" \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass "$STORE_PASSWORD" \
  -keypass "$KEY_PASSWORD" \
  -dname "CN=Mi Salud Diaria,O=Personal,C=ES"

# Codifica en una sola línea compatible con Linux y macOS
if base64 --help 2>&1 | grep -q -- "-w"; then
  base64 -w 0 "$KEYSTORE_FILE" > "$BASE64_FILE"
else
  base64 < "$KEYSTORE_FILE" | tr -d '\n' > "$BASE64_FILE"
fi

echo ""
echo "=== Listo! Guarda una copia de seguridad segura de $KEYSTORE_FILE ==="
echo "Nunca subas $KEYSTORE_FILE ni $BASE64_FILE a GitHub."
echo ""
echo "1) Agrega estos 3 secrets en GitHub -> Settings -> Secrets and variables -> Actions:"
echo "   - RELEASE_KEYSTORE_BASE64 : copia el contenido completo de '$BASE64_FILE'"
echo "   - STORE_PASSWORD          : la contraseña que acabas de crear"
echo "   - KEY_PASSWORD            : tu key password"
echo ""
echo "2) Registra estas huellas en Firebase Console (para que Google Sign-In funcione en el APK oficial):"
keytool -list -v -keystore "$KEYSTORE_FILE" -alias upload -storepass "$STORE_PASSWORD" | grep -E "SHA1:|SHA256:"
echo ""
echo "Cuando termines de pegar RELEASE_KEYSTORE_BASE64 en GitHub, borra '$BASE64_FILE'."
