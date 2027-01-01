package com.nexuseye.pet

import android.content.Context
import android.graphics.Color

data class PetTheme(val name:String,val outline:Int,val body:Int,val eye:Int,val accent:Int,val bubble:Int) {
    companion object {
        val presets=listOf(
            PetTheme("Cyber cyan",Color.rgb(0,245,255),Color.rgb(18,19,42),Color.WHITE,Color.rgb(255,45,190),Color.rgb(0,245,255)),
            PetTheme("Neon pink",Color.rgb(255,45,190),Color.rgb(35,12,34),Color.WHITE,Color.rgb(0,245,255),Color.rgb(255,45,190)),
            PetTheme("Toxic green",Color.rgb(80,255,90),Color.rgb(12,30,22),Color.WHITE,Color.rgb(210,255,0),Color.rgb(80,255,90)),
            PetTheme("Purple plasma",Color.rgb(170,90,255),Color.rgb(26,14,48),Color.WHITE,Color.rgb(0,220,255),Color.rgb(170,90,255)),
            PetTheme("Solar orange",Color.rgb(255,145,35),Color.rgb(42,20,14),Color.WHITE,Color.rgb(255,55,80),Color.rgb(255,145,35)),
            PetTheme("Ice blue",Color.rgb(110,200,255),Color.rgb(12,28,45),Color.WHITE,Color.rgb(190,245,255),Color.rgb(110,200,255)),
            PetTheme("Ghost white",Color.rgb(235,240,255),Color.rgb(25,27,40),Color.WHITE,Color.rgb(150,160,190),Color.rgb(235,240,255)),
            PetTheme("Пустоты",Color.rgb(245,245,255),Color.rgb(8,8,12),Color.rgb(255,255,255),Color.rgb(150,150,170),Color.rgb(235,235,255))
        )
        private val colors=listOf(Color.rgb(245,245,255),Color.rgb(0,245,255),Color.rgb(255,45,190),Color.rgb(80,255,90),Color.rgb(170,90,255),Color.rgb(255,145,35),Color.rgb(110,200,255),Color.WHITE,Color.rgb(25,27,40))
        fun load(c:Context):PetTheme {
            val p=c.getSharedPreferences("nexus_eye",0);val base=presets.getOrElse(p.getInt("theme",0)){presets[0]}
            return base.copy(outline=p.getInt("custom_outline",base.outline),body=p.getInt("custom_body",base.body),eye=p.getInt("custom_eye",base.eye),accent=p.getInt("custom_accent",base.accent),bubble=p.getInt("custom_bubble",base.bubble))
        }
        fun save(c:Context,index:Int) {
            val t=presets.getOrElse(index){presets[0]}
            c.getSharedPreferences("nexus_eye",0).edit().putInt("theme",index).putInt("custom_outline",t.outline).putInt("custom_body",t.body).putInt("custom_eye",t.eye).putInt("custom_accent",t.accent).putInt("custom_bubble",t.bubble).apply()
        }
        fun cyclePart(c:Context,part:String) {
            val p=c.getSharedPreferences("nexus_eye",0);val t=load(c)
            val current=when(part){"outline"->t.outline;"body"->t.body;"eye"->t.eye;"accent"->t.accent;else->t.bubble}
            val next=colors[(colors.indexOf(current)+1).coerceAtLeast(0)%colors.size]
            p.edit().putInt("custom_$part",next).putInt("theme",-1).apply()
        }
    }
}