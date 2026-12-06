# 🍔 Full Stack Food Delivery App

A full stack food delivery application where users can browse restaurants, view menus, add items to a cart and place orders.

## 🛠️ Tech Stack

**Backend**
- Java, Spring Boot
- Spring Data JPA
- Maven
- MySQL / PostgreSQL (update as per your project)

**Frontend**
- React
- Axios / Fetch API
- CSS

## ✨ Features

- Browse restaurants and food items
- Add / remove items from cart
- Place orders
- REST API based backend
- (Add more features of your project here)

## 📁 Project Structure

```
FoodApp/
├── backend/     # Spring Boot REST API
└── frontend/    # React application
```

## 🚀 Run Locally

### Prerequisites
- Java 17+
- Maven
- Node.js 18+
- MySQL / PostgreSQL

### 1. Clone the repo
```bash
git clone https://github.com/waradeprashant507-byte/FullStackFoodDelivery.git
cd FullStackFoodDelivery
```

### 2. Backend
Update database details in `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fooddelivery
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=update
```
Then run:
```bash
cd backend
mvnw spring-boot:run
```
Backend starts on `http://localhost:8080`

### 3. Frontend
```bash
cd frontend
npm install
npm start
```
Frontend starts on `http://localhost:3000`

## 🔌 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/...` | (Add your endpoints here) |

## 📸 Screenshots

(Add screenshots of your app here)

## 👨‍💻 Author

**Prashant Warade**
GitHub: [@waradeprashant507-byte](https://github.com/waradeprashant507-byte)
