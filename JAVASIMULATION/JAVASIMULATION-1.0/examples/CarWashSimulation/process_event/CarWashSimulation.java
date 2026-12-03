import javaSimulation.*;
import javaSimulation.Process;

public class CarWashSimulation extends Process {
    int noOfCarWashers;
    double simPeriod = 200;
    Head tearoom = new Head();
    Head waitingLine = new Head();
    Random random = new Random(5);
    double throughTime; 
    int noOfCustomers, maxLength;
    long startTime = System.currentTimeMillis();
	
    CarWashSimulation(int n) { noOfCarWashers = n; }
    
    public void actions() { 
        for (int i = 1; i <= noOfCarWashers; i++)
            new CarWasher().into(tearoom);
        activate(new CarArrival());
        hold(simPeriod+1000000);
        report();
    }
        
    void report() {
        System.out.println(noOfCarWashers + " car washer simulation");
        System.out.println("No.of cars through the system = " + 
                           noOfCustomers);
        java.text.NumberFormat fmt = java.text.NumberFormat.getNumberInstance();
        fmt.setMaximumFractionDigits(2);
        System.out.println("Av.elapsed time = " + 
                           fmt.format(throughTime/noOfCustomers));
        System.out.println("Maximum queue length = " + maxLength);
        System.out.println("\nExecution time: " +
                            fmt.format((System.currentTimeMillis() 
                                        - startTime)/1000.0) +			   
                           " secs.\n");
    }
	
    class CarWasher extends Link { }

    class Car extends Link { double entryTime = time(); }

    class CarArrival extends Process {		
        public void actions() {
            if (time() > simPeriod) 
                 return; 
            Car theCar = new Car();
            theCar.into(waitingLine);
            int qLength = waitingLine.cardinal();
            if (maxLength < qLength) 
                maxLength = qLength;
            if (!tearoom.empty()) 
                activate(new StartCarWashing((CarWasher) tearoom.first()));
            activate(new CarArrival(), delay, random.negexp(1/11.0));
        }	
    }

    class StartCarWashing extends Process {
        CarWasher theCarWasher;
		
        StartCarWashing(CarWasher cw) { theCarWasher = cw; }
		
        public void actions() {
            theCarWasher.out();
            Car theCar = (Car) waitingLine.first();
            theCar.out();
            activate(new StopCarWashing(theCarWasher, theCar), delay, 10);
        }
    }
		
    class StopCarWashing extends Process {
        CarWasher theCarWasher;
        Car theCar;
		
        StopCarWashing(CarWasher cw, Car c) { theCarWasher = cw; theCar = c; }
		
        public void actions() {
            theCarWasher.into(tearoom);
            noOfCustomers++;
            throughTime += time() - theCar.entryTime;
            if (!waitingLine.empty()) 
                activate(new StartCarWashing(theCarWasher));
        }
    }
	
    public static void main(String args[]) {
        activate(new CarWashSimulation(1));
        activate(new CarWashSimulation(2));
    } 
}