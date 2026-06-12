//
// To compile this Java program, type:
//
//	javac GlobalAlignment.java
//
// To run the program, type:
//
//	java GlobalAlignment
//

import java.util.ArrayList;

public class GlobalAlignment {

	public static final int MAX_LENGTH	= 100;

	public static final int MATCH_SCORE	= 2;
	public static final int MISMATCH_SCORE	= -1;
	public static final int GAP_PENALTY	= -2;

	public static final int STOP = 0;
	public static final int DIAG = 1 << 0; // 1
	public static final int UP   = 1 << 1; // 2
	public static final int LEFT = 1 << 2; // 4

    public static void main(String[] args) {

		int i, j;

		String X = "ATTA";
		String Y = "ATTTTA";

		int F[][] = new int[MAX_LENGTH+1][MAX_LENGTH+1]; /* score matrix */
		byte trace[][] = new byte[MAX_LENGTH+1][MAX_LENGTH+1]; /* trace matrix */	

		int m = X.length();
		int n = Y.length();


		//
		// Initialise matrices
		//

		F[0][0] = 0;
		trace[0][0] = STOP;
		for ( i=1 ; i<=m ; i++ ) {
			F[i][0] = F[i-1][0] + GAP_PENALTY;
			trace[i][0] = STOP;
		}
		for ( j=1 ; j<=n ; j++ ) {
			F[0][j] = F[0][j-1] + GAP_PENALTY;
			trace[0][j] = STOP;
		}


		//
		// Fill matrices
		//

		for ( i=1 ; i<=m ; i++ ) {

			for ( j=1 ; j<=n ; j++ ) {

				int match = F[i-1][j-1] + ((X.charAt(i - 1) == Y.charAt(j - 1)) ? MATCH_SCORE : MISMATCH_SCORE);
				int up = F[i-1][j] + GAP_PENALTY;
				int left = F[i][j-1] + GAP_PENALTY;

				int maxScore = Math.max(match, Math.max(up, left));
        		F[i][j] = maxScore;

				if (match == maxScore) trace[i][j] |= DIAG;
				if (up == maxScore) trace[i][j] |= UP;
				if (left == maxScore) trace[i][j] |= LEFT;
			}
		}


		//
		// Print score matrix
		//
		System.out.println("\n");
		System.out.println("Score matrix:");
		System.out.print("      ");
		for ( j=0 ; j<n ; ++j ) {
			System.out.print("    " + Y.charAt(j));
		}
		System.out.println();
		for ( i=0 ; i<=m ; i++ ) {
			if ( i==0 ) {
				System.out.print(" ");
			} else {
				System.out.print(X.charAt(i-1));
			}
			for ( j=0 ; j<=n ; j++ ) {
				System.out.format("%5d", F[i][j]);
			}
			System.out.println();
		}
		System.out.println();


		//
		// Trace back all optimal alignments
		//
		ArrayList<String[]> alignments = new ArrayList<>();
		traceback(X, Y, trace, m, n, "", "", alignments);


		//
		// Print all optimal alignments
		//
		int matches = 0;
		System.out.println("Optimal alignments: ");
		for (String[] a : alignments) {
			String ax = a[0];
			String ay = a[1];

			System.out.println(ax);
			matches = 0;
			for (i=0; i<ax.length(); i++) {
				if (ax.charAt(i) == ay.charAt(i)) {
					System.out.print("|");
					matches++;
				} else {
					System.out.print(" ");
				}
			}
			System.out.println();
			System.out.println(ay);
			System.out.println();
		}

		//
		// Print number of optimal alignments
		//

		System.out.println("Number of Optimal Alignments: " + alignments.size()); 

		//
		// Print percent identity
		//

		float percentIdentity = 100*matches/((m+n)/2); // I calculate the percent identity by dividing with the average length of the two sequences
		System.out.println("Percent Identity: " + percentIdentity);


		//
		// Print hamming distance
		//

		int alignmentLength = alignments.getFirst()[0].length(); // length will be same for all optimal alignments so we just use the first one 
		int hammingDistance = alignmentLength-matches;
		System.out.println("Hamming Distance: " + hammingDistance); 

		System.out.println();
    }

	private static void traceback(
			String X, String Y,
			byte[][] trace,
			int i, int j,
			String alignX,
			String alignY,
			ArrayList<String[]> results
	) {
		if (i == 0 && j == 0) {
			// reached top-left, reverse strings for proper alignment
			results.add(new String[]{
				new StringBuilder(alignX).reverse().toString(),
				new StringBuilder(alignY).reverse().toString()
			});
			return;
		}

		byte dir = trace[i][j];

		if ((dir & DIAG) != 0) 
			traceback(X, Y, trace, i-1, j-1, alignX + X.charAt(i-1), alignY + Y.charAt(j-1), results);
		
		if ((dir & UP) != 0) 
			traceback(X, Y, trace, i-1, j, alignX + X.charAt(i-1), alignY + "-", results);
		
		if ((dir & LEFT) != 0) 
			traceback(X, Y, trace, i, j-1, alignX + "-", alignY + Y.charAt(j-1), results);
		
	}
}
