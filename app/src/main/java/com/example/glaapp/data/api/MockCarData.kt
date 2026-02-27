package com.example.glaapp.data.api

import com.example.glaapp.data.model.Car
import com.example.glaapp.data.model.CarsResponse

/**
 * Mock data for testing the app when a real API is not available
 */
object MockCarData {

    fun getMockCarsResponse(): CarsResponse {
        return CarsResponse(
            success = true,
            cars = listOf(
                // LUXURY SEDANS
                Car(
                    id = 1,
                    name = "Model S Plaid",
                    brand = "Tesla",
                    price = 94990.00,
                    year = 2024,
                    color = "Pearl White Multi-Coat",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=tesla&modelFamily=model-s&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "High-performance electric sedan with 1020 HP and 0-60 in 1.99 seconds",
                    mileage = "0 miles"
                ),
                Car(
                    id = 2,
                    name = "3 Series",
                    brand = "BMW",
                    price = 49900.00,
                    year = 2024,
                    color = "Alpine White",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=bmw&modelFamily=3-series&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Luxury compact sedan with advanced driver assistance",
                    mileage = "5000 miles"
                ),

                // COMPACT CARS
                Car(
                    id = 3,
                    name = "Civic",
                    brand = "Honda",
                    price = 28900.00,
                    year = 2024,
                    color = "Sonic Pearl",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=honda&modelFamily=civic&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Reliable compact car with excellent fuel efficiency",
                    mileage = "1200 miles"
                ),

                // MUSCLE CARS
                Car(
                    id = 4,
                    name = "Mustang GT",
                    brand = "Ford",
                    price = 47500.00,
                    year = 2024,
                    color = "Race Red",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=ford&modelFamily=mustang&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Iconic American muscle car with 480 HP 5.0L V8 engine",
                    mileage = "3500 miles"
                ),

                // PREMIUM SEDANS
                Car(
                    id = 5,
                    name = "A4",
                    brand = "Audi",
                    price = 45000.00,
                    year = 2024,
                    color = "Glacier White",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=audi&modelFamily=a4&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Premium sedan with latest infotainment and safety features",
                    mileage = "2000 miles"
                ),
                Car(
                    id = 6,
                    name = "Accord",
                    brand = "Honda",
                    price = 35800.00,
                    year = 2024,
                    color = "Sonic Gray",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=honda&modelFamily=accord&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Mid-size sedan known for reliability and comfort",
                    mileage = "8500 miles"
                ),

                // SUVs
                Car(
                    id = 7,
                    name = "Model X",
                    brand = "Tesla",
                    price = 79990.00,
                    year = 2024,
                    color = "Deep Blue Metallic",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=tesla&modelFamily=model-x&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Luxury electric SUV with falcon-wing doors and 7-seat capacity",
                    mileage = "500 miles"
                ),
                Car(
                    id = 8,
                    name = "X5",
                    brand = "BMW",
                    price = 68500.00,
                    year = 2024,
                    color = "Carbon Black",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=bmw&modelFamily=x5&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Premium mid-size SUV with xDrive all-wheel drive",
                    mileage = "2500 miles"
                ),
                Car(
                    id = 9,
                    name = "CR-V",
                    brand = "Honda",
                    price = 32500.00,
                    year = 2024,
                    color = "Meteorite Gray",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=honda&modelFamily=cr-v&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Best-selling compact SUV with spacious interior",
                    mileage = "4200 miles"
                ),

                // TRUCKS
                Car(
                    id = 10,
                    name = "F-150 Lightning",
                    brand = "Ford",
                    price = 59974.00,
                    year = 2024,
                    color = "Antimatter Blue",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=ford&modelFamily=f-150&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "All-electric pickup truck with 563 HP and 775 lb-ft torque",
                    mileage = "1800 miles"
                ),
                Car(
                    id = 11,
                    name = "Ridgeline",
                    brand = "Honda",
                    price = 43920.00,
                    year = 2024,
                    color = "Obsidian Blue",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=honda&modelFamily=ridgeline&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Versatile pickup with in-bed trunk and smooth car-like ride",
                    mileage = "6700 miles"
                ),

                // SPORTS CARS
                Car(
                    id = 12,
                    name = "911 Carrera",
                    brand = "Porsche",
                    price = 115000.00,
                    year = 2024,
                    color = "Guards Red",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=porsche&modelFamily=911&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Legendary sports car with 379 HP flat-six engine",
                    mileage = "1200 miles"
                ),

                // ELECTRIC VEHICLES
                Car(
                    id = 13,
                    name = "EQS",
                    brand = "Mercedes",
                    price = 104400.00,
                    year = 2024,
                    color = "Selenite Grey",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=mercedes-benz&modelFamily=eqs&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Luxury electric sedan with up to 453 miles of range",
                    mileage = "800 miles"
                ),

                // HYBRIDS
                Car(
                    id = 14,
                    name = "Prius",
                    brand = "Toyota",
                    price = 32450.00,
                    year = 2024,
                    color = "Wind Chill Pearl",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=toyota&modelFamily=prius&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Iconic hybrid with 57 MPG combined fuel efficiency",
                    mileage = "3400 miles"
                ),

                // LUXURY SUVs
                Car(
                    id = 15,
                    name = "Escalade",
                    brand = "Cadillac",
                    price = 85290.00,
                    year = 2024,
                    color = "Black Raven",
                    image = "https://cdn.imagin.studio/getImage?customer=img&make=cadillac&modelFamily=escalade&zoomType=fullscreen&zoomLevel=0&angle=01",
                    description = "Full-size luxury SUV with 38-inch curved OLED display",
                    mileage = "2100 miles"
                )
            )
        )
    }

    fun getMockCar(id: Int): Car? {
        return getMockCarsResponse().cars.find { it.id == id }
    }
}

