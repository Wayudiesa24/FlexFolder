package com.wayudiesa.flexfolder;
import android.content.*;
import android.content.pm.*;
import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.util.*;
import java.io.InputStream;
final class AppCatalog {
    static final String[] PACK_ACTIONS={"org.adw.launcher.THEMES","com.novalauncher.THEME","com.anddoes.launcher.THEME","com.teslacoilsw.launcher.THEME","com.gau.go.launcherex.theme"};
    static final class Entry {
        final String key,label; final Drawable icon;
        Entry(String k,String l,Drawable i){key=k;label=l;icon=i;}
    }
    static ArrayList<Entry> apps(Context c) {
        PackageManager pm=c.getPackageManager(); ArrayList<Entry> out=new ArrayList<>(); HashSet<String> seen=new HashSet<>();
        Intent q=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for(ResolveInfo r:pm.queryIntentActivities(q,0)) {
            if(r.activityInfo==null) continue;
            String key=new ComponentName(r.activityInfo.packageName,r.activityInfo.name).flattenToString();
            if(seen.add(key)) out.add(new Entry(key,r.loadLabel(pm).toString(),r.loadIcon(pm)));
        }
        out.sort(Comparator.comparing((Entry e)->e.label,String.CASE_INSENSITIVE_ORDER).thenComparing(e->e.key)); return out;
    }
    static Entry entry(Context c,String key) {
        ComponentName n=ComponentName.unflattenFromString(key); PackageManager pm=c.getPackageManager();
        if(n!=null) try { ActivityInfo a=pm.getActivityInfo(n,0); return new Entry(key,a.loadLabel(pm).toString(),a.loadIcon(pm)); } catch(Exception ignored){}
        return new Entry(key,n==null?key:n.getPackageName(),c.getDrawable(R.drawable.ic_more));
    }
    static Intent launch(String key) {
        ComponentName n=ComponentName.unflattenFromString(key);
        return n==null?null:new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(n).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
    }
    static Bitmap bitmap(Drawable d,int size) {
        Bitmap b=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888); Canvas cv=new Canvas(b);
        if(d!=null) { Rect old=new Rect(d.getBounds()); int w=d.getIntrinsicWidth(),h=d.getIntrinsicHeight();
            float scale=(w>0&&h>0)?(float)size/Math.max(w,h):1; int dw=w>0&&h>0?Math.max(1,Math.round(w*scale)):size,dh=w>0&&h>0?Math.max(1,Math.round(h*scale)):size;
            d.setBounds((size-dw)/2,(size-dh)/2,(size+dw)/2,(size+dh)/2);d.draw(cv);d.setBounds(old); }
        return b;
    }
    static LinkedHashMap<String,String> packs(Context c) {
        LinkedHashMap<String,String> out=new LinkedHashMap<>();out.put("","System icons"); PackageManager pm=c.getPackageManager();
        for(String action:PACK_ACTIONS) for(ResolveInfo r:pm.queryIntentActivities(new Intent(action),0)) if(r.activityInfo!=null) {
            String p=r.activityInfo.packageName;out.put(p,r.activityInfo.applicationInfo.loadLabel(pm).toString()); }
        return out;
    }
    static final class IconPack {
        private Resources res; private String pkg; private final Map<String,String> mapping=new HashMap<>();
        IconPack(Context c,String p) {
            pkg=p; if(p==null||p.isEmpty())return;
            try { res=c.getPackageManager().getResourcesForApplication(p);
                int id=res.getIdentifier("appfilter","xml",p);
                if(id!=0) { android.content.res.XmlResourceParser xp=res.getXml(id);try{parse(xp);}finally{xp.close();} }
                else try(InputStream in=res.getAssets().open("appfilter.xml")) { XmlPullParser xp=XmlPullParserFactory.newInstance().newPullParser();xp.setInput(in,"UTF-8");parse(xp); }
            }catch(Exception ignored){}
        }
        void parse(XmlPullParser p)throws Exception {
            for(int ev=p.getEventType();ev!=XmlPullParser.END_DOCUMENT;ev=p.next()) if(ev==XmlPullParser.START_TAG&&"item".equals(p.getName())) {
                String key=p.getAttributeValue(null,"component"), val=p.getAttributeValue(null,"drawable");
                if(key!=null&&val!=null) {key=key.replace("ComponentInfo{", "").replace("}", ""); ComponentName n=ComponentName.unflattenFromString(key);if(n!=null) mapping.put(n.flattenToString(),val);}
            }
        }
        Drawable icon(Entry e) { if(res!=null)try {String v=mapping.get(e.key);if(v!=null){int id=res.getIdentifier(v,"drawable",pkg);if(id==0)id=res.getIdentifier(v,"mipmap",pkg);if(id!=0)return res.getDrawable(id,null);}}catch(Exception ignored){} return e.icon; }
    }
}
