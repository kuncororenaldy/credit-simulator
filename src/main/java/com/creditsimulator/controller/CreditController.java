package com.creditsimulator.controller;

import com.creditsimulator.model.CalculationResult;
import com.creditsimulator.model.Loan;
import com.creditsimulator.model.LoanWebServiceDTO;
import com.creditsimulator.model.Vehicle;
import com.creditsimulator.service.InterestRateStrategyService;
import com.creditsimulator.service.LoanCalculatorService;
import com.creditsimulator.service.SimpleJson;
import com.creditsimulator.service.VehicleFactoryService;
import com.creditsimulator.util.Menu;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Year;
import java.util.*;

public class CreditController {
    private final Scanner scanner = new Scanner(System.in);
    private final VehicleFactoryService vehicleFactory = new VehicleFactoryService();
    private final LoanCalculatorService calculator = new LoanCalculatorService(new InterestRateStrategyService());
    private final Menu menu = new Menu();

    private CalculationResult lastResult = null;
    private String activeSheetName = null;

    public void runInteractive() {
        welcome();
        menu.show();
        while (true) {
            System.out.print("\n> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            String cmd = parts[0].toLowerCase(Locale.ROOT);
            try {
                switch (cmd) {
                    case "show":
                        menu.show();
                        break;
                    case "new":
                        handleNewCalculation();
                        break;
                    case "save":
                    case "save-sheet":
                        String name = parts.length >= 2 ? parts[1] : prompt("Sheet name (alnum, dash, underscore): ");
                        saveSheet(name);
                        break;
                    case "switch":
                    case "switch-sheet":
                        String to = parts.length >= 2 ? parts[1] : prompt("Sheet name to load: ");
                        switchSheet(to);
                        break;
                    case "load":
                        loadFromWebService();
                        break;
                    case "list":
                        listSheets();
                        break;
                    case "exit":
                    case "quit":
                        System.out.println("Bye.");
                        return;
                    default:
                        System.out.println("Unknown command: " + cmd);
                        menu.show();
                }
            } catch (Exception ex) {
                System.err.println("[ERROR] " + ex.getMessage());
            }
        }
    }


    public void runFromFiles(String[] files) {
        welcome();
        for (String f : files) {
            System.out.println("[FILE] Processing: " + f);
            try {
                List<String> lines = Files.readAllLines(Path.of(f));
                for (String line : lines) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    dispatchLine(line);
                }
            } catch (IOException e) {
                System.err.println("[ERROR] Cannot read file: " + f + " -> " + e.getMessage());
            }
        }
    }

    private void dispatchLine(String line) {
        String[] parts = line.split("\\s+");
        String cmd = parts[0].toLowerCase(Locale.ROOT);
        try {
            switch (cmd) {
                case "show":
                    menu.show();
                    break;
                case "new":
                    handleNewCalculationFromArray(Arrays.copyOfRange(parts, 1, parts.length));
                    break;
                case "save":
                case "save-sheet":
                    saveSheet(parts.length >= 2 ? parts[1] : "autosave");
                    break;
                case "switch":
                case "switch-sheet":
                    switchSheet(parts.length >= 2 ? parts[1] : "");
                    break;
                case "load":
                    loadFromWebService();
                    break;
                case "list":
                    listSheets();
                    break;
                default:
                    System.out.println("[WARN] Unknown file command: " + line);
            }
        } catch (Exception ex) {
            System.err.println("[ERROR] " + ex.getMessage());
        }
    }

    private void welcome() {
        System.out.println("Credit Simulator — Console (Java)\n" +
                "Type 'show' to list commands. Type 'new' to start.");
    }

    private String prompt(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    private void handleNewCalculation() {
        String jenis = prompt("Jenis Kendaraan (Motor|Mobil): ");
        String kondisi = prompt("Kondisi (Baru|Bekas): ");
        int tahun = parseInt(prompt("Tahun Kendaraan (4 digit): "), 1900, 9999);
        BigDecimal pinjaman = parseMoney(prompt("Jumlah Pinjaman (<=1,000,000,000): "));
        int tenor = parseInt(prompt("Tenor Pinjaman (1-6 thn): "), 1, 6);
        BigDecimal dp = parseMoney(prompt("Jumlah DP: "));


        Vehicle v = vehicleFactory.create(jenis);
        boolean isNew = kondisi.equalsIgnoreCase("Baru");
        Loan loan = new Loan(v, isNew, tahun, pinjaman, tenor, dp);


        validateLoan(loan);
        CalculationResult result = calculator.calculate(loan);
        lastResult = result;
        activeSheetName = null; // unnamed until saved
        printResult(result);
    }


    private void handleNewCalculationFromArray(String[] args) {
// expected order: jenis kondisi tahun pinjaman tenor dp
        if (args.length < 6) {
            System.err.println("[ERROR] new requires 6 args: new <Motor|Mobil> <Baru|Bekas> <tahun> <pinjaman> <tenor> <dp>");
            return;
        }
        String jenis = args[0];
        String kondisi = args[1];
        int tahun = Integer.parseInt(args[2]);
        BigDecimal pinjaman = new BigDecimal(args[3]);
        int tenor = Integer.parseInt(args[4]);
        BigDecimal dp = new BigDecimal(args[5]);


        Vehicle v = vehicleFactory.create(jenis);
        boolean isNew = kondisi.equalsIgnoreCase("Baru");
        Loan loan = new Loan(v, isNew, tahun, pinjaman, tenor, dp);
        validateLoan(loan);
        lastResult = calculator.calculate(loan);
        printResult(lastResult);
    }


    private void validateLoan(Loan loan) {
        int currentYear = Year.now().getValue();
        if (loan.isNewCondition() && loan.getYear() < currentYear - 1) {
            throw new IllegalArgumentException("Vehicle NEW cannot have year < " + (currentYear - 1));
        }
        if (loan.getTenorYears() < 1 || loan.getTenorYears() > 6) {
            throw new IllegalArgumentException("Tenor must be 1..6 years");
        }
        if (loan.getAmount().compareTo(new BigDecimal("1000000000")) > 0) {
            throw new IllegalArgumentException("Loan amount must be <= 1,000,000,000");
        }
        BigDecimal minDpPercent = loan.isNewCondition() ? new BigDecimal("0.35") : new BigDecimal("0.25");
        BigDecimal minDp = loan.getAmount().multiply(minDpPercent);
        if (loan.getDownPayment().compareTo(minDp) < 0) {
            throw new IllegalArgumentException("DP too low. Minimum " + minDpPercent.multiply(new BigDecimal("100")) + "% of loan = " + minDp);
        }
    }

    private void printResult(CalculationResult result) {
        System.out.println("\n=== HASIL PERHITUNGAN ===");
        System.out.println("Jenis: " + result.getLoan().getVehicle().name());
        System.out.println("Kondisi: " + (result.getLoan().isNewCondition()?"Baru":"Bekas"));
        System.out.println("Tahun: " + result.getLoan().getYear());
        System.out.println("Pinjaman: Rp " + result.getLoan().getAmount());
        System.out.println("Tenor: " + result.getLoan().getTenorYears() + " tahun");
        System.out.println("DP: Rp " + result.getLoan().getDownPayment());
        System.out.println();
        for (int y = 1; y <= result.getLoan().getTenorYears(); y++) {
            BigDecimal monthly = result.getMonthlyByYear().get(y);
            BigDecimal rate = result.getAnnualRateByYear().get(y);
            System.out.printf(java.util.Locale.ROOT,
                    "tahun %d : Rp. %,.2f/bln , Suku Bunga : %s%%%n",
                    y, monthly, rate);
        }
        System.out.println("========================\n");
    }


    private void saveSheet(String name) throws IOException {
        if (lastResult == null) {
            System.out.println("No calculation to save. Run 'new' or 'load' first.");
            return;
        }
        if (!name.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid sheet name");
        }
        Files.createDirectories(Path.of("sheets"));
        Path p = Path.of("sheets", name + ".json");
        String json = SimpleJson.stringify(lastResult);
        Files.writeString(p, json);
        activeSheetName = name;
        System.out.println("Saved sheet -> " + p.toString());
    }


    private void switchSheet(String name) throws IOException {
        if (name == null || name.isBlank()) {
            System.out.println("Usage: switch-sheet <name>");
            return;
        }
        Path p = Path.of("sheets", name + ".json");
        if (!Files.exists(p)) {
            System.out.println("Sheet not found: " + p);
            return;
        }
        String s = Files.readString(p);
        lastResult = SimpleJson.parseCalculationResult(s);
        activeSheetName = name;
        System.out.println("Active sheet -> " + name);
        printResult(lastResult);
    }

    private void listSheets() throws IOException {
        Files.createDirectories(Path.of("sheets"));
        System.out.println("Available sheets:");
        try (var stream = Files.list(Path.of("sheets"))) {
            stream.filter(f -> f.getFileName().toString().endsWith(".json"))
                    .forEach(f -> System.out.println(" - " + f.getFileName().toString().replaceFirst("\\.json$", "")));
        }
    }


    private void loadFromWebService() {
        try {
            System.out.println("Start Load from web service.");
            URL url = new URL("https://68a7c9a9bb882f2aa6dc794b.mockapi.io/api/v1/Credit");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            Gson gson = new Gson();
            Type listType = new TypeToken<List<LoanWebServiceDTO>>() {}.getType();
            List<LoanWebServiceDTO> loanDtos = gson.fromJson(response.toString(), listType);
            LoanWebServiceDTO loanDto = loanDtos.get(0);
            Vehicle vehicle = vehicleFactory.create(loanDto.getVehicleType());
            Loan loan = new Loan(vehicle, loanDto.getCondition().equalsIgnoreCase("Baru"), loanDto.getYear(),
                    new BigDecimal(loanDto.getLoanAmount()), loanDto.getTenorYears(), new BigDecimal(loanDto.getDownPayment()));
            validateLoan(loan);
            lastResult = calculator.calculate(loan);
            System.out.println("Loaded from web service.");
            printResult(lastResult);
        } catch (Exception e) {
            System.err.println("[ERROR] Failed loading from web service: " + e.getMessage());
        }
    }

    private int parseInt(String v, int min, int max) {
        try {
            int i = Integer.parseInt(v);
            if (i < min || i > max) throw new NumberFormatException();
            return i;
        } catch (Exception e) {
            throw new IllegalArgumentException("Expected integer between " + min + " and " + max);
        }
    }

    private java.math.BigDecimal parseMoney(String s) {
        String digits = s.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) throw new IllegalArgumentException("Invalid money input");
        return new java.math.BigDecimal(digits);
    }
}
