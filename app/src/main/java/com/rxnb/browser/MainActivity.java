package com.rxnb.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.content.SharedPreferences;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private LinearLayout root, toolbar, tabsBar;
    private EditText address;
    private ProgressBar progress;
    private final ArrayList<WebView> pages = new ArrayList<>();
    private int current = 0;
    private SharedPreferences prefs;
    private static final String HOME = "https://www.google.com/";

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(0);
        prefs = getSharedPreferences("rxnb", MODE_PRIVATE);
        buildInterface();
        addTab(HOME);
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(13); b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(39,48,64)));
        b.setOnClickListener(v -> action.run());
        b.setFocusable(true);
        return b;
    }

    private void buildInterface() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(16,19,26));
        setContentView(root);

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL); brand.setPadding(dp(12),dp(5),dp(12),dp(2));
        TextView logo = text("RXNB", 22, Color.rgb(86,200,255));
        brand.addView(logo, new LinearLayout.LayoutParams(dp(75), dp(42)));
        TextView tagline = text("DESKTOP WEB", 11, Color.LTGRAY);
        tagline.setGravity(Gravity.CENTER_VERTICAL);
        brand.addView(tagline);
        root.addView(brand);

        toolbar = new LinearLayout(this); toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(5),dp(3),dp(5),dp(3));
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(52)));
        toolbar.addView(button("‹", () -> goBack()), new LinearLayout.LayoutParams(dp(48),-1));
        toolbar.addView(button("›", () -> active().goForward()), new LinearLayout.LayoutParams(dp(48),-1));
        toolbar.addView(button("↻", () -> active().reload()), new LinearLayout.LayoutParams(dp(48),-1));
        address = new EditText(this);
        address.setSingleLine(true); address.setTextSize(14); address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.LTGRAY); address.setHint("Search or enter website");
        address.setPadding(dp(10),0,dp(8),0);
        address.setSelectAllOnFocus(true);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        address.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(86,200,255)));
        toolbar.addView(address, new LinearLayout.LayoutParams(0,dp(43),1));
        address.setOnEditorActionListener((v, id, event) -> {
            if (id == EditorInfo.IME_ACTION_GO || (event != null && event.getKeyCode()==KeyEvent.KEYCODE_ENTER)) {
                loadAddress(address.getText().toString()); return true;
            } return false;
        });
        toolbar.addView(button("GO", () -> loadAddress(address.getText().toString())), new LinearLayout.LayoutParams(dp(55),-1));

        LinearLayout actions = new LinearLayout(this);
        actions.setPadding(dp(5),0,dp(5),dp(3));
        root.addView(actions, new LinearLayout.LayoutParams(-1,dp(42)));
        actions.addView(button("Home", () -> active().loadUrl(HOME)), new LinearLayout.LayoutParams(0,-1,1));
        actions.addView(button("＋ Tab", () -> addTab(HOME)), new LinearLayout.LayoutParams(0,-1,1));
        actions.addView(button("Next tab", () -> nextTab()), new LinearLayout.LayoutParams(0,-1,1));
        actions.addView(button("★ Save", () -> saveBookmark()), new LinearLayout.LayoutParams(0,-1,1));
        actions.addView(button("★ Open", () -> showBookmarks()), new LinearLayout.LayoutParams(0,-1,1));

        tabsBar = new LinearLayout(this); tabsBar.setPadding(dp(5),0,dp(5),dp(3));
        root.addView(tabsBar, new LinearLayout.LayoutParams(-1,dp(38)));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(progress, new LinearLayout.LayoutParams(-1,dp(3)));
    }

    private WebView active() { return pages.get(current); }

    private void addTab(String url) {
        WebView w = new WebView(this);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportZoom(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        String ua = s.getUserAgentString();
        ua = ua.replace("Android", "X11; Linux x86_64").replace("Mobile", "");
        s.setUserAgentString(ua);
        w.setBackgroundColor(Color.WHITE);
        w.setFocusable(true);
        w.setFocusableInTouchMode(true);
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return false; }
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                if (view == active()) address.setText(url);
            }
            @Override public void onPageFinished(WebView view, String url) {
                if (view == active()) address.setText(url);
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int p) {
                if (view == active()) { progress.setProgress(p); progress.setVisibility(p >= 100 ? View.GONE : View.VISIBLE); }
            }
            @Override public void onReceivedTitle(WebView view, String title) { refreshTabs(); }
        });
        pages.add(w); current = pages.size()-1;
        root.addView(w, new LinearLayout.LayoutParams(-1,0,1));
        refreshPages(); refreshTabs();
        w.loadUrl(url);
    }

    private void refreshPages() {
        for (int i=0;i<pages.size();i++) {
            View v=pages.get(i);
            if (v.getParent()!=null) ((ViewGroup)v.getParent()).removeView(v);
            root.addView(v, new LinearLayout.LayoutParams(-1,0,1));
            v.setVisibility(i==current ? View.VISIBLE : View.GONE);
        }
        address.setText(active().getUrl()==null ? "" : active().getUrl());
        active().requestFocus();
    }

    private void refreshTabs() {
        if (tabsBar == null) return;
        tabsBar.removeAllViews();
        for (int i=0;i<pages.size();i++) {
            final int index=i;
            String title=pages.get(i).getTitle();
            if (title==null || title.length()==0) title="Tab "+(i+1);
            if (title.length()>12) title=title.substring(0,12)+"…";
            Button b=button((i==current ? "● " : "")+title, () -> { current=index; refreshPages(); refreshTabs(); });
            tabsBar.addView(b,new LinearLayout.LayoutParams(0,-1,1));
        }
    }

    private void nextTab() { if (pages.size()>1) { current=(current+1)%pages.size(); refreshPages(); refreshTabs(); } }

    private void loadAddress(String input) {
        String q=input.trim(); if(q.length()==0) return;
        String url;
        if(q.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) url=q;
        else if(q.contains(".") && !q.contains(" ")) url="https://"+q;
        else url="https://www.google.com/search?q="+android.net.Uri.encode(q);
        active().loadUrl(url); active().requestFocus();
    }

    private void goBack() {
        if(active().canGoBack()) active().goBack();
        else if(pages.size()>1) {
            WebView old=pages.remove(current); root.removeView(old); old.destroy();
            current=Math.max(0,current-1); refreshPages(); refreshTabs();
        } else super.onBackPressed();
    }

    private void saveBookmark() {
        String url=active().getUrl(); if(url==null) return;
        String title=active().getTitle(); if(title==null) title=url;
        prefs.edit().putString(title,url).apply();
        Toast.makeText(this,"Bookmark saved",Toast.LENGTH_SHORT).show();
    }

    private void showBookmarks() {
        java.util.Map<String,?> all=prefs.getAll();
        if(all.isEmpty()) { Toast.makeText(this,"No bookmarks saved yet",Toast.LENGTH_SHORT).show(); return; }
        String[] names=all.keySet().toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("RXNB Bookmarks").setItems(names,(d,which)->active().loadUrl(prefs.getString(names[which],HOME))).setNegativeButton("Close",null).show();
    }

    @Override public void onBackPressed() { goBack(); }
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if(event.getAction()==KeyEvent.ACTION_DOWN && event.getKeyCode()==KeyEvent.KEYCODE_MENU) {
            Toast.makeText(this,"Use the address bar, tabs and browser controls",Toast.LENGTH_SHORT).show(); return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override protected void onDestroy() {
        for(WebView w:pages) { w.stopLoading(); w.destroy(); }
        pages.clear(); super.onDestroy();
    }
}
