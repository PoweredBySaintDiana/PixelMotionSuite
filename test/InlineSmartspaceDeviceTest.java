package dev.pixelsuite.clock;

import android.content.*;
import android.content.res.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import de.robv.android.xposed.*;
import java.lang.reflect.*;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.time.LocalDate;

/** Real native Smartspace payloads/hosts, offline binding and first measurement. */
final class InlineSmartspaceDeviceTest {
    private static final String SAVED_MORNING = "今日 29°C / 24°C · 大部多云";
    static int checks;
    static void check(boolean v,String message){checks++;if(!v)throw new AssertionError(message);}
    static Object allocate(Class<?> c)throws Exception{return dev.pixelsuite.shade.TilePanelDeviceTest.allocate(c);}
    static Object invoke(Object object,String method,Object value)throws Exception {
        for(Method m:object.getClass().getMethods())if(m.getName().equals(method)&&m.getParameterCount()==1){m.invoke(object,value);return object;}
        throw new NoSuchMethodException(method);
    }
    static Object target(ClassLoader loader,int feature,String primary,String subtitle,boolean templated)throws Exception {
        Class<?> builder=loader.loadClass("android.app.smartspace.SmartspaceTarget$Builder"),user=Class.forName("android.os.UserHandle");
        Object b=builder.getConstructor(String.class,ComponentName.class,user).newInstance("test-"+feature,new ComponentName("com.google.android.googlequicksearchbox","Test"),user.getMethod("of",int.class).invoke(null,0));invoke(b,"setFeatureType",feature);
        if(templated){
            Object template=loader.loadClass("android.app.smartspace.uitemplatedata.BaseTemplateData$Builder").getConstructor(int.class).newInstance(1);
            for(String[] pair:new String[][]{{"setPrimaryItem",primary},{"setSubtitleItem",subtitle}}){
                if(pair[1].isEmpty())continue;
                Object text=loader.loadClass("android.app.smartspace.uitemplatedata.Text$Builder").getConstructor(CharSequence.class).newInstance(pair[1]);text=text.getClass().getMethod("build").invoke(text);
                Object item=loader.loadClass("android.app.smartspace.uitemplatedata.BaseTemplateData$SubItemInfo$Builder").getConstructor().newInstance();invoke(item,"setText",text);item=item.getClass().getMethod("build").invoke(item);invoke(template,pair[0],item);
            }
            invoke(b,"setTemplateData",template.getClass().getMethod("build").invoke(template));
        }else{
            Object action=loader.loadClass("android.app.smartspace.SmartspaceAction$Builder").getConstructor(String.class,String.class).newInstance("action-"+feature,primary);invoke(action,"setSubtitle",subtitle);invoke(b,"setHeaderAction",action.getClass().getMethod("build").invoke(action));
        }
        return b.getClass().getMethod("build").invoke(b);
    }
    static void run(Context context)throws Throwable {
        File folder=Files.createTempDirectory(new File("/data/local/tmp").toPath(),"pms-forecast-").toFile();
        File cacheFile=new File(folder,"forecast.xml");
        File callbackFile=new File(folder,"callback.xml");
        try {
            int user=(Integer)android.app.ActivityManager.class.getMethod("getCurrentUser").invoke(null);
            SharedPreferences writer=openPreferences(callbackFile);
            new InlineSmartspace.DailyForecast(writer).update(
                    new InlineSmartspace.Update(Collections.emptyList(),SAVED_MORNING,"","",null),
                    user,LocalDate.now());
            check(writer.edit().commit(),"saved forecast is available to the fresh lockscreen");
            SharedPreferences preferences=openPreferences(callbackFile);
            Context isolated=new ContextWrapper(context) {
                @Override public Context createDeviceProtectedStorageContext() { return this; }
                @Override public SharedPreferences getSharedPreferences(String name,int mode) { return preferences; }
            };
            try {
                run(isolated,cacheFile);
            } finally {
                preferences.edit().commit();
            }
        } finally {
            for (File file : folder.listFiles()) Files.deleteIfExists(file.toPath());
            Files.deleteIfExists(folder.toPath());
        }
    }

    private static SharedPreferences openPreferences(File file)throws ReflectiveOperationException {
        Constructor<?> constructor=Class.forName("android.app.SharedPreferencesImpl")
                .getDeclaredConstructor(File.class,int.class);
        constructor.setAccessible(true);
        return (SharedPreferences)constructor.newInstance(file,Context.MODE_PRIVATE);
    }

    private static void run(Context context,File cacheFile)throws Throwable {
        ClassLoader loader=context.getClassLoader();Map<Member,List<XC_MethodHook>> old=new LinkedHashMap<>(XposedBridge.hooks);XposedBridge.hooks.clear();
        try{
            InlineSmartspace.install(loader);InlineSmartspace api=new InlineSmartspace(loader);check(XposedBridge.hooks.size()==4,"summary uses binding, host construction, color and native date hooks");
            for(Member m:XposedBridge.hooks.keySet())check(!m.getName().equals("onLayout")&&!m.getName().equals("onPreDraw")&&!m.getName().equals("onDraw"),"no late geometry modifications");
            Object weather=target(loader,54,"今天 29°C / 24°C · 大部多云","每日天气预报",true),device=target(loader,25,"已连接“OPPO Enco Free4”","电量：80%",false),calendar=target(loader,2,"会议","14:30",false),tomorrow=target(loader,61,"明天 28°C / 23°C","小雨",true);
            List<?> incoming=Collections.unmodifiableList(Arrays.asList(weather,device,calendar,tomorrow));InlineSmartspace.Update result=api.extract(incoming);
            check(result.targets.size()==1&&result.targets.get(0)==calendar,"both forecast types and device card merged; other native targets retained");
            check(incoming.size()==4,"provider list remains immutable and untouched");
            check(result.today.equals("今日 29°C / 24°C · 大部多云"),"morning forecast is available independently");
            check(result.tomorrow.equals("明日 28°C / 23°C · 小雨"),"evening forecast is available independently");
            LocalDate forecastDate=LocalDate.now();
            InlineSmartspace.DailyForecast cache=new InlineSmartspace.DailyForecast(null);
            InlineSmartspace.Update morning=api.extract(Arrays.asList(weather,device));
            InlineSmartspace.Update empty=api.extract(Collections.emptyList());
            check(cache.update(morning,0,forecastDate).weather.equals(result.today),"morning forecast displays when received");
            InlineSmartspace.Summary held=cache.update(empty,0,forecastDate);
            check(held.weather.equals(result.today)&&held.device.isEmpty(),"daily forecast persists but disconnected headset clears");
            check(cache.update(result,0,forecastDate).weather.equals(result.tomorrow),"evening wins if both targets arrive");
            check(cache.update(morning,0,forecastDate).weather.isEmpty(),"expired evening does not bring back the same day's morning forecast");
            check(cache.update(empty,0,forecastDate.plusDays(1)).weather.isEmpty(),"rollover clears old forecast");
            check(cache.update(morning,0,forecastDate.plusDays(1)).weather.equals(result.today),"next day's morning starts a new cycle");
            check(cache.update(empty,10,forecastDate.plusDays(1)).weather.isEmpty(),"user change clears cached text");
            check(cache.update(result,0,forecastDate.plusDays(1)).weather.equals(result.tomorrow),"native overnight forecast can stay visible past midnight");
            check(cache.update(empty,0,forecastDate.plusDays(1)).weather.equals(result.today),"new morning held after overnight forecast is removed");
            SharedPreferences storage=openPreferences(cacheFile);
            cache=new InlineSmartspace.DailyForecast(storage);
            cache.update(morning,0,forecastDate);
            check(storage.edit().commit(),"morning snapshot reached disk");
            SharedPreferences reopened=openPreferences(cacheFile);
            cache=new InlineSmartspace.DailyForecast(reopened);
            check(cache.restore(10,forecastDate).text().isEmpty(),"another user cannot restore the saved forecast");
            check(cache.restore(0,forecastDate.plusDays(1)).text().isEmpty(),"saved forecast expires after midnight");
            check(cache.restore(0,forecastDate).text().equals(result.today),"cold start restores just the morning forecast");
            check(cache.update(empty,0,forecastDate).text().equals(result.today),"empty first feed retains restored forecast");
            check(cache.update(result,0,forecastDate).weather.equals(result.tomorrow),"evening replaces the saved forecast");
            check(reopened.edit().commit(),"evening state reached disk");
            cache=new InlineSmartspace.DailyForecast(openPreferences(cacheFile));
            check(cache.update(morning,0,forecastDate).weather.isEmpty(),"restarting after evening keeps the morning hidden");
            String evening="东莞市明天的最高气温为 21°C";
            String comparison="气温比今天低 5°";
            for (boolean templated : new boolean[]{true,false}) {
                InlineSmartspace.Update update=api.extract(Arrays.asList(target(loader,61,evening,comparison,templated)));
                check(update.targets.isEmpty() && update.tomorrow.equals(evening),
                        "evening target keeps its main sentence without comparison or redundant prefix");
            }
            check(InlineSmartspace.forecast(Arrays.asList(evening+" · "+comparison),true).equals(evening),"comparison is also removed when part of the forecast field");
            check(InlineSmartspace.forecast(Arrays.asList("明天有雨","明日天气预报"),true).equals("明天有雨"),"native sentence keeps its own wording");
            check(InlineSmartspace.forecast(Arrays.asList(comparison,"明日天气预报"),true).isEmpty(),"comparison alone is not used as the forecast");
            check(morning.today.equals(result.today),"morning forecast works independently");
            check(result.device.equals("OPPO Enco Free4 80%"),"actual legacy headset action retains name and battery only");
            check(api.extract(Arrays.asList(target(loader,25,"已连接耳机","",false))).targets.size()==1,"unknown device format keeps native card");
            check(api.extract(Arrays.asList(target(loader,54,"","今日天气预报",true))).targets.size()==1,"missing useful forecast retains native card");
            check(InlineSmartspace.forecast(Arrays.asList("今日 27°C / 21°C","今日天气预报"),false).equals("今日 27°C / 21°C"),"full heading removed");
            check(InlineSmartspace.forecast(Arrays.asList("今天有雨，明天转晴","每日天气预报"),false).equals("今日 有雨，明天转晴"),"internal tomorrow text remains intact");
            check(InlineSmartspace.device(Arrays.asList("已连接“耳机 A”","左耳 70% · 右耳 80%")).equals("耳机 A 左耳 70% · 右耳 80%"),"per-ear levels remain readable");
            ViewGroup root=new FrameLayout(context);View host=(View)api.adapter.getDeclaringClass().getConstructor(Context.class,android.util.AttributeSet.class).newInstance(context,null);host.setId(context.getResources().getIdentifier("bc_smartspace_view","id","com.android.systemui"));root.addView(host);
            Object adapter=allocate(api.adapter.getType());api.adapter.set(host,adapter);api.surface.set(adapter,"lockscreen");
            Method targets=host.getClass().getDeclaredMethod("onSmartspaceTargetsUpdated",List.class,Runnable.class);
            Method setup=XposedBridge.hooks.keySet().stream().filter(m->m.getName().equals("setupDateWeather"))
                    .map(Method.class::cast).findFirst().orElseThrow();
            for(String name:new String[]{"date_smartspace_view_large","date_smartspace_view"}){
                LinearLayout row=(LinearLayout)api.dateType.getConstructor(Context.class).newInstance(context);row.setId(context.getResources().getIdentifier(name,"id","com.android.systemui"));row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER);
                Class<?> dateType=api.dateText.getType();TextView date=(TextView)dateType.getConstructor(Context.class,android.util.AttributeSet.class).newInstance(context,null);date.setText("12月6日周日");date.setTextSize(14);date.setTextColor(Color.WHITE);date.setSingleLine(true);row.addView(date,new LinearLayout.LayoutParams(-2,-2));api.dateText.set(row,date);
                FrameLayout temperature=new FrameLayout(context);temperature.setId(context.getResources().getIdentifier(name.endsWith("large")?"weather_smartspace_view_large":"weather_smartspace_view","id","com.android.systemui"));TextView text=new TextView(context);text.setText(" 28°C");text.setTextSize(14);temperature.addView(text);row.addView(temperature,new LinearLayout.LayoutParams(-2,-2));root.addView(row,new FrameLayout.LayoutParams(-2,-2));
                XposedBridge.Param built=XposedBridge.before(setup,null,root,name.endsWith("large"));
                built.setResult(row);
                XposedBridge.after(setup,built);
                TextView label=InlineSmartspace.label(row);
                check(label!=null && label.getVisibility()==View.VISIBLE
                        && label.getText().toString().equals(SAVED_MORNING),
                        "new date row shows the stored forecast before measurement and any provider callback");
            }
            root.removeView(host);
            XposedBridge.Param missing=XposedBridge.before(targets,host,incoming,null);
            check(missing.args[0]==incoming,"without date host no useful card is hidden");
            InlineSmartspace.pending.clear();
            root.addView(host,0);
            for(String surface:new String[]{"dream","home","lockscreen"}){
                api.surface.set(adapter,surface);XposedBridge.Param p=XposedBridge.before(targets,host,incoming,null);
                check(surface.equals("lockscreen")?((List<?>)p.args[0]).size()==1:p.args[0]==incoming,"inline target selection scoped to lockscreen");
            }
            api.surface.set(adapter,"lockscreen");
            for(int pass=0;pass<3;pass++){
                XposedBridge.before(targets,host,incoming,null);
                for(String name:new String[]{"date_smartspace_view_large","date_smartspace_view"}){
                    LinearLayout row=(LinearLayout)InlineSmartspace.find(root,name);
                    TextView label=InlineSmartspace.label(row);
                    check(label!=null&&label.getText().toString().equals(result.tomorrow+" · OPPO Enco Free4 80%"),"summary contains evening forecast and device data");
                    check(row.getChildCount()==2&&row.getChildAt(1)==label,"repeated data updates never duplicate the summary");
                    ViewGroup header=(ViewGroup)row.getChildAt(0);
                    check(header.getChildCount()==2,"date and temperature remain in the same horizontal row");
                    for(int width:new int[]{260,500,1000,2200}){
                        row.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.AT_MOST),View.MeasureSpec.makeMeasureSpec(300,View.MeasureSpec.AT_MOST));row.layout(0,0,row.getMeasuredWidth(),row.getMeasuredHeight());
                        check(row.getMeasuredWidth()<=width && label.getRight()<=width,"first native row measurement fits available width");
                        check(label.getTop()==header.getBottom()+InlineSmartspace.dp(row,4),"summary sits below date with a top gap");
                        check(row.getHeight()-label.getBottom()==InlineSmartspace.dp(row,6),"summary leaves a bottom gap");
                        check(Math.abs(label.getLeft()+label.getRight()-row.getWidth())<=1 && label.getLineCount()==1,"long content stays centered on one line");
                    }
                    TextView date=(TextView)api.dateText.get(row);date.setTextColor(0xffc0ffee);Method color=row.getClass().getDeclaredMethod("updateColorForExtras");XposedBridge.after(color,XposedBridge.before(color,row));check(label.getCurrentTextColor()==0xffc0ffee,"doze/theme update uses native date color");
                    row.setTranslationX(7);row.setTranslationY(11);
                    XposedBridge.before(targets,host,incoming,null);
                    check(row.getTranslationX()==7&&row.getTranslationY()==11,"native date-row burn-in offsets remain intact");
                }
            }
            XposedBridge.before(targets,host,Collections.emptyList(),null);
            for(String name:new String[]{"date_smartspace_view_large","date_smartspace_view"}){TextView label=InlineSmartspace.label(InlineSmartspace.find(root,name));check(label.getVisibility()==View.GONE&&label.getText().length()==0,"disconnect/empty feed removes text and its space");}
            check(api.extract(incoming).device.equals(result.device),"reading summary never mutates original target payload");
            System.out.println("PASS inline lockscreen Smartspace: "+checks+" real native target, lifecycle, theme, first-measure and protected surface checks");
        }finally{InlineSmartspace.summaries.clear();InlineSmartspace.pending.clear();InlineSmartspace.labels.clear();XposedBridge.hooks.clear();XposedBridge.hooks.putAll(old);}
    }

}
