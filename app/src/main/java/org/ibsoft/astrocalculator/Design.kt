package org.ibsoft.astrocalculator

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.*

@Composable fun HomeHero(greek:Boolean){
 val primary=MaterialTheme.colorScheme.primary;val secondary=MaterialTheme.colorScheme.secondary
 Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface,secondary.copy(alpha=.14f))),RoundedCornerShape(24.dp)).border(1.dp,secondary.copy(alpha=.3f),RoundedCornerShape(24.dp))){
  Canvas(Modifier.matchParentSize()){
   val c=Offset(size.width*.88f,size.height*.28f)
   for(i in 1..3)drawCircle(secondary.copy(alpha=.13f),size.width*.15f*i,c,style=Stroke(1f))
   for(i in 0..15){val x=((i*73+13)%101)/100f*size.width;val y=((i*29+17)%97)/100f*size.height;drawCircle(primary.copy(alpha=.2f),if(i%3==0)2.2f else 1.2f,Offset(x,y))}
  }
  Column(Modifier.padding(22.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){Icon(painterResource(R.drawable.ic_star),null,Modifier.size(18.dp),tint=primary);Text(if(greek)"ΑΣΤΡΟΝΟΜΙΑ ΣΤΗΝ ΤΣΕΠΗ ΣΟΥ" else "YOUR POCKET OBSERVATORY",style=MaterialTheme.typography.labelSmall,color=primary)}
   Text(if(greek)"Κάθε λεπτομέρεια\nμετράει." else "Every detail\ncounts.",style=MaterialTheme.typography.headlineLarge)
   Text(if(greek)"Από τα οπτικά μέχρι τα άστρα. Υπολογισμοί με σαφήνεια, χωρίς διαδίκτυο." else "From optics to the stars. Clear calculations, wherever you observe.",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(if(greek)"23 εργαλεία" else "23 tools","100% offline").forEach{Text(it,Modifier.background(primary.copy(alpha=.1f),RoundedCornerShape(8.dp)).padding(horizontal=10.dp,vertical=6.dp),color=primary,style=MaterialTheme.typography.labelSmall)}}
  }
 }
}
@Composable fun CalculatorTile(c:Calculator,greek:Boolean,onClick:()->Unit){
 val icon=when(c.group){optics->R.drawable.ic_telescope;binoculars->R.drawable.ic_binoculars;imaging->R.drawable.ic_camera;helpers->R.drawable.ic_guide;else->R.drawable.ic_ruler}
 Card(onClick=onClick,shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)){
  Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)){
   Box(Modifier.size(46.dp).background(MaterialTheme.colorScheme.secondary.copy(alpha=.12f),RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center){Icon(painterResource(icon),null,Modifier.size(26.dp),tint=MaterialTheme.colorScheme.secondary)}
   Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(c.title.text(greek),style=MaterialTheme.typography.titleMedium);Text(c.inputs.size.toString()+if(greek)" παράμετροι · με επεξήγηση" else " inputs · explained",style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)}
   Icon(painterResource(R.drawable.ic_arrow),null,Modifier.size(18.dp),tint=MaterialTheme.colorScheme.primary)
  }
 }
}
