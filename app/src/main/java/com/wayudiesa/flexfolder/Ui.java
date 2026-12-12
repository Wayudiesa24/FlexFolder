package com.wayudiesa.flexfolder;
import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
final class Ui {
    static int dp(Context c,float d){return (int)(c.getResources().getDisplayMetrics().density*d+.5f);}
    static boolean dark(Context c){return (c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
    static int ink(Context c){return dark(c)?0xffecedf5:0xff202536;}
    static int muted(Context c){return dark(c)?0xffaeb5ca:0xff586176;}
    static int surface(Context c){return dark(c)?0xff242735:0xffffffff;}
    static GradientDrawable shape(Context c,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));return d;}
    static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
    static LinearLayout row(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    static TextView text(Context c,String s,int size,boolean bold){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(ink(c));if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    static TextView hint(Context c,String s){TextView t=text(c,s,13,false);t.setTextColor(muted(c));return t;}
    static void padding(View v,int d){int p=dp(v.getContext(),d);v.setPadding(p,p,p,p);}
    static Button button(Context c,String s,Runnable run){Button b=new Button(c);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->run.run());return b;}
    static void section(LinearLayout l,String s){TextView t=text(l.getContext(),s,16,true);t.setPadding(0,dp(l.getContext(),18),0,dp(l.getContext(),5));l.addView(t);}
    static void heading(LinearLayout l,String s,String sub){l.addView(text(l.getContext(),s,28,true));l.addView(hint(l.getContext(),sub));}
    static void full(Activity a,LinearLayout root){padding(root,16);a.setContentView(root);}
}
