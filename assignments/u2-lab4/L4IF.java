public interface L4IF {
	double LB_KG_CONST = 0.45359237;
	
	double toPounds(double kilograms);
	
	double toFahrenheit(double celsius);
	
	int toASCII(char letter);
	
	String webify(String normal);
	
	boolean isEven(int num);
}
