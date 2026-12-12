package com.fonsi.tvvms

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Avisos con la app en segundo plano (solo edición completa): escucha los eventos y muestra una ventana
 * flotante con la foto sobre la app que estés usando. Con la app abierta se calla (la escucha la propia app).
 */
class AlertService : Service() {

    companion object {
        /** La pantalla de la app está a la vista: el servicio no escucha para no duplicar conexiones. */
        @Volatile var visible = false
        @Volatile var instance: AlertService? = null
        private const val CHANNEL = "alerts"
        private const val NOTIF_ID = 71

        fun start(context: Context) {
            val i = Intent(context, AlertService::class.java)
            try {
                if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i) else context.startService(i)
            } catch (e: Exception) {
            }
        }

        fun stop(context: Context) {
            try { context.stopService(Intent(context, AlertService::class.java)) } catch (e: Exception) { }
        }

        fun canOverlay(context: Context): Boolean = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(context)
    }

    private val handler = Handler(Looper.getMainLooper())
    private var hub: EventHub? = null
    private var store: CameraStore? = null
    private var popup: View? = null
    private var popupImg: ImageView? = null
    private var popupEv: CamEvent? = null
    private val hide = Runnable { removePopup() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        goForeground()
        update()
        return START_STICKY
    }

    private fun goForeground() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "Avisos de cámaras", NotificationManager.IMPORTANCE_MIN))
        }
        val open = android.app.PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL) else Notification.Builder(this)
        val n = b.setContentTitle("TV VMS: avisos activados")
            .setContentText("Te aviso de personas y vehículos aunque estés en otra app")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, n)
        }
    }

    /** Escucha solo mientras la app no está a la vista. */
    fun update() {
        if (visible) {
            stopHub()
            handler.post { removePopup() }
        } else if (hub == null) {
            startHub()
        }
    }

    private fun startHub() {
        val st = CameraStore(this)
        store = st
        DeviceNames.init(this)
        val cams = st.load()
        if (cams.isEmpty()) return
        val h = EventHub(
            onEvent = { ev ->
                if (store?.alertKinds?.contains(ev.kind.name) == true) handler.post { showPopup(ev) }
            },
            onThumb = { ev ->
                handler.post {
                    if (popupEv === ev) popupImg?.setImageBitmap(ev.thumb)
                }
            },
            onStatus = { _, _, _ -> }
        )
        hub = h
        Thread { h.start(cams) }.start()
    }

    private fun stopHub() {
        val h = hub ?: return
        hub = null
        Thread { h.stop() }.start()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun removePopup() {
        handler.removeCallbacks(hide)
        val v = popup ?: return
        popup = null
        popupImg = null
        popupEv = null
        try {
            (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(v)
        } catch (e: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    private fun showPopup(ev: CamEvent) {
        if (visible || !canOverlay(this)) return
        removePopup()
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        val bg = GradientDrawable()
        bg.setColor(Color.parseColor("#E6101419"))
        bg.cornerRadius = dp(14).toFloat()
        bg.setStroke(dp(3), ev.kind.color)
        root.background = bg
        root.setPadding(dp(8), dp(8), dp(8), dp(8))

        val img = ImageView(this)
        img.scaleType = ImageView.ScaleType.CENTER_CROP
        img.setBackgroundColor(Color.parseColor("#1B2027"))
        img.setImageBitmap(ev.thumb)
        root.addView(img, LinearLayout.LayoutParams(dp(320), dp(180)))

        val type = TextView(this)
        type.text = ev.type
        type.setTextColor(ev.kind.color)
        type.textSize = 18f
        type.typeface = Typeface.DEFAULT_BOLD
        type.setPadding(dp(4), dp(6), dp(4), 0)
        root.addView(type)
        val cam = TextView(this)
        cam.text = ev.camera.label
        cam.setTextColor(Color.WHITE)
        cam.textSize = 14f
        cam.setPadding(dp(4), 0, dp(4), 0)
        root.addView(cam)

        val type2 = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, type2,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.END
        lp.x = dp(24)
        lp.y = dp(24)
        try {
            (getSystemService(Context.WINDOW_SERVICE) as WindowManager).addView(root, lp)
        } catch (e: Exception) {
            return
        }
        popup = root
        popupImg = img
        popupEv = ev
        handler.postDelayed(hide, 8000L)
    }

    override fun onDestroy() {
        instance = null
        stopHub()
        removePopup()
        super.onDestroy()
    }
}
