package id.nocturne.offlinefirst.core.data.local

import kotlinx.serialization.json.Json

/** Json bersama. Field diurutkan sesuai deklarasi supaya snapshot stabil untuk hash. */
val AppJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
}
