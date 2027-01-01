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

class MainActivity:Activity(){
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private lateinit var info:TextView
    private fun command(action:String,extra:String?=null,value:Int=0){val i=Intent(this,PetOverlayService::class.java).setAction(action);if(extra!=null)i.putExtra(extra,value);startService(i)}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL;setPadding(dp(20),dp(26),dp(20),dp(26));setBackgroundColor(Color.rgb(8,8,18))}
        val title=TextView(this).apply{text="NEXUS EYE  //  v0.3.0\n\nТвой неоновый питомец";textSize=23f;setTextColor(Color.WHITE);gravity=Gravity.CENTER}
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
        setContentView(root)
    }
}