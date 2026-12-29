package org.ibsoft.astrocalculator

import android.app.DatePickerDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.view.MotionEvent
import android.view.View
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.cosinekitty.astronomy.*
import java.time.LocalDate
import kotlin.math.*

data class Disk(val distance:Double,val diameter:Double){val angular get()=Math.toDegrees(2*asin(diameter/2/distance))*3600}
fun diskAt(date:LocalDate,moon:Boolean):Disk{
 require(date.year in 1900..2100)
 val t=Time(date.year,date.monthValue,date.dayOfMonth,12,0,0.0)
 val distance=(if(moon)geoMoon(t) else geoVector(Body.Sun,t,Aberration.Corrected)).length()*149597870.7
 return Disk(distance,if(moon)3474.8 else 1391400.0)
}
data class Loaded(val bitmap:Bitmap,val originalWidth:Int,val originalHeight:Int)
fun loadImage(context:Context,uri:Uri):Loaded{
 val opt=BitmapFactory.Options().apply{inJustDecodeBounds=true};context.contentResolver.openInputStream(uri).use{BitmapFactory.decodeStream(it,null,opt)}
 require(opt.outWidth>0&&opt.outHeight>0)
 val rotation=context.contentResolver.openInputStream(uri).use{ExifInterface(it!!).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL)}
 var sample=1;while(max(opt.outWidth,opt.outHeight)/sample>2048)sample*=2
 val bitmap=context.contentResolver.openInputStream(uri).use{BitmapFactory.decodeStream(it,null,BitmapFactory.Options().apply{inSampleSize=sample})}?:error("image")
 val matrix=Matrix();when(rotation){2->matrix.setScale(-1f,1f);3->matrix.setRotate(180f);4->matrix.setScale(1f,-1f);5->{matrix.setRotate(90f);matrix.postScale(-1f,1f)};6->matrix.setRotate(90f);7->{matrix.setRotate(-90f);matrix.postScale(-1f,1f)};8->matrix.setRotate(-90f)}
 val rotated=Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,matrix,true)
 return Loaded(rotated,if(rotation in 5..8)opt.outHeight else opt.outWidth,if(rotation in 5..8)opt.outWidth else opt.outHeight)
}
data class Mark(val type:Int,val x1:Float,val y1:Float,val x2:Float,val y2:Float)
class MeasureView(context:Context):View(context){
 var loaded:Loaded?=null
 var mode=0
 var pixelValue=1.0
 var units="px"
 var earthPixels=1.0
 var onChange:(List<Mark>)->Unit={}
 val marks=mutableListOf<Mark>()
 private var start:Pair<Float,Float>?=null
 private var pending:Mark?=null
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 fun frame(w:Int=width,h:Int=height):RectF{val b=loaded?.bitmap?:return RectF();val s=min(w.toFloat()/b.width,h.toFloat()/b.height);val x=(w-b.width*s)/2;val y=(h-b.height*s)/2;return RectF(x,y,x+b.width*s,y+b.height*s)}
 fun length(m:Mark):Double{val img=loaded?:return 0.0;return hypot((m.x2-m.x1)*img.originalWidth.toDouble(),(m.y2-m.y1)*img.originalHeight.toDouble())}
 override fun onDraw(canvas:AndroidCanvas){super.onDraw(canvas);render(canvas,width,height,true)}
 fun render(canvas:AndroidCanvas,w:Int,h:Int,preview:Boolean){
  canvas.drawColor(AndroidColor.rgb(5,10,20));val img=loaded?:return;val r=frame(w,h);paint.style=Paint.Style.FILL;canvas.drawBitmap(img.bitmap,null,r,paint)
  for(m in marks+(if(preview)listOfNotNull(pending) else emptyList())){
   val x=r.left+m.x1*r.width();val y=r.top+m.y1*r.height();val x2=r.left+m.x2*r.width();val y2=r.top+m.y2*r.height()
   paint.color=AndroidColor.rgb(255,210,122);paint.strokeWidth=max(2f,w/400f);paint.style=Paint.Style.STROKE
   val label=if(m.type==2){val radius=(earthPixels/img.originalWidth*r.width()/2).toFloat();paint.color=AndroidColor.CYAN;canvas.drawCircle(x,y,radius,paint);canvas.drawLine(x-radius,y,x+radius,y,paint);canvas.drawLine(x,y-radius,x,y+radius,paint);"Earth / Γη · 12,742 km"}else{if(m.type==0)canvas.drawLine(x,y,x2,y2,paint)else canvas.drawCircle((x+x2)/2,(y+y2)/2,hypot(x2-x,y2-y)/2,paint);fmt(length(m)*pixelValue)+" "+units}
   paint.style=Paint.Style.FILL;paint.textSize=max(12f,w/48f);val lx=x.coerceIn(0f,max(0f,w-paint.measureText(label)));val ly=(y-8).coerceIn(paint.textSize,h.toFloat());paint.setShadowLayer(3f,1f,1f,AndroidColor.BLACK);canvas.drawText(label,lx,ly,paint);paint.clearShadowLayer()
  }
 }
 override fun onTouchEvent(event:MotionEvent):Boolean{
  if(loaded==null)return false
  val r=frame();val x=((event.x-r.left)/r.width()).coerceIn(0f,1f);val y=((event.y-r.top)/r.height()).coerceIn(0f,1f)
  when(event.actionMasked){MotionEvent.ACTION_DOWN->{if(!r.contains(event.x,event.y))return false;parent.requestDisallowInterceptTouchEvent(true);start=x to y;pending=Mark(mode,x,y,x,y);return true}
   MotionEvent.ACTION_MOVE->{val s=start?:return false;pending=if(mode==2)Mark(2,x,y,x,y)else Mark(mode,s.first,s.second,x,y);invalidate();return true}
   MotionEvent.ACTION_UP->{val s=start?:return false;val m=if(mode==2)Mark(2,x,y,x,y)else Mark(mode,s.first,s.second,x,y);if(mode==2||length(m)>1){marks.add(m);onChange(marks.toList())};start=null;pending=null;parent.requestDisallowInterceptTouchEvent(false);performClick();invalidate();return true}
   MotionEvent.ACTION_CANCEL->{start=null;pending=null;parent.requestDisallowInterceptTouchEvent(false);invalidate()}}
  return true
 }
 override fun performClick():Boolean{super.performClick();return true}
 fun export():Bitmap{val img=loaded?:error("image");return Bitmap.createBitmap(img.bitmap.width,img.bitmap.height,Bitmap.Config.ARGB_8888).also{render(AndroidCanvas(it),it.width,it.height,false)}}
}
@Composable fun ImageLab(host:MainActivity,greek:Boolean){
 fun t(a:String,b:String)=if(greek)b else a
 var body by rememberSaveable{mutableIntStateOf(0)};var date by rememberSaveable{mutableStateOf(LocalDate.now().toString())};var focal by rememberSaveable{mutableStateOf("1000")};var pixel by rememberSaveable{mutableStateOf("3.76")};var bin by rememberSaveable{mutableStateOf("1")};var factor by rememberSaveable{mutableStateOf("1")};var ratio by rememberSaveable{mutableStateOf("5")};var calibrated by rememberSaveable{mutableStateOf("")};var mode by rememberSaveable{mutableIntStateOf(0)}
 var loaded by remember{mutableStateOf<Loaded?>(null)};var view by remember{mutableStateOf<MeasureView?>(null)};var marks by remember{mutableStateOf<List<Mark>>(emptyList())}
 val disk=remember(date,body){runCatching{diskAt(LocalDate.parse(date),body==1)}.getOrNull()}
 fun n(s:String)=s.replace(',','.').toDoubleOrNull()?.takeIf{it.isFinite()&&it>0&&it<1e10}
 val f=n(focal);val p=n(pixel);val b=n(bin);val multiplier=n(factor);val fr=n(ratio);val manual=n(calibrated)
 val scale=if(f!=null&&p!=null&&b!=null&&multiplier!=null&&b==floor(b)&&b<=16)Optics.scale(p,f*multiplier,b) else null
 val valid=(calibrated.isBlank()||manual!=null||body==2)&&if(body==2)p!=null&&b!=null&&fr!=null&&b==floor(b)&&b<=16 else disk!=null&&(manual!=null||scale!=null)
 val pixelKm=if(disk!=null){if(manual!=null)disk.diameter/manual else if(scale!=null)Optics.projectedSize(1.0,scale,disk.distance)else 0.0}else 0.0
 val value=if(body==2&&(p!=null&&b!=null&&fr!=null))p*b*fr/1000 else pixelKm
 val pick=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->if(uri!=null)runCatching{loadImage(host,uri)}.onSuccess{loaded=it;marks=emptyList();view?.marks?.clear();view?.invalidate();host.toast(t("Image loaded locally","Η εικόνα φορτώθηκε τοπικά"))}.onFailure{host.toast(t("Unable to read this image","Αδυναμία ανάγνωσης εικόνας"))}}
 val save=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")){uri->if(uri!=null)runCatching{val bitmap=view!!.export();host.contentResolver.openOutputStream(uri).use{requireNotNull(it);check(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))};bitmap.recycle()}.onSuccess{host.toast(t("Annotated image saved","Η σχολιασμένη εικόνα αποθηκεύτηκε"))}.onFailure{host.toast(t("Unable to save image","Αδυναμία αποθήκευσης εικόνας"))}}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text(t("Image measurement lab","Εργαστήριο μέτρησης εικόνων"),style=MaterialTheme.typography.headlineMedium)
  Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(t("Sun","Ήλιος"),t("Moon","Σελήνη"),t("Dust","Σκόνη")).forEachIndexed{i,label->FilterChip(body==i,{body=i;view?.marks?.clear();marks=emptyList();view?.invalidate();if(body!=0&&mode==2)mode=0},label={Text(label)})}}
  if(body!=2){Button(onClick={val d=LocalDate.parse(date);DatePickerDialog(host,{_,y,m,day->date=LocalDate.of(y,m+1,day).toString()},d.year,d.monthValue-1,d.dayOfMonth).show()}){Text(date+" · 12:00 UTC")}}
  NumberField(t("Focal length (mm)","Εστιακή απόσταση (mm)"),focal){focal=it};NumberField(t("Pixel size (µm)","Μέγεθος pixel (µm)"),pixel){pixel=it};NumberField(t("Binning (1–16)","Binning (1–16)"),bin){bin=it};NumberField(t("Barlow / reducer (×)","Barlow / μειωτής (×)"),factor){factor=it}
  if(body==2)NumberField(t("Effective focal ratio (f/)","Ενεργός εστιακός λόγος (f/)"),ratio){ratio=it}
  else NumberField(t("Measured full disk diameter (px), optional","Μετρημένη πλήρης διάμετρος δίσκου (px), προαιρετικά"),calibrated){calibrated=it}
  if(valid)Panel{
   if(body!=2&&disk!=null){Text(t("Geocentric distance","Γεωκεντρική απόσταση")+": "+fmt(disk.distance)+" km");Text(t("Angular diameter","Γωνιακή διάμετρος")+": "+fmt(disk.angular)+"″");if(scale!=null){Text(t("Equipment plate scale","Κλίμακα εξοπλισμού")+": "+fmt(scale)+"″/px");Text(t("Predicted disk diameter","Προβλεπόμενη διάμετρος δίσκου")+": "+fmt(disk.angular/scale)+" px")};Text(t("Measurement scale","Κλίμακα μέτρησης")+": "+fmt(value)+" km/px");if(body==0)Text(t("Earth overlay diameter","Διάμετρος συμβόλου Γης")+": "+fmt(12742/value)+" px")}
   else Text(t("Sensor distance per shadow pixel","Απόσταση αισθητήρα ανά pixel σκιάς")+": "+fmt(value)+" mm/px")
  }else Text(t("Enter valid positive values; date range 1900–2100.","Εισαγάγετε έγκυρες θετικές τιμές· ημερομηνίες 1900–2100."),color=MaterialTheme.colorScheme.error)
  Text(t("Measurements are projected sizes. Foreshortening near the limb is not corrected. For resized images, enter the measured full-disk diameter or update the effective pixel scale. A cropped partial disk cannot provide full-disk calibration.","Οι μετρήσεις είναι προβαλλόμενα μεγέθη. Δεν διορθώνεται η βράχυνση κοντά στο χείλος. Σε εικόνες με αλλαγή μεγέθους εισαγάγετε τη μετρημένη πλήρη διάμετρο ή διορθώστε την κλίμακα. Ένας κομμένος δίσκος δεν δίνει βαθμονόμηση πλήρους δίσκου."),style=MaterialTheme.typography.bodySmall)
  Button(onClick={pick.launch(arrayOf("image/*"))}){Text(t("Import image","Εισαγωγή εικόνας"))}
  if(loaded!=null){
   Text("${loaded!!.originalWidth} × ${loaded!!.originalHeight} px · "+t("export up to 2048 px","εξαγωγή έως 2048 px"))
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(t("Line","Γραμμή"),t("Circle","Κύκλος")).forEachIndexed{i,label->FilterChip(mode==i,{mode=i},label={Text(label)})};if(body==0)FilterChip(mode==2,{mode=2},label={Text(t("Earth","Γη"))})}
   Text(t("Drag across a feature. Circle uses the drag endpoints as its diameter. Earth: tap or drag to place a scale symbol.","Σύρετε πάνω στο χαρακτηριστικό. Ο κύκλος χρησιμοποιεί τα άκρα ως διάμετρο. Γη: πατήστε ή σύρετε για τοποθέτηση συμβόλου κλίμακας."))
   if(valid)AndroidView(modifier=Modifier.fillMaxWidth().height(360.dp),factory={MeasureView(it).also{v->view=v;v.marks.addAll(marks);v.onChange={marks=it}}},update={v->v.loaded=loaded;v.mode=mode;v.pixelValue=value;v.units=if(body==2)"mm" else "km";v.earthPixels=if(value>0)12742/value else 0.0;v.invalidate()})
   Row{TextButton(onClick={view?.marks?.clear();marks=emptyList();view?.invalidate()}){Text(t("Clear all","Καθαρισμός"))};Button(onClick={save.launch("AstroCalculator-$date.png")},enabled=valid&&marks.isNotEmpty()){Text(t("Export PNG","Εξαγωγή PNG"))}}
   marks.forEachIndexed{i,m->Row{val len=(view?.length(m)?:0.0)*value;Text(if(m.type==2)t("Earth scale symbol","Σύμβολο κλίμακας Γης") else "${i+1}: ${fmt(len)} "+(if(body==2)"mm" else "km · ${fmt(len/1.609344)} mi"),Modifier.weight(1f));TextButton(onClick={view?.marks?.removeAt(i);marks=view?.marks?.toList()?:emptyList();view?.invalidate()}){Text("×")}}}
  }
 }
}
