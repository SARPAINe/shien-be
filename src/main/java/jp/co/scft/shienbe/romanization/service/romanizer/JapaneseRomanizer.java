package jp.co.scft.shienbe.romanization.service.romanizer;

import fr.free.nrw.jakaroma.Jakaroma;

public class JapaneseRomanizer implements RomanizerInterface {
    @Override
    public String romanize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        Jakaroma jakaroma = new Jakaroma();
        String romanized = jakaroma.convert(text, true, false);

        romanized = romanized.replaceAll("\\s+", " ").trim();
        return romanized.toLowerCase();
    }
}
