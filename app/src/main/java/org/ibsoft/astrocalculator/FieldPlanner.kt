package org.ibsoft.astrocalculator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.*

data class Frame(val width:Double,val height:Double,val angle:Float,val circle:Boolean)
@Composable fun FieldPlanner(greek:Boolean){
 fun t(a:String,b:String)=if(greek)b else a
 var focal by rememberSaveable{mutableStateOf("1000")};var width by rememberSaveable{mutableStateOf("23.5")};var height by rememberSaveable{mutableStateOf("15.7")};var eye by rememberSaveable{mutableStateOf("20")};var apparent by rememberSaveable{mutableStateOf("60")};var factor by rememberSaveable{mutableStateOf("1")};var targetX by rememberSaveable{mutableStateOf("30")};var targetY by rememberSaveable{mutableStateOf("30")};var visual by rememberSaveable{mutableStateOf(false)};var angle by rememberSaveable{mutableFloatStateOf(0f)}
 val frames=remember{mutableStateListOf<Frame>()}
 fun n(s:String)=s.replace(',','.').toDoubleOrNull()?.takeIf{it.isFinite()&&it>0&&it<1e7}
 val f=n(focal);val b=n(factor);val x=n(width);val y=n(height);val e=n(eye);val af=n(apparent);val tx=n(targetX);val ty=n(targetY)
 val current=if(f!=null&&b!=null&&(if(visual)e!=null&&af!=null else x!=null&&y!=null)) {val w=if(visual)af!!*e!!/(f*b) else Optics.fov(x!!,f*b);Frame(w,if(visual)w else Optics.fov(y!!,f*b),angle,visual)}else null
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text(t("Field comparison","Σύγκριση πεδίων"),style=MaterialTheme.typography.headlineMedium)
  Text(t("An angular-scale diagram, not a sky photograph. Add frames to compare equipment against a target of known angular size.","Διάγραμμα γωνιακής κλίμακας, όχι φωτογραφία ουρανού. Προσθέστε πλαίσια για σύγκριση εξοπλισμού με στόχο γνωστού γωνιακού μεγέθους."))
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(!visual,{visual=false},label={Text(t("Camera","Κάμερα"))});FilterChip(visual,{visual=true},label={Text(t("Visual","Οπτικό"))})}
  NumberField(t("Focal length (mm)","Εστιακή απόσταση (mm)"),focal){focal=it};NumberField(t("Barlow / reducer (×)","Barlow / μειωτής (×)"),factor){factor=it}
  if(visual){NumberField(t("Eyepiece (mm)","Προσοφθάλμιο (mm)"),eye){eye=it};NumberField(t("Apparent field (°)","Φαινόμενο πεδίο (°)"),apparent){apparent=it}}else{NumberField(t("Sensor width (mm)","Πλάτος αισθητήρα (mm)"),width){width=it};NumberField(t("Sensor height (mm)","Ύψος αισθητήρα (mm)"),height){height=it}}
  NumberField(t("Target width (arcmin)","Πλάτος στόχου (λεπτά τόξου)"),targetX){targetX=it};NumberField(t("Target height (arcmin)","Ύψος στόχου (λεπτά τόξου)"),targetY){targetY=it}
  Text(t("Rotation","Περιστροφή")+": ${angle.toInt()}°");Slider(angle,{angle=it},valueRange=0f..180f)
  if(current!=null&&tx!=null&&ty!=null){
   Text(fmt(current.width)+"° × "+fmt(current.height)+"°",style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary)
   val all=frames.toList()+current;val span=max(max(tx,ty)/60,all.maxOf{hypot(it.width,it.height)})*1.15
   Canvas(Modifier.fillMaxWidth().height(300.dp)){
    drawRect(Color(0xFF050A14));val scale=min(size.width,size.height)/span.toFloat();val cx=size.width/2;val cy=size.height/2
    for(i in 1..5){val pos=i/6f;drawLine(Color(0xFF202C48),Offset(size.width*pos,0f),Offset(size.width*pos,size.height));drawLine(Color(0xFF202C48),Offset(0f,size.height*pos),Offset(size.width,size.height*pos))}
    drawOval(Color(0xFF7C8BA9),Offset(cx-(tx/60*scale/2).toFloat(),cy-(ty/60*scale/2).toFloat()),Size((tx/60*scale).toFloat(),(ty/60*scale).toFloat()),style=Stroke(2f))
    all.forEachIndexed{i,a->val color=if(i==all.lastIndex)Gold else listOf(Color.Cyan,Color(0xFFEB89E1),Color(0xFF8FDCA6))[i%3];val w=(a.width*scale).toFloat();val h=(a.height*scale).toFloat();rotate(a.angle,Offset(cx,cy)){if(a.circle)drawCircle(color,w/2,Offset(cx,cy),style=Stroke(3f))else drawRect(color,Offset(cx-w/2,cy-h/2),Size(w,h),style=Stroke(3f))}}
   }
   Text(t("Grey: target • Gold: current setup","Γκρι: στόχος • Χρυσό: τρέχουσα διάταξη"),style=MaterialTheme.typography.bodySmall)
   Row{Button(onClick={if(frames.size<8)frames.add(current)},enabled=frames.size<8){Text(t("Add comparison","Προσθήκη σύγκρισης"))};TextButton(onClick={frames.clear()}){Text(t("Clear","Καθαρισμός"))}}
   frames.forEachIndexed{i,a->Row{Text("${i+1}: ${fmt(a.width)}° × ${fmt(a.height)}°",Modifier.weight(1f));TextButton(onClick={frames.removeAt(i)}){Text("×")}}}
  }else Text(t("Enter positive finite dimensions.","Εισαγάγετε θετικές πεπερασμένες διαστάσεις."),color=MaterialTheme.colorScheme.error)
 }
}
