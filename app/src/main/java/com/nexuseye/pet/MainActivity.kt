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
    private val prefs by lazy { getSharedPreferences("nexsus_vision", MODE_PRIVATE) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(color: Int, radius: Int = 18): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun tr(value: String): String { val l=prefs.getString("app_language","ru"); if(l=="ru") return value; val map=if(l=="de") mapOf("Язык приложения" to "App-Sprache","Модули и функции" to "Module & Funktionen","Разрешения Android" to "Android-Berechtigungen","Показать питомца" to "Begleiter anzeigen","Скрыть питомца" to "Begleiter ausblenden","Все модели · OpenRouter" to "Alle Modelle · OpenRouter","ФИЛЬТРЫ КАТАЛОГА" to "KATALOGFILTER","Популярность (7 дней)" to "Beliebtheit (7 Tage)","Только популярные" to "Nur beliebte","Интересные возможности" to "Besondere Funktionen","Вызов инструментов" to "Tool-Aufrufe","Большой контекст (128K+)" to "Großer Kontext (128K+)","Новые за 30 дней" to "Neu in 30 Tagen","Мультимодальные" to "Multimodal","Сохранить язык" to "Sprache speichern","Русский" to "Russisch","← Назад" to "← Zurück") else mapOf("Язык приложения" to "App language","Модули и функции" to "Modules & features","Разрешения Android" to "Android permissions","Показать питомца" to "Show pet","Скрыть питомца" to "Hide pet","Все модели · OpenRouter" to "All models · OpenRouter","ФИЛЬТРЫ КАТАЛОГА" to "CATALOG FILTERS","Популярность (7 дней)" to "Popularity (7 days)","Только популярные" to "Popular only","Интересные возможности" to "Special capabilities","Вызов инструментов" to "Tool calling","Большой контекст (128K+)" to "Long context (128K+)","Новые за 30 дней" to "Added in 30 days","Мультимодальные" to "Multimodal","Сохранить язык" to "Save language","Русский" to "Russian","← Назад" to "← Back"); return map[value] ?: value }
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) = TextView(this).apply { text = tr(value); textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD) }
    private fun button(label: String, action: () -> Unit, primary: Boolean = false) = TextView(this).apply {
        text = tr(label); textSize = 15f; gravity = Gravity.CENTER; setTextColor(if (primary) Color.rgb(8,12,24) else Color.WHITE)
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
        settings.addView(button("Каталог информации", { showInformationCatalog() }))
        addGap(settings, 7)
        settings.addView(button("Язык приложения", { showLanguageSettings() }))
        addGap(settings, 7)
        settings.addView(button("Разрешения Android", { showPermissions() }))
        root.addView(settings)
        root.addView(text("NEXSUS VISION · ранняя сборка. Некоторые системные функции требуют отдельных разрешений и ещё проходят проверку на устройстве.", 11f, Color.rgb(135,150,175)))
    }
    private fun showLanguageSettings() {
        base("Язык приложения", "Выбери язык. Выбор сохраняется на устройстве.")
        val codes=listOf("ru","en","de"); val spinner=Spinner(this)
        spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("Русский","English","Deutsch"))
        spinner.setSelection(codes.indexOf(prefs.getString("app_language","ru")).coerceAtLeast(0))
        root.addView(spinner,LinearLayout.LayoutParams(-1,dp(52))); addGap(root,12)
        root.addView(button("Сохранить язык",{prefs.edit().putString("app_language",codes[spinner.selectedItemPosition]).apply();showHome()},true))
        addGap(root,8); root.addView(button("← Назад",{showHome()}))
    }

    private fun showProviders() {
        base("Каталог интеллекта", "Одна лента моделей: выбирай конкретную модель, смотри её возможности и стоимость.")
        root.addView(button("Открыть полный каталог моделей", { showModelCatalog() }, true))
        addGap(root, 8)
        root.addView(button("Открыть каталог информации", { showInformationCatalog() }))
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
        val info = text(if(p.name == "Свой сервер") "Endpoint — базовый адрес API, обычно заканчивается на /v1. Модель — точный ID, который знает сервер. API-ключ — пароль доступа; оставь пустым, если авторизация не нужна. Запрос отправляется на /chat/completions." else "Endpoint — адрес API провайдера. Модель — её точный ID. API-ключ — секрет для доступа и хранится зашифрованным Android Keystore.", 12f, Color.rgb(170,185,205))
        root.addView(info)
        addGap(root,16)
        root.addView(button("Сохранить подключение", {
            val e=endpoint.text.toString().trim().trimEnd('/')
            val m=model.text.toString().trim()
            val k=key.text.toString()
            if(e.isBlank() || m.isBlank() || (k.isBlank() && p.name != "Свой сервер")) {
                info.text=if(p.name == "Свой сервер") "Заполни адрес сервера и ID модели. API-ключ можно оставить пустым, если сервер не требует авторизацию." else "Заполни endpoint, модель и API-ключ."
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
        base("Все модели · OpenRouter", "Ищи модель и отбирай её по цене, контексту и возможностям.")
        val search = EditText(this).apply {
            hint = "Название, ID или провайдер"
            setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            background = bg(Color.rgb(31,35,55)); setPadding(dp(13),dp(12),dp(13),dp(12))
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(50)))
        addGap(root, 6)
        root.addView(button("Очистить поиск  ×", { search.setText("") }))
        addGap(root, 10)

        val filters = card()
        filters.addView(text("ФИЛЬТРЫ КАТАЛОГА", 13f, Color.rgb(0,235,230), true))
        addGap(filters, 5)
        filters.addView(text("Цена указана в долларах за 1 миллион токенов. Пустое поле — без ограничения.", 11f, Color.rgb(165,180,205)))
        fun numberField(hintText: String): EditText = EditText(this).apply {
            hint = hintText; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            background = bg(Color.rgb(31,35,55)); setPadding(dp(11),dp(8),dp(11),dp(8))
        }
        val maxInput = numberField("Макс. цена входа, $ / 1M")
        val maxOutput = numberField("Макс. цена выхода, $ / 1M")
        val minContext = numberField("Мин. контекст, токенов")
        listOf(maxInput, maxOutput, minContext).forEach { field ->
            addGap(filters, 7); filters.addView(field, LinearLayout.LayoutParams(-1, dp(47)))
        }

        val freeOnly = CheckBox(this).apply {
            text = "Только бесплатные модели"; setTextColor(Color.WHITE)
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.rgb(0,235,230))
        }
        addGap(filters, 5); filters.addView(freeOnly)
        filters.addView(text("Интересные возможности",12f,Color.rgb(190,205,225),true))
        val special=Spinner(this)
        special.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("Любые","Reasoning","Вызов инструментов","Большой контекст (128K+)","Новые за 30 дней","Мультимодальные").map{tr(it)})
        filters.addView(special,LinearLayout.LayoutParams(-1,dp(48)))
        filters.addView(text("Тип возможностей", 12f, Color.rgb(190,205,225), true))
        val modality = Spinner(this)
        modality.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Любые", "Текст", "Изображения", "Аудио", "Видео"))
        filters.addView(modality, LinearLayout.LayoutParams(-1, dp(48)))
        filters.addView(text("Сортировать по", 12f, Color.rgb(190,205,225), true))
        val sort = Spinner(this)
        sort.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Названию", "Цене входа · дешевле", "Цене выхода · дешевле", "Контекст · больше", "Популярности").map{tr(it)})
        filters.addView(sort, LinearLayout.LayoutParams(-1, dp(48)))
        val popularityLabel = text("Период популярности", 12f, Color.rgb(190,205,225), true)
        val popularityPeriod = Spinner(this)
        popularityPeriod.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("7 дней", "30 дней", "90 дней", "365 дней", "За всё время").map{tr(it)})
        filters.addView(popularityLabel)
        filters.addView(popularityPeriod, LinearLayout.LayoutParams(-1, dp(48)))
        popularityLabel.visibility = View.GONE
        popularityPeriod.visibility = View.GONE
        lateinit var filtersToggle: TextView
        filtersToggle=button("Свернуть фильтры  ▴", {
            filters.visibility=if(filters.visibility==View.VISIBLE) View.GONE else View.VISIBLE
            filtersToggle.text=if(filters.visibility==View.VISIBLE) "Свернуть фильтры  ▴" else "Показать фильтры  ▾"
        })
        root.addView(filtersToggle)
        addGap(root, 5)
        root.addView(filters)
        addGap(root, 6)
        root.addView(button("Сбросить все фильтры", { search.setText(""); maxInput.setText(""); maxOutput.setText(""); minContext.setText(""); freeOnly.isChecked=false; special.setSelection(0); modality.setSelection(0); sort.setSelection(0); popularityPeriod.setSelection(0); popularityLabel.visibility=View.GONE; popularityPeriod.visibility=View.GONE }))
        addGap(root, 8)

        val explain = card()
        explain.addView(text("Как читать характеристики", 14f, Color.WHITE, true))
        addGap(explain, 5)
        explain.addView(text(
            "• Вход — цена за токены твоего сообщения и переданного контекста.\n" +
            "• Выход — цена за токены ответа модели.\n" +
            "• Контекст — объём текста, который модель учитывает за один запрос; это не память навсегда.\n" +
            "• Ввод/вывод — поддерживаемые форматы: текст, изображения, аудио или видео.\n" +
            "• Бесплатно — нулевая цена модели; лимиты провайдера всё равно действуют.\n" +
            "• ID — техническое имя модели для API.",
            12f, Color.rgb(175,190,212)))
        root.addView(explain)
        addGap(root, 8)
        val limits = card()
        limits.addView(text("Лимиты OpenRouter", 14f, Color.WHITE, true))
        addGap(limits, 4)
        limits.addView(text(
            "Для бесплатных вариантов с окончанием :free сейчас действует общий лимит 20 запросов в минуту и 50 в день. Дневной лимит может быть 1 000 после покупки кредитов на сумму от $10. Это лимит аккаунта, а не конкретной модели. У отдельных моделей и провайдеров могут быть дополнительные ограничения. Платные модели обычно ограничиваются правилами провайдера и балансом/бюджетом аккаунта. Точные актуальные цифры смотри в официальной документации.",
            11f, Color.rgb(175,190,212)))
        limits.addView(button("Официально: лимиты и ошибки 402/429", {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openrouter.ai/docs/api_reference/limits")))
        }))
        root.addView(limits)

        val status = text("Загружаю каталог моделей…", 13f, Color.rgb(170,185,205))
        root.addView(status)
        val models = mutableListOf<org.json.JSONObject>()
        val popularity=mutableMapOf<String,Long>(); val popularIds=mutableSetOf<String>()
        val compareSelected = linkedMapOf<String, org.json.JSONObject>()
        val rankingStatus=text("Популярность загружается автоматически через подключение OpenRouter.",11f,Color.rgb(165,180,205)); root.addView(rankingStatus)
        lateinit var renderCallback: () -> Unit
        addGap(root,5)
        root.addView(button("↻  Обновить популярность", {
            if(sort.selectedItemPosition==4) {
                rankingStatus.text="Обновляю популярность…"
                loadPopularity(popularityPeriod.selectedItemPosition,rankingStatus,popularity,popularIds,models,renderCallback)
            } else rankingStatus.text="Сначала выбери «Популярности» в поле «Сортировать по»."
        }))
        addGap(root,5)
        val compareButton=button("⚖  СРАВНИТЬ МОДЕЛИ  ·  0/4", { showComparison(compareSelected.values.toList()) }, true)
        root.addView(compareButton)
        addGap(root,6)
        root.addView(text("Отметь галочкой минимум две модели ниже — они появятся в сравнении.",11f,Color.rgb(165,180,205)))
        addGap(root,8)
        root.addView(button("Объяснение суффиксов и источники оценок", { showModelReferenceGuide() }))
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list)

        fun price(m: org.json.JSONObject, key: String): Double? =
            m.optJSONObject("pricing")?.optString(key)?.toDoubleOrNull()?.times(1_000_000.0)
        fun money(v: Double?): String = if (v == null) "нет данных" else String.format(java.util.Locale.US, "%.4f $", v)
        fun arrayText(obj: org.json.JSONObject?, key: String): String =
            obj?.optJSONArray(key)?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } } ?: "не указано"

        lateinit var modelDetailsDialog: AlertDialog
        fun showModelDetails(m: org.json.JSONObject) {
            val id = m.optString("id")
            val name = m.optString("name", id)
            val description = m.optString("description", "").ifBlank { "Поставщик не добавил описание этой модели в каталог." }
            val arch = m.optJSONObject("architecture")
            val input = arrayText(arch, "input_modalities")
            val output = arrayText(arch, "output_modalities")
            val context = m.optLong("context_length", 0L)
            val top = m.optJSONObject("top_provider")
            val maxOutputTokens = top?.optLong("max_completion_tokens", 0L) ?: 0L
            val requestLimits = m.optJSONObject("per_request_limits")
            val supported = m.optJSONArray("supported_parameters")
            val toolSupport = supported?.toString()?.contains("tools") == true
            val free = (price(m,"prompt") ?: -1.0) == 0.0 && (price(m,"completion") ?: -1.0) == 0.0
            val reviewText = buildString {
                append("Профессиональный разбор характеристик: ")
                append(if (context >= 128000L) "большой контекст удобен для длинных документов и многошаговых задач. " else "контекст стоит проверить на реальной длине ваших запросов. ")
                append(if (toolSupport) "Заявлена поддержка инструментов — полезно для агентов и автоматизации. " else "Вызов инструментов в метаданных не заявлен. ")
                append(if (input.contains("image")) "Есть визуальный ввод. " else "Модель ориентирована на текстовый ввод по опубликованным данным. ")
                append(if (free) "Каталожная цена входа и выхода нулевая, но квоты и доступность могут меняться." else "Оцените полную стоимость на типичных запросах, включая длинные ответы.")
            }
            val pros = mutableListOf<String>()
            val cons = mutableListOf<String>()
            if (context >= 128000L) pros.add("Большой контекст: до ${String.format(java.util.Locale.US, "%,d", context)} токенов по каталогу.")
            if (input.contains("image")) pros.add("Принимает изображения.")
            if (input.contains("audio") || output.contains("audio")) pros.add("Есть поддержка аудио.")
            if (input.contains("video") || output.contains("video")) pros.add("Есть поддержка видео.")
            if (toolSupport) pros.add("В каталоге заявлена поддержка вызова инструментов.")
            if (free) pros.add("Нулевая цена входа и выхода в каталоге.")
            if (pros.isEmpty()) pros.add("Подходит для тестирования текстовых запросов; проверь качество на своих задачах.")
            if (context in 1L..32000L) cons.add("Контекст сравнительно небольшой: ${context} токенов.")
            if (!input.contains("image")) cons.add("Приём изображений не заявлен.")
            if (!toolSupport) cons.add("Поддержка tools/function calling не указана.")
            if (!free && (price(m,"prompt") != null || price(m,"completion") != null)) cons.add("Модель платная: стоимость зависит от длины запроса и ответа.")
            if (requestLimits == null) cons.add("Точные лимиты запросов для этой модели не раскрыты в общей карточке каталога.")
            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(20),dp(16),dp(20),dp(12))
                background = bg(Color.rgb(14,18,34),18)
            }
            details.addView(text(name,20f,Color.WHITE,true)); addGap(details,3)
            details.addView(text(id,11f,Color.rgb(0,235,230))); addGap(details,10)
            details.addView(text("Описание модели",12f,Color.WHITE,true)); addGap(details,2)
            details.addView(text(description,11f,Color.rgb(205,214,232))); addGap(details,7)
            details.addView(text("Экспертный анализ · по характеристикам",12f,Color.rgb(80,230,180),true))
            details.addView(text(reviewText,11f,Color.rgb(205,214,232)))
            details.addView(text("Оценка сообщества рассчитывается по объёму использования OpenRouter, если для модели есть публичная статистика. Это не звёздные отзывы и не оценка качества.",10f,Color.rgb(150,165,190)))
            addGap(details,8)
            details.addView(text("Плюсы по данным каталога",12f,Color.rgb(80,230,180),true))
            pros.forEach { details.addView(text("＋ $it",12f,Color.rgb(190,220,210))) }
            addGap(details,8)
            details.addView(text("Минусы и ограничения",12f,Color.rgb(255,190,110),true))
            cons.forEach { details.addView(text("− $it",12f,Color.rgb(220,205,185))) }
            addGap(details,10)
            details.addView(text("Характеристики",12f,Color.WHITE,true)); addGap(details,3)
            details.addView(text(
                "Цена входа: ${money(price(m,"prompt"))} / 1M токенов\n" +
                "Цена выхода: ${money(price(m,"completion"))} / 1M токенов\n" +
                "Контекст: ${if(context>0) String.format(java.util.Locale.US, "%,d",context) else "не указан"}\n" +
                "Максимум выходных токенов у провайдера: ${if(maxOutputTokens>0) String.format(java.util.Locale.US, "%,d",maxOutputTokens) else "не указан"}\n" +
                "Ввод: $input\nВывод: $output\n" +
                "Инструменты: ${if(toolSupport) "поддержка заявлена" else "не указано"}\n" +
                "Ограничения на запрос: ${requestLimits?.toString() ?: "не опубликованы в каталоге"}\n" +
                "Бесплатная модель: ${if(free) "да, но есть квоты и лимиты" else "нет"}",
                12f,Color.rgb(175,190,212)))
            addGap(details,10)
            details.addView(button("Подробная страница модели ↗", {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openrouter.ai/$id")))
            }))
            addGap(details,6)
            addGap(details,8)
            details.addView(text("Оценки пользователей и независимые тесты",12f,Color.WHITE,true))
            val sourceSpinner=Spinner(this)
            sourceSpinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("Artificial Analysis · тесты, скорость и цена","Arena · слепые оценки людей","LiveBench · обновляемые тесты","Hugging Face · карточка и обсуждения","Reddit · обсуждения пользователей"))
            details.addView(sourceSpinner,LinearLayout.LayoutParams(-1,dp(48)))
            details.addView(button("Открыть выбранный источник ↗", {
                val query=java.net.URLEncoder.encode(name+" "+id,"UTF-8")
                val url=when(sourceSpinner.selectedItemPosition){
                    0 -> "https://www.google.com/search?q="+java.net.URLEncoder.encode("site:artificialanalysis.ai/models "+name,"UTF-8")
                    1 -> "https://www.google.com/search?q="+java.net.URLEncoder.encode("site:arena.ai "+name+" leaderboard","UTF-8")
                    2 -> "https://www.google.com/search?q="+java.net.URLEncoder.encode("site:livebench.ai "+name,"UTF-8")
                    3 -> "https://huggingface.co/models?search="+java.net.URLEncoder.encode(id.substringBefore('/'),"UTF-8")
                    else -> "https://www.reddit.com/search/?q="+query
                }
                startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))
            }))
            addGap(details,6)
            details.addView(button("Документация по лимитам ↗", {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openrouter.ai/docs/api_reference/limits")))
            }))
            addGap(details,6)
            details.addView(button("Выбрать эту модель", {
                val descriptionText = "$name · вход ${money(price(m,"prompt"))} / 1M · выход ${money(price(m,"completion"))} / 1M"
                modelDetailsDialog.dismiss()
                showProviderForm(AiConnection.Provider("OpenRouter", "https://openrouter.ai/api/v1", id, descriptionText))
            }, true))
            val scroll = ScrollView(this).apply { addView(details) }
            modelDetailsDialog = AlertDialog.Builder(this).setView(scroll).setNegativeButton("Закрыть", null).create()
            modelDetailsDialog.show()
        }

        fun render() {
            list.removeAllViews()
            val q = search.text.toString().trim().lowercase()
            val inputLimit = maxInput.text.toString().toDoubleOrNull()
            val outputLimit = maxOutput.text.toString().toDoubleOrNull()
            val contextLimit = minContext.text.toString().toLongOrNull() ?: 0L
            val wanted = when (modality.selectedItemPosition) { 1 -> "text"; 2 -> "image"; 3 -> "audio"; 4 -> "video"; else -> "" }
            val filtered = models.filter { m ->
                val arch = m.optJSONObject("architecture")
                val inputs = arch?.optJSONArray("input_modalities")
                val outputs = arch?.optJSONArray("output_modalities")
                val searchable = (m.optString("name") + " " + m.optString("id") + " " + m.optString("description") + " " + inputs.toString() + " " + outputs.toString()).lowercase()
                val inPrice = price(m, "prompt")
                val outPrice = price(m, "completion")
                val isFree = (inPrice ?: -1.0) == 0.0 && (outPrice ?: -1.0) == 0.0
                val hasMode = wanted.isEmpty() || inputs?.toString()?.contains(wanted) == true || outputs?.toString()?.contains(wanted) == true
                val sp=m.optJSONArray("supported_parameters")?.toString()?.lowercase() ?: ""
                val specialOk=when(special.selectedItemPosition){1->sp.contains("reasoning");2->sp.contains("tools");3->m.optLong("context_length",0L)>=128000L;4->m.optLong("created",0L)>=System.currentTimeMillis()/1000L-30L*86400L;5->inputs?.toString()?.let{it.contains("image")||it.contains("audio")||it.contains("video")}==true;else->true}
                searchable.contains(q) && hasMode && specialOk &&
                    (inputLimit == null || (inPrice != null && inPrice <= inputLimit)) &&
                    (outputLimit == null || (outPrice != null && outPrice <= outputLimit)) &&
                    (contextLimit <= 0L || m.optLong("context_length",0L) >= contextLimit) &&
                    (!freeOnly.isChecked || isFree)
            }.toMutableList()
            when(sort.selectedItemPosition) {
                1 -> filtered.sortBy { price(it,"prompt") ?: Double.MAX_VALUE }
                2 -> filtered.sortBy { price(it,"completion") ?: Double.MAX_VALUE }
                3 -> filtered.sortByDescending { it.optLong("context_length",0L) }
                4 -> filtered.sortWith(Comparator { a, b ->
                    val aId = a.optString("id").trim().lowercase()
                    val bId = b.optString("id").trim().lowercase()
                    val aSlug = a.optString("canonical_slug").trim().lowercase()
                    val bSlug = b.optString("canonical_slug").trim().lowercase()
                    val aUsage = maxOf(popularity[aId] ?: 0L, popularity[aSlug] ?: 0L)
                    val bUsage = maxOf(popularity[bId] ?: 0L, popularity[bSlug] ?: 0L)
                    bUsage.compareTo(aUsage)
                })
                else -> filtered.sortBy { it.optString("name").lowercase() }
            }
            status.text = "Найдено: ${filtered.size} · В каталоге: ${models.size}"
            filtered.take(250).forEach { m ->
                val id = m.optString("id")
                val name = m.optString("name",id)
                val context = m.optLong("context_length",0L)
                val arch = m.optJSONObject("architecture")
                val tools = m.optJSONArray("supported_parameters")?.toString()?.contains("tools") == true
                val modelCard = card()
                val compareCheck=CheckBox(this).apply {
                    text="Добавить в сравнение"; setTextColor(Color.rgb(175,190,212))
                    isChecked=compareSelected.containsKey(id)
                    buttonTintList=android.content.res.ColorStateList.valueOf(Color.rgb(0,235,230))
                    setOnCheckedChangeListener { _, checked ->
                        if(checked && compareSelected.size>=4){isChecked=false;Toast.makeText(this@MainActivity,"Можно сравнить максимум 4 модели.",Toast.LENGTH_SHORT).show()}
                        else {if(checked) compareSelected[id]=m else compareSelected.remove(id);compareButtonTextUpdate(compareButton,compareSelected.size)}
                    }
                }
                modelCard.addView(compareCheck)
                modelCard.addView(text(name,16f,Color.WHITE,true)); addGap(modelCard,3)
                modelCard.addView(text(id,11f,Color.rgb(0,235,230))); addGap(modelCard,6)
                modelCard.addView(text("Вход: ${money(price(m,"prompt"))} / 1M   ·   Выход: ${money(price(m,"completion"))} / 1M",12f,Color.rgb(205,214,232)))
                modelCard.addView(text("Контекст ${if(context>0) String.format(java.util.Locale.US,"%,d",context) else "—"} · Tools ${if(tools) "да" else "—"}",10f,Color.rgb(165,180,205)))
                val rankValue=maxOf(popularity[id.trim().lowercase()] ?: 0L, popularity[m.optString("canonical_slug").trim().lowercase()] ?: 0L)
                if(rankValue>0L) {
                    val rankLabel=when {
                        rankValue>=1_000_000_000L -> String.format(java.util.Locale.US,"%.2f млрд токенов",rankValue/1_000_000_000.0)
                        rankValue>=1_000_000L -> String.format(java.util.Locale.US,"%.2f млн токенов",rankValue/1_000_000.0)
                        rankValue>=1_000L -> String.format(java.util.Locale.US,"%.1f тыс. токенов",rankValue/1_000.0)
                        else -> "$rankValue токенов"
                    }
                    modelCard.addView(text("🔥 Использование OpenRouter · $rankLabel",10f,Color.rgb(80,230,180),true))
                    val maxUsage=popularity.values.maxOrNull() ?: rankValue
                    val communityScore=if(maxUsage>0L) (1.0+4.0*kotlin.math.ln(1.0+rankValue.toDouble())/kotlin.math.ln(1.0+maxUsage.toDouble())).coerceIn(1.0,5.0) else 0.0
                    modelCard.addView(text("Оценка сообщества · " + String.format(java.util.Locale.US,"%.1f",communityScore) + "/5 · по использованию",10f,Color.rgb(180,195,220)))
                } else {
                    modelCard.addView(text("Оценка сообщества · нет публичных данных",10f,Color.rgb(165,180,205)))
                }
                addGap(modelCard,7)
                modelCard.addView(button("Подробнее о модели", { showModelDetails(m) }))
                modelCard.addView(button("Выбрать модель", {
                    val descriptionText = "$name · вход ${money(price(m,"prompt"))} / 1M · выход ${money(price(m,"completion"))} / 1M"
                    showProviderForm(AiConnection.Provider("OpenRouter","https://openrouter.ai/api/v1",id,descriptionText))
                },true))
                list.addView(modelCard)
            }
            if(filtered.size>250) list.addView(text("Показаны первые 250 результатов. Уточни фильтры.",12f,Color.LTGRAY))
        }

        renderCallback = { render() }

        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        search.addTextChangedListener(watcher)
        listOf(maxInput,maxOutput,minContext).forEach { it.addTextChangedListener(watcher) }
        freeOnly.setOnCheckedChangeListener { _, _ -> render() }

        special.onItemSelectedListener=object:android.widget.AdapterView.OnItemSelectedListener { override fun onNothingSelected(parent:android.widget.AdapterView<*>?){}; override fun onItemSelected(parent:android.widget.AdapterView<*>?,view:View?,position:Int,id:Long){render()} }
        modality.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) { render() }
        }
        sort.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val showPopularity=position==4
                popularityLabel.visibility=if(showPopularity) View.VISIBLE else View.GONE
                popularityPeriod.visibility=if(showPopularity) View.VISIBLE else View.GONE
                if(showPopularity) {
                    val p=popularityPeriod.selectedItemPosition
                    rankingStatus.text=if(p==4) "Загружаю популярность за всё время…" else "Загружаю популярность за ${intArrayOf(7,30,90,365)[p]} дней…"
                    loadPopularity(p,rankingStatus,popularity,popularIds,models,renderCallback)
                } else {
                    synchronized(popularity) { popularity.clear(); popularIds.clear() }
                    rankingStatus.text="Выбери сортировку «Популярности», чтобы загрузить рейтинг."
                    render()
                }
            }
        }
        popularityPeriod.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                if(sort.selectedItemPosition==4) {
                    rankingStatus.text=if(position==4) "Загружаю популярность за всё время…" else "Загружаю популярность за ${intArrayOf(7,30,90,365)[position]} дней…"
                    loadPopularity(position,rankingStatus,popularity,popularIds,models,renderCallback)
                }
            }
        }
        worker.execute {
            try {
                val connection = java.net.URL("https://openrouter.ai/api/v1/models?output_modalities=all&limit=1000").openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 20000; connection.readTimeout = 45000
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val data = org.json.JSONObject(response).optJSONArray("data") ?: org.json.JSONArray()
                for(i in 0 until data.length()) models.add(data.getJSONObject(i))
                runOnUiThread { render() }
            } catch(ex: Exception) {
                runOnUiThread { status.text = "Не удалось загрузить каталог: ${ex.message}. Проверь интернет и повтори." }
            }
        }
        addGap(root,12)
        root.addView(button("← Назад", { showProviders() }))
    }
        private fun compareButtonTextUpdate(button: TextView, count: Int) { button.text=tr("Сравнить выбранные модели")+" ($count/4)" }

    private fun showComparison(selected: List<org.json.JSONObject>) {
        if(selected.size<2){AlertDialog.Builder(this).setMessage("Выбери минимум две модели, максимум четыре.").setPositiveButton("ОК",null).show();return}
        base("Сравнение моделей","Сопоставление опубликованных характеристик OpenRouter. Значения скорости и качества не выдумываются.")
        val columns=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        fun line(label:String, value:(org.json.JSONObject)->String){
            val row=card(); row.addView(text(label,13f,Color.rgb(0,235,230),true))
            selected.forEach{m->row.addView(text(m.optString("name",m.optString("id")),12f,Color.WHITE,true));row.addView(text(value(m),12f,Color.rgb(195,207,225)))}
            columns.addView(row)
        }
        line("ID"){it.optString("id")}
        line("Контекст"){it.optLong("context_length").toString()+" токенов"}
        line("Цена входа / 1M"){it.optJSONObject("pricing")?.optString("prompt")?.toDoubleOrNull()?.times(1_000_000)?.let{v->String.format(java.util.Locale.US,"%.4f $",v)}?:"нет данных"}
        line("Цена выхода / 1M"){it.optJSONObject("pricing")?.optString("completion")?.toDoubleOrNull()?.times(1_000_000)?.let{v->String.format(java.util.Locale.US,"%.4f $",v)}?:"нет данных"}
        line("Форматы ввода"){it.optJSONObject("architecture")?.optJSONArray("input_modalities")?.toString()?:"—"}
        line("Форматы вывода"){it.optJSONObject("architecture")?.optJSONArray("output_modalities")?.toString()?:"—"}
        line("Инструменты"){if(it.optJSONArray("supported_parameters")?.toString()?.contains("tools")==true)"Заявлены" else "Не указаны"}
        line("Макс. выход"){it.optJSONObject("top_provider")?.optLong("max_completion_tokens")?.takeIf{n->n>0}?.toString()?:"Не указан"}
        root.addView(columns)
        root.addView(button("Открыть источник OpenRouter ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://openrouter.ai/models")))}))
        addGap(root,8);root.addView(button("← К каталогу",{showModelCatalog()}))
    }

    private fun showInformationCatalog() {
        base("Каталог информации", "Отдельный справочник по моделям, рейтингам, ценам и возможностям ИИ.")
        fun section(title:String, body:String, links:List<Pair<String,String>> = emptyList()) {
            val item=card()
            item.addView(text(title,16f,Color.WHITE,true)); addGap(item,6)
            item.addView(text(body,12f,Color.rgb(195,207,225)))
            links.forEach { (label,url) ->
                addGap(item,5)
                item.addView(button("$label ↗", { startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url))) }))
            }
            root.addView(item)
        }
        section("Как выбирать модель",
            "Смотри на задачу, цену входа и выхода, размер контекста, форматы ввода/вывода и поддержку инструментов. Большой контекст не означает автоматически высокое качество.")
        section("Цена и бесплатный доступ",
            "Цена обычно указана за 1 миллион входных и выходных токенов. Нулевая цена в каталоге не гарантирует постоянную доступность: действуют квоты OpenRouter и ограничения конкретного провайдера.",
            listOf("Цены OpenRouter" to "https://openrouter.ai/pricing","Лимиты и ошибки API" to "https://openrouter.ai/docs/api_reference/limits"))
        section("Популярность и рейтинг",
            "Рейтинг OpenRouter измеряет объём обработанных токенов, а не качество, точность или скорость. API возвращает только 50 самых используемых публичных моделей на каждый день плюс общую строку other. Модель вне ежедневного топ‑50 может не попасть в статистику. Варианты :free и другие варианты учитываются отдельно.",
            listOf("Рейтинг OpenRouter" to "https://openrouter.ai/rankings","Документация Rankings API" to "https://openrouter.ai/docs/cookbook/administration/data-api"))
        section("Контекст и модальности",
            "Контекст — максимальный объём информации в одном запросе, а не постоянная память. Модальности показывают, какие типы данных модель принимает и выдаёт: текст, изображения, аудио или видео. Поддержка зависит от конкретного маршрута провайдера.")
        section("Инструменты и агенты",
            "Поддержка tools/function calling позволяет модели запрашивать вызов функций. Это не означает, что сама модель получает доступ к телефону или файлам: действия выполняет приложение через отдельные разрешения и проверки.")
        section("Независимые тесты и отзывы",
            "Внешние площадки используют разные методики и наборы задач. Сравнивай дату теста, версию модели, условия и тип оценки. Ссылки открывают источники; приложение не выдаёт их оценки за собственные результаты.",
            listOf("Artificial Analysis" to "https://artificialanalysis.ai/","Arena Leaderboard" to "https://arena.ai/leaderboard","LiveBench" to "https://livebench.ai/","Hugging Face" to "https://huggingface.co/models","Reddit" to "https://www.reddit.com/r/LocalLLaMA/"))
        section("Суффиксы моделей",
            ":free — бесплатный вариант с отдельными квотами. :batch — асинхронная пакетная обработка. :nitro — приоритет скорости маршрутизации. :floor — приоритет низкой цены. :exacto — маршрутизация с упором на надёжность инструментов. Проверяй доступность конкретного варианта в каталоге.",
            listOf("Официальное описание вариантов" to "https://openrouter.ai/docs/guides/routing/model-variants/overview"))
        root.addView(button("Открыть каталог моделей", { showModelCatalog() }, true))
        addGap(root,8)
        root.addView(button("← Назад", { showHome() }))
    }

    private fun showModelReferenceGuide() {
        base("Суффиксы и источники","Объяснения относятся к OpenRouter. Не каждый суффикс доступен у каждой модели.")
        val c=card()
        val entries=listOf(
            ":free — бесплатный вариант с отдельными квотами и провайдерами." ,
            ":batch — отдельная пакетная асинхронная обработка; нужен Batch API, не обычный чат." ,
            ":nitro — приоритет более высокой пропускной способности; может подключать более дорогие priority endpoints." ,
            ":floor — приоритет минимальной цены; flex endpoints могут отвечать медленнее." ,
            ":exacto — приоритет провайдеров с лучшими сигналами надёжности вызова инструментов." ,
            ":thinking — устаревший вариант; используй параметр reasoning, если модель его поддерживает." ,
            ":extended — устаревший вариант; сейчас в каталоге не предлагается." ,
            ":online — устаревший вариант; вместо него используется инструмент openrouter:web_search."
        )
        entries.forEach{c.addView(text(it,12f,Color.rgb(205,214,232)));addGap(c,7)}
        root.addView(c)
        root.addView(button("Официально: все варианты ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://openrouter.ai/docs/guides/routing/model-variants/overview")))}))
        root.addView(button("Официально: Batch API ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://openrouter.ai/docs/batch-quickstart")))}))
        root.addView(button("OpenRouter Rankings ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://openrouter.ai/rankings")))}))
        root.addView(button("Artificial Analysis ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://artificialanalysis.ai/")))}))
        root.addView(button("Arena ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://arena.ai/leaderboard")))}))
        root.addView(button("LiveBench ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://livebench.ai/")))}))
        root.addView(button("Hugging Face ↗",{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://huggingface.co/models")))}))
        root.addView(button("← Назад",{showModelCatalog()}))
    }

    private fun loadPopularity(periodIndex:Int, status:TextView, totals:MutableMap<String,Long>, ids:MutableSet<String>, models:List<org.json.JSONObject>, done:()->Unit) {
        val cfg=AiConnection.read(this)
        val rankingsKey=if(cfg?.name?.startsWith("OpenRouter")==true) cfg.key else ""
        if(rankingsKey.isBlank()) {
            status.text="Для популярности подключи OpenRouter и сохрани API-ключ в основных подключениях ИИ."
            done()
            return
        }
        synchronized(totals) { totals.clear(); ids.clear() }
        status.text="Подключаюсь к OpenRouter Rankings…"
        worker.execute {
            var conn:java.net.HttpURLConnection?=null
            try {
                val utc=java.util.TimeZone.getTimeZone("UTC")
                val fmt=java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US).apply{timeZone=utc}
                val endDate=java.util.Calendar.getInstance(utc).apply{add(java.util.Calendar.DAY_OF_YEAR,-1)}.time
                val startCal=java.util.Calendar.getInstance(utc)
                val periodLabel:String
                if(periodIndex==4) {
                    startCal.set(2025,java.util.Calendar.JANUARY,1,0,0,0)
                    startCal.set(java.util.Calendar.MILLISECOND,0)
                    periodLabel="за всё время"
                } else {
                    val days=intArrayOf(7,30,90,365)[periodIndex.coerceIn(0,3)]
                    startCal.time=endDate
                    startCal.add(java.util.Calendar.DAY_OF_YEAR,-(days-1))
                    periodLabel="за $days дней"
                }
                val startDate=startCal.time
                val allTotals=mutableMapOf<String,Long>()
                var cursor=java.util.Calendar.getInstance(utc).apply{time=startDate}
                var metaAsOf=""
                while(!cursor.time.after(endDate)) {
                    val chunkStart=cursor.time
                    val chunkEnd=java.util.Calendar.getInstance(utc).apply {
                        time=chunkStart
                        add(java.util.Calendar.DAY_OF_YEAR,365)
                    }
                    if(chunkEnd.time.after(endDate)) chunkEnd.time=endDate
                    val url="https://openrouter.ai/api/v1/datasets/rankings-daily?start_date=${fmt.format(chunkStart)}&end_date=${fmt.format(chunkEnd.time)}"
                    conn=(java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
                        requestMethod="GET"
                        connectTimeout=20000
                        readTimeout=60000
                        useCaches=false
                        setRequestProperty("Authorization","Bearer ${rankingsKey.trim()}")
                        setRequestProperty("Accept","application/json")
                        setRequestProperty("X-OpenRouter-Title","NEXSUS VISION")
                    }
                    val code=conn!!.responseCode
                    val stream=if(code in 200..299) conn!!.inputStream else conn!!.errorStream
                    val body=stream?.bufferedReader()?.use{it.readText()} ?: ""
                    if(code !in 200..299) {
                        val detail=try {
                            val obj=org.json.JSONObject(body)
                            obj.optJSONObject("error")?.optString("message")?.takeIf{!it.isNullOrBlank()}
                                ?: obj.optString("message").takeIf{!it.isNullOrBlank()}
                                ?: body.take(180)
                        } catch(_:Exception) { body.take(180) }
                        throw IllegalStateException("HTTP $code · ${detail.ifBlank{"OpenRouter отклонил запрос"}}")
                    }
                    val payload=org.json.JSONObject(body)
                    val meta=payload.optJSONObject("meta")
                    if(metaAsOf.isBlank()) metaAsOf=meta?.optString("as_of").orEmpty()
                    val rows=payload.optJSONArray("data") ?: org.json.JSONArray()
                    for(i in 0 until rows.length()) {
                        val row=rows.optJSONObject(i) ?: continue
                        val id=row.optString("model_permaslug").trim().lowercase()
                        if(id.isNotBlank() && id!="other") {
                            val raw=row.opt("total_tokens")
                            val count=when(raw) {
                                is Number -> raw.toLong()
                                else -> raw?.toString()?.toLongOrNull() ?: 0L
                            }
                            if(count>0L) allTotals[id]=(allTotals[id] ?: 0L)+count
                        }
                    }
                    conn!!.disconnect()
                    conn=null
                    cursor=java.util.Calendar.getInstance(utc).apply {
                        time=chunkEnd.time
                        add(java.util.Calendar.DAY_OF_YEAR,1)
                    }
                }
                val rankedModels=mutableMapOf<String,Long>()
                fun norm(value:String)=value.trim().lowercase().removeSuffix("/")
                fun modelKeys(value:String):Set<String> {
                    val key=norm(value)
                    if(key.isBlank()) return emptySet()
                    val noVariant=key.substringBefore(':')
                    return setOf(key,noVariant).filter{it.isNotBlank()}.toSet()
                }
                for(model in models) {
                    val id=norm(model.optString("id"))
                    val canonical=norm(model.optString("canonical_slug"))
                    val keys=modelKeys(id)+modelKeys(canonical)
                    val matches=allTotals.entries.filter { (rankId,_) ->
                        val rankBase=rankId.substringBefore(':')
                        keys.any { key ->
                            rankId==key || rankBase==key ||
                            rankId.startsWith(key+"-") ||
                            rankBase.startsWith(key+"-") ||
                            key.startsWith(rankBase+"-")
                        }
                    }
                    val best=matches.sumOf{it.value}.takeIf{it>0L}
                    if(id.isNotBlank() && best!=null) rankedModels[id]=best
                }
                synchronized(totals) {
                    totals.clear()
                    ids.clear()
                    rankedModels.forEach { (id,value) -> totals[id]=value; ids.add(id) }
                }
                val sourceDate=if(metaAsOf.isBlank()) fmt.format(endDate) else metaAsOf
                status.post {
                    status.text=if(rankedModels.isEmpty())
                        "Рейтинг загружен, но совпадений с каталогом нет. Проверь обновление каталога моделей."
                    else
                        "Популярность: $periodLabel · найдено моделей: ${rankedModels.size} · данные OpenRouter на $sourceDate. В выборке ежедневный топ‑50, это объём токенов, не оценка качества."
                    done()
                }
            } catch(e:Exception) {
                val message=e.message ?: "Неизвестная ошибка"
                status.post {
                    status.text="Не удалось загрузить популярность: $message. Проверь ключ OpenRouter и попробуй ещё раз."
                    done()
                }
            } finally {
                conn?.disconnect()
            }
        }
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
