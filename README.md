# Smart Travel Planner

A Java-based Telegram bot application that helps users find the shortest travel routes between major Indian cities, estimate fuel costs, and manage live route traffic alerts using Dijkstra's shortest-path algorithm.

## Features

- **Shortest Route Finder**: Computes the shortest path between 30 major Indian cities using Dijkstra's algorithm.
- **Distance Calculation**: Displays total route distance in kilometers along with the full city-by-city path.
- **Fuel Cost Estimation**: Calculates estimated trip fuel cost (in ₹) based on city-specific fuel prices, mileage (15 km/L), and optional user-defined route fuel adjustments.
- **Route Alerts**: Allows users to add and view traffic alerts on specific route segments.
- **Telegram Bot Interface**: Interactive menu-driven Telegram bot supporting `/start` and guided prompts for route lookup, traffic alerts, and fuel price updates.

## Tech Stack

- **Java** (JDK 23)
- **Maven** (build & dependency management)
- **java-telegram-bot-api** (`com.github.pengrad:java-telegram-bot-api` 6.9.0)
- **Jackson** (`com.fasterxml.jackson.core:jackson-databind` 2.15.0)

## Prerequisites

- Java Development Kit (JDK) 23 or higher
- Apache Maven
- A Telegram Bot Token (obtained via [@BotFather](https://t.me/BotFather) on Telegram)

## Setup

1. Clone the repository:

   ```powershell
   git clone https://github.com/gharageabhay2006/Smart_Travel_Planner.git
   cd Smart_Travel_Planner
   ```

2. Build the project using Maven:

   ```powershell
   mvn clean compile
   ```

3. Set the required `TELEGRAM_BOT_TOKEN` environment variable before running the bot:

   **In PowerShell:**

   ```powershell
   $env:TELEGRAM_BOT_TOKEN="your_token_here"
   ```

   **Or in IntelliJ IDEA:**
   Go to **Run Configuration -> Environment variables** and add:

   ```text
   TELEGRAM_BOT_TOKEN=your_token_here
   ```

   > **Note:** If `TELEGRAM_BOT_TOKEN` is not set, the application will print an error message and exit.

## How to Run

1. Make sure `TELEGRAM_BOT_TOKEN` is set in your environment.
2. Run the `Main` class from IntelliJ IDEA, or via Maven/Java in PowerShell:

   ```powershell
   mvn compile exec:java "-Dexec.mainClass=Main"
   ```

   *(Alternatively, run `Main.main` directly from your IDE.)*

3. Open your bot in Telegram and send `/start` to access the main menu:
   - `a` — Find the shortest route
   - `b` — Add traffic alert for a route
   - `c` — Update fuel cost for a route
   - `d` — Exit
