package com.esoislamerpothe.app.core.location

data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

/** Built-in city list for manual selection. The first entry is the default. */
object Cities {
    val all: List<City> = listOf(
        City("ঢাকা", 23.8103, 90.4125, "Asia/Dhaka"),
        City("চট্টগ্রাম", 22.3569, 91.7832, "Asia/Dhaka"),
        City("রংপুর", 25.7439, 89.2752, "Asia/Dhaka"),
        City("সিলেট", 24.8949, 91.8687, "Asia/Dhaka"),
        City("রাজশাহী", 24.3745, 88.6042, "Asia/Dhaka"),
        City("খুলনা", 22.8456, 89.5403, "Asia/Dhaka"),
        City("বরিশাল", 22.7010, 90.3535, "Asia/Dhaka"),
        City("ময়মনসিংহ", 24.7471, 90.4203, "Asia/Dhaka"),
        City("কুমিল্লা", 23.4607, 91.1809, "Asia/Dhaka"),
        City("বগুড়া", 24.8465, 89.3777, "Asia/Dhaka"),
        City("কক্সবাজার", 21.4272, 91.9702, "Asia/Dhaka"),
        City("মক্কা", 21.3891, 39.8579, "Asia/Riyadh"),
        City("মদিনা", 24.4672, 39.6111, "Asia/Riyadh"),
        City("দুবাই", 25.2048, 55.2708, "Asia/Dubai"),
        City("কুয়ালালামপুর", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        City("কলকাতা", 22.5726, 88.3639, "Asia/Kolkata"),
        City("লন্ডন", 51.5074, -0.1278, "Europe/London"),
        City("নিউ ইয়র্ক", 40.7128, -74.0060, "America/New_York")
    )
}
