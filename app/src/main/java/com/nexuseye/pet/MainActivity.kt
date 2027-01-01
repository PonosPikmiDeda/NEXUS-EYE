package com.nexuseye.pet

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Switch

class MainActivity:Activity(){
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private lateinit var info:TextView
    private fun command(action:String,extra:String?=null,value:Int=0){val i=Intent(this,PetOverlayService::class.java).setAction(action);if(extra!=null)i.putExtra(extra,value);startService(i)}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL;setPadding(dp(20),dp(26),dp(20),dp(26));setBackgroundColor(Color.rgb(8,8,18))}
        val title=TextView(this).apply{text="NEXUS EYE  //  v1.0.0\n\nТвой неоновый питомец";textSize=23f;setTextColor(Color.WHITE);gravity=Gravity.CENTER}
        info=TextView(this).apply{text="Выбирай скин или собирай собственный образ по частям.";textSize=14f;setTextColor(Color.LTGRAY);gravity=Gravity.CENTER;setPadding(0,dp(14),0,dp(16))}
        fun button(label:String,action:()->Unit)=Button(this).apply{text=label;isAllCaps=false;setOnClickListener{action()};layoutParams=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT).apply{bottomMargin=dp(5)}}
        fun section(label:String){root.addView(TextView(this).apply{text=label;textSize=14f;setTextColor(Color.rgb(0,245,255));setPadding(0,dp(18),0,dp(8))})}
        root.addView(title);root.addView(info)
        root.addView(button("Разрешить поверх приложений"){if(!Settings.canDrawOverlays(this))startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName")))})
        root.addView(button("Показать котика"){if(Settings.canDrawOverlays(this))command(PetOverlayService.ACTION_SHOW)else info.text="Сначала включи разрешение поверх приложений."})
        root.addView(button("Скрыть котика"){command(PetOverlayService.ACTION_HIDE)})
        root.addView(button("Думает / удивлён"){command(PetOverlayService.ACTION_TOGGLE_THINKING)})
        section("ГОТОВЫЕ СКИНЫ")
        PetTheme.presets.forEachIndexed{index,t->root.addView(button("✦  ${t.name}"){PetTheme.save(this,index);command(PetOverlayService.ACTION_SET_THEME,PetOverlayService.EXTRA_THEME,index);info.text="Активен скин: ${t.name}"})}
        section("КОНСТРУКТОР — МЕНЯЙ ЧАСТИ ОТДЕЛЬНО")
        listOf("outline" to "Контур","body" to "Окрас","eye" to "Глаза","accent" to "Акценты","bubble" to "Пузырь").forEach{(key,label)->root.addView(button("Сменить цвет: $label"){PetTheme.cyclePart(this,key);command(PetOverlayService.ACTION_REFRESH);info.text="$label: цвет изменён и сохранён"})}
        root.addView(button("Сбросить кастомизацию"){PetTheme.save(this,0);command(PetOverlayService.ACTION_SET_THEME,PetOverlayService.EXTRA_THEME,0);info.text="Вернул Cyber cyan"})

        section("МОДУЛИ NEXUS — ЛОКАЛЬНЫЕ ПЕРЕКЛЮЧАТЕЛИ")
        val modules = listOf(
            "live_reactions" to ("Живые реакции" to "Моргание и движение"),
            "hologram" to ("Голограмма" to "Неоновое свечение"),
            "radial_menu" to ("Круговое меню" to "Быстрые действия"),
            "mood_system" to ("Настроение" to "Счастливый, сонный, любопытный, раздражённый"),
            "mini_hud" to ("Mini-HUD" to "Локальные часы"),
            "music_mode" to ("Музыка" to "Требует интеграции MediaSession — пока подготовительный переключатель"),
            "teleportation" to ("Телепортация" to "Пока переключает режим меню; перемещение окна ещё требует доработки"),
            "wardrobe" to ("Гардероб" to "Очки, наушники, маска, ошейник"),
            "voice_personality" to ("Голосовая личность" to "Провайдер не подключён; микрофон не активируется"),
            "digital_room" to ("Цифровая комната" to "Локальная рамка-сцена питомца")
        )
        val current = PetFeatures.load(this)
        val states = mapOf(
            "live_reactions" to current.liveReactions, "hologram" to current.hologram,
            "radial_menu" to current.radialMenu, "mood_system" to current.moodSystem,
            "mini_hud" to current.miniHud, "music_mode" to current.musicMode,
            "teleportation" to current.teleportation, "wardrobe" to current.wardrobe,
            "voice_personality" to current.voicePersonality, "digital_room" to current.digitalRoom
        )
        modules.forEach { (key, pair) ->
            val sw = Switch(this).apply {
                text = pair.first + "\\n" + pair.second
                textSize = 14f
                setTextColor(Color.WHITE)
                isChecked = states[key] == true
                setPadding(dp(4), dp(7), dp(4), dp(7))
                setOnCheckedChangeListener { _, checked ->
                    PetFeatures.set(this@MainActivity, key, checked)
                    command(PetOverlayService.ACTION_REFRESH)
                }
            }
            root.addView(sw, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        root.addView(button("Сменить настроение") { command(PetOverlayService.ACTION_MOOD) })
        root.addView(button("Сменить аксессуар") { command(PetOverlayService.ACTION_ACCESSORY) })
\n        setContentView(root)
    }
}