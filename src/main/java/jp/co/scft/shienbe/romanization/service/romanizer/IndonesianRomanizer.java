package jp.co.scft.shienbe.romanization.service.romanizer;

public class IndonesianRomanizer implements RomanizerInterface {
    @Override
    public String romanize(String text) {
        // Indonesian is already in the Latin script, so no changes are needed.
        return text.toLowerCase();
    }
}
