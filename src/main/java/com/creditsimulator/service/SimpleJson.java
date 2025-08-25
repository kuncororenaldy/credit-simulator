package com.creditsimulator.service;

import com.creditsimulator.model.CalculationResult;
import com.creditsimulator.model.Loan;
import com.creditsimulator.model.Vehicle;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SimpleJson {

    private SimpleJson() {}

    public static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public static String stringify(CalculationResult r) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        Loan l = r.getLoan();
        sb.append("\"vehicleType\":\"").append(escape(l.getVehicle().name())).append("\",");
        sb.append("\"condition\":\"").append(l.isNewCondition()?"Baru":"Bekas").append("\",");
        sb.append("\"year\":").append(l.getYear()).append(",");
        sb.append("\"loanAmount\":").append(l.getAmount()).append(",");
        sb.append("\"tenorYears\":").append(l.getTenorYears()).append(",");
        sb.append("\"downPayment\":").append(l.getDownPayment()).append(",");
        sb.append("\"annualRates\":{");
        boolean first = true;
        for (var e : r.getAnnualRateByYear().entrySet()) {
            if (!first) sb.append(',');
            sb.append('"').append(e.getKey()).append('"').append(':').append(e.getValue());
            first = false;
        }
        sb.append("},\"monthly\":{");
        first = true;
        for (var e : r.getMonthlyByYear().entrySet()) {
            if (!first) sb.append(',');
            sb.append('"').append(e.getKey()).append('"').append(':').append(e.getValue());
            first = false;
        }
        sb.append("}}");
        return sb.toString();
    }


    public static Map<String, Object> parseObject(String json) {
        Map<String, Object> map = new HashMap<>();
        String s = json.trim();
        if (!s.startsWith("{") || !s.endsWith("}")) throw new IllegalArgumentException("Not a JSON object");
        s = s.substring(1, s.length()-1);
        int i=0; boolean inStr=false; StringBuilder tok=new StringBuilder();
        java.util.List<String> pairs = new java.util.ArrayList<>();
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c=='"' && (i==0 || s.charAt(i-1)!='\\')) inStr = !inStr;
            if (c==',' && !inStr) { pairs.add(tok.toString()); tok.setLength(0); }
            else tok.append(c);
            i++;
        }
        if (tok.length()>0) pairs.add(tok.toString());
        for (String p : pairs) {
            if (p.isBlank()) continue;
            int idx = p.indexOf(':');
            if (idx<0) continue;
            String k = unquote(p.substring(0, idx).trim());
            String v = p.substring(idx+1).trim();
            map.put(k, parseValue(v));
        }
        return new CaseInsensitiveMap(map);
    }

    public static CalculationResult parseCalculationResult(String json) {
        Map<String,Object> o = parseObject(json);
        String jenis = String.valueOf(o.getOrDefault("vehicleType", "Mobil"));
        boolean isNew = String.valueOf(o.getOrDefault("condition", "Baru")).equalsIgnoreCase("Baru");
        int year = Integer.parseInt(String.valueOf(o.getOrDefault("year", 2024)));
        BigDecimal amt = new BigDecimal(String.valueOf(o.getOrDefault("loanAmount", 100000000)));
        int tenor = Integer.parseInt(String.valueOf(o.getOrDefault("tenorYears", 3)));
        BigDecimal dp = new BigDecimal(String.valueOf(o.getOrDefault("downPayment", 35000000)));
        Vehicle v = new VehicleFactoryService().create(jenis);
        Loan loan = new Loan(v, isNew, year, amt, tenor, dp);
        LoanCalculatorService calc = new LoanCalculatorService(new InterestRateStrategyService());
        return calc.calculate(loan);
    }


    private static Object parseValue(String v) {
        if (v.startsWith("\"")) return unquote(v);
        if (v.equals("true") || v.equals("false")) return Boolean.valueOf(v);
// number until comma or end or brace
        int end = v.indexOf(','); if (end<0) end=v.length();
        String n = v.substring(0, end).replaceAll("[^0-9.-]", "");
        if (n.isEmpty()) return "";
        try { return new java.math.BigDecimal(n); } catch (Exception e) { return n; }
    }


    private static String unquote(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) s = s.substring(1, s.length()-1);
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }


    /** Case-insensitive lookup helper */
    private static class CaseInsensitiveMap extends java.util.AbstractMap<String,Object> {
        private final Map<String,Object> delegate;
        private final Map<String,String> keyMap = new HashMap<>();
        CaseInsensitiveMap(Map<String,Object> m){
            delegate = new HashMap<>();
            for (var e: m.entrySet()) {
                keyMap.put(e.getKey().toLowerCase(), e.getKey());
                delegate.put(e.getKey(), e.getValue());
            }
        }
        @Override public Object get(Object key){
            if (key==null) return null;
            String k = key.toString().toLowerCase();
            String real = keyMap.getOrDefault(k, key.toString());
            return delegate.get(real);
        }
        @Override public Set<Entry<String, Object>> entrySet() { return delegate.entrySet(); }
        @Override public Object put(String key, Object value) {
            keyMap.put(key.toLowerCase(), key);
            return delegate.put(key, value);
        }
    }
}
