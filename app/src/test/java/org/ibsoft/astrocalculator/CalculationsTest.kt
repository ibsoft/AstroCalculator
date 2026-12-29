package org.ibsoft.astrocalculator

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CalculationsTest {
 private fun calc(id:String,vararg overrides:Pair<String,String>):List<Answer>{val c=catalog.single{it.id==id};return c.calculate(c.inputs.associate{it.key to it.initial}+overrides.toMap())}
 @Test fun opticsReferenceCases(){
  assertEquals(1000.0,calc("focal")[0].value,1e-10)
  assertEquals(5.0,calc("ratio")[0].value,1e-10)
  assertEquals(50.0,calc("magnification")[0].value,1e-10)
  assertEquals(4.0,calc("magnification")[1].value,1e-10)
  assertEquals(20.0,calc("eyepiece")[0].value,1e-10)
  assertEquals(500.0,calc("max")[0].value,1e-10)
  assertEquals(350.0,calc("max")[1].value,1e-10)
  assertEquals(1.2,calc("visual")[0].value,1e-10)
  assertEquals(0.58,calc("resolution")[0].value,1e-10)
  assertEquals(0.69,calc("resolution")[1].value,1e-10)
  assertEquals(14.2051499783,calc("magnitude")[0].value,1e-8)
  assertEquals(4.0,calc("grasp","small" to "100")[0].value,1e-10)
 }
 @Test fun sensorAndDiagnosticsReferenceCases(){
  assertEquals(0.7755564,calc("scale")[0].value,1e-10)
  assertEquals(4.0,calc("pixelsize","x" to "24","nx" to "6000")[0].value,1e-10)
  val sensor=calc("chipsize","p" to "4","py" to "4","nx" to "6000","ny" to "4000")
  assertEquals(24.0,sensor[0].value,1e-10);assertEquals(16.0,sensor[1].value,1e-10);assertEquals(28.8444102037,sensor[2].value,1e-8)
  assertEquals(31.734,calc("filter")[0].value,1e-10)
  assertEquals(1.88,calc("dust")[0].value,1e-10)
  assertEquals(4.15558510638,calc("guide")[2].value,1e-8)
  assertEquals(2.0/3,calc("sampling")[1].value,1e-10)
  assertEquals(2.0,calc("sampling")[2].value,1e-10)
 }
 @Test fun angleConversionsAndFov(){
  assertEquals(90.0,Optics.fov(2000.0,1000.0),1e-10)
  assertEquals(90.0,calc("camera_fov","x" to "2000")[0].value,1e-10)
  assertEquals(90.0,calc("fieldstop","stop" to "2000")[0].value,1e-10)
  assertEquals(45.0,calc("binoangle","span" to "1000")[0].value,1e-10)
  assertEquals(1000.0,calc("binolinear","angle" to "45")[0].value,1e-8)
  assertEquals(65.0,calc("binoapparent")[0].value,1e-10)
  assertEquals(203.2,calc("inch")[0].value,1e-10)
  assertEquals(8.0,calc("mm","v" to "203.2")[0].value,1e-10)
 }
 @Test fun allDefaultCalculatorsAreFiniteAndBilingual(){assertEquals(23,catalog.size);catalog.forEach{c->assertTrue(c.title.el.isNotBlank());val r=c.calculate(c.inputs.associate{it.key to it.initial});assertTrue(r.isNotEmpty());assertTrue(r.all{it.value.isFinite()&&it.title.el.isNotBlank()})}}
 @Test fun invalidInputsRejectedAcrossCatalog(){catalog.forEach{c->val raw=c.inputs.associate{it.key to it.initial};for(value in listOf("","NaN","Infinity","-1")){assertThrows(IllegalArgumentException::class.java){try{c.calculate(raw+(c.inputs.first().key to value))}catch(e:IllegalStateException){throw IllegalArgumentException(e)}}}}}
 @Test fun domainConstraints(){assertThrows(IllegalArgumentException::class.java){calc("filter","gap" to "1000")};assertThrows(IllegalArgumentException::class.java){calc("sampling","low" to "5","high" to "2")};assertThrows(IllegalArgumentException::class.java){calc("scale","bin" to "1.5")};assertEquals(28.3,calc("filter","gap" to "0")[0].value,1e-10)}
 @Test fun decimalCommaAndBinning(){assertEquals(1.5511128,calc("scale","p" to "3,76","bin" to "2")[0].value,1e-10);assertEquals(100.0,calc("magnification","b" to "2")[0].value,1e-10)}
 @Test fun ephemerisAndImageScale(){val jan=diskAt(LocalDate.of(2026,1,3),false);val jul=diskAt(LocalDate.of(2026,7,4),false);assertTrue(jan.distance in 147e6..148e6);assertTrue(jul.distance in 151e6..153e6);assertTrue(jan.angular>jul.angular);val moon=diskAt(LocalDate.of(2026,12,29),true);assertTrue(moon.distance in 350000.0..410000.0);assertTrue(moon.angular in 1700.0..2100.0);assertEquals(1.0,Optics.projectedSize(1.0,206264.806247/1000,1000.0),1e-6)}
}
