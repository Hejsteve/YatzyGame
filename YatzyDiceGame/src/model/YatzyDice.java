package model;

import java.util.Arrays;
import java.util.Random;

public class YatzyDice {
	private int[] values = new int[5];
	private int throwCount = 0;
	private Random random = new Random();

	public YatzyDice() {
	}

	public int[] getValues() {
		return values;
	}

	void setValues(int[] values) {
		this.values = values;
	}

	public int getThrowCount() {
		return throwCount;

	}

	public void resetThrowCount() {
		throwCount = 0;
	}


	public void throwDice(boolean[] holds) {
		if (throwCount < 3) {
			for (int i = 0; i < values.length; i++)
				if (holds[i] == false) {
					values[i] = (int) (Math.random() * 6) + 1;
				}
			throwCount++;

		}
	}


	// -------------------------------------------------------------------------

	/**
	 * Return all results possible with the current face values.<br/>
	 * The order of the results is the same as on the score board.<br/>
	 * Note: This is an optional method. Comment this method out,<br/>
	 * if you don't want use it.
	 */
	public int[] getResults() {
		int[] results = new int[15];
		for (int i = 0; i <= 5; i++) {
			results[i] = this.sameValuePoints(i + 1);
		}
		results[6] = this.onePairPoints();
		results[7] = this.twoPairPoints();
		results[8] = this.threeSamePoints();
		results[9] = this.fourSamePoints();
		results[10] = this.fullHousePoints();
		results[11] = this.smallStraightPoints();
		results[12] = this.largeStraightPoints();
		results[13] = this.chancePoints();
		results[14] = this.yatzyPoints();

		return results;
	}

	// -------------------------------------------------------------------------

	// Return an int[7] containing the frequency of face values.
	// Frequency at index v is the number of dice with the face value v, 1 <= v <= 6.
	// Index 0 is not used.
	// Note: This method can be used in several of the following methods.
	private int[] frequency() {
		int[] freq = new int[7];
		for (int i = 0; i < values.length; i++) {
			int v = values[i];
			freq[v]++;
		}
		return freq;
	}

	/**
	 * Return same-value points for the given face value.<br/>
	 * Returns 0, if no dice has the given face value.<br/>
	 * Pre: 1 <= value <= 6;
	 */
	public int sameValuePoints(int value) {
		int[] freq = frequency();
		return freq[value] * value;
	}


	/**
	 * Return points for one pair (for the face value giving the highest points).<br/>
	 * Return 0, if there aren't 2 dice with the same face value.
	 */
	public int onePairPoints() {
		int[] freq = frequency();
		for (int value = 6; value >= 1; value--) {
			if (freq[value] >= 2) {
				return value * 2;
			}
		}
		return 0;
	}

	/**
	 * Return points for two pairs<br/>
	 * (for the 2 face values giving the highest points).<br/>
	 * Return 0, if there aren't 2 dice with the same face value<br/>
	 * and 2 other dice with the same but different face value.
	 */
	public int twoPairPoints() {
		int[] freq = frequency();
		int pairs = 0;
		int point = 0;

		for (int value = 6; value >= 0; value--) {
			if (freq[value] >= 2) {
				pairs++;
				point += value * 2;
			} else if (pairs == 2)
				return point;
		}
		return 0;
	}

	/**
	 * Return points for 3 of a kind.<br/>
	 * Return 0, if there aren't 3 dice with the same face value.
	 */
	public int threeSamePoints() {
		int[] freq = frequency();
		for (int value = 6; value >= 1; value--) {
			if (freq[value] >= 3) {
				return value * 3;
			}
		}
		return 0;
	}

	/**
	 * Return points for 4 of a kind.<br/>
	 * Return 0, if there aren't 4 dice with the same face value.
	 */
	public int fourSamePoints() {
		int[] freq = frequency();
		for (int value = 6; value >= 1; value--) {
			if (freq[value] >= 4) {
				return value * 4;
			}
		}
		return 0;
	}

	/**
	 * Return points for full house.<br/>
	 * Return 0, if there aren't 3 dice with the same face value<br/>
	 * and 2 other dice with the same but different face value.
	 */
	public int fullHousePoints() {
		int[] freq = frequency();
		boolean foundThree = false;
		boolean foundTwo = false;
		int totalPoints = 0;

		for (int value = 1; value <= 6; value++) {
			if (freq[value] == 3) {
				foundThree = true;
				totalPoints += (value * 3);
			} else if (freq[value] == 2) {
				foundTwo = true;
				totalPoints += (value * 2);
			}
		}
		if (foundThree && foundTwo) {
			return totalPoints;
		}
		return 0;
	}

	/**
	 * Return points for small straight.<br/>
	 * Return 0, if the dice aren't showing 1,2,3,4,5.
	 */
	public int smallStraightPoints() {
		int[] freq = frequency();
		for (int value = 1; value <= 5; value++) {
			if (freq[value] == 0) {
				return 0;
			}
		}
		return 15;
	}

	/**
	 * Return points for large straight.<br/>
	 * Return 0, if the dice aren't showing 2,3,4,5,6.
	 */
	public int largeStraightPoints() {
		int[] freq = frequency();
		for (int value = 2; value <= 6; value++) {
			if (freq[value] == 0) {
				return 0;
			}
		}
		return 20;
	}

	/**
	 * Return points for chance (the sum of face values).
	 */
	public int chancePoints() {
		return Arrays.stream(values).sum();
	}

	/**
	 * Return points for yatzy (50 points).<br/>
	 * Return 0, if there aren't 5 dice with the same face value.
	 */
	public int yatzyPoints() {
		int[] freq = frequency();
		for (int value = 1; value <= 6; value++) {
			if (freq[value] == 5) {
				return 50;
			}
		}
		return 0;
	}
}
