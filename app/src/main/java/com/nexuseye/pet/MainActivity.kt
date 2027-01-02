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
        base("Подключение ИИ · Free + Premium", "Выбирай бесплатные и платные модели. Перед платной моделью будет подтверждение.")
        val providers = listOf(
            
            AiConnection.Provider("OpenRouter · Free + Premium", "https://openrouter.ai/api/v1", "openrouter/free", "GPT, Claude, Gemini, Qwen, DeepSeek, Kimi, Mistral и другие модели"),
            AiConnection.Provider("Groq · Free plan", "https://api.groq.com/openai/v1", "", "Укажи только модель, которая сейчас перечислена в Free Plan Limits твоего аккаунта"),
            AiConnection.Provider("Свой сервер", "", "", "Любой OpenAI-совместимый endpoint")
        )
        providers.forEach { p ->
            val c = card()
            c.addView(text(p.name, 17f, Color.WHITE, true))
            addGap(c, 5)
            c.addView(text(p.description, 13f, Color.rgb(180,195,215)))
            addGap(c, 8)
            c.addView(button("Выбрать", { showProviderForm(p) }, true))
            root.addView(c)
        }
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

    private fun showAiGuide() {
        base("AI Center · модели и тарифы", "Три бесплатных направления: OpenRouter, Groq Free и локальный Qwen. Это инструкции, а не утверждение, что локальный движок уже встроен.")
        fun link(label: String, url: String) {
            root.addView(button(label, { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { Toast.makeText(this, "Не удалось открыть ссылку", Toast.LENGTH_SHORT).show() } }))
            addGap(root, 7)
        }
        val c = card()
        c.addView(text("1 · OpenRouter", 18f, Color.WHITE, true))
        addGap(c, 6)
        c.addView(text("Основной онлайн-мозг. Используй openrouter/free или конкретную модель с суффиксом :free. Не добавляй платные fallback-модели и платные дополнения.", 14f, Color.rgb(190,201,220)))
        root.addView(c)
        link("Полный каталог моделей и цены", "https://openrouter.ai/models")
        link("Инструкция Free Models Router", "https://openrouter.ai/docs/guides/routing/routers/free-router")
        link("Инструкция :free и ограничения", "https://openrouter.ai/docs/guides/routing/model-variants/free")
        link("Создать API-ключ", "https://openrouter.ai/keys")
        val g = card()
        g.addView(text("2 · Groq Free", 18f, Color.WHITE, true))
        addGap(g, 6)
        g.addView(text("Резервный онлайн-мозг. Оставайся на Free plan. Модель выбирай только после проверки списка Free Plan Limits своего аккаунта. При 429/ошибке переключаемся на локальный режим, не на платный тариф.", 14f, Color.rgb(190,201,220)))
        root.addView(g)
        link("Groq Quickstart", "https://console.groq.com/docs/quickstart")
        link("Groq: модели", "https://console.groq.com/docs/models")
        link("Groq: Free Plan Limits", "https://console.groq.com/docs/rate-limits")
        link("Создать API-ключ Groq", "https://console.groq.com/keys")
        val l = card()
        l.addView(text("3 · Локальный Qwen", 18f, Color.WHITE, true))
        addGap(l, 6)
        l.addView(text("Установленное приложение Qwen не отдаёт автоматически свою модель NEXUS. Для настоящего офлайна потребуется GGUF-файл и встроенный llama.cpp runtime. Начнём с небольшой модели, проверим память и нагрев, затем выберем размер.", 14f, Color.rgb(190,201,220)))
        root.addView(l)
        link("Официальный Qwen3", "https://github.com/QwenLM/Qwen3")
        link("Qwen GGUF + llama.cpp guide", "https://github.com/QwenLM/Qwen3/blob/main/docs/source/run_locally/llama.cpp.md")
        link("Qwen3 0.6B model card", "https://huggingface.co/Qwen/Qwen3-0.6B")
        link("llama.cpp Android instructions", "https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md")
        link("llama.cpp Android build", "https://github.com/ggml-org/llama.cpp/blob/master/docs/build.md")
        link("Adreno OpenCL backend", "https://github.com/ggml-org/llama.cpp/blob/master/docs/backend/OPENCL.md")
        val warning = card()
        warning.addView(text("Контроль расходов", 17f, Color.rgb(0,235,230), true))
        addGap(warning, 6)
        warning.addView(text("Подтверждение в приложении не ограничивает списания у провайдера. Проверь цены и установи лимиты расходов. Платёжные данные настраивай только с разрешения владельца аккаунта и взрослого. Если бесплатная квота закончилась — NEXUS должен перейти на локальную модель или сообщить, что она ещё не настроена.", 13f, Color.rgb(205,214,232)))
        root.addView(warning)
        root.addView(button("← Назад", { showHome() }))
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
