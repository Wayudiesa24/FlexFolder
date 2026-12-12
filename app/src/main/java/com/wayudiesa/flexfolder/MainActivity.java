package com.wayudiesa.flexfolder;
import android.app.Activity;
import android.appwidget.*;
import android.content.*;
import android.os.Bundle;
import android.widget.*;
public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b){super.onCreate(b);}
    @Override public void onResume(){super.onResume();render();}
    void render(){LinearLayout outer=Ui.column(this);Ui.padding(outer,20);Ui.heading(outer,"FlexFolder","Your apps. Your layout. Your launcher.");
        ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.ic_folder);outer.addView(logo,new LinearLayout.LayoutParams(Ui.dp(this,80),Ui.dp(this,88)));
        TextView intro=Ui.text(this,"OxygenOS-inspired folders, without replacing your launcher.",18,true);outer.addView(intro);
        outer.addView(Ui.hint(this,"Long-press your home screen → Widgets → FlexFolder. Choose apps, then long-press the widget to resize it."));
        AppWidgetManager m=AppWidgetManager.getInstance(this);ComponentName provider=new ComponentName(this,FolderWidget.class);
        if(m.isRequestPinAppWidgetSupported())outer.addView(Ui.button(this,"+ Add folder to home screen",()->{if(!m.requestPinAppWidget(provider,null,null))Toast.makeText(this,"Use your launcher’s widget picker instead",Toast.LENGTH_LONG).show();}));
        Ui.section(outer,"Your folders");ScrollView scroll=new ScrollView(this);LinearLayout list=Ui.column(this);scroll.addView(list);outer.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));int[] ids=m.getAppWidgetIds(provider);
        if(ids.length==0)list.addView(Ui.hint(this,"No folders yet. Add your first one from the widget picker."));
        for(int id:ids){FolderData f=FolderData.load(this,id);LinearLayout row=Ui.row(this);LinearLayout labels=Ui.column(this);labels.addView(Ui.text(this,f.name,16,true));labels.addView(Ui.hint(this,f.apps.size()+" apps · "+f.theme+" · #"+id));row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));row.addView(Ui.button(this,"Edit",()->startActivity(FolderWidget.edit(this,id))));list.addView(row);}
        outer.addView(Ui.button(this,"Refresh widgets",()->{for(int id:ids)FolderWidget.update(this,m,id,m.getAppWidgetOptions(id));Toast.makeText(this,"Widgets refreshed",Toast.LENGTH_SHORT).show();render();}));outer.addView(Ui.hint(this,"Offline • No ads • No account • v0.1.0"));setContentView(outer);}
}
