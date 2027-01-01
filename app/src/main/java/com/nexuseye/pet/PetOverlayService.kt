package com.nexuseye.pet

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class PetOverlayService:Service() {
    companion object {
        const val ACTION_SHOW="com.nexuseye.pet.SHOW"
        const val ACTION_HIDE="com.nexuseye.pet.HIDE"
        const val ACTION_TOGGLE_THINKING="com.nexuseye.pet.TOGGLE_THINKING"
        const val ACTION_SET_THEME="com.nexuseye.pet.SET_THEME"
        const val ACTION_REFRESH="com.nexuseye.pet.REFRESH"
        const val ACTION_MOOD="com.nexuseye.pet.MOOD"
        const val ACTION_ACCESSORY="com.nexuseye.pet.ACCESSORY"
        const val EXTRA_THEME="theme_index"
    }
    private lateinit var wm:WindowManager
    private var pet:PetView?=null
    private var params:WindowManager.LayoutParams?=null
    override fun onCreate(){super.onCreate();wm=getSystemService(WINDOW_SERVICE) as WindowManager}
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        when(intent?.action){
            ACTION_HIDE->removePet()
            ACTION_TOGGLE_THINKING->pet?.toggleThinking()
            ACTION_SET_THEME->{PetTheme.save(this,intent.getIntExtra(EXTRA_THEME,0));pet?.reloadTheme()}
            ACTION_REFRESH-> { pet?.reloadTheme(); pet?.reloadFeatures() }
            ACTION_MOOD->pet?.cycleMood()
            ACTION_ACCESSORY->pet?.cycleAccessory()
            else->showPet()
        }
        return START_NOT_STICKY
    }
    private fun showPet(){
        if(pet!=null)return
        lateinit var view:PetView
        view=PetView(this){dx,dy->params?.let{p->p.x+=dx;p.y+=dy;try{wm.updateViewLayout(view,p)}catch(_:Exception){}}}
        val p=WindowManager.LayoutParams(dp(116),dp(116),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT).apply{gravity=Gravity.TOP or Gravity.LEFT;x=dp(12);y=dp(70)}
        try{wm.addView(view,p);pet=view;params=p}catch(_:Exception){stopSelf()}
    }
    private fun removePet(){pet?.let{try{wm.removeView(it)}catch(_:Exception){}};pet=null;params=null;stopSelf()}
    override fun onDestroy(){pet?.let{try{wm.removeView(it)}catch(_:Exception){}};pet=null;params=null;super.onDestroy()}
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    override fun onBind(intent:Intent?):IBinder?=null
}