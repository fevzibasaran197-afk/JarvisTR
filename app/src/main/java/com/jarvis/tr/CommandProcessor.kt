package com.jarvis.tr

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Locale

object CommandProcessor {

    var onCommandListener: ((command: String, reply: String) -> Unit)? = null

    private val appPackages = mapOf(
        "youtube" to "com.google.android.youtube",
        "whatsapp" to "com.whatsapp",
        "chrome" to "com.android.chrome",
        "instagram" to "com.instagram.android",
        "spotify" to "com.spotify.music",
        "haritalar" to "com.google.android.apps.maps",
        "maps" to "com.google.android.apps.maps"
    )

    fun process(context: Context, rawInput: String): String {
        val cleaned = rawInput
            .lowercase(Locale("tr", "TR"))
            .replace("hey jarvis", "")
            .replace("hey friday", "")
            .replace("jarvis", "")
            .replace("friday", "")
            .trim()

        if (cleaned.isEmpty()) {
            return notify(rawInput, "Dinliyorum efendim.")
        }

        val acc = JarvisAccessibilityService.instance

        // 1) "youtube aç arama yerine ... yaz"
        val searchRegex = Regex("""(youtube|chrome).*?(?:arama yerine|araya|ara)\s+(.+?)\s*(?:yaz|ara)?$""")
        val searchMatch = searchRegex.find(cleaned)
        if (searchMatch != null) {
            val appName = searchMatch.groupValues[1]
            val query = searchMatch.groupValues[2].trim()
            if (appName == "youtube") {
                launchApp(context, "com.google.android.youtube")
                if (acc != null) {
                    acc.openSearchAndType(query, delayMs = 1800L)
                    return notify(rawInput, "YouTube açılıyor ve arama yerine '$query' yazılıyor.")
                } else {
                    // Erişilebilirlik kapalıysa doğrudan YouTube arama intenti ile aç
                    val intent = Intent(Intent.ACTION_SEARCH).apply {
                        setPackage("com.google.android.youtube")
                        putExtra("query", query)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                    return notify(rawInput, "YouTube'da '$query' aranıyor.")
                }
            }
            if (appName == "chrome") {
                val url = "https://www.google.com/search?q=" + Uri.encode(query)
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return notify(rawInput, "Chrome'da '$query' aranıyor.")
            }
        }

        // 2) Uygulama açma ("whatsapp aç", "youtube aç" vb.)
        if (cleaned.endsWith("aç") || cleaned.endsWith("ac")) {
            val targetName = cleaned.removeSuffix("aç").removeSuffix("ac").trim()
            val pkg = appPackages.entries.firstOrNull { targetName.contains(it.key) }?.value
            if (pkg != null) {
                val ok = launchApp(context, pkg)
                return notify(
                    rawInput,
                    if (ok) "$targetName açılıyor." else "$targetName bulunamadı."
                )
            }
        }

        // 3) Doğrudan ekrana yazı yazma ("ekrana merhaba yaz" / "merhaba yaz")
        val typeRegex = Regex("""^(?:ekrana|arama yerine|yazı yerine)?\s*(.+?)\s+yaz$""")
        val typeMatch = typeRegex.find(cleaned)
        if (typeMatch != null) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            val textToType = typeMatch.groupValues[1].trim()
            val ok = acc.typeIntoFocusedOrFirstInput(textToType, submit = false)
            return notify(
                rawInput,
                if (ok) "'$textToType' yazıldı." else "Ekranda yazı yazılacak alan bulunamadı."
            )
        }

        // 4) Ekranda bir butona/metne tıklama ("abone ol tıkla")
        if (cleaned.endsWith("tıkla") || cleaned.endsWith("tikla") || cleaned.endsWith("bas")) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            val label = cleaned
                .removeSuffix("tıkla")
                .removeSuffix("tikla")
                .removeSuffix("bas")
                .trim()
            val ok = acc.clickByText(label)
            return notify(rawInput, if (ok) "'$label' tıklandı." else "'$label' ekranda bulunamadı.")
        }

        // 5) Sistem / Ekran Kontrolü
        if (cleaned.contains("geri git") || cleaned == "geri") {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            acc.goBack()
            return notify(rawInput, "Geri gidildi.")
        }
        if (cleaned.contains("ana ekran")) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            acc.goHome()
            return notify(rawInput, "Ana ekrana dönüldü.")
        }
        if (cleaned.contains("aşağı kaydır") || cleaned.contains("asagi kaydir")) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            acc.swipe(down = true)
            return notify(rawInput, "Aşağı kaydırıldı.")
        }
        if (cleaned.contains("yukarı kaydır") || cleaned.contains("yukari kaydir")) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            acc.swipe(down = false)
            return notify(rawInput, "Yukarı kaydırıldı.")
        }
        if (cleaned.contains("bildirimler")) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            acc.openNotifications()
            return notify(rawInput, "Bildirim paneli açıldı.")
        }
        if (cleaned.contains("son uygulamalar")) {
            if (acc == null) return notify(rawInput, "Erişilebilirlik izni kapalı.")
            acc.openRecents()
            return notify(rawInput, "Son uygulamalar açıldı.")
        }

        return notify(rawInput, "Bu komutu henüz anlamadım: $cleaned")
    }

    private fun launchApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }

    private fun notify(command: String, reply: String): String {
        onCommandListener?.invoke(command, reply)
        return reply
    }
}
