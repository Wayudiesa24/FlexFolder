package com.wayudiesa.flexfolder;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
final class FolderData {
    String name = "Apps", theme = "glass", pack = "";
    int columns = 0, rows = 0;
    boolean labels = false, header = false, darkText = false;
    final ArrayList<String> apps = new ArrayList<>();
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("folders", Context.MODE_PRIVATE); }
    static FolderData load(Context c, int id) {
        FolderData f = new FolderData();
        try {
            JSONObject j = new JSONObject(prefs(c).getString("folder_"+id, "{}"));
            f.name=j.optString("name","Apps"); f.theme=j.optString("theme","glass"); f.pack=j.optString("pack", "");
            f.columns=j.optInt("columns",0); f.rows=j.optInt("rows",0);
            f.labels=j.optBoolean("labels",false); f.header=j.optBoolean("header",false); f.darkText=j.optBoolean("darkText",false);
            JSONArray a=j.optJSONArray("apps");
            if(a!=null) for(int i=0;i<a.length();i++) { String key=a.optString(i); if(!key.isEmpty()&&!f.apps.contains(key)) f.apps.add(key); }
        } catch(Exception ignored) { }
        return f;
    }
    boolean save(Context c,int id) {
        try {
            JSONObject j=new JSONObject(); j.put("name",name);j.put("theme",theme);j.put("pack",pack);j.put("columns",columns);j.put("rows",rows);
            j.put("labels",labels);j.put("header",header);j.put("darkText",darkText);j.put("apps",new JSONArray(apps));
            return prefs(c).edit().putString("folder_"+id,j.toString()).commit();
        } catch(Exception ignored) { return false; }
    }
    static void remove(Context c,int id) { prefs(c).edit().remove("folder_"+id).apply(); }
}
