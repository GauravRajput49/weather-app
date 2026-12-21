
const searchForm = document.getElementById("search-form");
const cityInput = document.getElementById("city-input");
const statusText = document.getElementById("status");

function getWeatherInfo(code) {
    if (code === 0) return ["☀️", "Clear Sky"];
    if ([1, 2, 3].includes(code)) return ["⛅", "Partly Cloudy"];
    if ([45, 48].includes(code)) return ["🌫️", "Foggy"];
    if ([51, 53, 55, 56, 57].includes(code)) return ["🌦️", "Drizzle"];
    if ([61, 63, 65, 66, 67].includes(code)) return ["🌧️", "Rainy"];
    if ([71, 73, 75, 77].includes(code)) return ["❄️", "Snowy"];
    if ([80, 81, 82].includes(code)) return ["🌧️", "Rain Showers"];
    if ([85, 86].includes(code)) return ["🌨️", "Snow Showers"];
    if ([95, 96, 99].includes(code)) return ["⛈️", "Thunderstorm"];

    return ["🌤️", "Unknown Weather"];
}

async function getWeather(city) {
    try {
        statusText.textContent = "Fetching weather data...";

        // Step 1: Find city coordinates
        const geoUrl =
            `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(city)}&count=1&language=en&format=json`;

        const geoResponse = await fetch(geoUrl);

        if (!geoResponse.ok) {
            throw new Error("Unable to find city.");
        }

        const geoData = await geoResponse.json();

        if (!geoData.results || geoData.results.length === 0) {
            throw new Error("City not found. Try another city.");
        }

        const place = geoData.results[0];
        const { latitude, longitude, name, country } = place;

        // Step 2: Get weather forecast
        const weatherUrl =
            `https://api.open-meteo.com/v1/forecast?latitude=${latitude}&longitude=${longitude}&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=5`;

        const weatherResponse = await fetch(weatherUrl);

        if (!weatherResponse.ok) {
            throw new Error("Unable to fetch weather.");
        }

        const data = await weatherResponse.json();

        // Step 3: Display current weather
        const current = data.current;
        const info = getWeatherInfo(current.weather_code);

        document.getElementById("location").textContent =
            `${name}, ${country}`;

        document.getElementById("date").textContent =
            new Date().toLocaleDateString("en-IN", {
                weekday: "long",
                day: "numeric",
                month: "long"
            });

        document.getElementById("weather-icon").textContent = info[0];
        document.getElementById("temperature").textContent =
            `${Math.round(current.temperature_2m)}°C`;

        document.getElementById("description").textContent = info[1];

        document.getElementById("feels-like").textContent =
            `${Math.round(current.apparent_temperature)}°C`;

        document.getElementById("humidity").textContent =
            `${current.relative_humidity_2m}%`;

        document.getElementById("wind").textContent =
            `${current.wind_speed_10m} km/h`;

        // Step 4: Display 5-day forecast
        const forecastContainer = document.getElementById("forecast");
        forecastContainer.innerHTML = "";

        data.daily.time.forEach((day, index) => {
            const forecastInfo =
                getWeatherInfo(data.daily.weather_code[index]);

            const date = new Date(day + "T00:00:00");

            const dayName = date.toLocaleDateString("en-IN", {
                weekday: "short"
            });

            const card = document.createElement("div");
            card.className = "forecast-card";

            const dayText = document.createElement("p");
            dayText.textContent = dayName;

            const icon = document.createElement("div");
            icon.className = "icon";
            icon.textContent = forecastInfo[0];

            const condition = document.createElement("p");
            condition.textContent = forecastInfo[1];

            const temperature = document.createElement("h3");
            temperature.textContent =
                `${Math.round(data.daily.temperature_2m_max[index])}° / ${Math.round(data.daily.temperature_2m_min[index])}°`;

            card.append(dayText, icon, condition, temperature);
            forecastContainer.appendChild(card);
        });

        statusText.textContent = "Weather updated successfully!";

    } catch (error) {
        statusText.textContent = error.message;
    }
}

// Search city
searchForm.addEventListener("submit", function(event) {
    event.preventDefault();

    const city = cityInput.value.trim();

    if (city) {
        getWeather(city);
    }
});

// Default city
getWeather("New Delhi");
