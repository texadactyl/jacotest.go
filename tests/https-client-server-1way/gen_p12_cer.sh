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
  -ext "SAN=IP:127.0.0.1,DNS:localhost"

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
  
