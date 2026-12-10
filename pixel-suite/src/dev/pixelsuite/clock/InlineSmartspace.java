package dev.pixelsuite.clock;

import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import de.robv.android.xposed.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.regex.Pattern;

/** Consume native lockscreen targets at binding, before their cards are laid out. */
final class InlineSmartspace {
    static boolean installed;
    static final WeakHashMap<View,Summary> summaries=new WeakHashMap<>();
    static final WeakHashMap<View,List<?>> pending=new WeakHashMap<>();
    static final WeakHashMap<View,WeakReference<TextView>> labels=new WeakHashMap<>();
    static final Pattern PERCENT=Pattern.compile("[0-9０-９]{1,3}\\s*[%％]");
    private static final int DAILY_FORECAST = 54;
    private static final int TOMORROW_FORECAST = 61;
    private static final int DEVICE_BATTERY = 25;
    private static final Pattern FORECAST_HEADING = Pattern.compile(
            "^(?:[今明][日天](?:的)?天气(?:预报|预告)?|每日天气预报|daily forecast|today'?s forecast|tomorrow'?s forecast)[ ：:]*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern FORECAST_PREFIX = Pattern.compile(
            "^(?:[今明][日天](?:(?:的)?天气(?:预报|预告)?(?=[ ：:，,·]|$))?|(?:today|tomorrow)\\b)[ ：:，,·]*",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TOMORROW_COMPARISON = Pattern.compile(
            "(?:^|\\s*[·•，,；;]\\s*)(?:(?:气温|温度)?\\s*比\\s*(?:今天|今日)\\s*(?:高|低)"
                    + "|\\d+(?:\\.\\d+)?\\s*°[CF]?\\s+(?:warmer|cooler)\\s+than\\s+today\\b)[^·•]*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TOMORROW_IN_TEXT = Pattern.compile("明[天日]|\\btomorrow\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOMORROW_SENTENCE_START = Pattern.compile("^明[天日](?=[\\p{IsHan}])");
    static final class Summary {
        final String weather,device;
        Summary(String weather,String device){this.weather=weather;this.device=device;}
        String text(){return join(weather,device);}
    }
    static final class Update {
        final List<?> targets;final Summary summary;
        Update(List<?> targets,Summary summary){this.targets=targets;this.summary=summary;}
    }
    final Class<?> targetType,dateType;
    final Method feature,targetId,header,template,primary,subtitle,extra,line,itemText,textValue,title,actionSubtitle;
    final Field adapter,surface,dateText;
    InlineSmartspace(ClassLoader loader)throws ReflectiveOperationException {
        Class<?> target=Class.forName("android.app.smartspace.SmartspaceTarget",false,loader);targetType=target;
        feature=target.getMethod("getFeatureType");header=target.getMethod("getHeaderAction");template=target.getMethod("getTemplateData");
        targetId=target.getMethod("getSmartspaceTargetId");
        Class<?> data=template.getReturnType();primary=data.getMethod("getPrimaryItem");subtitle=data.getMethod("getSubtitleItem");extra=data.getMethod("getSubtitleSupplementalItem");line=data.getMethod("getSupplementalLineItem");
        itemText=primary.getReturnType().getMethod("getText");textValue=itemText.getReturnType().getMethod("getText");
        title=header.getReturnType().getMethod("getTitle");actionSubtitle=header.getReturnType().getMethod("getSubtitle");
        Class<?> host=Class.forName("com.google.android.systemui.smartspace.BcSmartspaceView",false,loader);
        adapter=field(host,"mAdapter");surface=field(adapter.getType(),"uiSurface");
        dateType=Class.forName("com.google.android.systemui.smartspace.DateSmartspaceView",false,loader);dateText=field(dateType,"mDateView");
    }
    static Field field(Class<?> type,String name)throws NoSuchFieldException{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    static synchronized void install(ClassLoader loader)throws ReflectiveOperationException {
        if(installed)return;InlineSmartspace api=new InlineSmartspace(loader);
        Class<?> section=Class.forName("com.android.systemui.keyguard.ui.view.layout.sections.SmartspaceSection",false,loader);
        Class<?> layout=Class.forName("androidx.constraintlayout.widget.ConstraintLayout",false,loader);
        Method setup=section.getDeclaredMethod("setupDateWeather",layout,boolean.class);
        Method targets=api.adapter.getDeclaringClass().getDeclaredMethod("onSmartspaceTargetsUpdated",List.class,Runnable.class);
        Method color=api.dateType.getDeclaredMethod("updateColorForExtras");
        ArrayList<XC_MethodHook.Unhook> hooks=new ArrayList<>();
        try{
            hooks.add(XposedBridge.hookMethod(targets,new XC_MethodHook(){@Override protected void beforeHookedMethod(MethodHookParam p){
                try{
                    Object nativeAdapter=api.adapter.get(p.thisObject);if(nativeAdapter==null||!"lockscreen".equals(api.surface.get(nativeAdapter)))return;
                    List<?> incoming=(List<?>)p.args[0];if(incoming==null)return;
                    Update update=api.extract(incoming);View host=(View)p.thisObject;
                    // Keep native cards if the date host is unavailable. Rebind
                    // during its construction once it exists, before first measure.
                    if(!api.updateRows(host,update.summary)){pending.put(host,incoming);return;}
                    pending.remove(host);summaries.put(host,update.summary);p.args[0]=update.targets;
                }catch(ReflectiveOperationException|RuntimeException error){ClassicClock.warn(error);}
            }}));
            hooks.add(XposedBridge.hookMethod(setup,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){
                if(p.hasThrowable()||!(p.getResult() instanceof LinearLayout))return;
                try{
                    LinearLayout row=(LinearLayout)p.getResult();api.ensure(row);
                    View host=find(row.getRootView(),"bc_smartspace_view");if(host==null)return;
                    List<?> waiting=pending.get(host);
                    if(waiting!=null)targets.invoke(host,waiting,null);
                    else{Summary summary=summaries.get(host);if(summary!=null)api.updateRows(host,summary);}
                }catch(ReflectiveOperationException|RuntimeException error){ClassicClock.warn(error);}
            }}));
            hooks.add(XposedBridge.hookMethod(color,new XC_MethodHook(){@Override protected void afterHookedMethod(MethodHookParam p){
                if(p.hasThrowable())return;try{TextView label=label((View)p.thisObject);if(label!=null)api.style((LinearLayout)p.thisObject,label);}catch(ReflectiveOperationException|RuntimeException error){ClassicClock.warn(error);}
            }}));
            Method deopt=XposedBridge.class.getMethod("deoptimizeMethod",Member.class);
            for(Method method:new Method[]{setup,targets,color})deopt.invoke(null,method);
            installed=true;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError error){for(XC_MethodHook.Unhook hook:hooks)if(hook!=null)hook.unhook();throw error;}
    }
    Update extract(List<?> incoming)throws ReflectiveOperationException {
        ArrayList<Object> retained=new ArrayList<>();
        String today="", tomorrow="", headphones="";
        for (Object target : incoming) {
            if (!targetType.isInstance(target)) {
                retained.add(target);
                continue;
            }
            int kind=(Integer)feature.invoke(target);
            String id=(String)targetId.invoke(target);
            boolean nextDay=kind==TOMORROW_FORECAST || (id!=null && id.startsWith("WEATHER_TOMORROW_FORECAST"));
            boolean weather=nextDay || kind==DAILY_FORECAST;
            if (!weather && kind!=DEVICE_BATTERY) {
                retained.add(target);
                continue;
            }
            ArrayList<String> parts=new ArrayList<>();
            Object data=template.invoke(target);
            if (data!=null) for (Method getter : new Method[]{primary,subtitle,extra,line}) {
                Object item=getter.invoke(data);
                Object text=item==null ? null : itemText.invoke(item);
                if (text!=null) add(parts,clean(textValue.invoke(text)));
            }
            String compact=weather ? forecast(parts,nextDay) : device(parts);
            if (compact.isEmpty()) {
                Object action=header.invoke(target);
                if (action!=null) {
                    add(parts,clean(title.invoke(action)));
                    add(parts,clean(actionSubtitle.invoke(action)));
                    compact=weather ? forecast(parts,nextDay) : device(parts);
                }
            }
            if (compact.isEmpty()) retained.add(target);
            else if (nextDay) {
                if (tomorrow.isEmpty()) tomorrow=compact;
            } else if (weather) {
                if (today.isEmpty()) today=compact;
            } else if (headphones.isEmpty()) headphones=compact;
        }
        return new Update(retained,new Summary(join(today,tomorrow),headphones));
    }
    static String clean(Object text){return text==null?"":text.toString().replaceAll("[\\s\\u00a0\\u3000]+"," ").trim();}
    static void add(List<String> out,String value){if(!value.isEmpty()&&!out.contains(value))out.add(value);}
    static String join(String a,String b){return a.isEmpty()?b:b.isEmpty()?a:a+" · "+b;}
    static String forecast(List<String> parts,boolean tomorrow) {
        ArrayList<String> body=new ArrayList<>();
        for (String value : parts) {
            String part = tomorrow ? TOMORROW_COMPARISON.matcher(value).replaceFirst("").trim() : value;
            if (FORECAST_HEADING.matcher(part).matches()) continue;
            if (!tomorrow || !TOMORROW_SENTENCE_START.matcher(part).find()) {
                part = FORECAST_PREFIX.matcher(part).replaceFirst("").trim();
            }
            add(body,part);
        }
        if (body.isEmpty()) return "";
        String forecast = String.join(" · ",body);
        if (!tomorrow) return "今日 " + forecast;
        return TOMORROW_IN_TEXT.matcher(forecast).find() ? forecast : "明日 " + forecast;
    }
    static String device(List<String> parts){
        String name="",battery="";
        for(String value:parts){
            if(PERCENT.matcher(value).find()){
                String part=value.replaceFirst("^(?:剩余电量|耳机电量|电池电量|电量|Battery(?: level)?)[ ：:]*","");
                battery=join(battery,part.trim());
            }else{
                String part=value.replaceFirst("^(?:已连接到|已连接至|已连接|Connected to)[ ：:]*","").trim();
                if((part.startsWith("“")&&part.endsWith("”"))||(part.startsWith("\"")&&part.endsWith("\"")))part=part.substring(1,part.length()-1).trim();
                if(!part.isEmpty()&&!part.equals("耳机电量")&&!part.equals("电量")&&!part.equals("已连接"))name=join(name,part);
            }
        }
        // An unrecognized device card remains native instead of losing content.
        return name.isEmpty()||battery.isEmpty()?"":name+" "+battery;
    }
    static View find(View root,String name){int id=root.getResources().getIdentifier(name,"id","com.android.systemui");return id==0?null:root.findViewById(id);}
    static TextView label(View row){WeakReference<TextView> ref=labels.get(row);return ref==null?null:ref.get();}
    static int dp(View view,int value) {
        return Math.round(value*view.getResources().getDisplayMetrics().density);
    }
    TextView ensure(LinearLayout row)throws ReflectiveOperationException {
        TextView label=label(row);
        if (label!=null) return label;
        LinearLayout headerRow=new LinearLayout(row.getContext());
        headerRow.setGravity(Gravity.CENTER);
        while (row.getChildCount()>0) {
            View child=row.getChildAt(0);
            ViewGroup.LayoutParams params=child.getLayoutParams();
            row.removeViewAt(0);
            headerRow.addView(child,params);
        }
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_HORIZONTAL);
        row.addView(headerRow,new LinearLayout.LayoutParams(-2,-2));
        label=new TextView(row.getContext());
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        label.setIncludeFontPadding(false);
        label.setGravity(Gravity.CENTER);
        label.setVisibility(View.GONE);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);
        lp.setMargins(dp(row,16),dp(row,4),dp(row,16),dp(row,6));
        row.addView(label,lp);
        labels.put(row,new WeakReference<>(label));
        ClockPlacement.normalizeDate(row);
        style(row,label);
        return label;
    }
    void style(LinearLayout row,TextView label)throws IllegalAccessException {
        TextView date=(TextView)dateText.get(row);if(date==null)return;
        label.setTextColor(date.getTextColors());label.setTextSize(TypedValue.COMPLEX_UNIT_PX,date.getTextSize());label.setTypeface(date.getTypeface());label.setLetterSpacing(date.getLetterSpacing());
        label.setShadowLayer(date.getShadowRadius(),date.getShadowDx(),date.getShadowDy(),date.getShadowColor());
    }
    boolean updateRows(View host,Summary summary)throws ReflectiveOperationException {
        boolean found=false;View root=host.getRootView();
        for(String name:new String[]{"date_smartspace_view_large","date_smartspace_view"}){
            View view=find(root,name);if(!dateType.isInstance(view))continue;LinearLayout row=(LinearLayout)view;
            TextView label=ensure(row);String text=summary.text();
            if(!TextUtils.equals(label.getText(),text))label.setText(text);
            int visibility=text.isEmpty()?View.GONE:View.VISIBLE;if(label.getVisibility()!=visibility)label.setVisibility(visibility);
            style(row,label);found=true;
        }
        return found;
    }
}
