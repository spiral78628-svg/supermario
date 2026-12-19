package com.example.supermariocoinrush

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.widget.*
import kotlin.random.Random
import kotlin.math.*

class MainActivity : Activity() {
 private lateinit var game: CoinGameView
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(17,35,72); window.navigationBarColor=Color.rgb(17,35,72)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(17,35,72))}
  val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=android.view.Gravity.CENTER_VERTICAL;setPadding(16,8,16,8)}
  val score=TextView(this).apply{text="🪙 0";textSize=22f;setTextColor(Color.WHITE);typeface=Typeface.DEFAULT_BOLD}
  val level=TextView(this).apply{text="LEVEL 1";textSize=16f;gravity=android.view.Gravity.CENTER;setTextColor(Color.rgb(255,218,80))}
  val exit=Button(this).apply{text="EXIT";setOnClickListener{finish()}}
  bar.addView(score,LinearLayout.LayoutParams(0,-2,1f));bar.addView(level,LinearLayout.LayoutParams(0,-2,1f));bar.addView(exit);root.addView(bar)
  game=CoinGameView(this){s,l->score.text="🪙 $s";level.text="LEVEL $l"}
  root.addView(game,LinearLayout.LayoutParams(-1,0,1f))
  root.addView(TextView(this).apply{text="TOUCH LEFT OR RIGHT SIDE TO MOVE  •  COLLECT THE COINS";textSize=11f;gravity=android.view.Gravity.CENTER;setTextColor(Color.rgb(205,225,255));setPadding(5,12,5,16)})
  setContentView(root)
 }
 override fun onPause(){super.onPause();if(::game.isInitialized)game.pauseGame()}
}
private data class Coin(var x:Float,var y:Float,var r:Float,var speed:Float,var phase:Float)
private class CoinGameView(context:android.content.Context,val hud:(Int,Int)->Unit):View(context){
 private val p=Paint(Paint.ANTI_ALIAS_FLAG);private val coins= mutableListOf<Coin>();private val d=resources.displayMetrics.density
 private var score=0;private var level=1;private var playerX=.5f;private var direction=0f;private var last=0L;private var spawn=0f;private var paused=false
 private val ground get()=height-38f*d
 private val pw get()=58f*d
 private val ph get()=76f*d
 init{isFocusable=true}
 fun pauseGame(){paused=true}
 override fun onDraw(c:Canvas){super.onDraw(c);val now=System.nanoTime();val dt=if(last==0L)0f else ((now-last)/1e9f).coerceAtMost(.04f);last=now;background(c)
  if(!paused)update(dt);drawCoins(c);drawMario(c)
  if(!paused)postInvalidateOnAnimation()
 }
 private fun update(dt:Float){
  playerX=(playerX+direction*0.78f*dt).coerceIn(.055f,.945f);spawn+=dt
  val interval=max(.30f,1.05f-(level-1)*.065f)
  if(spawn>=interval){spawn=0f;val r=13f*d;coins.add(Coin(Random.nextFloat()*(width-2*r)+r,-r,r,(145f+(level-1)*27f+Random.nextFloat()*50f)*d,0f))}
  val left=playerX*width-pw/2;val right=playerX*width+pw/2;val top=ground-ph
  val it=coins.iterator();while(it.hasNext()){val coin=it.next();coin.y+=coin.speed*dt;coin.phase+=dt*5
   val hit=coin.x+coin.r>left&&coin.x-coin.r<right&&coin.y+coin.r>top&&coin.y-coin.r<ground
   if(hit){score++;level=score/10+1;hud(score,level);it.remove()}else if(coin.y-coin.r>height)it.remove()
  }
 }
 private fun background(c:Canvas){
  p.shader=LinearGradient(0f,0f,0f,height.toFloat(),Color.rgb(61,166,239),Color.rgb(202,236,255),Shader.TileMode.CLAMP);c.drawRect(0f,0f,width.toFloat(),height.toFloat(),p);p.shader=null
  p.color=Color.argb(120,255,255,255)
  for(i in 0..5){val x=(i*171f*d+25*d)%(width+70f);val y=(55+i%3*72)*d;c.drawCircle(x,y,21*d,p);c.drawCircle(x+20*d,y+4*d,17*d,p);c.drawCircle(x-17*d,y+7*d,14*d,p)}
  p.color=Color.rgb(77,174,107);val hill=Path().apply{moveTo(0f,ground-20*d);lineTo(width*.24f,ground-165*d);lineTo(width*.5f,ground-20*d);close()};c.drawPath(hill,p)
  p.color=Color.rgb(54,145,91);val hill2=Path().apply{moveTo(width*.38f,ground-12*d);lineTo(width*.72f,ground-190*d);lineTo(width.toFloat(),ground-12*d);close()};c.drawPath(hill2,p)
  p.color=Color.rgb(100,190,80);c.drawRect(0f,ground,width.toFloat(),height.toFloat(),p);p.color=Color.rgb(119,74,43);c.drawRect(0f,ground+9*d,width.toFloat(),height.toFloat(),p)
  p.color=Color.rgb(72,174,70);c.drawRect(0f,ground,width.toFloat(),ground+9*d,p)
 }
 private fun drawCoins(c:Canvas){for(q in coins){c.save();c.rotate(sin(q.phase)*16,q.x,q.y);p.color=Color.rgb(255,190,22);c.drawOval(q.x-q.r*.7f,q.y-q.r,q.x+q.r*.7f,q.y+q.r,p);p.color=Color.rgb(255,238,135);p.style=Paint.Style.STROKE;p.strokeWidth=3*d;c.drawOval(q.x-q.r*.7f,q.y-q.r,q.x+q.r*.7f,q.y+q.r,p);p.style=Paint.Style.FILL;p.color=Color.rgb(164,99,0);p.textAlign=Paint.Align.CENTER;p.textSize=q.r*1.1f;c.drawText("$",q.x,q.y+q.r*.4f,p);c.restore()}}
 private fun drawMario(c:Canvas){val x=playerX*width;val y=ground-ph
  p.color=Color.rgb(40,52,111);c.drawRoundRect(x-24*d,y+32*d,x+24*d,ground,8*d,8*d,p)
  p.color=Color.rgb(215,45,38);c.drawRoundRect(x-28*d,y+12*d,x+28*d,y+42*d,7*d,7*d,p)
  p.color=Color.rgb(255,204,157);c.drawCircle(x,y+9*d,19*d,p)
  p.color=Color.rgb(205,35,31);c.drawRoundRect(x-24*d,y-3*d,x+24*d,y+7*d,5*d,5*d,p)
  p.color=Color.WHITE;c.drawCircle(x+7*d,y+9*d,3*d,p);p.color=Color.BLACK;c.drawCircle(x+8*d,y+9*d,1.5f*d,p)
  p.color=Color.rgb(76,43,29);c.drawRoundRect(x-23*d,ground-15*d,x-2*d,ground,5*d,5*d,p);c.drawRoundRect(x+2*d,ground-15*d,x+23*d,ground,5*d,5*d,p)
 }
 override fun onTouchEvent(e:MotionEvent):Boolean{when(e.action){MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE->{direction=if(e.x<width/2f)-1f else 1f;paused=false;invalidate();return true};MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->{direction=0f;return true}};return true}
}
