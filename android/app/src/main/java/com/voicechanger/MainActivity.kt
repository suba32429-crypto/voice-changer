package com.voicechanger

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

private data class Voice(val name:String,val pitch:Float,val robot:Float,val distortion:Float,val echo:Float)
private val voices = listOf(
    Voice("Голос ребёнка",1.35f,.05f,.02f,.05f), Voice("Голос подростка",1.15f,.02f,.01f,.03f),
    Voice("Голос взрослого",1f,0f,0f,0f), Voice("Пожилой",.88f,.03f,.02f,.08f),
    Voice("Мужской низкий",.78f,0f,0f,0f), Voice("Мужской высокий",1.12f,0f,0f,0f),
    Voice("Женский мягкий",1.22f,.02f,0f,.02f), Voice("Женский низкий",.94f,0f,0f,0f),
    Voice("Робот",1f,.95f,.18f,.02f), Voice("Андроид",1.08f,.75f,.08f,.02f),
    Voice("Киборг",.92f,.85f,.3f,.02f), Voice("Инопланетянин",1.45f,.55f,.1f,.12f),
    Voice("Монстр",.62f,.2f,.2f,.12f), Voice("Демон",.68f,.55f,.28f,.15f),
    Voice("Эльф",1.28f,.12f,.02f,.08f), Voice("Гелиевый",1.65f,.05f,0f,0f),
    Voice("Под водой",.95f,.15f,.12f,.45f), Voice("Радио",.98f,.18f,.3f,.02f),
    Voice("Телефон",1f,.08f,.16f,0f), Voice("Глитч",1.12f,.8f,.55f,.02f),
    Voice("Цифровой",1f,.7f,.35f,.01f), Voice("Сломанный динамик",.9f,.15f,.75f,.02f),
    Voice("Призрак",1.18f,.3f,.08f,.75f), Voice("Космический",1.25f,.65f,.08f,.35f),
    Voice("Пещерный",.82f,.05f,.02f,.8f), Voice("Мультяшный",1.32f,.1f,.05f,.02f),
    Voice("Гигант",.58f,.08f,.04f,.12f), Voice("Карикатурный",1.48f,.22f,.08f,.03f),
    Voice("Диктор",.96f,.02f,0f,.04f), Voice("Радиоведущий",.92f,.08f,.05f,.03f),
    Voice("Игровой NPC",1.08f,.25f,.06f,.08f), Voice("Механический",.88f,.9f,.22f,.02f),
    Voice("Эхо",1f,.05f,0f,.95f), Voice("Глубокий бас",.68f,.02f,.02f,0f),
    Voice("Чипманк",1.8f,.08f,0f,0f), Voice("Ретро",.96f,.2f,.25f,.05f)
)
private data class Params(val pitch:Float=1f,val strength:Float=1f,val distortion:Float=0f,val robot:Float=0f,val echo:Float=0f,val gain:Float=1f)

class MainActivity:ComponentActivity(){
    private var engine:AudioEngine?=null
    private val permission=registerForActivityResult(ActivityResultContracts.RequestPermission()){}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        setContent { Screen({ip,port,p-> if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED){engine?.stop();engine=AudioEngine(ip,port){p.value}.also{it.start()}}else permission.launch(Manifest.permission.RECORD_AUDIO)},{engine?.stop();engine=null}) }
    }
    override fun onDestroy(){engine?.stop();super.onDestroy()}
}

@Composable private fun Screen(start:(String,Int,State<Params>)->Unit,stop:()->Unit){
    var chosen by remember{mutableIntStateOf(2)}
    var p by remember{mutableStateOf(Params())}
    val latest=rememberUpdatedState(p)
    var ip by remember{mutableStateOf("192.168.1.100")}
    var running by remember{mutableStateOf(false)}
    val v=voices[chosen]
    MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFB36BFF),background=Color(0xFF090611),surface=Color(0xFF171025))){
        Column(Modifier.fillMaxSize().background(Color(0xFF090611)).padding(14.dp)){
            Text("VOICE CHANGER",style=MaterialTheme.typography.headlineMedium,color=Color.White)
            Text("Голос в реальном времени • 36 эффектов",color=Color(0xFFBFA6FF))
            Spacer(Modifier.height(8.dp))
            Text("Выбранный голос: ${v.name}",color=Color.White,style=MaterialTheme.typography.titleMedium)
            Row(Modifier.weight(1f).fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
                LazyColumn(Modifier.weight(.85f).fillMaxHeight().background(Color(0xFF171025)).padding(6.dp)){
                    items(voices){voice->Text((if(voice==v)"● " else "○ ")+voice.name,Modifier.fillMaxWidth().clickable{chosen=voices.indexOf(voice);p=p.copy(pitch=voice.pitch,robot=voice.robot,distortion=voice.distortion,echo=voice.echo)}.padding(9.dp),color=Color.White)}
                }
                Column(Modifier.weight(1.15f).fillMaxHeight().verticalScroll(rememberScrollState()).background(Color(0xFF171025)).padding(10.dp)){
                    Text("НАСТРОЙКИ ЭФФЕКТОВ",color=Color.White,style=MaterialTheme.typography.titleMedium)
                    Control("Высота тона",p.pitch,.5f,2f){p=p.copy(pitch=it)}
                    Control("Сила эффекта",p.strength,0f,1f){p=p.copy(strength=it)}
                    Control("Искажение",p.distortion,0f,1f){p=p.copy(distortion=it)}
                    Control("Роботность",p.robot,0f,1f){p=p.copy(robot=it)}
                    Control("Эхо",p.echo,0f,1f){p=p.copy(echo=it)}
                    Control("Усиление (ограничено)",p.gain,.5f,2f){p=p.copy(gain=it)}
                }
            }
            OutlinedTextField(ip,{ip=it},label={Text("IP компьютера")},singleLine=true,modifier=Modifier.fillMaxWidth())
            Button(onClick={if(running){stop();running=false}else{start(ip,50005,latest);running=true}},modifier=Modifier.fillMaxWidth()){Text(if(running)"ОСТАНОВИТЬ ПЕРЕДАЧУ" else "НАЧАТЬ ПЕРЕДАЧУ НА ПК")}
            Text(if(running)"Передача активна" else "Передача выключена",color=if(running)Color.Green else Color.LightGray)
        }
    }
}
@Composable private fun Control(label:String,value:Float,min:Float,max:Float,onChange:(Float)->Unit){
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp)){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(label,color=Color.White);Text("%.2f".format(value),color=Color.LightGray)}
        Slider(value=value.coerceIn(min,max),onValueChange=onChange,valueRange=min..max)
    }
}
private class AudioEngine(private val host:String,private val port:Int,private val params:()->Params){
    @Volatile private var active=false
    private var thread:Thread?=null
    fun start(){active=true;thread=Thread{
        val rate=48000
        val min=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
        val rec=AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,maxOf(min,4096))
        val socket=DatagramSocket();val addr=InetAddress.getByName(host);val input=ShortArray(1024);val packet=ByteArray(4+input.size*2)
        var phase=0.0;var echo=0f
        try{rec.startRecording();while(active){val n=rec.read(input,0,input.size);if(n<=0)continue;val a=params()
            for(i in 0 until n){var x=input[i]/32768f*a.strength*a.gain
                if(a.distortion>0){val d=1+a.distortion*12;val clipped=(tanh((x*d).toDouble())/tanh(d.toDouble())).toFloat();x=x*(1-a.distortion)+clipped*a.distortion}
                if(a.robot>0){phase+=2*PI*70/rate;x=x*(1-a.robot)+x*sin(phase).toFloat()*a.robot}
                x+=echo*a.echo*.6f;echo=x*.3f
                x=(x*a.pitch).coerceIn(-1f,1f)
                val sample=(x.coerceIn(-.98f,.98f)*32767).toInt().toShort();val j=4+i*2
                packet[j]=sample.toInt().toByte();packet[j+1]=(sample.toInt() shr 8).toByte()
            }
            packet[0]='V'.code.toByte();packet[1]='C'.code.toByte();packet[2]='0'.code.toByte();packet[3]='1'.code.toByte()
            socket.send(DatagramPacket(packet,4+n*2,addr,port))
        }}catch(_:Exception){}finally{try{rec.stop()}catch(_:Exception){};rec.release();socket.close()}
    } .apply{name="VoiceChangerAudio";priority=Thread.MAX_PRIORITY;start()}}
    fun stop(){active=false;thread?.join(700);thread=null}
}
