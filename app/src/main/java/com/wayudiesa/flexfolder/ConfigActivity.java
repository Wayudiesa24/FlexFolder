package com.wayudiesa.flexfolder;
import android.app.Activity;
import android.appwidget.*;
import android.content.*;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class ConfigActivity extends Activity {
    private int id; private FolderData f; private ArrayList<AppCatalog.Entry> catalog; private final HashMap<String,AppCatalog.Entry> byKey=new HashMap<>();
    private LinearLayout selected,results; private TextView count; private EditText name,search; private Spinner theme,cols,rows,pack; private CheckBox labels,header,darkText;
    private ArrayList<String> packKeys; private final String[] themeKeys={"glass","dark","light","clear","blue"};
    @Override public void onCreate(Bundle state){super.onCreate(state);setResult(RESULT_CANCELED);
        id=getIntent().getIntExtra(FolderWidget.ID,AppWidgetManager.INVALID_APPWIDGET_ID);
        AppWidgetProviderInfo info=AppWidgetManager.getInstance(this).getAppWidgetInfo(id);
        if(id==AppWidgetManager.INVALID_APPWIDGET_ID||info==null||!info.provider.equals(new ComponentName(this,FolderWidget.class))){finish();return;}
        f=FolderData.load(this,id);catalog=AppCatalog.apps(this);for(AppCatalog.Entry e:catalog)byKey.put(e.key,e);
        if(state!=null){f.apps.clear();ArrayList<String> saved=state.getStringArrayList("apps");if(saved!=null)f.apps.addAll(saved);f.name=state.getString("name",f.name);f.theme=state.getString("theme",f.theme);f.pack=state.getString("pack",f.pack);f.columns=state.getInt("cols",f.columns);f.rows=state.getInt("rows",f.rows);f.labels=state.getBoolean("labels",f.labels);f.header=state.getBoolean("header",f.header);f.darkText=state.getBoolean("darkText",f.darkText);}
        LinearLayout root=Ui.column(this);Ui.padding(root,16);Ui.heading(root,"Make it yours","Choose apps, then resize the folder on your home screen.");
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout content=Ui.column(this);scroll.addView(content);
        Ui.section(content,"Folder name");name=new EditText(this);name.setSingleLine();name.setText(f.name);name.setHint("Apps");content.addView(name);
        Ui.section(content,"Appearance");theme=spinner(new String[]{"Liquid glass","Midnight","Pearl","Transparent","Ocean blue"},Math.max(0,Arrays.asList(themeKeys).indexOf(f.theme)));content.addView(theme);
        LinkedHashMap<String,String> packs=AppCatalog.packs(this);if(!packs.containsKey(f.pack))packs.put(f.pack,"Unavailable pack (system fallback)");packKeys=new ArrayList<>(packs.keySet());
        Ui.section(content,"Icon pack");pack=spinner(packs.values().toArray(new String[0]),Math.max(0,packKeys.indexOf(f.pack)));content.addView(pack);
        Ui.section(content,"Grid size");String[] sizes={"Auto","1","2","3","4","5"};LinearLayout grids=Ui.row(this);LinearLayout left=Ui.column(this),right=Ui.column(this);left.addView(Ui.hint(this,"Columns"));right.addView(Ui.hint(this,"Rows"));cols=spinner(sizes,FolderWidget.clamp(f.columns,0,5));rows=spinner(sizes,FolderWidget.clamp(f.rows,0,5));left.addView(cols);right.addView(rows);grids.addView(left,new LinearLayout.LayoutParams(0,-2,1));grids.addView(right,new LinearLayout.LayoutParams(0,-2,1));content.addView(grids);
        labels=check("Show app names",f.labels);header=check("Show folder title / open button",f.header);darkText=check("Dark text for light wallpapers",f.darkText);content.addView(labels);content.addView(header);content.addView(darkText);
        Ui.section(content,"Selected apps · tap arrows to reorder");count=Ui.hint(this,"");content.addView(count);selected=Ui.column(this);content.addView(selected);content.addView(Ui.button(this,"Clear selected apps",()->{f.apps.clear();refreshSelected();refreshResults();}));
        Ui.section(content,"Add apps");search=new EditText(this);search.setSingleLine(true);search.setHint("Search installed apps");content.addView(search);results=Ui.column(this);content.addView(results);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void onTextChanged(CharSequence s,int a,int b,int c){refreshResults();}public void afterTextChanged(Editable e){}});
        LinearLayout footer=Ui.row(this);footer.addView(Ui.button(this,"Cancel",this::finish),new LinearLayout.LayoutParams(0,-2,1));footer.addView(Ui.button(this,"Save folder",this::save),new LinearLayout.LayoutParams(0,-2,1));root.addView(footer);setContentView(root);root.setFocusableInTouchMode(true);root.requestFocus();getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);refreshSelected();refreshResults();
    }
    Spinner spinner(String[] items,int choice){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,items);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setSelection(choice);return s;}
    CheckBox check(String s,boolean value){CheckBox b=new CheckBox(this);b.setText(s);b.setChecked(value);return b;}
    AppCatalog.Entry entry(String key){AppCatalog.Entry e=byKey.get(key);return e!=null?e:AppCatalog.entry(this,key);}
    ImageView icon(AppCatalog.Entry e){ImageView i=new ImageView(this);i.setImageDrawable(e.icon);i.setScaleType(ImageView.ScaleType.FIT_CENTER);return i;}
    void refreshSelected(){selected.removeAllViews();count.setText(f.apps.size()+" selected · extra apps appear in the expanded folder");
        for(int n=0;n<f.apps.size();n++){final int pos=n;String key=f.apps.get(n);AppCatalog.Entry e=entry(key);LinearLayout row=Ui.row(this);row.addView(icon(e),new LinearLayout.LayoutParams(Ui.dp(this,32),Ui.dp(this,36)));TextView t=Ui.text(this,e.label,14,false);t.setPadding(Ui.dp(this,8),0,0,0);row.addView(t,new LinearLayout.LayoutParams(0,-2,1));
            Button up=Ui.button(this,"↑",()->move(pos,-1)),down=Ui.button(this,"↓",()->move(pos,1)),remove=Ui.button(this,"×",()->{f.apps.remove(key);refreshSelected();refreshResults();});up.setContentDescription("Move "+e.label+" up");down.setContentDescription("Move "+e.label+" down");remove.setContentDescription("Remove "+e.label);up.setEnabled(n>0);down.setEnabled(n<f.apps.size()-1);
            for(Button b:new Button[]{up,down,remove}){b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,0);row.addView(b,new LinearLayout.LayoutParams(Ui.dp(this,46),Ui.dp(this,44)));}selected.addView(row);}
    }
    void move(int from,int delta){int to=from+delta;if(to>=0&&to<f.apps.size()){Collections.swap(f.apps,from,to);refreshSelected();}}
    void refreshResults(){results.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);int shown=0;
        for(AppCatalog.Entry e:catalog){if(!e.label.toLowerCase(Locale.ROOT).contains(q)&&!e.key.toLowerCase(Locale.ROOT).contains(q))continue;shown++;LinearLayout row=Ui.row(this);row.addView(icon(e),new LinearLayout.LayoutParams(Ui.dp(this,38),Ui.dp(this,44)));CheckBox b=new CheckBox(this);b.setText(e.label);b.setChecked(f.apps.contains(e.key));row.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnCheckedChangeListener((v,checked)->{if(checked){if(!f.apps.contains(e.key))f.apps.add(e.key);}else f.apps.remove(e.key);refreshSelected();});row.setOnClickListener(v->b.setChecked(!b.isChecked()));results.addView(row);}
        if(shown==0)results.addView(Ui.hint(this,"No matching apps."));
    }
    void readSettings(){f.name=name.getText().toString().trim();if(f.name.isEmpty())f.name="Apps";f.theme=themeKeys[theme.getSelectedItemPosition()];f.pack=packKeys.get(pack.getSelectedItemPosition());f.columns=cols.getSelectedItemPosition();f.rows=rows.getSelectedItemPosition();f.labels=labels.isChecked();f.header=header.isChecked();f.darkText=darkText.isChecked();}
    void save(){readSettings();if(f.apps.isEmpty()){Toast.makeText(this,"Select at least one app",Toast.LENGTH_SHORT).show();return;}if(!f.save(this,id)){Toast.makeText(this,"Could not save folder",Toast.LENGTH_LONG).show();return;}
        AppWidgetManager m=AppWidgetManager.getInstance(this);FolderWidget.update(this,m,id,m.getAppWidgetOptions(id));setResult(RESULT_OK,new Intent().putExtra(FolderWidget.ID,id));finish();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);if(name==null)return;readSettings();out.putStringArrayList("apps",new ArrayList<>(f.apps));out.putString("name",f.name);out.putString("theme",f.theme);out.putString("pack",f.pack);out.putInt("cols",f.columns);out.putInt("rows",f.rows);out.putBoolean("labels",f.labels);out.putBoolean("header",f.header);out.putBoolean("darkText",f.darkText);}
}
