
public class Main {
	public static void main(String[] args) {
		LanguageTranslator hordeToAlliance = new LanguageTranslator();
		
		// Here you would have to add all the sentences you can, extracted in-game.
		// (First what horde says, then what alliance reads)
		// Add as much as you can.
		
		hordeToAlliance.addTraduction("a", "x");
		hordeToAlliance.addTraduction("ho", "pe");
		hordeToAlliance.addTraduction("l", "z");
		
		
		// Then you try to translate words.
		// Please: Note that the computation complexity is n^n where n = string.length()
		//         so if you want to translate a long word and the program freeze,
		//         try to split that word in pieces (this may be done automatically in future versions)
		String stringToTranslate = "hola";
		
		if (hordeToAlliance.canTranslateByParts(stringToTranslate)) {
			String test[] = hordeToAlliance.translateByParts("hola");
			System.out.println(test[0] + " --> " + test[1]);
		} else {
			System.out.println("Not enought words to translate that");
		}
		
	}
}
