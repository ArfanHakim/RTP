public class Vehicle {
    private final String vehicleId;
    private final String brand;
    private final String model;
    private final int year;
    private final double startingPrice;

    public Vehicle(String vehicleId, String brand, String model,
                   int year, double startingPrice) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.startingPrice = startingPrice;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public double getStartingPrice() {
        return startingPrice;
    }

    public void displayVehicle() {
        System.out.println("Vehicle ID: " + vehicleId);
        System.out.println("Brand: " + brand);
        System.out.println("Model: " + model);
        System.out.println("Year: " + year);
        System.out.println("Starting Price: RM " + startingPrice);
    }
}