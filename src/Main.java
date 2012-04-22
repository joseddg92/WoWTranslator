import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;
import java.util.Vector;


public class Main {
	public static void main(String[] args) {	
		
		for (String a : LanguageTranslator.getSimilarStrings("llamo")) {
			System.out.println(a);
		}
		//System.exit(1);
		LanguageTranslator hordeToAlliance = LanguageTranslator.getHordeToAlliance();
		LanguageTranslator allianceToHorde = LanguageTranslator.getAllianceToHorde();
		
		System.out.print("Sentence to translate (or exit):  ");
		Scanner reader = new Scanner(System.in);
		String sentence = reader.nextLine().toLowerCase();
		while (!sentence.equalsIgnoreCase("exit")) {
			System.out.println();
			String words[] = sentence.split(" ");
			System.out.println("Horde to alliance translation: ");
			translateWords(words,hordeToAlliance);
			
			System.out.println("Alliance to Horde translation: ");
			translateWords(words,allianceToHorde);
			System.out.print("Sentence to translate (or exit):  ");
			sentence = reader.nextLine().toLowerCase();
		}
	}
	
	private static void translateWords(String[] words, LanguageTranslator translator) {
		for (String stringToTranslate : words) {
			if (translator.canTranslateByParts(stringToTranslate)) {
				String test[] = translator.translateByParts(stringToTranslate);
				String translateAnotation = '\t' + stringToTranslate + ": " + test[1] + " --> " + test[0];
				System.out.println(translateAnotation);
			} else {
				Vector<String[]> result = translator.translateByPartsHardly(stringToTranslate);
				if (result.isEmpty()) {
					System.out.println("\tNo translation founded for " + stringToTranslate + " :(");
				} else {
					for (String[] test : result) {
						String translateAnotation = "\t[-] " + stringToTranslate + ": " + test[1] + " --> " + test[0];
						System.out.println(translateAnotation);
					}
				}
			}
		}
	}
	
	/**
	 * This method will create dictionaries to be used from WoWChatLog's 
	 * 
	 * Note: the dicctionaries files are not text files.
	 * 
	 * @param hordeSays Path of a log which logs what an Horde reads when an Horde writes. Must be the same chat session that the one used for the next file log.
	 * @param allianceReads Path of a log which logs what an Alliance rads when an Horde writes. Must be the same chat session that the one used for the previous file log.
	 * @param allianceSays Path of a log which logs what a Alliance reads when an Alliance writes. Must be the same chat session that the one used for the next file log.
	 * @param hordeReads Path of a log which logs what an Horde rads when a Alliance writes. Must be the same chat session that the one used for the previous file log.
	 * @param AtoH Path to save the Alliance to Horde dictionary. Extension '.db' will be added.
	 * @param HtoAPath to save the AtoH dictionary. Extension '.db' will be added.
	 * @throws Exception For any error in the method.
	 */
	@SuppressWarnings("unused")
	private static void createDictionaries(String hordeSays, String allianceReads, String allianceSays, String hordeReads, String AtoH, String HtoA) throws Exception {
		
		// Write H --> A dictionary
		Scanner hordeReader = new Scanner(new File(hordeSays));
		Scanner allianceReader = new Scanner(new File(allianceReads));
		
		LanguageTranslator auxTranslator = new LanguageTranslator();
		
		while (hordeReader.hasNext() && allianceReader.hasNext()) {
			String hordeWords[] = hordeReader.nextLine().split(" ");
			String allianceWords[] = allianceReader.nextLine().split(" ");
			auxTranslator.addTraduction(hordeWords[hordeWords.length-1], allianceWords[allianceWords.length-1]);
		}
		ObjectOutputStream writeStream = new ObjectOutputStream(new FileOutputStream(new File(HtoA)));
		writeStream.writeObject(auxTranslator.getDictionaryCopy());
		writeStream.close();
		
		//Write A --> H dictionary
		allianceReader = new Scanner(new File(allianceSays));
		hordeReader = new Scanner(new File(hordeReads));
		
	    auxTranslator = new LanguageTranslator();
		
		while (hordeReader.hasNext() && allianceReader.hasNext()) {
			String hordeWords[] = hordeReader.nextLine().split(" ");
			String allianceWords[] = allianceReader.nextLine().split(" ");
			auxTranslator.addTraduction(allianceWords[allianceWords.length-1],hordeWords[hordeWords.length-1]);
		}
		writeStream = new ObjectOutputStream(new FileOutputStream(new File(AtoH)));
		writeStream.writeObject(auxTranslator.getDictionaryCopy());
		writeStream.close();
	}
}
