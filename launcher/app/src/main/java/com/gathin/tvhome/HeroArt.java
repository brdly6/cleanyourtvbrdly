package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

final class HeroArt {
    static final int W = 48, H = 27;
    private static final float SATURATION = 1.7f;
    private static final Map<String, String> CUSTOM_3D = new HashMap<>();

    static {
        CUSTOM_3D.put("com.netflix.ninja", "netflix.jpg");
        CUSTOM_3D.put("com.disney.disneyplus", "disney.jpg");
        CUSTOM_3D.put("com.wbd.stream", "hbomax.jpg");
        CUSTOM_3D.put("com.amazon.amazonvideo.livingroom", "primevideo.jpg");
        CUSTOM_3D.put("com.google.android.youtube.tv", "youtube.jpg");
        CUSTOM_3D.put("com.google.android.youtube.tvmusic", "youtube.jpg");
        CUSTOM_3D.put("com.spotify.tv.android", "spotify.jpg");
        CUSTOM_3D.put("com.fgl27.twitch", "twitch.jpg");
        CUSTOM_3D.put("tv.twitch.android.app", "twitch.jpg");
        CUSTOM_3D.put("com.dazn", "dazn.jpg");
        CUSTOM_3D.put("com.cbs.ca", "paramount.jpg");
        CUSTOM_3D.put("com.univision.prendetv", "vix.jpg");
        CUSTOM_3D.put("gt.tv.tigosports", "guatesports.jpg");
        CUSTOM_3D.put("com.android.vending", "playstore.jpg");
        CUSTOM_3D.put("com.apple.atve.androidtv.appletv", "appletv.jpg");
        CUSTOM_3D.put("com.mediatek.wwtv.mediaplayer", "multimedia.jpg");
        CUSTOM_3D.put("com.instantbits.cast.receiver", "webvideocaster.jpg");
        CUSTOM_3D.put("com.haier.apps.evoSmart", "haiertv.jpg");
        CUSTOM_3D.put("com.haier.apps", "haiertv.jpg");
        CUSTOM_3D.put("com.haier.launcher.haiermatrix", "haiertv.jpg");
    }

    private HeroArt() {
    }

    static Bitmap from(Context ctx, String pkg, Drawable live) {
        if (ctx != null && pkg != null) {
            String assetName = CUSTOM_3D.get(pkg);
            if (assetName != null) {
                try (InputStream is = ctx.getAssets().open("hero_3d/" + assetName)) {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
                    Bitmap custom = BitmapFactory.decodeStream(is, null, opts);
                    if (custom != null) return custom;
                } catch (Exception ignored) {
                }
            }
        }
        return from(live);
    }

    static Bitmap from(Drawable live) {
        if (live == null) return null;
        Drawable d = live.getConstantState() != null ? live.getConstantState().newDrawable().mutate() : live;
        Rect saved = new Rect(d.getBounds());
        Bitmap big = Bitmap.createBitmap(W * 4, H * 4, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(big);
        c.drawColor(Color.BLACK);
        d.setBounds(0, 0, big.getWidth(), big.getHeight());
        d.draw(c);
        d.setBounds(saved);
        Bitmap half = Bitmap.createScaledBitmap(big, W * 2, H * 2, true);
        big.recycle();
        Bitmap small = Bitmap.createScaledBitmap(half, W, H, true);
        half.recycle();

        int[] px = new int[W * H];
        small.getPixels(px, 0, W, 0, 0, W, H);
        saturate(px);
        for (int pass = 0; pass < 3; pass++) {
            px = boxBlur(px, W, H, 2, true);
            px = boxBlur(px, W, H, 2, false);
        }
        Bitmap out = small.isMutable() ? small : small.copy(Bitmap.Config.ARGB_8888, true);
        if (out != small) small.recycle();
        out.setPixels(px, 0, W, 0, 0, W, H);
        return out;
    }

    private static void saturate(int[] px) {
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            int r = Color.red(p), g = Color.green(p), b = Color.blue(p);
            float lum = 0.2126f * r + 0.7152f * g + 0.0722f * b;
            px[i] = Color.rgb(clamp(lum + (r - lum) * SATURATION), clamp(lum + (g - lum) * SATURATION),
                    clamp(lum + (b - lum) * SATURATION));
        }
    }

    private static int clamp(float v) {
        return v < 0 ? 0 : v > 255 ? 255 : Math.round(v);
    }

    private static int[] boxBlur(int[] src, int w, int h, int radius, boolean horizontal) {
        int[] dst = new int[src.length];
        int lines = horizontal ? h : w, length = horizontal ? w : h, span = 2 * radius + 1;
        for (int line = 0; line < lines; line++) {
            for (int i = 0; i < length; i++) {
                int r = 0, g = 0, b = 0;
                for (int k = -radius; k <= radius; k++) {
                    int j = Math.max(0, Math.min(length - 1, i + k));
                    int p = horizontal ? src[line * w + j] : src[j * w + line];
                    r += Color.red(p);
                    g += Color.green(p);
                    b += Color.blue(p);
                }
                dst[horizontal ? line * w + i : i * w + line] = Color.rgb(r / span, g / span, b / span);
            }
        }
        return dst;
    }
}
