# Art Management Mvc

A full-stack **Spring Boot MVC** web application for managing art gallery inventory and customer sales transactions. Built with Spring Data JPA, Hibernate single-table inheritance, Thymeleaf, Bootstrap 5, DataTables, and MySQL.

- **Repository:** [https://github.com/ewilkerson7/ArtManagementMvc](https://github.com/ewilkerson7/ArtManagementMvc)
- **Suggested GitHub Topics:** `java` `spring-boot` `spring-mvc` `spring-data-jpa` `thymeleaf` `mysql` `bootstrap5` `hibernate` `inventory-management` `crud-application`

---

## Features & Domain Logic

### 1. Art Inventory Management (`/inventory`)
Supports full CRUD operations for four specialized art types modeled via JPA `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)` using the `art_type` discriminator column:

| Art Type | Discriminator | Specialized Attributes |
| :--- | :--- | :--- |
| **Painting** | `PAINTING` | `heightInches`, `widthInches`, `style`, `technique`, `category` |
| **Drawing** | `DRAWING` | `style`, `technique`, `category` |
| **Print** | `PRINT` | `openEditionType` (canvas, paper, photo), `category` |
| **Sculpture** | `SCULPTURE` | `material` (stone, metal, ceramic, wood, glass), `weightOunces` |

- **Shared Fields & Validation:** Every piece requires a unique 10-character ID matching `^ART\d{7}$`, positive price, valid creation year ($\ge 1$), title, artist name, description (up to 500 characters), and tracks `available` inventory status.

### 2. Customer & Transaction Management (`/transactions`)
- **Transaction IDs:** Enforces unique 8-character identifiers matching `^TXN-\d{4}$`.
- **Embedded Customer Details:** Stores `firstName`, `lastName`, `mailingAddress`, validated phone numbers, and email addresses via `@Embeddable`.
- **Pending vs. Completed Lifecycle:**
  - Leaving `transactionDate` blank (`null`) saves the transaction as **incomplete/pending** while keeping artworks available.
  - Setting a completion date locks the transaction against further edits, verifies artwork availability, marks each purchased artwork as unavailable (`available = false`), and calculates the total price.

### 3. Automated Shipping & Total Price Calculation
When a transaction is completed, `TransactionService` computes the final price rounded to two decimal places:

$$\text{Total} = \sum (\text{Art Price} + \$10.99\text{ base shipping} + \text{Type Surcharge})$$

- **Sculpture Surcharge:** $\$0.20 \times \text{weightOunces}$
- **Painting Surcharge** (based on $\text{area} = \text{heightInches} \times \text{widthInches}$):
  - $\text{area} < 100\text{ sq. in.}$: $+\$5.99$
  - $100 \le \text{area} \le 300\text{ sq. in.}$: $+\$10.99$
  - $\text{area} > 300\text{ sq. in.}$: $+\$15.99$

---

## Tech Stack

- **Backend:** Java 27, Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Bean Validation, Thymeleaf, DevTools)
- **Database:** MySQL (`mysql-connector-j`)
- **Frontend:** Thymeleaf templates, Bootstrap `5.3.8`, jQuery `4.0.0`, DataTables `2.3.7` (via WebJars)
- **Logging & Testing:** Reload4j, jcabi-log, JUnit 5, Spring Boot Test

---

## Getting Started

### Prerequisites
- **JDK 27**
- **Maven 3.9+** (or the included `./mvnw` wrapper)
- **MySQL Server** running locally on port `3306`

### Installation & Running Locally

1. **Clone the repository:**
   ```bash
   git clone https://github.com/ewilkerson7/ArtManagementMvc.git
   cd ArtManagementMvc
   ```

2. **Configure MySQL credentials:**
   Edit `src/main/resources/application.properties` to match your local MySQL setup (`artmanagementdb` is created automatically if it does not exist):
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/artmanagementdb?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```

3. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Open in your browser:**
   - **Art Inventory:** `http://localhost:8080/inventory`
   - **Transactions:** `http://localhost:8080/transactions`

### Running Tests
```bash
./mvnw test
```
## Project Structure

```text
ArtManagementMvc/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/ArtManagementMvc/
    │   │   ├── ArtManagementMvcApplication.java
    │   │   ├── controller/
    │   │   │   ├── ArtController.java
    │   │   │   └── TransactionController.java
    │   │   ├── dto/
    │   │   │   ├── ArtForm.java
    │   │   │   └── TransactionForm.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateObjectException.java
    │   │   │   ├── InvalidTransOperationException.java
    │   │   │   └── InvalidTransactionException.java
    │   │   ├── model/
    │   │   │   ├── Art.java
    │   │   │   ├── Customer.java
    │   │   │   ├── Drawing.java
    │   │   │   ├── Painting.java
    │   │   │   ├── Print.java
    │   │   │   └── Sculpture.java
    │   │   │   └── Transaction.java
    │   │   ├── repository/
    │   │   │   ├── ArtRepository.java
    │   │   │   └── TransactionRepository.java
    │   │   └── service/
    │   │       ├── ArtService.java
    │   │       └── TransactionService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       └── templates/
    │           ├── inventory.html
    │           ├── inventoryAdd.html
    │           ├── inventoryDetail.html
    │           ├── inventoryEdit.html
    │           ├── Transactions.html
    │           ├── TransactionAdd.html
    │           ├── TransactionDetail.html
    │           └── TransactionEdit.html
    └── test/
