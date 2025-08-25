FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY . .

RUN ./mvnw -B package -DskipTests

# Buat script agar bisa dipanggil dengan ./credit_simulator
RUN chmod +x bin/credit_simulator

# Default command saat container dijalankan
CMD ["./bin/credit_simulator"]
