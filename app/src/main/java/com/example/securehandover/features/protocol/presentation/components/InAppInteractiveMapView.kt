package com.example.securehandover.features.protocol.presentation.components

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.securehandover.core.ui.map.AppTileSources
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

@SuppressLint("ClickableViewAccessibility")
@Composable
fun InAppInteractiveMapView(
    latitude: Double,
    longitude: Double,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    onLocationPicked: (lat: Double, lng: Double) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    remember {
        true
    }

    val targetPoint = remember(latitude, longitude) { GeoPoint(latitude, longitude) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(AppTileSources.ESRI_STREET)
            setMultiTouchControls(interactive)
            zoomController.setVisibility(
                if (interactive) CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT
                else CustomZoomButtonsController.Visibility.NEVER
            )
            controller.setZoom(16.5)
            controller.setCenter(targetPoint)

            setOnTouchListener { view, event ->
                if (interactive && (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE)) {
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                }
                !interactive
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(latitude, longitude, interactive) {
        mapView.overlays.clear()

        val geofenceCircle = Polygon(mapView).apply {
            points = Polygon.pointsAsCircle(targetPoint, 15.0)
            fillPaint.color = Color.argb(40, 30, 111, 78)
            outlinePaint.color = Color.rgb(30, 111, 78)
            outlinePaint.strokeWidth = 3f
        }
        mapView.overlays.add(geofenceCircle)

        val marker = Marker(mapView).apply {
            position = targetPoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            isDraggable = interactive
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDrag(m: Marker) {}
                override fun onMarkerDragStart(m: Marker) {}
                override fun onMarkerDragEnd(m: Marker) {
                    onLocationPicked(m.position.latitude, m.position.longitude)
                }
            })
        }
        mapView.overlays.add(marker)

        if (interactive) {
            val tapOverlay = MapEventsOverlay(object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                    marker.position = p
                    geofenceCircle.points = Polygon.pointsAsCircle(p, 15.0)
                    mapView.invalidate()
                    onLocationPicked(p.latitude, p.longitude)
                    return true
                }

                override fun longPressHelper(p: GeoPoint): Boolean = false
            })
            mapView.overlays.add(0, tapOverlay)
        }

        mapView.controller.animateTo(targetPoint)
        mapView.invalidate()
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}