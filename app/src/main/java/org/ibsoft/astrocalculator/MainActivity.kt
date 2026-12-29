package org.ibsoft.astrocalculator

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import java.util.Locale

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){installSplashScreen();super.onCreate(savedInstanceState);enableEdgeToEdge(statusBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),navigationBarStyle=SystemBarStyle.dark(android.graphics.Color.TRANSPARENT));setContent{App(this)}}
 fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
}
val Navy=Color(0xFF0B1020)
val Gold=Color(0xFFFFD27A)
fun fmt(n:Double)=if(n!=0.0&&(kotlin.math.abs(n)<0.001||kotlin.math.abs(n)>1e8))String.format(Locale.US,"%.4e",n) else String.format(Locale.US,"%.4f",n).trimEnd('0').trimEnd('.')
@Composable fun Panel(content:@Composable ColumnScope.()->Unit){Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}}
@Composable fun NumberField(label:String,value:String,modifier:Modifier=Modifier,onChange:(String)->Unit){OutlinedTextField(value,onChange,modifier.fillMaxWidth(),label={Text(label)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))}
@Composable fun App(host:MainActivity){
 val prefs=remember{host.getSharedPreferences("astro",0)}
 var greek by remember{mutableStateOf(prefs.getBoolean("greek",false))};var red by remember{mutableStateOf(prefs.getBoolean("red",false))}
 fun t(a:String,b:String)=if(greek)b else a
 var tab by rememberSaveable{mutableIntStateOf(0)};var selected by rememberSaveable{mutableStateOf<String?>(null)}
 var query by rememberSaveable{mutableStateOf("")}
 val colors=darkColorScheme(primary=if(red)Color(0xFFFF7569) else Gold,secondary=if(red)Color(0xFFDC554A) else Color(0xFF5AA9FF),background=if(red)Color(0xFF100000) else Navy,surface=if(red)Color(0xFF210605) else Color(0xFF121A31),onSurface=if(red)Color(0xFFFF9E91) else Color(0xFFE6EBF7),onBackground=if(red)Color(0xFFFF9E91) else Color(0xFFE6EBF7),onSurfaceVariant=if(red)Color(0xFFD38579) else Color(0xFF9AA7C7),outline=Color(0xFF354160),outlineVariant=if(red)Color(0xFF43201B) else Color(0xFF263551))
 MaterialTheme(colorScheme=colors,typography=AstroTypography){Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background){
  Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding()){
   Row(Modifier.fillMaxWidth().padding(16.dp),verticalAlignment=Alignment.CenterVertically){Icon(painterResource(R.drawable.astro_mark),null,Modifier.size(42.dp),tint=Color.Unspecified);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text("AstroCalculator",style=MaterialTheme.typography.titleLarge);Text(t("PRECISION UNDER THE STARS · OFFLINE","ΑΚΡΙΒΕΙΑ ΚΑΤΩ ΑΠΟ ΤΑ ΑΣΤΡΑ · OFFLINE"),style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.secondary)};TextButton(onClick={red=!red;prefs.edit().putBoolean("red",red).apply()}){Text(if(red)t("Day","Ημέρα") else t("Night","Νύχτα"))}}
   Box(Modifier.weight(1f)){
    when(tab){
     0->{val calc=catalog.find{it.id==selected};if(calc!=null){BackHandler{selected=null};CalculatorScreen(calc,greek,host,{selected=null})}else LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
      item{HomeHero(greek)}
      item{OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text(t("Find a calculator","Αναζήτηση υπολογιστή"))},leadingIcon={Icon(painterResource(R.drawable.ic_search),null)},shape=RoundedCornerShape(16.dp),singleLine=true)}
      catalog.filter{query.isBlank()||it.title.en.contains(query,true)||it.title.el.contains(query,true)||it.group.text(greek).contains(query,true)}.groupBy{it.group}.forEach{(group,entries)->
       item{Text(group.text(greek),style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.secondary)}
       items(entries,key={it.id}){c->CalculatorTile(c,greek){selected=c.id}}
      }
     }}
     1->FieldPlanner(greek)
     2->ImageLab(host,greek)
     else->Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
      Text(t("Settings & science","Ρυθμίσεις & επιστήμη"),style=MaterialTheme.typography.headlineMedium)
      Panel{Text(t("Language","Γλώσσα"));Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){FilterChip(!greek,{greek=false;prefs.edit().putBoolean("greek",false).apply()},label={Text("English")});FilterChip(greek,{greek=true;prefs.edit().putBoolean("greek",true).apply()},label={Text("Ελληνικά")})}}
      Panel{Text(t("Offline by design","Σχεδιασμένο για χρήση offline"),style=MaterialTheme.typography.titleLarge);Text(t("No internet permission, web pages, accounts or tracking. Values and saved setups stay on this device. Import and export images using Android’s file picker.","Χωρίς άδεια διαδικτύου, ιστοσελίδες, λογαριασμούς ή παρακολούθηση. Τιμές και διατάξεις μένουν στη συσκευή. Εισαγωγή και εξαγωγή εικόνων με τον επιλογέα αρχείων Android."))}
      Panel{Text(t("Scientific assumptions","Επιστημονικές παραδοχές"),style=MaterialTheme.typography.titleLarge);Text(t("Equipment must be entered from its specifications. Calculators include their formula and limitations. Image distances are projected dimensions, not surface-corrected lengths. Image resizing changes plate scale. Date calculations use 12:00 UTC and geocentric distance.","Ο εξοπλισμός εισάγεται από τις προδιαγραφές του. Κάθε υπολογιστής περιλαμβάνει τύπο και περιορισμούς. Οι μετρήσεις εικόνων είναι προβολές, όχι διορθωμένα μήκη επιφανείας. Η αλλαγή μεγέθους εικόνας αλλάζει την κλίμακα. Οι ημερομηνίες χρησιμοποιούν 12:00 UTC και γεωκεντρική απόσταση."))}
      Panel{Text(t("Support AstroCalculator","Υποστήριξη του AstroCalculator"),style=MaterialTheme.typography.titleLarge);Button(onClick={runCatching{host.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.paypal.com/paypalme/insbhrs/4EUR")))}.onFailure{host.toast(t("No browser available","Δεν υπάρχει διαθέσιμος περιηγητής"))}},modifier=Modifier.fillMaxWidth()){Text(t("Buy me a coffee · €4 ↗","Κέρασέ με έναν καφέ · 4 € ↗"))};Text(t("Opens PayPal in your browser. Internet is needed only for this optional support link.","Ανοίγει το PayPal στον περιηγητή. Διαδίκτυο χρειάζεται μόνο για αυτόν τον προαιρετικό σύνδεσμο υποστήριξης."),style=MaterialTheme.typography.bodySmall)}
      Panel{Text(t("Credits","Συντελεστές"),style=MaterialTheme.typography.titleLarge);Text("AstroCalculator · 1.0.1\nIoannis (Yannis) A. Bouhras · IBSoft");Text(t("Independent native implementation inspired by the calculator collection at astronomy.tools. No website code, equipment database or survey images are bundled.","Ανεξάρτητη εγγενής υλοποίηση εμπνευσμένη από τη συλλογή astronomy.tools. Δεν περιλαμβάνει κώδικα ιστοτόπου, βάση εξοπλισμού ή εικόνες επισκοπήσεων."));Text("Astronomy Engine © Don Cross · MIT");var show by remember{mutableStateOf(false)};TextButton(onClick={show=!show}){Text(t("Open-source licence","Άδεια ανοικτού κώδικα"))};if(show)Text(remember{host.assets.open("ASTRONOMY-LICENSE.txt").bufferedReader().use{it.readText()}},style=MaterialTheme.typography.bodySmall)}
     }
    }
   }
   NavigationBar(containerColor=MaterialTheme.colorScheme.surface){listOf(R.drawable.ic_calculate to t("Calculate","Υπολογισμοί"),R.drawable.ic_field to t("Field","Πεδίο"),R.drawable.ic_images to t("Images","Εικόνες"),R.drawable.ic_settings to t("Settings","Ρυθμίσεις")).forEachIndexed{i,(icon,label)->NavigationBarItem(tab==i,{tab=i},icon={Icon(painterResource(icon),null,Modifier.size(24.dp))},label={Text(label,maxLines=1,style=MaterialTheme.typography.labelSmall)})}}
  }
 }}
}
@Composable fun CalculatorScreen(c:Calculator,greek:Boolean,host:MainActivity,onBack:()->Unit){
 fun t(a:String,b:String)=if(greek)b else a
 val prefs=remember{host.getSharedPreferences("astro",0)}
 val raw=remember(c.id){mutableStateMapOf<String,String>().apply{c.inputs.forEach{put(it.key,prefs.getString(c.id+"."+it.key,it.initial)?:it.initial)}}}
 val result=runCatching{c.calculate(raw)}.getOrNull()
 var saveDialog by remember{mutableStateOf(false)};var loadDialog by remember{mutableStateOf(false)};var name by remember{mutableStateOf("")}
 val setups=remember(c.id){mutableStateMapOf<String,String>().apply{val j=runCatching{JSONObject(prefs.getString("setups."+c.id,"{}")!!)}.getOrDefault(JSONObject());j.keys().forEach{put(it,j.getString(it))}}}
 fun persist(){prefs.edit().putString("setups."+c.id,JSONObject(setups.toMap()).toString()).apply()}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  TextButton(onClick=onBack){Text("← "+t("All calculators","Όλοι οι υπολογιστές"))};Text(c.title.text(greek),style=MaterialTheme.typography.headlineMedium)
  Panel{Text(c.formula,color=MaterialTheme.colorScheme.primary);Text(c.explanation.text(greek),style=MaterialTheme.typography.bodyMedium)}
  c.inputs.forEach{f->NumberField(f.title.text(greek)+" ("+f.unit+")",raw[f.key]?:""){v->raw[f.key]=v;prefs.edit().putString(c.id+"."+f.key,v).apply()}}
  if(result==null)Text(t("Enter valid numbers in every field. Values must be positive (zero is allowed for conversions and filter distance); counts and binning must be whole numbers. Check range/order constraints.","Συμπληρώστε έγκυρους αριθμούς. Απαιτούνται θετικές τιμές (μηδέν επιτρέπεται στις μετατροπές και την απόσταση φίλτρου), ακέραια πλήθη και binning. Ελέγξτε όρια και σειρά τιμών."),color=MaterialTheme.colorScheme.error)
  else Panel{Text(t("Results","Αποτελέσματα"),style=MaterialTheme.typography.titleLarge);result.forEach{a->Text(a.title.text(greek),color=MaterialTheme.colorScheme.onSurfaceVariant);Text(fmt(a.value)+" "+a.unit,style=MaterialTheme.typography.headlineMedium,color=MaterialTheme.colorScheme.primary)}
   if(c.id=="sampling"){val x=result[0].value;Text(if(x<result[1].value)t("Oversampled","Υπερδειγματοληψία") else if(x>result[2].value)t("Undersampled","Υποδειγματοληψία") else t("Within suggested sampling band","Εντός προτεινόμενου εύρους"))}
  }
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={saveDialog=true},enabled=result!=null){Text(t("Save setup","Αποθήκευση"))};OutlinedButton(onClick={loadDialog=true},enabled=setups.isNotEmpty()){Text(t("Load","Φόρτωση"))};TextButton(onClick={c.inputs.forEach{raw[it.key]=it.initial;prefs.edit().remove(c.id+"."+it.key).apply()}}){Text(t("Reset","Επαναφορά"))}}
 }
 if(saveDialog)AlertDialog(onDismissRequest={saveDialog=false},title={Text(t("Name this setup","Όνομα διάταξης"))},text={OutlinedTextField(name,{name=it.take(60)},singleLine=true)},confirmButton={TextButton(enabled=name.isNotBlank(),onClick={setups[name.trim()]=JSONObject(raw.toMap()).toString();persist();saveDialog=false;host.toast(t("Setup saved","Η διάταξη αποθηκεύτηκε"))}){Text(t("Save","Αποθήκευση"))}},dismissButton={TextButton(onClick={saveDialog=false}){Text(t("Cancel","Ακύρωση"))}})
 if(loadDialog)AlertDialog(onDismissRequest={loadDialog=false},title={Text(t("Saved setups","Αποθηκευμένες διατάξεις"))},text={Column(Modifier.verticalScroll(rememberScrollState())){setups.keys.sorted().forEach{n->Row{TextButton(onClick={val j=JSONObject(setups.getValue(n));c.inputs.forEach{val value=j.optString(it.key,it.initial);raw[it.key]=value;prefs.edit().putString(c.id+"."+it.key,value).apply()};loadDialog=false},modifier=Modifier.weight(1f)){Text(n)};TextButton(onClick={setups.remove(n);persist()}){Text("×")}}}}},confirmButton={TextButton(onClick={loadDialog=false}){Text(t("Close","Κλείσιμο"))}})
}
