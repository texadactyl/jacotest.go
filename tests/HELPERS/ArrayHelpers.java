

class ArrayHelpers {

	public static double dmin(double[] array) {
		double minValue = array[0];
		for (int ix = 1; ix < array.length; ix++) {
			if (array[ix] < minValue)
				minValue = array[ix];
		}
		return minValue;
	}

	public static double dmax(double[] array) {
		double maxValue = array[0];
		for (int ix = 1; ix < array.length; ix++) {
			if (array[ix] > maxValue)
				maxValue = array[ix];
		}
		return maxValue;
	}

	public static double dsum(double[] array) {
		double sum = array[0];
		for (int ix = 1; ix < array.length; ix++) {
			sum += array[ix];
		}
		return sum;
	}

	public static String dToString(double[] array, int arrLength) {
		if (arrLength == 0) arrLength = array.length;
		String str = "";
		for (int ix = 0; ix < arrLength; ix++) {
			str += String.format("%f ", array[ix]);
		}
		return str;
	}

	public static int imin(int[] array) {
		int minValue = array[0];
		for (int ix = 1; ix < array.length; ix++) {
			if (array[ix] < minValue)
				minValue = array[ix];
		}
		return minValue;
	}

	public static int imax(int[] array) {
		int maxValue = array[0];
		for (int ix = 1; ix < array.length; ix++) {
			if (array[ix] > maxValue)
				maxValue = array[ix];
		}
		return maxValue;
	}

	public static int isum(int[] array) {
		int sum = array[0];
		for (int ix = 1; ix < array.length; ix++) {
			sum += array[ix];
		}
		return sum;
	}

	public static String iToString(int[] array, int arrLength) {
		if (arrLength == 0) arrLength = array.length;
		String str = "";
		for (int ix = 0; ix < arrLength; ix++) {
			str += String.format("%d ", array[ix]);
		}
		return str;
	}

}
