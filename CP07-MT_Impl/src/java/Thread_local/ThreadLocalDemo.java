package threadlocaldemo;
// Java Program to Illustrate ThreadLocal Class
// Via get() and set() Method

// Class
// ThreadLocalDemo
class ThreadLocalDemo {

	// Main driver method
	public static void main(String[] args)
	{

		// Creating objects of ThreadLocal class
		ThreadLocal<Number> gfg_local
			= new ThreadLocal<Number>();

		ThreadLocal<String> gfg = new ThreadLocal<String>();

		// Now setting custom value
		gfg_local.set(100);

		// Returns the current thread's value
		System.out.println("value = " + gfg_local.get());

		// Setting the value
		gfg_local.set(90);