package com.example.autobuild

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.*
import android.widget.*
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var viewport: ModelViewport
    private lateinit var status: TextView
    private val objects = mutableListOf("Cube")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(24,27,32)
        window.navigationBarColor = Color.rgb(18,20,24)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(28,31,37)) }
        val top = LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(14,8,14,8); setBackgroundColor(Color.rgb(35,39,46)) }
        top.addView(label("ANORA",18f,Color.WHITE,true),LinearLayout.LayoutParams(0,48,1f))
        top.addView(label("3D  •  v0.4",11f,Color.LTGRAY),LinearLayout.LayoutParams(-2,-2))
        root.addView(top)
        val workspace=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        val tools=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(5,8,5,8); setBackgroundColor(Color.rgb(33,37,43)) }
        listOf("SELECT","MOVE","ROTATE","SCALE","EDIT").forEach { t -> tools.addView(toolButton(t){status.text="Tool: "+t}) }
        workspace.addView(tools,LinearLayout.LayoutParams(dp(76),-1))
        viewport=ModelViewport(this)
        workspace.addView(viewport,LinearLayout.LayoutParams(0,-1,1f))
        root.addView(workspace,LinearLayout.LayoutParams(-1,0,1f))
        val bottom=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(8,6,8,8); setBackgroundColor(Color.rgb(35,39,46)) }
        status=label("Object: Cube  |  Drag to orbit  •  Pinch to zoom",11f,Color.LTGRAY)
        bottom.addView(status)
        val actions=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
        listOf("HOME","PROJECTS","ADD CUBE","BEVEL","BOOLEAN","SETTINGS").forEach { a ->
            actions.addView(toolButton(a) {
                when(a) {
                    "ADD CUBE" -> { val n="Cube."+objects.size.toString().padStart(3,'0'); objects.add(n); status.text="Added "+n }
                    "BEVEL" -> status.text="Bevel tool • geometry operation not yet implemented"
                    "BOOLEAN" -> status.text="Boolean tool • geometry operation not yet implemented"
                    else -> status.text=a+" • Anora 3D v0.4"
                }
            },LinearLayout.LayoutParams(0,dp(42),1f))
        }
        bottom.addView(actions); root.addView(bottom); setContentView(root)
    }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private fun label(s:String,size:Float,color:Int,bold:Boolean=false)=TextView(this).apply {
        text=s; textSize=size; setTextColor(color); if(bold)setTypeface(typeface,Typeface.BOLD); gravity=Gravity.CENTER_VERTICAL
    }
    private fun toolButton(s:String,click:()->Unit)=Button(this).apply {
        text=s; textSize=9f; isAllCaps=false; setTextColor(Color.WHITE)
        backgroundTintList=android.content.res.ColorStateList.valueOf(Color.rgb(54,61,72))
        setPadding(2,2,2,2); setOnClickListener{click()}
    }
}
private class ModelViewport(context:Activity):View(context) {
    private var yaw=-0.65f
    private var pitch=0.45f
    private var zoom=3.2f
    private var lastX=0f
    private var lastY=0f
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    private val v=arrayOf(
        floatArrayOf(-1f,-1f,-1f),floatArrayOf(1f,-1f,-1f),floatArrayOf(1f,1f,-1f),floatArrayOf(-1f,1f,-1f),
        floatArrayOf(-1f,-1f,1f),floatArrayOf(1f,-1f,1f),floatArrayOf(1f,1f,1f),floatArrayOf(-1f,1f,1f))
    private val edges=arrayOf(intArrayOf(0,1),intArrayOf(1,2),intArrayOf(2,3),intArrayOf(3,0),
        intArrayOf(4,5),intArrayOf(5,6),intArrayOf(6,7),intArrayOf(7,4),
        intArrayOf(0,4),intArrayOf(1,5),intArrayOf(2,6),intArrayOf(3,7))
    override fun onDraw(c:Canvas) {
        super.onDraw(c); c.drawColor(Color.rgb(48,53,61))
        val w=width.toFloat(); val h=height.toFloat(); val cx=w/2f; val cy=h/2f
        p.color=Color.rgb(67,73,82); p.strokeWidth=1f
        for(i in -10..10) { val q=min(w,h)/18f; c.drawLine(cx+i*q,0f,cx+i*q,h,p); c.drawLine(0f,cy+i*q,w,cy+i*q,p) }
        val pts=v.map { a ->
            val x=a[0]*cos(yaw)-a[2]*sin(yaw)
            val z=a[0]*sin(yaw)+a[2]*cos(yaw)
            val y=a[1]*cos(pitch)-z*sin(pitch)
            val z2=a[1]*sin(pitch)+z*cos(pitch)+zoom
            val f=min(w,h)*0.72f
            PointF(cx+x*f/z2,cy-y*f/z2)
        }
        p.color=Color.rgb(235,142,66); p.strokeWidth=3f; p.strokeCap=Paint.Cap.ROUND
        edges.forEach { e -> c.drawLine(pts[e[0]].x,pts[e[0]].y,pts[e[1]].x,pts[e[1]].y,p) }
        p.color=Color.WHITE; p.textSize=13f; c.drawText("USER PERSPECTIVE",14f,24f,p)
        p.color=Color.LTGRAY; p.textSize=11f; c.drawText("3D VIEWPORT  •  SOLID",14f,h-18f,p)
        p.color=Color.rgb(230,90,80); p.strokeWidth=3f; c.drawLine(26f,h-55f,56f,h-55f,p)
        p.color=Color.rgb(100,190,120); c.drawLine(26f,h-55f,26f,h-85f,p)
        p.color=Color.rgb(100,150,235); c.drawLine(26f,h-55f,43f,h-39f,p)
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {lastX=e.x;lastY=e.y;return true}
            MotionEvent.ACTION_POINTER_DOWN -> {lastX=e.getX(0);lastY=e.getY(0);return true}
            MotionEvent.ACTION_MOVE -> {
                if(e.pointerCount>=2) {
                    val dx=e.getX(0)-e.getX(1); val dy=e.getY(0)-e.getY(1)
                    val d=sqrt(dx*dx+dy*dy)
                    if(lastY>0f)zoom=(zoom-(d-lastY)*0.006f).coerceIn(2.2f,8f)
                    lastY=d
                } else {
                    yaw+=(e.x-lastX)*0.009f
                    pitch=(pitch+(e.y-lastY)*0.009f).coerceIn(-1.35f,1.35f)
                    lastX=e.x;lastY=e.y
                }
                invalidate();return true
            }
            MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL -> {lastY=0f;return true}
        }
        return true
    }
}
