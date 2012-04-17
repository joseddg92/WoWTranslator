import java.util.Vector;

public class SplitedString {
	
	Vector<String> pieces;
	
	public SplitedString(String pieces[]) throws IllegalArgumentException {
		
		if (pieces==null || pieces.length == 0) {
			throw new IllegalArgumentException();
		}
		
		this.pieces = new Vector<String>();
		for (int i=0; i<pieces.length; i++) {
			this.pieces.add(pieces[i]);
		}
	}
	
	public Vector<String> getPieces() {
		return pieces;
	}
	
	public String getString() {
		String retValue = "";
		for (String piece : pieces) {
			retValue = retValue.concat(piece);
		}
		return retValue;
	}
	
	public String getSpacedString() {
		String retValue = "";
		for (String piece : pieces) {
			retValue = retValue.concat(piece + " ");
		}
		return retValue;
	}
	
	public boolean equals(Object o) {
		if (!(o instanceof SplitedString)) {
			return false;
		}
		
		return ((SplitedString) o).pieces == this.pieces;
	}
	
	public static Vector<SplitedString> getPiecesFromString(String string) {
		int n = string.length();
		boolean spaces[] = new boolean[n-1];
		
		Vector<SplitedString> retValue = new Vector<SplitedString>();
		
		for (int i=0; i<Math.pow(2, n-1); i++) {
			for (int j=0; j<n-1; j++) {
				spaces[n-j-2] = (i >> j) % 2 == 1;
			}
			
			retValue.add(makeSplitedString(string,spaces));
		}
		
		return retValue;
	}
	
	private static SplitedString makeSplitedString(String string, boolean spaces[]) {
		if (spaces.length != string.length() -1) {
			throw new IllegalArgumentException();
		}
		
		Vector<String> pieces = new Vector<String>();
		String temp = "";
		
		for (int i=0; i< string.length(); i++) {
			temp = temp.concat(Character.toString(string.charAt(i)));
			
			if (i == string.length()-1 || spaces[i]) {
				pieces.add(temp);
				temp = "";
			}
		}
		
		String piecesArray[] = new String[pieces.size()];
		for (int i=0; i<pieces.size(); i++) {
			piecesArray[i] = pieces.get(i);
		}
		
		return new SplitedString(piecesArray);
	}
	
	public static void main(String[] args) {

		final String string = "Emilio";
		
		for (SplitedString a : getPiecesFromString(string)) {
			System.out.println(a.getSpacedString());
		}
	}
}
