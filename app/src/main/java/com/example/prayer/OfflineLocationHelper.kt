package com.example.prayer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

sealed interface OfflineLocationResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val cityName: String,
        val suggestedMethod: PrayerCalculationMethod?,
    ) : OfflineLocationResult

    data class Failure(val message: String) : OfflineLocationResult
}

object OfflineLocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return coarseGranted || fineGranted
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchLocation(context: Context): OfflineLocationResult {
        if (!hasLocationPermission(context)) {
            return OfflineLocationResult.Failure("يرجى منح إذن الموقع أولاً لتحديد الإحداثيات.")
        }

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return OfflineLocationResult.Failure("خدمة الموقع غير متوفرة على هذا الجهاز.")

        val enabledProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                runCatching { manager.isProviderEnabled(LocationManager.FUSED_PROVIDER) }.getOrDefault(false)
            ) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }

        var location: Location? = null
        for (provider in enabledProviders) {
            val fresh = withTimeoutOrNull(4_500L) {
                requestSingleLocation(context, manager, provider)
            }
            if (fresh != null) {
                location = fresh
                break
            }
        }

        if (location == null) {
            location = findBestLastKnownLocation(manager)
        }

        if (location == null) {
            return OfflineLocationResult.Failure(
                "تعذّر التقاط إشارة الموقع حالياً. تأكد من تفعيل GPS أو اختر المدينة يدوياً."
            )
        }

        val lat = location.latitude
        val lon = location.longitude

        val nearestPreset = PrayerScheduleCalculator.findNearestPresetCity(lat, lon)
        val geocodedName = if (nearestPreset == null) {
            resolveCityNameOfflineSafe(context, lat, lon)
        } else {
            null
        }

        val cityName = nearestPreset?.name
            ?: geocodedName
            ?: String.format(Locale.US, "موقعي (%.2f, %.2f)", lat, lon)

        return OfflineLocationResult.Success(
            latitude = lat,
            longitude = lon,
            cityName = cityName,
            suggestedMethod = nearestPreset?.recommendedMethod,
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        context: Context,
        manager: LocationManager,
        provider: String,
    ): Location? = suspendCancellableCoroutine { cont ->
        val cancellationSignal = CancellationSignal()
        cont.invokeOnCancellation {
            cancellationSignal.cancel()
        }
        try {
            LocationManagerCompat.getCurrentLocation(
                manager,
                provider,
                cancellationSignal,
                ContextCompat.getMainExecutor(context),
            ) { loc ->
                if (cont.isActive) {
                    cont.resume(loc)
                }
            }
        } catch (_: Throwable) {
            if (cont.isActive) {
                cont.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun findBestLastKnownLocation(manager: LocationManager): Location? {
        val providers = runCatching { manager.getProviders(false) }.getOrDefault(emptyList())
        var best: Location? = null
        for (provider in providers) {
            val candidate = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || candidate.time > best.time) {
                best = candidate
            }
        }
        return best
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityNameOfflineSafe(
        context: Context,
        latitude: Double,
        longitude: Double,
    ): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        withTimeoutOrNull(1_500L) {
            runCatching {
                val geocoder = Geocoder(context, Locale("ar"))
                val results = geocoder.getFromLocation(latitude, longitude, 1)
                val address = results?.firstOrNull()
                address?.locality ?: address?.subAdminArea ?: address?.adminArea
            }.getOrNull()
        }
    }
}
