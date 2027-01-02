package com.nexuseye.pet

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var root: LinearLayout
    private val prefs by lazy { getSharedPreferences("nexus_eye", MODE_PRIVATE) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply { text = value; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD) }
    private fun button(label: String, action: () -> Unit, primary: Boolean = false) = TextView(this).apply {
        text = label; textSize = 15f; gravity = Gravity.CENTER; setTextColor(if (primary) Color.rgb(8,12,24) else Color.WHITE)
        setTypeface(null, Typeface.BOLD); setPadding(dp(16), dp(15), dp(16), dp(15))
        background = bg(if (primary) Color.rgb(0,235,230) else Color.rgb(31,35,55), 15)
        isClickable = true; isFocusable = true; setOnClickListener { action() }
    }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(17), dp(16), dp(17), dp(16))
        background = bg(Color.rgb(20,24,42), 20)
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) }
    }
    private fun addGap(parent: LinearLayout, h: Int = 10) { parent.addView(View(this), LinearLayout.LayoutParams(1, dp(h))) }
    private fun startOverlay() {
        if (Settings.canDrawOverlays(this)) startService(Intent(this, PetOverlayService::class.java).setAction(PetOverlayService.ACTION_SHOW))
        else Toast.makeText(this, "Сначала разреши отображение поверх приложений.", Toast.LENGTH_LONG).show()
    }
    private fun base(title: String, subtitle: String): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(18), dp(18), dp(22))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(7,10,23), Color.rgb(20,12,42), Color.rgb(8,19,34)))
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        setContentView(scroll)
        root.addView(text("N E X U S   E Y E", 12f, Color.rgb(0,235,230), true))
        addGap(root, 12)
        root.addView(text(title, 28f, Color.WHITE, true))
        addGap(root, 6)
        root.addView(text(subtitle, 14f, Color.rgb(177,190,211)))
        addGap(root, 20)
        return root
    }
    private fun showWelcome() {
        base("Привет. Я Нексус. ✦", "Твой маленький цифровой спутник. Давай познакомимся и настроим его вместе.")
        val c = card()
        c.gravity = Gravity.CENTER
        c.addView(text(" /\\_/\\\\", 38f, Color.rgb(0,235,230), true))
        c.addView(text("( •.• )", 28f, Color.WHITE, true))
        c.addView(text(" > ^ <", 20f, Color.rgb(255,70,190), true))
        addGap(c, 12)
        c.addView(text("Я могу жить поверх приложений, менять настроение и помогать через подключённый ИИ.", 14f, Color.rgb(205,214,232)))
        root.addView(c)
        root.addView(button("Начать настройку  →", { showSetup(0) }, true))
        addGap(root, 8)
        root.addView(text("Никакого скрытого прослушивания. Микрофон включается только по твоей команде.", 12f, Color.rgb(145,160,185)))
    }
    private fun showSetup(step: Int) {
        when (step) {
            0 -> {
                base("Сначала — питомец", "Выбери, где и как он будет появляться.")
                val c = card()
                c.addView(text("🐈  Живой неоновый кот", 20f, Color.WHITE, true))
                addGap(c, 8)
                c.addView(text("Его можно будет перетаскивать, он будет моргать, реагировать на касания и показывать эмоции.", 14f, Color.rgb(190,201,220)))
                root.addView(c)
                root.addView(button("Дальше", { showSetup(1) }, true))
            }
            1 -> {
                base("Разрешение для питомца", "Android просит включить его отдельно — это системное ограничение.")
                val c = card()
                c.addView(text("Отображение поверх приложений", 18f, Color.WHITE, true))
                addGap(c, 6)
                c.addView(text("Нужно, чтобы котик был виден, когда ты пользуешься другими приложениями. Разрешение можно отозвать в настройках Android.", 14f, Color.rgb(190,201,220)))
                root.addView(c)
                root.addView(button("Открыть разрешение", {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }, true))
                addGap(root, 8)
                root.addView(button("Я уже разрешил — дальше", { showSetup(2) }))
                addGap(root, 8)
                root.addView(button("Пропустить пока", { showSetup(2) }))
            }
            else -> {
                base("Выберем интеллект", "Подключение ИИ необязательно. Можно сначала пожить с питомцем.")
                val c = card()
                c.addView(text("🧠  Подключи своего ИИ", 19f, Color.WHITE, true))
                addGap(c, 7)
                c.addView(text("OpenAI, OpenRouter (Qwen, Kimi и сотни моделей), Groq или свой OpenAI-совместимый сервер. Для API обычно нужен собственный ключ; платные запросы оплачиваются провайдеру отдельно.", 14f, Color.rgb(190,201,220)))
                root.addView(c)
                root.addView(button("Настроить ИИ", { showProviders() }, true))
                addGap(root, 8)
                root.addView(button("Пока без ИИ — показать питомца", {
                    prefs.edit().putBoolean("onboarding_complete", true).apply()
                    showHome(); startOverlay()
                }))
            }
        }
    }
    private fun showHome() {
        base("Твой NEXUS", "Питомец, интеллект и быстрые настройки — в одном месте.")
        val pet = card()
        pet.gravity = Gravity.CENTER
        pet.addView(text(" /\\_/\\\\", 40f, Color.rgb(0,235,230), true))
        pet.addView(text("( •ᴗ• )", 28f, Color.WHITE, true))
        pet.addView(text("Я рядом. Нажми, чтобы показать или спрятать меня.", 13f, Color.rgb(180,195,215)))
        root.addView(pet)
        val overlay = card()
        overlay.addView(text("ПИТОМЕЦ", 12f, Color.rgb(0,235,230), true))
        addGap(overlay, 8)
        overlay.addView(button("Показать питомца", { startOverlay() }, true))
        addGap(overlay, 7)
        overlay.addView(button("Скрыть питомца", { startService(Intent(this, PetOverlayService::class.java).setAction(PetOverlayService.ACTION_HIDE)) }))
        addGap(overlay, 7)
        overlay.addView(button("Настроить внешний вид", { showAppearance() }))
        root.addView(overlay)
        val ai = card()
        ai.addView(text("ИИ-ПОДКЛЮЧЕНИЕ", 12f, Color.rgb(255,80,190), true))
        addGap(ai, 7)
        val provider = AiConnection.read(this)
        ai.addView(text(if (provider == null) "Провайдер пока не подключён" else "Выбран: ${provider.name} · ${provider.model}", 15f))
        addGap(ai, 8)
        ai.addView(button("Подключить / сменить ИИ", { showProviders() }, true))
        addGap(ai, 7)
        ai.addView(button("Открыть чат с ИИ", { showChat() }))
        root.addView(ai)
        val settings = card()
        settings.addView(text("НАСТРОЙКИ NEXUS", 12f, Color.rgb(0,235,230), true))
        addGap(settings, 8)
        settings.addView(button("Модули и функции", { showModules() }))
        addGap(settings, 7)
        settings.addView(button("Разрешения Android", { showPermissions() }))
        root.addView(settings)
        root.addView(text("NEXUS EYE · ранняя сборка. Некоторые системные функции требуют отдельных разрешений и ещё проходят проверку на устройстве.", 11f, Color.rgb(135,150,175)))
    }
    private fun showProviders() {
        base("Каталог интеллекта", "Одна лента моделей: выбирай конкретную модель, смотри её возможности и стоимость.")
        root.addView(button("Открыть полный каталог моделей", { showModelCatalog() }, true))
        addGap(root, 9)
        root.addView(button("Подключить свой OpenAI-совместимый сервер", {
            showProviderForm(AiConnection.Provider("Свой сервер", "", "", "Собственный endpoint и модель"))
        }))
        addGap(root, 9)
        root.addView(button("← Назад", { showHome() }))
    }

        private fun showProviderForm(p: AiConnection.Provider) {
        base("Настройка · ${p.name}", "Укажи ID модели из каталога. Проверь цену и лимиты перед запросами.")
        val endpoint = EditText(this).apply { setText(p.endpoint); hint = "API URL, например https://.../v1"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); background = bg(Color.rgb(31,35,55)); setPadding(dp(12),dp(12),dp(12),dp(12)) }
        val model = EditText(this).apply { setText(p.model); hint = "Название модели"; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); background = bg(Color.rgb(31,35,55)); setPadding(dp(12),dp(12),dp(12),dp(12)) }
        val key = EditText(this).apply { hint = "API key"; inputType = 129; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); background = bg(Color.rgb(31,35,55)); setPadding(dp(12),dp(12),dp(12),dp(12)) }
        listOf("API endpoint", "Модель", "Секретный API-ключ").forEachIndexed { i, label ->
            root.addView(text(label, 13f, Color.rgb(0,235,230), true)); addGap(root,5)
            root.addView(when(i){0->endpoint;1->model;else->key}, LinearLayout.LayoutParams(-1, dp(52)))
            addGap(root,12)
        }
        val info = text("Ключ шифруется Android Keystore. OpenRouter: только openrouter/free или ID с :free. Groq: только модель из Free Plan Limits. Не включай платные дополнения и не добавляй оплату.", 12f, Color.rgb(170,185,205))
        root.addView(info)
        addGap(root,16)
        root.addView(button("Сохранить подключение", {
            val e=endpoint.text.toString().trim().trimEnd('/')
            val m=model.text.toString().trim()
            val k=key.text.toString()
            if(e.isBlank() || m.isBlank() || k.isBlank()) {
                info.text="Заполни endpoint, модель и API-ключ."
            } else {
                val paid = p.name.startsWith("OpenRouter") && m != "openrouter/free" && !m.endsWith(":free")
                val saveConfig: (Boolean) -> Unit = { approved ->
                    try { AiConnection.save(this, AiConnection.Config(p.name,e,m,k,approved)); showHome() }
                    catch(ex:Exception) { info.text="Не удалось безопасно сохранить ключ: ${ex.message}" }
                }
                if (paid) AlertDialog.Builder(this)
                    .setTitle("Платная модель")
                    .setMessage("Модель может списывать деньги за каждый запрос. Проверь цены и лимиты. Продолжать можно только с разрешения владельца платёжного аккаунта и взрослого.")
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Подтверждаю") { _, _ -> saveConfig(true) }
                    .show()
                else saveConfig(false)
            }
        }, true))
        addGap(root,8)
        root.addView(button("Отмена", { showProviders() }))
    }

    private fun showAiGuide() { showModelCatalog() }

    private fun showModelCatalog() {
        base("Все модели · OpenRouter", "Каждая модель отдельной карточкой. Цены и характеристики загружаются из каталога провайдера.")
        val search = EditText(this).apply {
            hint = "Поиск по названию, ID или провайдеру"
            setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            background = bg(Color.rgb(31,35,55)); setPadding(dp(13),dp(12),dp(13),dp(12))
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(52)))
        addGap(root, 10)
        val status = text("Загружаю каталог моделей…", 13f, Color.rgb(170,185,205))
        root.addView(status)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)
        val models = mutableListOf<org.json.JSONObject>()
        fun render(query: String = "") {
            list.removeAllViews()
            val q = query.trim().lowercase()
            val filtered = models.filter {
                (it.optString("name") + " " + it.optString("id") + " " +
                    it.optJSONObject("architecture")?.optJSONArray("input_modalities").toString() + " " +
                    it.optJSONObject("architecture")?.optJSONArray("output_modalities").toString()).lowercase().contains(q)
            }
            status.text = "Найдено: ${filtered.size} · Загружено: ${models.size}"
            filtered.take(250).forEach { m ->
                val id = m.optString("id")
                val name = m.optString("name", id)
                val pricing = m.optJSONObject("pricing")
                fun perMillion(key: String): String {
                    val raw = pricing?.optString(key, "") ?: ""
                    val value = raw.toDoubleOrNull() ?: return "—"
                    val amount = value * 1_000_000.0
                    return if (amount == 0.0) "0 $" else String.format(java.util.Locale.US, "%.4f $", amount)
                }
                val context = m.optLong("context_length", 0L)
                val arch = m.optJSONObject("architecture")
                val inputModes = arch?.optJSONArray("input_modalities")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } } ?: "text"
                val outputModes = arch?.optJSONArray("output_modalities")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } } ?: "text"
                val card = card()
                card.addView(text(name, 16f, Color.WHITE, true))
                addGap(card, 4)
                card.addView(text(id, 11f, Color.rgb(0,235,230)))
                addGap(card, 6)
                card.addView(text("Вход / 1 млн токенов: ${perMillion("prompt")}   ·   Выход: ${perMillion("completion")}", 12f, Color.rgb(205,214,232)))
                card.addView(text("Контекст: ${if(context>0) String.format(java.util.Locale.US, "%,d", context) else "—"} · Ввод: $inputModes · Вывод: $outputModes", 11f, Color.rgb(165,180,205)))
                addGap(card, 8)
                card.addView(button("Выбрать эту модель", {
                    val description = "${name} · вход ${perMillion("prompt")} / 1M · выход ${perMillion("completion")} / 1M"
                    showProviderForm(AiConnection.Provider("OpenRouter", "https://openrouter.ai/api/v1", id, description))
                }, true))
                list.addView(card)
            }
            if(filtered.size>250) list.addView(text("Показаны первые 250 результатов. Уточни поиск, чтобы сузить список.",12f,Color.LTGRAY))
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString() ?: "") }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        worker.execute {
            try {
                val connection = java.net.URL("https://openrouter.ai/api/v1/models?output_modalities=all&limit=1000").openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 20000; connection.readTimeout = 45000
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val data = org.json.JSONObject(response).optJSONArray("data") ?: org.json.JSONArray()
                for(i in 0 until data.length()) models.add(data.getJSONObject(i))
                models.sortBy { it.optString("name").lowercase() }
                runOnUiThread { render(search.text.toString()) }
            } catch(ex: Exception) {
                runOnUiThread { status.text = "Не удалось загрузить каталог: ${ex.message}. Проверь интернет и повтори." }
            }
        }
        addGap(root, 12)
        root.addView(button("← Назад", { showProviders() }))
    }

        private fun showChat() {
        base("NEXUS · AI chat", "Сообщения отправляются выбранному API-провайдеру.")
        val config = AiConnection.read(this)
        if(config == null) {
            root.addView(text("Сначала подключи ИИ и добавь собственный API-ключ.", 15f, Color.WHITE))
            addGap(root,12); root.addView(button("Подключить ИИ", { showProviders() }, true)); return
        }
        root.addView(text("Провайдер: ${config.name} · ${config.model}", 12f, Color.rgb(0,235,230)))
        addGap(root,12)
        val conversation = TextView(this).apply { text = "Нексус: Привет! О чём поговорим?"; textSize=15f; setTextColor(Color.WHITE); setPadding(dp(14),dp(14),dp(14),dp(14)); background=bg(Color.rgb(20,24,42)) }
        root.addView(conversation, LinearLayout.LayoutParams(-1,-2))
        addGap(root,12)
        val input = EditText(this).apply { hint="Напиши сообщение..."; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); background=bg(Color.rgb(31,35,55)); setPadding(dp(12),dp(10),dp(12),dp(10)) }
        root.addView(input, LinearLayout.LayoutParams(-1,dp(54)))
        addGap(root,8)
        val send = button("Отправить", {}, true)
        send.setOnClickListener {
            val prompt=input.text.toString().trim()
            if(prompt.isEmpty()) return@setOnClickListener
            input.setText("")
            conversation.text = conversation.text.toString() + "\n\nТы: $prompt\n\nНексус думает…"
            send.isEnabled=false
            worker.execute {
                val answer=try { AiConnection.chat(config,prompt) } catch(e:Exception) { "Ошибка: ${e.message ?: "не удалось связаться с API"}" }
                runOnUiThread { conversation.text=conversation.text.toString().substringBeforeLast("\n\nНексус думает…")+"\n\nНексус: $answer"; send.isEnabled=true }
            }
        }
        root.addView(send)
        addGap(root,10)
        root.addView(button("Сменить провайдера", { showProviders() }))
        addGap(root,7)
        root.addView(button("← На главную", { showHome() }))
    }
    private fun showAppearance() {
        base("Внешний вид", "Настрой образ и реакции своего питомца.")
        PetTheme.presets.forEachIndexed { i,t -> root.addView(button("✦  ${t.name}", { PetTheme.save(this,i); startService(Intent(this,PetOverlayService::class.java).setAction(PetOverlayService.ACTION_REFRESH)) })) ; addGap(root,6) }
        root.addView(button("Сменить аксессуар", { startService(Intent(this,PetOverlayService::class.java).setAction(PetOverlayService.ACTION_ACCESSORY)) }))
        addGap(root,8); root.addView(button("← Назад", { showHome() }))
    }
    private fun showModules() {
        base("Модули", "Каждый модуль можно включать отдельно. Недоступные интеграции не выдаются за готовые.")
        val current=PetFeatures.load(this)
        val rows=listOf("live_reactions" to ("Живые реакции" to current.liveReactions),"hologram" to ("Голограмма" to current.hologram),"radial_menu" to ("Круговое меню" to current.radialMenu),"mood_system" to ("Настроение" to current.moodSystem),"mini_hud" to ("Mini-HUD · часы" to current.miniHud),"music_mode" to ("Музыка · MediaSession ещё не подключён" to current.musicMode),"teleportation" to ("Телепортация · требует доработки" to current.teleportation),"wardrobe" to ("Гардероб" to current.wardrobe),"voice_personality" to ("Голос · голосовой ввод ещё не подключён" to current.voicePersonality),"digital_room" to ("Цифровая комната · базовая сцена" to current.digitalRoom))
        rows.forEach { (key,pair) -> val sw=Switch(this).apply { text=pair.first;setTextColor(Color.WHITE);isChecked=pair.second;setOnCheckedChangeListener { _,v -> PetFeatures.set(this@MainActivity,key,v);startService(Intent(this@MainActivity,PetOverlayService::class.java).setAction(PetOverlayService.ACTION_REFRESH)) } };root.addView(sw);addGap(root,7) }
        root.addView(button("← Назад", { showHome() }))
    }
    private fun showPermissions() {
        base("Разрешения", "Включай только те возможности, которые действительно нужны.")
        root.addView(button("Отображение поверх приложений", { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName"))) }, true))
        addGap(root,8);root.addView(button("Уведомления приложения", { startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,packageName)) }))
        addGap(root,8);root.addView(button("← Назад", { showHome() }))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if(!prefs.getBoolean("onboarding_complete",false)) showWelcome() else showHome()
    }
    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }
}
