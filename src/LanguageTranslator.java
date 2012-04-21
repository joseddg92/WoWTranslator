import java.io.InputStream;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Vector;


public class LanguageTranslator {

	private Map<String,String> dictionary;
	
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
			//System.out.println("If you have compiled this program, make sure that you place .db files in the smae directory that .class (NOT .java) files");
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
	
	public Vector<String[]> translateByPartsHardly(String originalString) {
		
		Vector<String[]> retValue = new Vector<String[]>();
		String firstTry[] = translateByParts(originalString) ;
		if (firstTry != null) {
			retValue.add(firstTry);
		}
		
		for (String tryy : getSimilarStrings(originalString)) {
			String oneTry[] = translateByParts(tryy);
			if (oneTry != null) {
				if (!retValue.contains(oneTry)) {
					retValue.add(oneTry);
				}
			}
		}
		return retValue;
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
	
	public static LanguageTranslator getAllianceToHorde() {
		return allianceToHorde;
	}
	
	public static LanguageTranslator getHordeToAlliance() {
		return hordeToAlliance;
	}
	
	public static Vector<String> getSimilarStrings(String original) {
		Vector<String> retValue = new Vector<String>();
		
		if (original.length()>5) {
			for (int i=0; i<original.length();i++) {
				retValue.add(original.substring(0,i) + original.substring(i+1,original.length()));
			}
		}
		
		if (original.length() > 3) {
			for (int i=0; i<original.length(); i++) {
				for (int character=97; character<123; character++) {
					retValue.add(original.substring(0,i) + String.valueOf((char) character) + original.substring(i,original.length()));
				}
			}
		}
		
		Vector<Integer> permutableIndexes = new Vector<Integer>();
		
		for (int i=0; i< original.length(); i++) {
			if (original.charAt(i) == 'c' || original.charAt(i) == 'k') {
				permutableIndexes.add(i);
			} else if (original.charAt(i) == 'b' || original.charAt(i) == 'v') {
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
			
			if (similarString.length()>4) {
				for (int k=0; k<similarString.length();k++) {
					retValue.add(similarString.substring(0,k) + similarString.substring(k+1,similarString.length()));
				}
			}
			
			for (int k=0; k<similarString.length(); k++) {
				for (int character=97; character<123; character++) {
					retValue.add(similarString.substring(0,k) + String.valueOf((char) character) + similarString.substring(k,similarString.length()));
				}
			}
			
			
		}
		
		return retValue;
	}
	
	private static String replaceIndex(int index,String original) {
		Character newChar;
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
		if (newChar != null) {
			
		}
		
		return original.substring(0,index) + newChar.toString() + original.substring(index+1,original.length());
	}
}
