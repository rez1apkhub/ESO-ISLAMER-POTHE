package com.esoislamerpothe.app.feature.prayer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.*

private data class V(val x: Float,val y: Float,val z: Float) {
    operator fun plus(b: V)=V(x+b.x,y+b.y,z+b.z)
    operator fun minus(b: V)=V(x-b.x,y-b.y,z-b.z)
    operator fun times(s: Float)=V(x*s,y*s,z*s)
    fun dot(b: V)=x*b.x+y*b.y+z*b.z
    fun cross(b: V)=V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x)
    fun unit()=this*(1f/sqrt(dot(this)).coerceAtLeast(.00001f))
}
private data class Face(val a: V,val b: V,val c: V,val color: Color)
private fun MutableList<Face>.surface(a: V,b: V,rx: Float,rz: Float,color: Color, taper: Float=1f, rings: Int=16, slices: Int=24) {
    val axis=(b-a).unit(); val u=axis.cross(if(abs(axis.x)<.9f) V(1f,0f,0f) else V(0f,0f,1f)).unit(); val v=axis.cross(u).unit()
    fun point(i:Int,j:Int):V {
        val t=PI.toFloat()*i/rings; val q=2*PI.toFloat()*j/slices
        val r=sin(t)*(1f+(taper-1f)*i/rings.toFloat())
        return a+(b-a)*((1f-cos(t))/2f)+u*(rx*r*cos(q))+v*(rz*r*sin(q))
    }
    for(i in 0 until rings) for(j in 0 until slices) {
        val p=point(i,j);val q=point(i+1,j);val r=point(i+1,j+1);val s=point(i,j+1)
        add(Face(p,q,r,color));add(Face(p,r,s,color))
    }
}
internal fun DrawScope.drawPrayerMesh(p: List<Float>, female:Boolean,yaw:Float,pitch:Float,zoom:Float, batterySaver: Boolean = false) {
    drawRect(brush = androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF182F35), Color(0xFF52716B))))
    val faces=mutableListOf<Face>()
    fun joint(i:Int,x:Float=0f)=V(x,(.87f-p[i*2+1])*2.5f,(p[i*2]-.5f)*2.5f)
    val cloth=if(female) Color(0xFF70528B) else Color(0xFFE6E1CF)
    val skin=Color(0xFFB78362);val dark=if(female) Color(0xFF4D365F) else Color(0xFFB6B3A4)
    val head=joint(0);val shoulder=joint(1);val hip=joint(2)
    // Optional low-detail mesh reduces generated triangles without changing joint positions.
    val rings = if (batterySaver) 10 else 16
    val slices = if (batterySaver) 16 else 24
    fun body(a:V,b:V,w:Float,d:Float,c:Color,t:Float=1f)=faces.surface(a,b,w,d,c,t,rings,slices)
    val mat=Color(0xFF397D69)
    val a=V(-.52f,-.025f,-.85f);val b=V(.52f,-.025f,-.85f);val c=V(.52f,-.025f,1.15f);val d=V(-.52f,-.025f,1.15f)
    faces.add(Face(a,b,c,mat));faces.add(Face(a,c,d,mat))
    // Raised woven border, modeled in world coordinates.
    fun tile(x1:Float,z1:Float,x2:Float,z2:Float,col:Color) {
        val a=V(x1,-.020f,z1); val b=V(x2,-.020f,z1); val c=V(x2,-.020f,z2); val d=V(x1,-.020f,z2)
        faces.add(Face(a,b,c,col)); faces.add(Face(a,c,d,col))
    }
    val trim=Color(0xFFD4B87A)
    tile(-.49f,-.82f,-.46f,1.12f,trim); tile(.46f,-.82f,.49f,1.12f,trim)
    tile(-.46f,-.82f,.46f,-.79f,trim); tile(-.46f,1.09f,.46f,1.12f,trim)
    for(side in listOf(-1f,1f)) {
        val h=joint(2,side*.13f);val k=joint(3,side*.14f);val f=joint(4,side*.14f)
        body(h,k,.135f,.14f,dark);body(k,f,.105f,.11f,cloth)
        body(f+V(0f,.045f,-.10f),f+V(0f,.045f,.16f),.085f,.055f,skin)
        val sh=joint(1,side*.22f);val el=joint(5,side*.24f);val hand=joint(6,side*.19f)
        body(sh,el,.09f,.10f,cloth);body(el,hand,.075f,.08f,cloth)
        body(hand+V(0f,.04f,-.035f),hand+V(0f,-.04f,.065f),.055f,.04f,skin)
    }
    body(shoulder+(shoulder-hip)*.16f,hip+(hip-shoulder)*.35f,.27f,.17f,cloth,if(female)1.35f else 1f)
    // Continuous garment volume over the hips and thighs; procedural, not a rigged human asset.
    val hem = joint(3) + (joint(4)-joint(3)) * (if(female) .82f else .25f)
    body(hip+(shoulder-hip)*.20f,hem,.27f,.19f,cloth,1.18f)
    body(shoulder,head,.08f,.08f,skin)
    if(female) body(head+V(0f,.23f,-.025f),shoulder+V(0f,-.13f,-.025f),.19f,.16f,dark)
    body(head+V(0f,.19f,.025f),head+V(0f,-.17f,.025f),.125f,.115f,skin)
    if(!female) body(head+V(0f,.24f,0f),head+V(0f,.08f,0f),.137f,.125f,cloth)
    val ya=yaw*PI.toFloat()/180f;val pi=pitch*PI.toFloat()/180f
    fun camera(v:V):V { val t=v-V(0f,.85f,.15f);val x=t.x*cos(ya)-t.z*sin(ya);val z=t.x*sin(ya)+t.z*cos(ya);return V(x,t.y*cos(pi)-z*sin(pi),t.y*sin(pi)+z*cos(pi)) }
    val scale=min(size.width/2.6f,size.height/2.65f)*zoom
    fun screen(v:V)=Offset(size.width/2+v.x*scale,size.height/2-v.y*scale)
    val light=V(-.4f,.8f,.65f).unit()
    faces.map { f -> Face(camera(f.a),camera(f.b),camera(f.c),f.color) }.sortedBy { (it.a.z+it.b.z+it.c.z)/3 }.forEach { f ->
        val n=(f.b-f.a).cross(f.c-f.a).unit();val shade=.57f+.43f*abs(n.dot(light))
        val color=Color(f.color.red*shade,f.color.green*shade,f.color.blue*shade)
        val a2=screen(f.a);val b2=screen(f.b);val c2=screen(f.c)
        drawPath(Path().apply { moveTo(a2.x,a2.y);lineTo(b2.x,b2.y);lineTo(c2.x,c2.y);close() },color)
    }
}
