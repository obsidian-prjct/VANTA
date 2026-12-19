package com.vanta.sharedreality.ar
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.Config
import com.google.ar.core.Session
import com.vanta.sharedreality.R
object ArMarkerConfig {
 const val MARKER_WIDTH_METERS=0.18f
 fun configure(context:Context,session:Session,config:Config) { val d=ContextCompat.getDrawable(context,R.drawable.vanta_reference)?:error("VANTA marker resource missing");val bitmap=toBitmap(d);val db=AugmentedImageDatabase(session);db.addImage("VANTA_REFERENCE_18CM",bitmap,MARKER_WIDTH_METERS);config.augmentedImageDatabase=db;config.updateMode=Config.UpdateMode.LATEST_CAMERA_IMAGE;config.planeFindingMode=Config.PlaneFindingMode.DISABLED }
 private fun toBitmap(d:Drawable):Bitmap { if(d is BitmapDrawable)return d.bitmap;val w=d.intrinsicWidth.coerceAtLeast(512);val h=d.intrinsicHeight.coerceAtLeast(512);return Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).also{b->val c=Canvas(b);d.setBounds(0,0,c.width,c.height);d.draw(c)} }
}