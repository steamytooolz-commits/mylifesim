package com.example.domain.models

data class CountryInfo(
    val id: String,
    val name: String,
    val currencyName: String,
    val exchangeRate: Double, // USD as baseline (1.0)
    val taxRate: Double, // 0.0 to 1.0
    val crimeRate: Double, // 0.0 to 1.0
    val healthIndex: Double, // 0.0 to 1.0
    val royaltyName: String, // e.g., "Windsor", "Yamato", "None"
    val formOfGovernment: String, // DEMOCRACY, AUTOCRACY, MONARCHY
    val costOfLivingMultiplier: Double,
    val cities: List<String>
)

object CountryData {
    val countries = listOf(
        CountryInfo("USA", "United States", "USD", 1.0, 0.25, 0.40, 0.80, "None", "DEMOCRACY", 1.2, listOf("New York", "Los Angeles", "Chicago", "Miami")),
        CountryInfo("GBR", "United Kingdom", "GBP", 0.78, 0.30, 0.30, 0.85, "Windsor", "MONARCHY", 1.1, listOf("London", "Manchester", "Edinburgh", "Birmingham")),
        CountryInfo("JPN", "Japan", "JPY", 155.0, 0.20, 0.10, 0.95, "Yamato", "MONARCHY", 1.0, listOf("Tokyo", "Osaka", "Kyoto", "Sapporo")),
        CountryInfo("BRA", "Brazil", "BRL", 5.2, 0.15, 0.65, 0.50, "None", "DEMOCRACY", 0.6, listOf("Rio de Janeiro", "São Paulo", "Brasília", "Salvador")),
        CountryInfo("CHE", "Switzerland", "CHF", 0.90, 0.12, 0.05, 0.98, "None", "DEMOCRACY", 1.8, listOf("Zurich", "Geneva", "Bern", "Basel")),
        CountryInfo("DEU", "Germany", "EUR", 0.92, 0.35, 0.20, 0.90, "None", "DEMOCRACY", 1.1, listOf("Berlin", "Munich", "Frankfurt", "Hamburg")),
        CountryInfo("FRA", "France", "EUR", 0.92, 0.38, 0.28, 0.88, "None", "DEMOCRACY", 1.1, listOf("Paris", "Marseille", "Lyon", "Nice")),
        CountryInfo("AUS", "Australia", "AUD", 1.50, 0.28, 0.22, 0.92, "Windsor", "MONARCHY", 1.2, listOf("Sydney", "Melbourne", "Brisbane", "Perth")),
        CountryInfo("CAN", "Canada", "CAD", 1.36, 0.26, 0.20, 0.88, "Windsor", "MONARCHY", 1.1, listOf("Toronto", "Vancouver", "Montreal", "Calgary")),
        CountryInfo("IND", "India", "INR", 83.0, 0.18, 0.45, 0.55, "None", "DEMOCRACY", 0.4, listOf("Mumbai", "Delhi", "Bangalore", "Kolkata")),
        CountryInfo("CHN", "China", "CNY", 7.25, 0.20, 0.25, 0.78, "None", "AUTOCRACY", 0.7, listOf("Beijing", "Shanghai", "Shenzhen", "Guangzhou")),
        CountryInfo("ZAF", "South Africa", "ZAR", 18.5, 0.22, 0.75, 0.48, "None", "DEMOCRACY", 0.5, listOf("Johannesburg", "Cape Town", "Durban", "Pretoria")),
        CountryInfo("RUS", "Russia", "RUB", 90.0, 0.13, 0.50, 0.60, "None", "AUTOCRACY", 0.5, listOf("Moscow", "Saint Petersburg", "Novosibirsk", "Kazan")),
        CountryInfo("ARE", "United Arab Emirates", "AED", 3.67, 0.05, 0.08, 0.85, "Al Maktoum", "MONARCHY", 1.4, listOf("Dubai", "Abu Dhabi", "Sharjah")),
        CountryInfo("KOR", "South Korea", "KRW", 1370.0, 0.22, 0.12, 0.92, "None", "DEMOCRACY", 0.9, listOf("Seoul", "Busan", "Incheon", "Daegu")),
        CountryInfo("MEX", "Mexico", "MXN", 17.5, 0.16, 0.58, 0.62, "None", "DEMOCRACY", 0.6, listOf("Mexico City", "Guadalajara", "Monterrey", "Cancún")),
        CountryInfo("ITA", "Italy", "EUR", 0.92, 0.32, 0.32, 0.89, "None", "DEMOCRACY", 0.9, listOf("Rome", "Milan", "Naples", "Florence")),
        CountryInfo("ESP", "Spain", "EUR", 0.92, 0.28, 0.24, 0.91, "Bourbon", "MONARCHY", 0.8, listOf("Madrid", "Barcelona", "Seville", "Valencia")),
        CountryInfo("SGP", "Singapore", "SGD", 1.35, 0.15, 0.03, 0.96, "None", "DEMOCRACY", 1.6, listOf("Singapore City")),
        CountryInfo("SAU", "Saudi Arabia", "SAR", 3.75, 0.05, 0.15, 0.75, "Al Saud", "MONARCHY", 1.0, listOf("Riyadh", "Jeddah", "Mecca", "Dammam"))
    )

    fun getCountry(id: String): CountryInfo {
        return countries.find { it.id == id } ?: countries[0]
    }
}
