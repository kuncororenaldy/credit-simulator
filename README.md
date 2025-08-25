# Credit Simulator

Console application in **Java 17 (Maven)** to calculate monthly installments for vehicle loans (mobil/motor).  
This project is designed as part of a backend engineer test, showcasing **OOP design, factory pattern, error handling, unit testing, and CI/CD (GitHub Actions + Docker Hub).**

---

## ✨ Features

- ✅ Menu-driven CLI (show, save, switch, load, exit)
- ✅ Supports both interactive mode and input from file
- ✅ Vehicle type: **Mobil | Motor**
- ✅ Condition: **Baru | Bekas**
- ✅ Loan rules enforced:
   - Mobil/Motor **Baru** → DP ≥ 35%
   - Mobil/Motor **Bekas** → DP ≥ 25%
   - Tenor max **6 years**
   - Kendaraan Baru → tahun ≥ `currentYear - 1`
- ✅ Interest rules:
   - Mobil base **8%**
   - Motor base **9%**
   - **+0.1%** per year
   - **+0.5%** every 2 years
- ✅ Load calculation from REST API: [https://68a7c9a9bb882f2aa6dc794b.mockapi.io/api/v1/Credit]
- ✅ Unit tests with **JUnit 5** (`mvn test`)
- ✅ CI/CD with **GitHub Actions** and **Docker Hub**

---

## 📂 Project Structure

```
credit-simulator/
│── bin/
│   └── credit_simulator      # Executable shell script
│
│── src/
│   └── main/java/com/creditsimulator/
│       ├── App.java          # Main entrypoint
│       ├── controller/
│       │    └── CreditController.java
│       ├── model/
│       │    ├── CalculationResult.java
│       │    ├── Vehicle.java
│       │    ├── Car.java
│       │    ├── Motorcycle.java
│       │    ├── Loan.java
│       │    ├── LoanWebServiceDTO.java
│       │    └── CalculationResult.java
│       ├── service/
│       │    ├── LoanCalculatorService.java
│       │    ├── InterestRateStrategyService.java
│       │    ├── SimpleJson.java
│       │    └── VehicleFactoryService.java
│       └── util/
│            ├── FileInputReader.java
│            └── Menu.java
│
│── src/test/java/com/creditsim/
│       ├── LoanCalculatorTest.java
│       └── VehicleFactoryServiceTest.java
│
│── pom.xml                    # Maven build file
│── Dockerfile                 # For containerization
│── .gitlab-ci.yml (or .github/workflows/ci.yml) # CI/CD pipeline
│── README.md                  # Instructions

```

---

## ⚙️ Build & Run

### Build
```bash
mvn clean package
```

### Run (Interactive Mode)
```bash
./bin/credit_simulator
```

### Run (From File Input)
```bash
./bin/credit_simulator input.txt
```

Example `input.txt`:
```
mobil
baru
2023
200000000
5
80000000
```

---

## 📊 Sample Output

```
Jenis Kendaraan: Mobil
Kondisi: Baru
Tahun: 2023
Pinjaman: Rp. 200,000,000
Tenor: 5 tahun
DP: Rp. 80,000,000

Hasil Simulasi Cicilan:
Tahun 1 : Rp. 2,433,333.33/bln , Suku Bunga : 8.0%
Tahun 2 : Rp. 2,450,000.00/bln , Suku Bunga : 8.1%
Tahun 3 : Rp. 2,466,666.67/bln , Suku Bunga : 8.6%
Tahun 4 : Rp. 2,483,333.33/bln , Suku Bunga : 8.7%
Tahun 5 : Rp. 2,500,000.00/bln , Suku Bunga : 9.2%
```

---

## 🧪 Unit Tests

This project includes **JUnit 5 tests**.  
Run tests:
```bash
mvn test
```

---

## 🚀 CI/CD with GitHub Actions

This repo contains `.github/workflows/ci.yml` which will:
1. Build project with Maven
2. Run unit tests
3. Build Docker image
4. Push image to Docker Hub

### Setup GitHub Secrets
To activate Docker Hub push, add repository secrets in GitHub:
- `DOCKERHUB_USERNAME`
- `DOCKERHUB_TOKEN`

---

## 🐳 Docker Usage

### Build image locally
```bash
docker build -t credit-simulator .
```

### Run container (interactive mode)
```bash
docker run -it credit-simulator
```

### Run container with file input
```bash
docker run -it -v $(pwd)/inputs.txt:/app/input.txt credit-simulator input.txt
```

---# credit-simulator
