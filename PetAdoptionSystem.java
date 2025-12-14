import java.util.ArrayList;
import java.util.Scanner;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Database {
    private static final String PETS_FILE = "pets_database.txt";
    private static final String ADOPTERS_FILE = "adopters_database.txt";
    private static final String ADOPTIONS_FILE = "adoptions_log.txt";

    public static void savePets(ArrayList<Pet> pets) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PETS_FILE))) {
            for (Pet pet : pets) {
                if (pet instanceof Dog) {
                    Dog dog = (Dog) pet;
                    writer.println("DOG|" + dog.getName() + "|" + dog.getAge() + "|" +
                            dog.getBreed() + "|" + dog.getSize() + "|" +
                            dog.isTrained() + "|" + dog.isAdopted());
                } else if (pet instanceof Cat) {
                    Cat cat = (Cat) pet;
                    writer.println("CAT|" + cat.getName() + "|" + cat.getAge() + "|" +
                            cat.getBreed() + "|" + cat.isIndoor() + "|" +
                            cat.isDeclawed() + "|" + cat.isAdopted());
                } else if (pet instanceof Bird) {
                    Bird bird = (Bird) pet;
                    writer.println("BIRD|" + bird.getName() + "|" + bird.getAge() + "|" +
                            bird.getBreed() + "|" + bird.getColor() + "|" +
                            bird.canTalk() + "|" + bird.isAdopted());
                }
            }
            System.out.println("✓ Pets saved to database");
        } catch (IOException e) {
            System.out.println("Error saving pets: " + e.getMessage());
        }
    }

    public static ArrayList<Pet> loadPets() {
        ArrayList<Pet> pets = new ArrayList<>();
        File file = new File(PETS_FILE);

        if (!file.exists()) {
            return pets;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(PETS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                String type = parts[0];

                Pet pet = null;
                if (type.equals("DOG")) {
                    pet = new Dog(parts[1], Integer.parseInt(parts[2]), parts[3],
                            parts[4], Boolean.parseBoolean(parts[5]));
                    pet.setAdopted(Boolean.parseBoolean(parts[6]));
                } else if (type.equals("CAT")) {
                    pet = new Cat(parts[1], Integer.parseInt(parts[2]), parts[3],
                            Boolean.parseBoolean(parts[4]), Boolean.parseBoolean(parts[5]));
                    pet.setAdopted(Boolean.parseBoolean(parts[6]));
                } else if (type.equals("BIRD")) {
                    pet = new Bird(parts[1], Integer.parseInt(parts[2]), parts[3],
                            parts[4], Boolean.parseBoolean(parts[5]));
                    pet.setAdopted(Boolean.parseBoolean(parts[6]));
                }

                if (pet != null) {
                    pets.add(pet);
                }
            }
            System.out.println("✓ Loaded " + pets.size() + " pets from database");
        } catch (IOException e) {
            System.out.println("Error loading pets: " + e.getMessage());
        }

        return pets;
    }

    public static void saveAdopters(ArrayList<Adopter> adopters, ArrayList<Pet> pets) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ADOPTERS_FILE))) {
            for (Adopter adopter : adopters) {
                String petName = (adopter.getAdoptedPet() != null) ? adopter.getAdoptedPet().getName() : "NONE";
                writer.println(adopter.getName() + "|" + adopter.getEmail() + "|" +
                        adopter.getPhone() + "|" + petName);
            }
            System.out.println("✓ Adopters saved to database");
        } catch (IOException e) {
            System.out.println("Error saving adopters: " + e.getMessage());
        }
    }

    public static ArrayList<Adopter> loadAdopters(ArrayList<Pet> pets) {
        ArrayList<Adopter> adopters = new ArrayList<>();
        File file = new File(ADOPTERS_FILE);

        if (!file.exists()) {
            return adopters;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(ADOPTERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                Adopter adopter = new Adopter(parts[0], parts[1], parts[2]);

                if (!parts[3].equals("NONE")) {
                    for (Pet pet : pets) {
                        if (pet.getName().equals(parts[3])) {
                            adopter.setAdoptedPet(pet);
                            break;
                        }
                    }
                }

                adopters.add(adopter);
            }
            System.out.println("✓ Loaded " + adopters.size() + " adopters from database");
        } catch (IOException e) {
            System.out.println("Error loading adopters: " + e.getMessage());
        }

        return adopters;
    }

    public static void logAdoption(String adopterName, String petName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ADOPTIONS_FILE, true))) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            writer.println(timestamp + " | " + adopterName + " adopted " + petName);
        } catch (IOException e) {
            System.out.println("Error logging adoption: " + e.getMessage());
        }
    }

    public static void viewAdoptionHistory() {
        File file = new File(ADOPTIONS_FILE);

        if (!file.exists()) {
            System.out.println("\nNo adoption history available.");
            return;
        }

        System.out.println("\n=== ADOPTION HISTORY LOG ===");
        try (BufferedReader reader = new BufferedReader(new FileReader(ADOPTIONS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("Error reading adoption history: " + e.getMessage());
        }
    }
}

abstract class Pet {
    private String name;
    private int age;
    private String breed;
    private boolean isAdopted;

    public Pet(String name, int age, String breed) {
        this.name = name;
        this.age = age;
        this.breed = breed;
        this.isAdopted = false;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getBreed() {
        return breed;
    }

    public boolean isAdopted() {
        return isAdopted;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setAdopted(boolean adopted) {
        isAdopted = adopted;
    }

    public abstract String makeSound();

    public abstract String getSpecialNeeds();

    public void displayInfo() {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age + " years");
        System.out.println("Breed: " + breed);
        System.out.println("Status: " + (isAdopted ? "Adopted" : "Available"));
    }
}

class Dog extends Pet {
    private String size;
    private boolean isTrained;

    public Dog(String name, int age, String breed, String size, boolean isTrained) {
        super(name, age, breed);
        this.size = size;
        this.isTrained = isTrained;
    }

    public String getSize() {
        return size;
    }

    public boolean isTrained() {
        return isTrained;
    }

    @Override
    public String makeSound() {
        return "Woof! Woof!";
    }

    @Override
    public String getSpecialNeeds() {
        return "Needs daily walks and playtime. " +
                (isTrained ? "Already trained." : "Needs training.");
    }

    @Override
    public void displayInfo() {
        System.out.println("\n=== DOG ===");
        super.displayInfo();
        System.out.println("Size: " + size);
        System.out.println("Trained: " + (isTrained ? "Yes" : "No"));
        System.out.println("Sound: " + makeSound());
        System.out.println("Special Needs: " + getSpecialNeeds());
    }
}

class Cat extends Pet {
    private boolean isIndoor;
    private boolean isDeclawed;

    public Cat(String name, int age, String breed, boolean isIndoor, boolean isDeclawed) {
        super(name, age, breed);
        this.isIndoor = isIndoor;
        this.isDeclawed = isDeclawed;
    }

    public boolean isIndoor() {
        return isIndoor;
    }

    public boolean isDeclawed() {
        return isDeclawed;
    }

    @Override
    public String makeSound() {
        return "Meow! Meow!";
    }

    @Override
    public String getSpecialNeeds() {
        return (isIndoor ? "Indoor cat only. " : "Can go outdoors. ") +
                "Needs scratching post and litter box.";
    }

    @Override
    public void displayInfo() {
        System.out.println("\n=== CAT ===");
        super.displayInfo();
        System.out.println("Indoor: " + (isIndoor ? "Yes" : "No"));
        System.out.println("Declawed: " + (isDeclawed ? "Yes" : "No"));
        System.out.println("Sound: " + makeSound());
        System.out.println("Special Needs: " + getSpecialNeeds());
    }
}

class Bird extends Pet {
    private String color;
    private boolean canTalk;

    public Bird(String name, int age, String breed, String color, boolean canTalk) {
        super(name, age, breed);
        this.color = color;
        this.canTalk = canTalk;
    }

    public String getColor() {
        return color;
    }

    public boolean canTalk() {
        return canTalk;
    }

    @Override
    public String makeSound() {
        return canTalk ? "Hello! Pretty bird!" : "Chirp! Chirp!";
    }

    @Override
    public String getSpecialNeeds() {
        return "Needs a spacious cage and regular interaction. " +
                (canTalk ? "Can mimic speech!" : "Enjoys singing.");
    }

    @Override
    public void displayInfo() {
        System.out.println("\n=== BIRD ===");
        super.displayInfo();
        System.out.println("Color: " + color);
        System.out.println("Can Talk: " + (canTalk ? "Yes" : "No"));
        System.out.println("Sound: " + makeSound());
        System.out.println("Special Needs: " + getSpecialNeeds());
    }
}

class Adopter {
    private String name;
    private String email;
    private String phone;
    private Pet adoptedPet;

    public Adopter(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.adoptedPet = null;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Pet getAdoptedPet() {
        return adoptedPet;
    }

    public void setAdoptedPet(Pet pet) {
        this.adoptedPet = pet;
    }

    public void adoptPet(Pet pet) {
        if (adoptedPet != null) {
            System.out.println("You have already adopted a pet!");
            return;
        }
        this.adoptedPet = pet;
        pet.setAdopted(true);
        System.out.println("\n🎉 Congratulations! " + name + " has adopted " + pet.getName());
        Database.logAdoption(name, pet.getName());
    }

    public void displayInfo() {
        System.out.println("\n=== ADOPTER INFO ===");
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Phone: " + phone);
        if (adoptedPet != null) {
            System.out.println("Adopted Pet: " + adoptedPet.getName());
        } else {
            System.out.println("No pet adopted yet");
        }
    }
}

public class PetAdoptionSystem {
    private ArrayList<Pet> availablePets;
    private ArrayList<Adopter> adopters;
    private Scanner scanner;

    public PetAdoptionSystem() {
        scanner = new Scanner(System.in);
        loadDataFromDatabase();

        if (availablePets.isEmpty()) {
            initializePets();
        }
    }

    private void loadDataFromDatabase() {
        System.out.println("\n🗄️  Loading data from database...");
        availablePets = Database.loadPets();
        adopters = Database.loadAdopters(availablePets);
    }

    private void saveDataToDatabase() {
        System.out.println("\n💾 Saving data to database...");
        Database.savePets(availablePets);
        Database.saveAdopters(adopters, availablePets);
    }

    private void initializePets() {
        availablePets = new ArrayList<>();
        adopters = new ArrayList<>();
        availablePets.add(new Dog("Buddy", 3, "Golden Retriever", "Large", true));
        availablePets.add(new Dog("Max", 2, "Beagle", "Medium", false));
        availablePets.add(new Cat("Whiskers", 1, "Persian", true, false));
        availablePets.add(new Cat("Luna", 4, "Siamese", false, false));
        availablePets.add(new Bird("Tweety", 2, "Canary", "Yellow", false));
        availablePets.add(new Bird("Polly", 5, "Parrot", "Green", true));
        saveDataToDatabase();
    }

    private void demonstratePolymorphism() {
        System.out.println("\n=== POLYMORPHISM DEMONSTRATION ===");
        System.out.println("All pets can make sounds, but each sounds different:\n");

        for (Pet pet : availablePets) {
            if (!pet.isAdopted()) {
                System.out.println(pet.getName() + " says: " + pet.makeSound());
            }
        }
    }

    private void displayMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   PET ADOPTION SYSTEM - OOP Demo      ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("1. View All Available Pets");
        System.out.println("2. View Pets by Type");
        System.out.println("3. Adopt a Pet");
        System.out.println("4. View My Adopted Pets");
        System.out.println("5. Demonstrate Polymorphism");
        System.out.println("6. Add New Pet to Database");
        System.out.println("7. View Adoption History");
        System.out.println("8. Save & Exit");
        System.out.print("\nEnter your choice: ");
    }

    private void viewAllPets() {
        System.out.println("\n=== ALL AVAILABLE PETS ===");
        boolean hasAvailable = false;

        for (int i = 0; i < availablePets.size(); i++) {
            Pet pet = availablePets.get(i);
            if (!pet.isAdopted()) {
                System.out.println("\n[" + (i + 1) + "]");
                pet.displayInfo();
                hasAvailable = true;
            }
        }

        if (!hasAvailable) {
            System.out.println("No pets available for adoption.");
        }
    }

    private void viewPetsByType() {
        System.out.println("\n1. Dogs");
        System.out.println("2. Cats");
        System.out.println("3. Birds");
        System.out.print("Select pet type: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        String type = "";
        Class<?> petClass = null;

        switch (choice) {
            case 1:
                type = "DOGS";
                petClass = Dog.class;
                break;
            case 2:
                type = "CATS";
                petClass = Cat.class;
                break;
            case 3:
                type = "BIRDS";
                petClass = Bird.class;
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        System.out.println("\n=== AVAILABLE " + type + " ===");
        boolean found = false;

        for (int i = 0; i < availablePets.size(); i++) {
            Pet pet = availablePets.get(i);
            if (!pet.isAdopted() && petClass.isInstance(pet)) {
                System.out.println("\n[" + (i + 1) + "]");
                pet.displayInfo();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No " + type.toLowerCase() + " available.");
        }
    }

    private void adoptPet() {
        viewAllPets();

        if (availablePets.stream().noneMatch(p -> !p.isAdopted())) {
            return;
        }

        System.out.print("\nEnter pet number to adopt: ");
        int petIndex = scanner.nextInt() - 1;
        scanner.nextLine();

        if (petIndex < 0 || petIndex >= availablePets.size()) {
            System.out.println("Invalid pet number!");
            return;
        }

        Pet selectedPet = availablePets.get(petIndex);

        if (selectedPet.isAdopted()) {
            System.out.println("This pet has already been adopted!");
            return;
        }

        System.out.println("\n=== ADOPTER REGISTRATION ===");
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your phone: ");
        String phone = scanner.nextLine();

        Adopter adopter = new Adopter(name, email, phone);
        adopter.adoptPet(selectedPet);
        adopters.add(adopter);

        saveDataToDatabase();

        System.out.println("\nAdoption successful! Here's your new pet's info:");
        selectedPet.displayInfo();
    }

    private void viewAdoptedPets() {
        if (adopters.isEmpty()) {
            System.out.println("\nNo adoptions yet.");
            return;
        }

        System.out.println("\n=== ADOPTION RECORDS ===");
        for (Adopter adopter : adopters) {
            adopter.displayInfo();
            if (adopter.getAdoptedPet() != null) {
                adopter.getAdoptedPet().displayInfo();
            }
            System.out.println("─────────────────────────────────");
        }
    }

    private void addNewPet() {
        System.out.println("\n=== ADD NEW PET TO DATABASE ===");
        System.out.println("1. Add Dog");
        System.out.println("2. Add Cat");
        System.out.println("3. Add Bird");
        System.out.print("Select pet type: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter breed: ");
        String breed = scanner.nextLine();

        Pet newPet = null;

        switch (choice) {
            case 1:
                System.out.print("Enter size (Small/Medium/Large): ");
                String size = scanner.nextLine();
                System.out.print("Is trained? (true/false): ");
                boolean trained = scanner.nextBoolean();
                newPet = new Dog(name, age, breed, size, trained);
                break;
            case 2:
                System.out.print("Is indoor? (true/false): ");
                boolean indoor = scanner.nextBoolean();
                System.out.print("Is declawed? (true/false): ");
                boolean declawed = scanner.nextBoolean();
                newPet = new Cat(name, age, breed, indoor, declawed);
                break;
            case 3:
                scanner.nextLine();
                System.out.print("Enter color: ");
                String color = scanner.nextLine();
                System.out.print("Can talk? (true/false): ");
                boolean canTalk = scanner.nextBoolean();
                newPet = new Bird(name, age, breed, color, canTalk);
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        if (newPet != null) {
            availablePets.add(newPet);
            saveDataToDatabase();
            System.out.println("\n✓ Pet added successfully to database!");
            newPet.displayInfo();
        }
    }

    public void run() {
        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║  Welcome to Pet Adoption System!                  ║");
        System.out.println("║  With File-Based Database Persistence             ║");
        System.out.println("║  Demonstrating OOP Concepts:                      ║");
        System.out.println("║  • Encapsulation (private fields)                 ║");
        System.out.println("║  • Abstraction (abstract Pet class)               ║");
        System.out.println("║  • Inheritance (Dog, Cat, Bird extend Pet)        ║");
        System.out.println("║  • Polymorphism (makeSound method)                ║");
        System.out.println("║  • Classes & Objects (Pet, Adopter instances)     ║");
        System.out.println("╚════════════════════════════════════════════════════╝");

        while (true) {
            displayMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    viewAllPets();
                    break;
                case 2:
                    viewPetsByType();
                    break;
                case 3:
                    adoptPet();
                    break;
                case 4:
                    viewAdoptedPets();
                    break;
                case 5:
                    demonstratePolymorphism();
                    break;
                case 6:
                    addNewPet();
                    break;
                case 7:
                    Database.viewAdoptionHistory();
                    break;
                case 8:
                    saveDataToDatabase();
                    System.out.println("\n🐾 Thank you for using Pet Adoption System! 🐾");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    public static void main(String[] args) {
        PetAdoptionSystem system = new PetAdoptionSystem();
        system.run();
    }
}