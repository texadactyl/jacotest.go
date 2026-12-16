#!/usr/bin/env bash
set -e

# Start clean: keytool refuses to overwrite an existing alias
rm -f server-keystore.p12 server-truststore.p12 client-keystore.p12 client-truststore.p12 \
  echo-server.cer echo-client.cer

# 1. Create server keystore with SANs for 127.0.0.1 and localhost
keytool -genkeypair \
  -alias echo-server \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore server-keystore.p12 \
  -storepass changeit \
  -keypass changeit \
  -validity 365 \
  -dname "CN=localhost" \
  -ext "SAN=IP:127.0.0.1,DNS:localhost" \
  -ext "EKU=serverAuth"

# 2. Export the server certificate
keytool -exportcert \
  -alias echo-server \
  -storetype PKCS12 \
  -keystore server-keystore.p12 \
  -storepass changeit \
  -file echo-server.cer

# 3. Import into client truststore
keytool -importcert \
  -alias echo-server \
  -noprompt \
  -storetype PKCS12 \
  -keystore client-truststore.p12 \
  -storepass changeit \
  -file echo-server.cer

# 4. Create client keystore
keytool -genkeypair \
  -alias echo-client \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore client-keystore.p12 \
  -storepass changeit \
  -keypass changeit \
  -validity 365 \
  -dname "CN=echo-client" \
  -ext "EKU=clientAuth"

# 5. Export the client certificate
keytool -exportcert \
  -alias echo-client \
  -storetype PKCS12 \
  -keystore client-keystore.p12 \
  -storepass changeit \
  -file echo-client.cer

# 6. Import into server truststore
keytool -importcert \
  -alias echo-client \
  -noprompt \
  -storetype PKCS12 \
  -keystore server-truststore.p12 \
  -storepass changeit \
  -file echo-client.cer
