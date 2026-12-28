package jp.co.scft.shienbe.romanization.service;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.Map;
import jp.co.scft.shienbe.romanization.service.romanizer.RomanizerInterface;
import jp.co.scft.shienbe.romanization.service.romanizer.JapaneseRomanizer;
import jp.co.scft.shienbe.romanization.service.romanizer.IndonesianRomanizer;
import jp.co.scft.shienbe.romanization.service.romanizer.VietnameseRomanizer;
import jp.co.scft.shienbe.romanization.service.romanizer.TagalogRomanizer;

@ApplicationScoped
public class RomanizationService implements RomanizationServiceInterface {

	private final Map<String, RomanizerInterface> romanizerMap;

	public RomanizationService() {
		romanizerMap = new HashMap<>();
		romanizerMap.put("ja", new JapaneseRomanizer());
		romanizerMap.put("id", new IndonesianRomanizer());
		romanizerMap.put("vi", new VietnameseRomanizer());
		romanizerMap.put("tl", new TagalogRomanizer());
	}

	@Override
	public String romanize(String text, String languageCode) {
		if (text == null || text.isBlank()) {
			return "";
		}
		RomanizerInterface romanizer = romanizerMap.get(languageCode);
		if (romanizer != null) {
			return romanizer.romanize(text);
		}
		return text;
	}
}
