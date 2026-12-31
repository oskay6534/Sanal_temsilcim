package com.sanaltemsilcim.gorev1_communication.question.strategy;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class TextSimilarityStrategy implements QuestionSimilarityStrategy {
    private static final Locale TURKISH = Locale.forLanguageTag("tr-TR");
    private static final Set<String> FILLER = Set.of(
            "acaba", "bir", "ve", "ile", "da", "de", "mi", "mu", "ben", "biri",
            "bana", "arkadaslar", "merhaba", "selam", "lutfen", "bilen", "var", "bilgisi");

    private static final Map<String, String> TERMS = Map.ofEntries(
            Map.entry("zaman", "tarih"), Map.entry("tarihi", "tarih"),
            Map.entry("tarihinde", "tarih"), Map.entry("gun", "tarih"),
            Map.entry("kacinda", "tarih"), Map.entry("kacta", "saat"),
            Map.entry("nerede", "yer"), Map.entry("nerde", "yer"),
            Map.entry("yeri", "yer"), Map.entry("nereden", "kaynak"),
            Map.entry("vizenin", "vize"), Map.entry("finalin", "final"),
            Map.entry("sinavlar", "sinav"), Map.entry("dersi", "ders"),
            Map.entry("vizesi", "vize"), Map.entry("finali", "final"),
            Map.entry("teslimine", "teslim"), Map.entry("tesliminin", "teslim"),
            Map.entry("sinavinin", "sinav"), Map.entry("sinavina", "sinav"),
            Map.entry("odevini", "odev"), Map.entry("odevler", "odev"),
            Map.entry("bitiyor", "bitis"), Map.entry("bitecek", "bitis"),
            Map.entry("odevi", "odev"), Map.entry("odevin", "odev"),
            Map.entry("sinavi", "sinav"), Map.entry("sinavin", "sinav"),
            Map.entry("sinavimiz", "sinav"), Map.entry("dersin", "ders"),
            Map.entry("olacak", "yapiliyor"), Map.entry("yapilacak", "yapiliyor"), Map.entry("yapilacakti", "yapiliyor"),
            Map.entry("teslimi", "teslim"), Map.entry("projenin", "proje"),
            Map.entry("projesi", "proje"), Map.entry("sonuclari", "sonuc"),
            Map.entry("aciklanir", "aciklanacak"), Map.entry("aciklaniyor", "aciklanacak"));

    // Strategy: Her kelimeyi en fazla bir kez eşleştirip iki sorunun ortak payını hesapla.
    @Override
    public double calculateSimilarity(String firstText, String secondText) {
        Set<String> first = words(firstText);
        Set<String> second = words(secondText);
        if (first.isEmpty() || second.isEmpty()) {
            return 0;
        }

        int total = first.size() + second.size();
        Set<String> common = new HashSet<>(first);
        common.retainAll(second);
        first.removeAll(common);
        second.removeAll(common);

        // Farklı sınavları, soru numaralarını ve saatleri birbirine karıştırma.
        if (hasNumber(first) && hasNumber(second)) {
            return 0;
        }
        if ((first.contains("vize") && second.contains("final"))
                || (first.contains("final") && second.contains("vize"))) {
            return 0;
        }

        int matches = common.size();
        for (String word : first) {
            String similar = findSimilar(word, second);
            if (similar != null) {
                matches++;
                second.remove(similar);
            }
        }
        return 2.0 * matches / total;
    }

    private Set<String> words(String text) {
        Set<String> result = new HashSet<>();
        if (text == null) {
            return result;
        }
        String normalized = text.toLowerCase(TURKISH)
                .replace('ı', 'i').replace('ç', 'c').replace('ş', 's')
                .replace('ü', 'u').replace('ö', 'o').replace('ğ', 'g')
                .replaceAll("['’][a-z]+", "")
                .replaceAll("\\bara\\s+sinav\\w*", "vize")
                .replaceAll("\\bne\\s+zaman\\b|\\bhangi\\s+gun\\b", "tarih")
                .replaceAll("\\bhangi\\s+sinifta\\b", "yer")
                .replaceAll("\\bsaat\\s+kacta\\b", "saat");
        for (String word : normalized.split("[^\\p{L}\\p{Nd}]+")) {
            if (!word.isEmpty() && !FILLER.contains(word)) {
                result.add(TERMS.getOrDefault(word, word));
            }
        }
        return result;
    }

    private boolean hasNumber(Set<String> words) {
        for (String word : words) {
            if (word.matches("[0-9]+")) {
                return true;
            }
        }
        return false;
    }

    private String findSimilar(String word, Set<String> candidates) {
        if (word.length() < 4 || word.matches(".*[0-9].*")) {
            return null;
        }
        for (String candidate : candidates) {
            if (candidate.length() < 4 || candidate.matches(".*[0-9].*")) {
                continue;
            }
            if (oneTypo(word, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    // Bir harfin yanlış yazılması, eksik kalması veya fazladan yazılması.
    private boolean oneTypo(String a, String b) {
        if (a.length() > b.length()) {
            return oneTypo(b, a);
        }
        if (b.length() - a.length() > 1) {
            return false;
        }
        int index = 0;
        while (index < a.length() && a.charAt(index) == b.charAt(index)) {
            index++;
        }
        if (index == a.length()) {
            return true;
        }
        if (a.length() == b.length()) {
            return a.substring(index + 1).equals(b.substring(index + 1));
        }
        return a.substring(index).equals(b.substring(index + 1));
    }
}
