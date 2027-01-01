package com.nexuseye.pet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class PetView(context:Context,private val moveWindow:(Int,Int)->Unit):View(context){
    private var theme=PetTheme.load(context);private var dragging=false;private var thinking=false
    private var lastX=0f;private var lastY=0f;private var rotation=0f
    private val stroke=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.STROKE;strokeWidth=3.5f}
    private val fill=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.FILL}
    fun toggleThinking(){thinking=!thinking;invalidate()}
    fun reloadTheme(){theme=PetTheme.load(context);invalidate()}
    override fun onDraw(canvas:Canvas){
        super.onDraw(canvas);val s=min(width,height).toFloat();val cx=width/2f;val cy=height/2f
        if(dragging){canvas.save();canvas.rotate(if(thinking)rotation else 0f,cx,cy);stroke.color=theme.bubble;stroke.strokeWidth=4f;canvas.drawCircle(cx,cy,s*.43f,stroke);stroke.color=theme.accent;stroke.strokeWidth=2f;canvas.drawCircle(cx,cy,s*.36f,stroke);canvas.restore();if(thinking)rotation=(rotation+5f)%360f}
        val head=Path().apply{moveTo(cx-s*.31f,cy-s*.05f);lineTo(cx-s*.37f,cy-s*.39f);lineTo(cx-s*.10f,cy-s*.28f);quadTo(cx,cy-s*.34f,cx+s*.10f,cy-s*.28f);lineTo(cx+s*.37f,cy-s*.39f);lineTo(cx+s*.31f,cy-s*.05f);quadTo(cx+s*.36f,cy+s*.34f,cx,cy+s*.35f);quadTo(cx-s*.36f,cy+s*.34f,cx-s*.31f,cy-s*.05f);close()}
        fill.color=theme.body;canvas.drawPath(head,fill);stroke.color=theme.outline;stroke.strokeWidth=3.5f;canvas.drawPath(head,stroke)
        val eyeY=cy-s*.02f;val eyeW=if(dragging&&!thinking)s*.10f else s*.075f;fill.color=theme.eye
        canvas.drawOval(RectF(cx-s*.22f,eyeY-s*.09f,cx-s*.22f+eyeW*2,eyeY+s*.09f),fill);canvas.drawOval(RectF(cx+s*.08f,eyeY-s*.09f,cx+s*.08f+eyeW*2,eyeY+s*.09f),fill)
        fill.color=theme.accent;canvas.drawCircle(cx-s*.15f,eyeY,s*.035f,fill);canvas.drawCircle(cx+s*.15f,eyeY,s*.035f,fill)
        stroke.color=theme.accent;canvas.drawCircle(cx,cy+s*.105f,s*.025f,stroke)
        val mouth=Path().apply{moveTo(cx,cy+s*.13f);if(dragging&&!thinking){quadTo(cx-s*.10f,cy+s*.27f,cx,cy+s*.25f);quadTo(cx+s*.10f,cy+s*.27f,cx,cy+s*.13f)}else{quadTo(cx,cy+s*.24f,cx+s*.08f,cy+s*.17f)}}
        canvas.drawPath(mouth,stroke)
        if(dragging&&!thinking){fill.color=theme.accent;canvas.drawCircle(cx-s*.25f,cy+s*.13f,s*.035f,fill);canvas.drawCircle(cx+s*.25f,cy+s*.13f,s*.035f,fill)}
        if(dragging&&thinking)postInvalidateOnAnimation()
    }
    override fun onTouchEvent(event:MotionEvent):Boolean{
        when(event.action){
            MotionEvent.ACTION_DOWN->{lastX=event.rawX;lastY=event.rawY;return true}
            MotionEvent.ACTION_MOVE->{val dx=(event.rawX-lastX).toInt();val dy=(event.rawY-lastY).toInt();if(kotlin.math.abs(dx)+kotlin.math.abs(dy)>1)dragging=true;moveWindow(dx,dy);lastX=event.rawX;lastY=event.rawY;invalidate();return true}
            MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->{dragging=false;invalidate();return true}
        };return true
    }
}