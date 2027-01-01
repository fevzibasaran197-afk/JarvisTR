package com.jarvis.tr

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "JarvisAccessibility"
        var instance: JarvisAccessibilityService? = null
            private set
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Log.i(TAG, "Jarvis Erişilebilirlik Servisi bağlandı.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // İstenirse gelecekte ekran değişim takibi buraya eklenebilir.
    }

    override fun onInterrupt() {
        Log.w(TAG, "Jarvis Erişilebilirlik Servisi kesildi.")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) instance = null
    }

    /**
     * Ekranda arama ikonunu bulup tıklar, ardından metin kutusuna yazar ve Enter/Ara aksiyonunu tetikler.
     */
    fun openSearchAndType(query: String, delayMs: Long = 1600L) {
        handler.postDelayed({
            val root = rootInActiveWindow ?: return@postDelayed

            // Önce doğrudan ekranda EditText varsa oraya yaz
            val existingInput = findEditableNode(root)
            if (existingInput != null) {
                setTextAndSubmit(existingInput, query)
                return@postDelayed
            }

            // Yoksa "Ara" / "Search" ikonunu bulup tıkla
            val searchBtn = findNodeByTextOrDesc(root, listOf("ara", "search", "arama"))
            if (searchBtn != null) {
                clickNodeOrParent(searchBtn)
                handler.postDelayed({
                    val newRoot = rootInActiveWindow ?: return@postDelayed
                    val inputNode = findEditableNode(newRoot)
                    if (inputNode != null) {
                        setTextAndSubmit(inputNode, query)
                    }
                }, 900L)
            }
        }, delayMs)
    }

    /**
     * Aktif ekrandaki ilk uygun yazı alanına metni yazar.
     */
    fun typeIntoFocusedOrFirstInput(text: String, submit: Boolean = false): Boolean {
        val root = rootInActiveWindow ?: return false
        val target = findEditableNode(root) ?: return false
        return setTextAndSubmit(target, text, submit)
    }

    private fun setTextAndSubmit(
        node: AccessibilityNodeInfo,
        text: String,
        submit: Boolean = true
    ): Boolean {
        node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        val args = Bundle()
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        val typed = node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)

        if (submit) {
            handler.postDelayed({
                // Android 11+ için IME Enter aksiyonu
                node.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)
            }, 350L)
        }
        return typed
    }

    /**
     * Ekranda verilen metni veya içerik açıklamasını barındıran elemana tıklar.
     */
    fun clickByText(label: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val node = findNodeByTextOrDesc(root, listOf(label.lowercase())) ?: return false
        return clickNodeOrParent(node)
    }

    /**
     * Ekranı yukarı veya aşağı kaydırır.
     */
    fun swipe(down: Boolean): Boolean {
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels / 2f
        val startY = if (down) metrics.heightPixels * 0.75f else metrics.heightPixels * 0.25f
        val endY = if (down) metrics.heightPixels * 0.25f else metrics.heightPixels * 0.75f

        val path = Path().apply {
            moveTo(x, startY)
            lineTo(x, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 350))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    fun goBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)
    fun goHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)
    fun openRecents(): Boolean = performGlobalAction(GLOBAL_ACTION_RECENTS)
    fun openNotifications(): Boolean = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)

    private fun clickNodeOrParent(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun findEditableNode(root: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        if (root == null) return null
        if (root.isEditable || root.className?.contains("EditText") == true) {
            return root
        }
        for (i in 0 until root.childCount) {
            val found = findEditableNode(root.getChild(i))
            if (found != null) return found
        }
        return null
    }

    private fun findNodeByTextOrDesc(
        root: AccessibilityNodeInfo?,
        keywords: List<String>
    ): AccessibilityNodeInfo? {
        if (root == null) return null
        val text = root.text?.toString()?.lowercase() ?: ""
        val desc = root.contentDescription?.toString()?.lowercase() ?: ""
        if (keywords.any { kw -> text.contains(kw) || desc.contains(kw) }) {
            return root
        }
        for (i in 0 until root.childCount) {
            val found = findNodeByTextOrDesc(root.getChild(i), keywords)
            if (found != null) return found
        }
        return null
    }
}
