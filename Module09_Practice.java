import java.util.*;

// ============================================================
// ПАТТЕРН 1: ФАСАД — Система управления гостиницей
// ============================================================

class RoomBookingSystem {
    public void bookRoom(String guestName, int roomNumber) {
        System.out.println("Бронирование: номер " + roomNumber + " забронирован для " + guestName);
    }

    public boolean checkAvailability(int roomNumber) {
        System.out.println("Проверка доступности номера " + roomNumber + ": свободен");
        return true;
    }

    public void cancelBooking(String guestName, int roomNumber) {
        System.out.println("Отмена бронирования: номер " + roomNumber + " для " + guestName + " отменен");
    }
}

class RestaurantSystem {
    public void bookTable(String guestName, int tableNumber) {
        System.out.println("Ресторан: стол " + tableNumber + " забронирован для " + guestName);
    }

    public void orderFood(String guestName, String dish) {
        System.out.println("Ресторан: заказ блюда " + dish + " для " + guestName);
    }

    public void cancelTableBooking(String guestName, int tableNumber) {
        System.out.println("Ресторан: бронь стола " + tableNumber + " для " + guestName + " отменена");
    }
}

class EventManagementSystem {
    public void bookConferenceRoom(String eventName, int capacity) {
        System.out.println("Мероприятие: конференц-зал на " + capacity + " человек забронирован для " + eventName);
    }

    public void orderEquipment(String equipment) {
        System.out.println("Мероприятие: оборудование заказано — " + equipment);
    }

    public void cancelEvent(String eventName) {
        System.out.println("Мероприятие: " + eventName + " отменено");
    }
}

class CleaningService {
    public void scheduleCleaning(int roomNumber, String time) {
        System.out.println("Уборка: номер " + roomNumber + " запланирован на " + time);
    }

    public void cleanRoom(int roomNumber) {
        System.out.println("Уборка: номер " + roomNumber + " убран");
    }
}

class TaxiService {
    public void callTaxi(String guestName, String destination) {
        System.out.println("Такси: вызвано для " + guestName + " до " + destination);
    }
}

// Фасад
class HotelFacade {
    private RoomBookingSystem roomBooking;
    private RestaurantSystem restaurant;
    private EventManagementSystem eventManagement;
    private CleaningService cleaning;
    private TaxiService taxi;

    public HotelFacade() {
        this.roomBooking = new RoomBookingSystem();
        this.restaurant = new RestaurantSystem();
        this.eventManagement = new EventManagementSystem();
        this.cleaning = new CleaningService();
        this.taxi = new TaxiService();
    }

    public void bookRoomWithServices(String guestName, int roomNumber, String dish) {
        System.out.println("--- Бронирование номера с услугами для " + guestName + " ---");
        roomBooking.checkAvailability(roomNumber);
        roomBooking.bookRoom(guestName, roomNumber);
        restaurant.orderFood(guestName, dish);
        cleaning.scheduleCleaning(roomNumber, "14:00");
    }

    public void organizeEvent(String eventName, int capacity, String equipment, String[] guests) {
        System.out.println("--- Организация мероприятия: " + eventName + " ---");
        eventManagement.bookConferenceRoom(eventName, capacity);
        eventManagement.orderEquipment(equipment);
        int roomNumber = 100;
        for (String guest : guests) {
            roomBooking.bookRoom(guest, roomNumber++);
        }
    }

    public void bookTableWithTaxi(String guestName, int tableNumber, String destination) {
        System.out.println("--- Бронирование стола с такси для " + guestName + " ---");
        restaurant.bookTable(guestName, tableNumber);
        taxi.callTaxi(guestName, destination);
    }

    public void cancelAllBookings(String guestName, int roomNumber, int tableNumber) {
        System.out.println("--- Отмена всех бронирований для " + guestName + " ---");
        roomBooking.cancelBooking(guestName, roomNumber);
        restaurant.cancelTableBooking(guestName, tableNumber);
    }

    public void requestCleaning(int roomNumber) {
        System.out.println("--- Уборка по запросу ---");
        cleaning.cleanRoom(roomNumber);
    }
}

// ============================================================
// ПАТТЕРН 2: КОМПОНОВЩИК — Корпоративная структура
// ============================================================

abstract class OrganizationComponent {
    protected String name;

    public OrganizationComponent(String name) {
        this.name = name;
    }

    public abstract void display(String indent);
    public abstract double getBudget();
    public abstract int getHeadcount();
    public abstract OrganizationComponent findByName(String name);
}

class Employee extends OrganizationComponent {
    private String position;
    private double salary;
    private boolean isContractor;

    public Employee(String name, String position, double salary) {
        super(name);
        this.position = position;
        this.salary = salary;
        this.isContractor = false;
    }

    public Employee(String name, String position, double salary, boolean isContractor) {
        super(name);
        this.position = position;
        this.salary = salary;
        this.isContractor = isContractor;
    }

    public void setSalary(double salary) {
        this.salary = salary;
        System.out.println(name + ": зарплата изменена на " + salary);
    }

    public double getSalary() {
        return salary;
    }

    public boolean isContractor() {
        return isContractor;
    }

    public void display(String indent) {
        String type = isContractor ? " [контрактор]" : "";
        System.out.println(indent + "Сотрудник: " + name + " — " + position + " — " + salary + " руб." + type);
    }

    public double getBudget() {
        return isContractor ? 0 : salary;
    }

    public int getHeadcount() {
        return 1;
    }

    public OrganizationComponent findByName(String searchName) {
        return this.name.equalsIgnoreCase(searchName) ? this : null;
    }
}

class Department extends OrganizationComponent {
    private List<OrganizationComponent> components = new ArrayList<>();

    public Department(String name) {
        super(name);
    }

    public void add(OrganizationComponent component) {
        if (components.contains(component)) {
            System.out.println("Компонент уже существует в отделе: " + component.name);
            return;
        }
        components.add(component);
    }

    public void remove(OrganizationComponent component) {
        if (!components.contains(component)) {
            System.out.println("Компонент не найден в отделе: " + component.name);
            return;
        }
        components.remove(component);
    }

    public void display(String indent) {
        System.out.println(indent + "Отдел: " + name +
                " | Бюджет: " + getBudget() + " руб." +
                " | Сотрудников: " + getHeadcount());
        for (OrganizationComponent component : components) {
            component.display(indent + "  ");
        }
    }

    public double getBudget() {
        double total = 0;
        for (OrganizationComponent component : components) {
            total += component.getBudget();
        }
        return total;
    }

    public int getHeadcount() {
        int total = 0;
        for (OrganizationComponent component : components) {
            total += component.getHeadcount();
        }
        return total;
    }

    public OrganizationComponent findByName(String searchName) {
        if (this.name.equalsIgnoreCase(searchName)) return this;
        for (OrganizationComponent component : components) {
            OrganizationComponent found = component.findByName(searchName);
            if (found != null) return found;
        }
        return null;
    }

    public void listAllEmployees(String indent) {
        for (OrganizationComponent component : components) {
            if (component instanceof Employee) {
                component.display(indent);
            } else if (component instanceof Department) {
                ((Department) component).listAllEmployees(indent);
            }
        }
    }
}

// ============================================================
// КЛИЕНТСКИЙ КОД
// ============================================================

public class Module09_Practice {

    public static void main(String[] args) {

        System.out.println("--- Facade: гостиница ---");

        HotelFacade hotel = new HotelFacade();

        hotel.bookRoomWithServices("Алиса", 101, "Стейк");
        System.out.println();

        hotel.organizeEvent("Конференция IT", 50, "Проектор, микрофон",
                new String[]{"Боб", "Кэрол", "Дмитрий"});
        System.out.println();

        hotel.bookTableWithTaxi("Алиса", 5, "Аэропорт");
        System.out.println();

        hotel.requestCleaning(101);
        System.out.println();

        hotel.cancelAllBookings("Алиса", 101, 5);

        System.out.println("\n--- Composite: корпоративная структура ---");

        Employee ceo = new Employee("Иван Петров", "Генеральный директор", 500000);

        Employee dev1 = new Employee("Алиса Смирнова", "Senior Developer", 200000);
        Employee dev2 = new Employee("Боб Козлов", "Junior Developer", 100000);
        Employee contractor = new Employee("Кэрол Ли", "Freelance Designer", 80000, true);

        Employee hr1 = new Employee("Дмитрий Иванов", "HR менеджер", 120000);
        Employee hr2 = new Employee("Елена Попова", "Рекрутер", 90000);

        Department devDept = new Department("Отдел разработки");
        devDept.add(dev1);
        devDept.add(dev2);
        devDept.add(contractor);

        Department hrDept = new Department("Отдел HR");
        hrDept.add(hr1);
        hrDept.add(hr2);

        Department company = new Department("Компания");
        company.add(ceo);
        company.add(devDept);
        company.add(hrDept);

        company.display("");

        System.out.println("\nВсе сотрудники компании:");
        company.listAllEmployees("  ");

        System.out.println("\nПоиск сотрудника Боб Козлов:");
        OrganizationComponent found = company.findByName("Боб Козлов");
        if (found != null) found.display("  ");

        System.out.println("\nИзменение зарплаты Боб Козлов:");
        Employee bob = (Employee) devDept.findByName("Боб Козлов");
        if (bob != null) bob.setSalary(120000);
        System.out.println("Новый бюджет отдела разработки: " + devDept.getBudget() + " руб.");

        System.out.println("\nПроверка дублирования:");
        devDept.add(dev1);

        System.out.println("\nУдаление несуществующего:");
        devDept.remove(hr1);
    }
}
