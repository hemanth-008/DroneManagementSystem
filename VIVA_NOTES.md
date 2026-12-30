# Viva notes

These notes follow the JNTUH R25 CSE course CS303PC, Object Oriented Programming through Java. The official [R25 CSE syllabus](https://jntuh.ac.in/uploads/bulletins/R25B.Tech.CSEIIIYearSyllabus.pdf#page=41) lists the units. Other branches may use a different course code or unit arrangement.

## OOP concepts in the project

| Concept | File and class | What to explain |
| --- | --- | --- |
| Class and object | `model/Parcel.java` · `Parcel` | A class describes a parcel. Each booking creates a parcel object with a weight and description. |
| Encapsulation | `model/Drone.java` · `Drone` | Battery and status are private. Methods control access to them. |
| Abstraction | `model/Drone.java` · `Drone` | The abstract class declares capacity and drain methods. Each drone type supplies its own values. |
| Inheritance | `model/User.java`, `Customer`, `Admin` | Both user types inherit the common ID, username and phone. |
| Method overriding | `model/LightDrone.java` · `LightDrone` | The subclass implements the abstract capacity and drain methods. |
| Runtime polymorphism | `service/DeliveryService.java` · `DeliveryService` | A `Drone` reference calls the methods of the actual light, medium or heavy object. |
| Interface | `storage/Repository.java` · `Repository<T>` | The interface describes load and save operations. `FileRepository<T>` implements them. |
| Generics | `storage/FileRepository.java` · `FileRepository<T>` | The repository uses a type parameter. The app supplies `DataStore` as its type. |
| Association and composition | `model/Delivery.java` · `Delivery` | A delivery identifies a customer and route, and contains a parcel. |
| Custom exceptions | `exception/OverweightException.java` | This extends `DeliveryException` and reports a specific booking failure. |
| Collections | `storage/DataStore.java` · `DataStore` | Hash maps hold records by ID and a linked queue holds waiting delivery IDs. |
| Thread and Runnable | `service/Simulation.java` · `Simulation` and `Flight` | The dispatcher and each flight run on threads. Flight sleeps occur outside the shared lock. |
| Synchronization | `service/DeliveryService.java` · `DeliveryService` | The store lock protects shared records during checks and changes. |
| Interthread communication | `service/Simulation.java` · `Simulation` | The dispatcher waits on the store. Changes notify it when there may be work. |
| Event handling | `ui/CustomerPanel.java` · `CustomerPanel` | Button listeners call service methods when the user books or cancels. |

## R25 unit mapping

| Unit | Project examples |
| --- | --- |
| I · Java basics and classes | `model/Parcel.java` has fields, a constructor and methods. `model/Delivery.java` uses a copy constructor. `service/InputValues.java` uses strings, conditions and conversion. The project uses loops and arrays throughout. Recursion is not needed here. |
| II · Inheritance, packages and interfaces | `model/Drone.java` and its three subclasses demonstrate abstraction and overriding. `model/Customer.java` calls `super`. `storage/Repository.java` defines an interface. Package declarations and imports connect the classes. |
| III · Exceptions and multithreading | `exception/DeliveryException.java` and its subclasses define checked exceptions. `service/Simulation.java` uses daemon threads, `wait` and `notifyAll`. Thread priorities and thread groups are syllabus topics without a dedicated example in this app. |
| IV · Java utility and I/O packages, events and layouts | `storage/FileRepository.java` uses object streams and `finally`. `storage/DataStore.java` uses Java collections. `ui/MainFrame.java` uses a window adapter and card layout. `ui/UiSupport.java` uses grid bag layout. The UI also uses border and flow layouts. |
| V · Swing | `ui/MainFrame.java` contains the frame and menu. `ui/CustomerPanel.java` contains tabs, fields, buttons and progress. `ui/TableView.java` uses tables and scroll panes. `ui/LiveMapPanel.java` overrides painting. The service and panels separate data operations from display. |

The syllabus also discusses topics such as applets and JDBC. This project deliberately excludes them under the project requirements. It has no dedicated tree, icon or radio-button example.

## Fifteen likely questions

1. **What is OOP?**  
   Organizing a program around objects that hold data and provide operations on it.

2. **What is encapsulation?**  
   Keeping fields private and exposing controlled methods. `Drone` keeps its battery private.

3. **Why is `Drone` abstract?**  
   Every drone shares common state, but each type defines its own capacity and drain.

4. **What is inheritance here?**  
   `LightDrone`, `MediumDrone` and `HeavyDrone` extend `Drone`.

5. **What is runtime polymorphism?**  
   A `Drone` reference can hold a subclass object. Calling `getCapacity()` runs that subclass's implementation.

6. **How does overriding differ from overloading?**  
   Overriding supplies a subclass implementation of an inherited method. Overloading uses the same name with different parameter lists. `Delivery` has two constructors with different parameters.

7. **What does `super` do?**  
   It calls a superclass constructor or accesses a superclass member. `Customer` uses it to initialize `User` fields.

8. **Why use an interface?**  
   It defines operations that implementations must provide. `Repository<T>` lets the service use a repository contract.

9. **Why use a custom exception?**  
   It identifies a domain failure. An overweight parcel produces `OverweightException`.

10. **What is a daemon thread?**  
    A background thread that does not keep the JVM alive after all non-daemon threads finish. The dispatcher and flights are daemon threads.

11. **Why synchronize on the store?**  
    Checking availability and assigning a drone must happen together. The shared lock prevents two bookings from taking the same drone.

12. **What do `wait` and `notifyAll` do?**  
    `wait` releases the lock while the dispatcher waits. `notifyAll` wakes waiting threads so they can check the state again.

13. **How is battery use calculated?**  
    Outbound cost includes the parcel weight. Return cost uses distance and drain only. Eligibility also requires a 20% reserve.

14. **Why use `SwingUtilities.invokeLater`?**  
    Swing components should be updated on the event dispatch thread. The listener schedules refreshes there.

15. **What happens after a restart?**  
    The loader reads the saved records, requeues unfinished deliveries and restores busy or charging drones to available at 100%.
