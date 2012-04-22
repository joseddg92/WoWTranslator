import java.io.InputStream;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Vector;


public class LanguageTranslator {

	private Map<String,String> dictionary;
	
	private static final int MIN_CHAR_TO_DEL_CHARS = 4;
	private static final int MAX_CHAR_TO_ADD_CHARS = 8;
	
	static private LanguageTranslator hordeToAlliance;
	static private LanguageTranslator allianceToHorde;
	
	static {
		System.out.println("Loading dictionaries...");
		hordeToAlliance = null;
		allianceToHorde = null;
		try {
			
			InputStream is = LanguageTranslator.class.getResourceAsStream("HtoA.db");
			if (is == null) {
				throw new Exception("HtoA.db not founded (corrupted jar?)");
			}
		    hordeToAlliance = new LanguageTranslator(is);
		    is = LanguageTranslator.class.getResourceAsStream("AtoH.db");
		    if (is == null) {
				throw new Exception("AtoH.db not founded (corrupted jar?)");
			}
		    allianceToHorde = new LanguageTranslator(is);
		} catch (Exception e) {
			System.out.println("Error trying to load dictionaries: " + e.getMessage());
			System.out.println("If you have compiled this program, make sure that you place .db files in the smae directory that .class (NOT .java) files");
			System.out.println();
			System.out.println("Press key to exit.");
			(new Scanner(System.in)).nextLine();
			System.exit(1);
		} 

		System.out.println("Done! ");
		System.out.println();
	}
	
	public LanguageTranslator() {
		dictionary = new HashMap<String,String>();
	}
	
	@SuppressWarnings("unchecked")
	public LanguageTranslator(InputStream is) throws Exception {
		// problem? ^^ 
		dictionary = (HashMap<String, String>) (new ObjectInputStream(is)).readObject(); //new FileInputStream(new File(filePath))).readObject();
	}

	public void addTraduction(String originalString, String translatedString) {
		if (!dictionary.keySet().contains(translatedString)) {
			dictionary.put(translatedString, originalString);
		}
	}
	
	public Map<String, String> getDictionaryCopy() {
		Map<String, String> dicCopy = new HashMap<String, String>();
		for (String key : dictionary.keySet()) {
			dicCopy.put(key, dictionary.get(key));
		}
		
		return dicCopy;
	}
	
	public boolean canTranslateExact(String string) {
		return dictionary.containsKey(string);
	}
	
	public boolean canTranslateByParts(String string) {
		tryloop:
			for (SplitedString possibleString : SplitedString.getPiecesFromString(string)) {
				for (String piece : possibleString.getPieces()) {
					if (!canTranslateExact(piece)) {
						continue tryloop;
					}
				}
				return true;
			}
		return false;
	}
	
	public String translateExact(String originalString) {
		return dictionary.get(originalString);
	}
	
	public Vector<String[]> translateByPartsHardly(String originalString) {
		
		Vector<String[]> retValue = new Vector<String[]>();
		String firstTry[] = translateByParts(originalString) ;
		if (firstTry != null) {
			retValue.add(firstTry);
		} else {		
			for (String tryy : getSimilarStrings(originalString)) {
				String oneTry[] = translateByParts(tryy);
				if (oneTry != null && !retValue.contains(oneTry)) {
					retValue.add(oneTry);
				}
			}
		}
		return retValue;
	}
	
	public String[] translateByParts(String originalString) {
		
		for (SplitedString possibleString : SplitedString.getPiecesFromString(originalString)) {
			boolean posible = true;
			for (String piece : possibleString.getPieces()) {
				posible = posible && canTranslateExact(piece);
				if (!posible) {
					break;
				}
			}
			if (posible) {
				String retValue[] = new String[2];
				retValue[0] = possibleString.getSpacedString();
				retValue[1] = "";
				
				for (String piece : possibleString.getPieces()) {
					retValue[1] = retValue[1] + translateExact(piece) + " ";
				}
				
				return retValue;
			}
		}
		return null;
	}
	
	public static LanguageTranslator getAllianceToHorde() {
		return allianceToHorde;
	}
	
	public static LanguageTranslator getHordeToAlliance() {
		return hordeToAlliance;
	}
	
	public static Vector<String> getSimilarStrings(String original) {
		Vector<String> retValue = new Vector<String>();
		
		if (original.length() >= MIN_CHAR_TO_DEL_CHARS) {
			for (int i=0; i<original.length();i++) {
				retValue.add(original.substring(0,i) + original.substring(i+1,original.length()));
			}
		}
		
		if (original.length() < MAX_CHAR_TO_ADD_CHARS ) {
			for (int i=0; i<original.length(); i++) {
				for (int character=97; character<123; character++) {
					retValue.add(original.substring(0,i) + String.valueOf((char) character) + original.substring(i,original.length()));
				}
			}
		}
		
		Vector<Integer> permutableIndexes = new Vector<Integer>();
		
		for (int i=0; i< original.length(); i++) {
			if (original.charAt(i) == 'c' || original.charAt(i) == 'k' || original.charAt(i) == 'b' || original.charAt(i) == 'v') {
				permutableIndexes.add(i);
			}
		}
		
		int n = permutableIndexes.size();
		boolean permuteCharacter[] = new boolean[n]; 
		
		for (int i=0; i<Math.pow(2, n); i++) {
			for (int j=0; j<n; j++) {
				permuteCharacter[n-j-1] = (i >> j) % 2 == 1;
			}
			
			String similarString = new String(original);
			for (int j=0; j<n; j++) {
				if (permuteCharacter[j]) {
					similarString = replaceIndex(permutableIndexes.get(j),similarString);
				}
			}
			
			retValue.add(similarString);
			
			if (similarString.length() >= MIN_CHAR_TO_DEL_CHARS) {
				for (int k=0; k<similarString.length();k++) {
					retValue.add(similarString.substring(0,k) + similarString.substring(k+1,similarString.length()));
				}
			}
			if (original.length() < MAX_CHAR_TO_ADD_CHARS ) {
				for (int k=0; k<similarString.length(); k++) {
					for (int character=97; character<123; character++) {
						retValue.add(similarString.substring(0,k) + String.valueOf((char) character) + similarString.substring(k,similarString.length()));
					}
				}
			}
			
		}
		
		return retValue;
	}
	
	private static String replaceIndex(int index,String original) {
		Character newChar = null;
		
		switch (original.charAt(index)) {
			case 'k':
				newChar = 'c';
				break;
			case 'c':
				newChar = 'k';
				break;
			case 'b':
				newChar = 'v';
				break;
			case 'v':
				newChar = 'b';
				break;
			default:
				newChar = null;
				break;
		}
		
		if (newChar == null) {
			return original;
		} else {
		     return original.substring(0,index) + newChar.toString() + original.substring(index+1,original.length());
		}
	}
}
