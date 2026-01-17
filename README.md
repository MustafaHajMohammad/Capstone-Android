# Caffeina AI: A Predictive Mobile Ordering Ecosystem

## Overview
Caffeina AI is an Android coffee shop application that uses Gemini AI and Machine Learning to predict wait times, suggest drinks based on user context (weather/time), and offer a conversational ordering interface.

## Features

### Core Features
- **User Authentication**: Secure signup/login via Firebase (Email & Google Sign-in)
- **Real-time Menu**: Syncing with Firestore cloud database for instant price/stock updates
- **Shopping Cart & Checkout**: Handling complex modifiers (Milk types, sugar levels, sizes)
- **Order History**: Persisting data so users can see their purchase history

### AI Features
- **Conversational Ordering**: Chat interface where users can describe their preferences (e.g., "I'm feeling tired and want something cold but not too sweet") and the AI suggests drinks and adds them to the cart
- **Context-Aware Recommendations**: ML-based suggestions that recommend "Hot Latte" if temperature is below 10°C, or "Espresso" if it's before 8 AM
- **Smart Wait-Time Estimator**: AI logic that calculates wait times based on: `WaitTime = (CurrentOrders × 3mins) + BaristaEfficiency`

### Technical Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Backend**: Firebase (Auth, Firestore)
- **AI Integration**: 
  - Gemini API: For conversational "AI Barista"
  - TensorFlow Lite: For on-device personalized drink recommendations
- **Database**: Room Database for offline support
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp for Weather API

## Setup Instructions

### Prerequisites
- Android Studio (latest version)
- Firebase project set up
- Gemini API key
- OpenWeatherMap API key (optional, for weather features)

### Configuration Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd myCoffeeShopApp
   ```

2. **Firebase Setup**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Enable Authentication (Email/Password and Google Sign-in)
   - Enable Firestore Database
   - Download `google-services.json` from Firebase Console
   - Place `google-services.json` in the `app/` directory

3. **API Keys Configuration**
   - Open `app/build.gradle.kts`
   - Update the following build config fields:
     ```kotlin
     buildConfigField("String", "GEMINI_API_KEY", "\"YOUR_GEMINI_API_KEY\"")
     buildConfigField("String", "WEATHER_API_KEY", "\"YOUR_WEATHER_API_KEY\"")
     ```
   - Get Gemini API key from [Google AI Studio](https://makersuite.google.com/app/apikey)
   - Get Weather API key from [OpenWeatherMap](https://openweathermap.org/api)

4. **Firestore Database Structure**
   Create the following collections in Firestore:
   - `menu_items`: Collection of menu items
   - `orders`: Collection of user orders

5. **Build and Run**
   ```bash
   ./gradlew build
   ```
   Or use Android Studio to build and run the app.

## Project Structure

```
app/
├── src/main/java/com/mustafa/mycoffeeshopapp/
│   ├── data/
│   │   ├── local/          # Room database (DAO, Entities, Database)
│   │   ├── model/          # Data models
│   │   ├── repository/     # Repositories
│   │   └── service/        # AI services, Weather service
│   ├── di/                 # Dependency Injection (Hilt)
│   ├── ui/
│   │   ├── navigation/     # Navigation graph
│   │   ├── screen/         # Compose screens
│   │   ├── theme/          # Material 3 theming
│   │   └── viewmodel/      # ViewModels
│   ├── CoffeeShopApplication.kt
│   └── MainActivity.kt
```

## Key Components

### Authentication
- Email/Password authentication
- Google Sign-in
- User session management

### Menu System
- Real-time Firestore sync
- Room database caching for offline access
- Category filtering

### Shopping Cart
- Add items with modifiers (milk, sugar, size)
- Quantity management
- Real-time price calculation

### AI Chat Interface
- Conversational ordering with Gemini AI
- Order parsing from natural language
- Drink suggestions based on context

### Recommendations
- Weather-based suggestions
- Time-of-day recommendations
- Personalized ML recommendations

### Order Management
- Order creation and tracking
- Wait time estimation
- Order history

## Non-Functional Requirements

### Scalability
- Handles 50+ simultaneous orders (simulated)
- Efficient Firestore queries
- Room database caching

### Accessibility
- TalkBack support with semantic labels
- High-contrast themes support
- Screen reader compatibility

### Offline Support
- Room database for menu browsing without internet
- Cached menu items
- Local cart storage

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

This project is created for educational purposes (Capstone Project).

## Contact

For questions or issues, please create an issue in the repository.

## Acknowledgments

- Google Gemini AI
- Firebase
- Jetpack Compose team
- OpenWeatherMap API
