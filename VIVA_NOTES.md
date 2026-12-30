# Viva notes

These notes follow Narsimha Reddy Engineering College (NRCM) NR25 CSE, II Year I Semester. The theory course is 25CS303 and the lab is 25CS307. Both carry 100 marks. Theory has 4 credits and the lab has 1.5 credits.

Source is the official [NRCM NR25 CSE syllabus](https://nrcmec.org/pdf/Syllabus/NR25/NR25%20CSE.pdf). Other branches may use different course codes or arrangements.

## OOP concepts in the project

Paths below are relative to `src/com/smartdrone` unless stated otherwise.

| Concept | File and class | What to explain |
| --- | --- | --- |
| Class and object | `model/Parcel.java` | A class describes a parcel. Each booking creates an object with a weight and description. |
| Encapsulation | `model/Drone.java` | Battery and status are private. Methods control access to them. |
| Abstraction | `model/Drone.java` | The abstract class declares capacity and drain methods. Each drone type supplies its own values. |
| Inheritance | `model/User.java`, `Customer`, `Admin` | Both user types inherit the common ID, username and phone. |
| Method overriding | `model/LightDrone.java` | The subclass implements the abstract capacity and drain methods. |
| Runtime polymorphism | `service/DeliveryService.java` | A `Drone` reference calls the methods of the actual drone object. |
| Constructor overloading | `model/Delivery.java` | The public booking constructor and private copy constructor have different parameters. |
| Interface and generics | `storage/Repository.java`, `FileRepository` | The interface defines load and save. The implementation uses a type parameter. |
| Association and composition | `model/Delivery.java` | A delivery identifies a customer and route, and contains a parcel. |
| Custom exceptions | `exception/OverweightException.java` | This extends `DeliveryException` and reports a booking failure. |
| Collections | `storage/DataStore.java` | Hash maps hold records by ID and a linked queue holds waiting delivery IDs. |
| Threads and synchronization | `service/Simulation.java`, `DeliveryService` | The dispatcher and flights use threads. The store lock protects shared state. |
| Interthread communication | `service/Simulation.java` | The dispatcher waits on the store. Changes notify it when work may be available. |
| Event handling | `ui/CustomerPanel.java` | Button listeners call service methods when the user books or cancels. |

## Theory unit mapping

| NRCM unit | Project examples and gaps |
| --- | --- |
| I · Object oriented thinking | `service/InputValues.java` uses variables, conversion, conditions and exceptions. `service/DeliveryService.java` uses loops and branching. `app/Main.java` is the entry point. Revise JVM, Java features and operators separately. |
| II · Classes, inheritance, polymorphism | `model/Drone.java` and its subclasses show abstraction and overriding. `model/Customer.java` uses `super`. `model/Delivery.java` has overloaded constructors. StringBuffer, StringTokenizer and method overloading need separate examples. |
| III · Interfaces, packages, exceptions | `storage/Repository.java` defines an interface. `storage/FileRepository.java` uses Java I/O and `finally`. `exception/DeliveryException.java` and its subclasses provide checked exceptions. Interface extension can be studied separately. |
| IV · Multithreading, collections | `service/Simulation.java` uses threads, `wait` and `notifyAll`. `storage/DataStore.java` uses hash maps and a queue. `tests/com/smartdrone/tests/ConcurrencyTests.java` uses `join`. Vector, TreeSet, Hashtable, Stack and thread priorities need separate examples. |
| V · Applets, AWT and Swing | `ui/MainFrame.java` uses a frame, menu, card layout and window adapter. `ui/TableView.java` uses JTable and JScrollPane. `ui/LiveMapPanel.java` overrides painting. Applets, JTree, radio buttons and explicit mouse and key listeners are not implemented. |

## Lab task mapping

The lab lists 12 groups of experiments. This table shows where the project helps with revision and what still needs a separate exercise.

| Task | Project connection |
| --- | --- |
| 1 · Classes and constructors | `model/Parcel.java` and `model/Delivery.java` show objects and parameterized or overloaded constructors. Add a small method-overloading exercise for practice. |
| 2 · Strings and sorting | `service/InputValues.java` parses text. The project sorts IDs in `DeliveryService.snapshot()`. Practise palindrome checking and StringTokenizer separately. |
| 3 · this, super, static and final | `model/Drone.java` uses `this` and final fields. `model/Customer.java` uses `super`. `app/Main.java` has a static entry point. |
| 4 · Overriding and dispatch | Drone subclasses override methods. `storage/FileRepository.java` implements an interface. Java can implement multiple interfaces. |
| 5 · File handling | `storage/FileRepository.java` reads and writes serialized objects. File metadata, numbered text lines and word counts need separate exercises. |
| 6 · Exceptions | `exception/` contains checked exceptions. Practise a small unchecked exception example too. |
| 7 · Threads and communication | `service/Simulation.java` coordinates queued work with `wait` and `notifyAll`. A standalone producer-consumer exercise can make the lab pattern easier to explain. |
| 8 · Collections | `storage/DataStore.java` uses HashMap and LinkedList. `service/Snapshot.java` uses ArrayList. Vector, Hashtable and Stack need separate practice. |
| 9 · Applets and calculator | The project uses Swing panels and buttons. The original project excludes applets. A Swing calculator can be a separate practice exercise. |
| 10 · Mouse and keyboard events | `ui/MainFrame.java` uses a window adapter. Explicit mouse and key listener exercises remain useful. |
| 11 · GUI exception handling | `ui/UiSupport.java` displays errors from actions. `service/InputValues.java` validates numbers. A division form can demonstrate NumberFormatException and ArithmeticException. |
| 12 · Radio buttons, drawing and tables | `ui/LiveMapPanel.java` draws the map and `ui/TableView.java` displays tables. Radio-button selection and loading a text table need separate practice. |

The project deliberately omits applets and JDBC under the original requirements. The syllabus lists applets, which can be studied conceptually alongside the Swing examples.

## Fifteen likely questions

1. **What is OOP?** Organizing a program around objects that hold data and provide operations on it.

2. **What is encapsulation?** Keeping fields private and exposing controlled methods. `Drone` keeps its battery private.

3. **Why is `Drone` abstract?** All drones share state while each type supplies its own capacity and drain.

4. **What is inheritance here?** The three drone types extend `Drone` and reuse its common behavior.

5. **What is dynamic method dispatch?** A call through a `Drone` reference runs the overridden method of the actual object.

6. **How does overloading differ from overriding?** Overloading uses different parameter lists. Overriding supplies a subclass implementation of an inherited method.

7. **What does `super` do?** It can call a superclass constructor. `Customer` uses it to initialize `User` fields.

8. **Why use an interface?** It defines operations that implementations provide. `Repository<T>` defines load and save.

9. **What is a checked exception?** An exception that a method must catch or declare. `DeliveryException` is checked.

10. **What is a daemon thread?** A background thread that does not keep the JVM alive on its own. The dispatcher and flights are daemon threads.

11. **Why synchronize on the store?** Checking availability and assigning a drone must happen together so two bookings cannot take the same drone.

12. **What do `wait` and `notifyAll` do?** `wait` releases the lock while the dispatcher waits. `notifyAll` wakes waiting threads so they can check the state again.

13. **How is battery use calculated?** Outbound cost includes parcel weight. Return cost uses distance and drain. Eligibility also requires a 20% reserve.

14. **Why use `SwingUtilities.invokeLater`?** Swing updates belong on the event dispatch thread. The listener schedules refreshes there.

15. **What happens after a restart?** The loader reads saved records, requeues unfinished deliveries and restores busy or charging drones to available at 100%.
