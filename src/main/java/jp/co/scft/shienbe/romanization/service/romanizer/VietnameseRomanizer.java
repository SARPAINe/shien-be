package jp.co.scft.shienbe.romanization.service.romanizer;

import java.text.Normalizer;

public class VietnameseRomanizer implements RomanizerInterface {
    @Override
    public String romanize(String text) {
        if (text == null) return null;

        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        String romanized = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        return romanized.toLowerCase();
    }
}
