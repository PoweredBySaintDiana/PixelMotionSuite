package dev.pixelsuite.appearance;

/** Fixed Google blue and neutral surfaces. Resource semantics, not wallpaper colors. */
public final class ClassicPalette {
    public static final int BLUE=0xff1a73e8;
    public static final int WHITE=0xffffffff;
    private static final int[] STEPS={0,10,50,100,200,300,400,500,600,700,800,900,1000};
    private static final int[] BLUES={WHITE,0xfff8fbff,0xffe8f0fe,0xffd2e3fc,0xffaecbfa,
            0xff8ab4f8,0xff669df6,0xff4285f4,BLUE,0xff1967d2,0xff185abc,0xff174ea6,0xff0d2a50};
    private static final int[] GRAYS={WHITE,0xfffdfdfd,0xfff8f9fa,0xfff1f3f4,0xffe8eaed,
            0xffdadce0,0xffbdc1c6,0xff9aa0a6,0xff80868b,0xff5f6368,0xff3c4043,0xff202124,0xff000000};

    /** Returns null for resources outside the fixed palette. Error colors stay native. */
    static Integer color(String name) {
        if(!name.startsWith("android:color/system_"))return null;
        String role=name.substring("android:color/system_".length());
        for(String prefix:new String[]{"accent1_","accent2_","accent3_","neutral1_","neutral2_"}) {
            if(!role.startsWith(prefix))continue;
            String suffix=role.substring(prefix.length());
            // Native overlays also publish mode-qualified tonal palette resources.
            if(suffix.endsWith("_light"))suffix=suffix.substring(0,suffix.length()-6);
            else if(suffix.endsWith("_dark"))suffix=suffix.substring(0,suffix.length()-5);
            try {
                int step=Integer.parseInt(suffix);
                for(int i=0;i<STEPS.length;i++)if(STEPS[i]==step)
                    return prefix.startsWith("accent")?BLUES[i]:GRAYS[i];
            } catch(NumberFormatException ignored){ }
            return null;
        }
        boolean dark=role.endsWith("_dark");
        if(!dark && !role.endsWith("_light"))return null;
        role=role.substring(0,role.length()-(dark?5:6));
        switch(role) {
            case "primary":case "secondary":case "tertiary":return dark?0xff8ab4f8:BLUE;
            case "on_primary":case "on_secondary":case "on_tertiary":return dark?0xff0d2a50:WHITE;
            case "primary_container":case "secondary_container":case "tertiary_container":return dark?0xff174ea6:0xffe8f0fe;
            case "on_primary_container":case "on_secondary_container":case "on_tertiary_container":return dark?0xffe8f0fe:0xff174ea6;
            case "primary_fixed":case "secondary_fixed":case "tertiary_fixed":return 0xffd2e3fc;
            case "primary_fixed_dim":case "secondary_fixed_dim":case "tertiary_fixed_dim":return 0xff8ab4f8;
            case "on_primary_fixed":case "on_secondary_fixed":case "on_tertiary_fixed":return 0xff0d2a50;
            case "on_primary_fixed_variant":case "on_secondary_fixed_variant":case "on_tertiary_fixed_variant":return 0xff174ea6;
            case "background":case "surface":case "surface_bright":case "surface_container_lowest":case "under_surface":return dark?0xff121212:WHITE;
            case "surface_dim":case "surface_variant":case "surface_container_highest":return dark?0xff303134:0xffe8eaed;
            case "surface_container_low":return dark?0xff171717:0xfff8f9fa;
            case "surface_container":return dark?0xff202124:0xfff1f3f4;
            case "surface_container_high":return dark?0xff292a2d:0xffe8eaed;
            case "on_background":case "on_surface":return dark?0xffe8eaed:0xff202124;
            case "on_surface_variant":return dark?0xffbdc1c6:0xff5f6368;
            case "inverse_surface":return dark?0xffe8eaed:0xff303134;
            case "inverse_on_surface":return dark?0xff202124:0xfff1f3f4;
            case "inverse_primary":return dark?BLUE:0xff8ab4f8;
            case "outline":return dark?0xff9aa0a6:0xff80868b;
            case "outline_variant":return dark?0xff5f6368:0xffdadce0;
            case "surface_tint":return dark?0xff8ab4f8:BLUE;
            case "shade_active":return dark?0xff8ab4f8:BLUE;
            case "on_shade_active":return dark?0xff0d2a50:WHITE;
            case "on_shade_active_variant":return dark?0xff174ea6:0xffe8f0fe;
            case "shade_inactive":case "widget_background":return dark?0xff303134:0xfff1f3f4;
            case "shade_disabled":return dark?0xff202124:0xfff8f9fa;
            case "on_shade_inactive":return dark?0xffe8eaed:0xff202124;
            case "on_shade_inactive_variant":return dark?0xffbdc1c6:0xff5f6368;
            case "shadow":case "scrim":return 0xff000000;
            default:return null;
        }
    }
    private ClassicPalette() { }
}
