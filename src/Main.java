
public class Main {
	public static void main(String[] args) {
		LanguageTranslator hordeToAlliance = new LanguageTranslator();
		
		// Here, you would have to add all the sentences you can, extracted in-game
		// (First what horda says, then what alliance reads)
		// Add as much as you can.
		
		hordeToAlliance.addTraduction("a", "x");
		hordeToAlliance.addTraduction("ho", "pe");
		hordeToAlliance.addTraduction("l", "z");
		
		
		// Then, you can translate (or try to) sentences.
		// PLZ: Note that the computation complexity is n^n where n = string.length()
		// So, if you want to translate a long word and the program won't respond
		// try to split it in pieces (this may be auto in future versions)
		String stringToTranslate = "hola";
		
		if (hordeToAlliance.canTranslateByParts(stringToTranslate)) {
			String test[] = hordeToAlliance.translateByParts("hola");
			System.out.println(test[0] + " --> " + test[1]);
		} else {
			System.out.println("Not enought words to translate that");
		}
		
	}
}
