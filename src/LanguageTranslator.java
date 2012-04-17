import java.util.HashMap;
import java.util.Map;
import java.util.Vector;


public class LanguageTranslator {

	private Map<String,String> dictionary;
	
	public LanguageTranslator() {
		dictionary = new HashMap<String,String>();
	}
	
	public boolean addTraduction(String originalString, String originalText) {
		if (dictionary.keySet().contains(originalString)) {
			if (dictionary.get(originalString).equals(originalText)) {
				return false;
			} else {
				throw new RuntimeException("Different translations given for " + originalString + " (old: " + dictionary.get(originalString) + " ; new given: " + originalText);
			}
		} else {
			dictionary.put(originalString, originalText);
			return true;
		}
	}
	
	public boolean canTranslateExact(String string) {
		return dictionary.keySet().contains(string);
	}
	
	public boolean canTranslateByParts(String string) {
		Vector<SplitedString> waysToTranslate = SplitedString.getPiecesFromString(string);
		
		for (SplitedString tryy : waysToTranslate) {
			boolean posible = true;
			for (String piece : tryy.getPieces()) {
				posible = posible && canTranslateExact(piece);
				if (!posible) {
					break;
				}
			}
			if (posible) {
				return true;
			}
		}
		
		return false;
	}
	
	public String translateExact(String originalString) {
		if (!canTranslateExact(originalString)) {
			return null;
		} else {
			return dictionary.get(originalString);
		}
	}
	
	public String[] translateByParts(String originalString) {
		if (!canTranslateByParts(originalString)) {
			return null;
		} else {
			
			String retValue[] = new String[2];
			Vector<SplitedString> waysToTranslate = SplitedString.getPiecesFromString(originalString);

			for (SplitedString tryy : waysToTranslate) {
				boolean posible = true;
				for (String piece : tryy.getPieces()) {
					posible = posible && canTranslateExact(piece);
					if (!posible) {
						break;
					}
				}
				if (posible) {
					retValue[0] = tryy.getSpacedString();
					
					retValue[1] = "";
					for (String piece : tryy.getPieces()) {
						retValue[1] = retValue[1] + translateExact(piece) + " ";
					}
					
					return retValue;
				}
			}
			throw new RuntimeException("Imposible to translate by parts, although canTranslateByParts returned true :( ");
		}
	}
}
