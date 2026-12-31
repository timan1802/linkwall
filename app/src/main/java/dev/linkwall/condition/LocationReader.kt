package dev.linkwall.condition

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class LocationReader(private val context: Context) {
    private val manager = context.getSystemService(LocationManager::class.java)

    /** 수백 m 반경을 구분해야 하므로 '대략적인 위치'만으로는 부족하다. */
    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun current(): GeoPoint? {
        if (!hasPermission()) return null
        return PROVIDERS.filter { it in manager.allProviders && manager.isProviderEnabled(it) }
            .firstNotNullOfOrNull { provider -> withTimeoutOrNull(PROVIDER_TIMEOUT) { currentFrom(provider) } }
            ?.let { GeoPoint(it.latitude, it.longitude) }
    }

    @SuppressLint("MissingPermission") // current() 가 먼저 확인한다.
    private suspend fun currentFrom(provider: String): Location? = suspendCancellableCoroutine { continuation ->
        val cancellation = CancellationSignal()
        continuation.invokeOnCancellation { cancellation.cancel() }
        LocationManagerCompat.getCurrentLocation(
            manager,
            provider,
            cancellation,
            ContextCompat.getMainExecutor(context),
        ) { location -> if (continuation.isActive) continuation.resume(location) }
    }

    /** 주소나 장소 이름으로 좌표를 찾는다. 없거나 찾을 수 없으면 null. */
    suspend fun search(query: String): Pair<String, GeoPoint>? = withContext(Dispatchers.IO) {
        try {
            @Suppress("DEPRECATION") // 콜백 방식은 API 33 부터라 minSdk 26 에서는 이 방식을 쓴다.
            Geocoder(context).getFromLocationName(query, 1)?.firstOrNull()?.toNamedPoint(query)
        } catch (e: IOException) {
            Log.w(TAG, "주소 검색 실패", e)
            null
        }
    }

    private fun Address.toNamedPoint(query: String) = query to GeoPoint(latitude, longitude)

    private companion object {
        const val TAG = "LocationReader"
        val PROVIDER_TIMEOUT = 10.seconds
        val PROVIDERS = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
    }
}
