package com.moncy.wellness.app;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
public final class MainActivity extends Activity {
 private static final String HOST="expensivebreath-art.github.io", PATH="/Moncy-reddy-wellness/", SITE="https://"+HOST+PATH;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private WebView web; private LinearLayout root,top,nav; private ProgressBar progress; private TextView title;
 private final String[] views={"home","journal","health","planner","settings"};
 private final Button[] tabs=new Button[5]; private boolean resumed,destroyed; private String active="";
 private ValueCallback<Uri[]> picker;
 private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private int c(String x){return Color.parseColor(x);}
 private GradientDrawable bg(String x){GradientDrawable d=new GradientDrawable();d.setColor(c(x));d.setCornerRadius(dp(13));return d;}
 private Button btn(String x){Button b=new Button(this);b.setText(x);b.setAllCaps(false);b.setTextSize(12);b.setTextColor(c("#F3E1D6"));b.setBackground(bg("#392735"));b.setMinimumWidth(0);b.setMinHeight(dp(44));return b;}
 private boolean trusted(Uri u){return "https".equalsIgnoreCase(u.getScheme())&&HOST.equalsIgnoreCase(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&u.getPath()!=null&&u.getPath().startsWith(PATH);}
 private boolean trustedPage(){return web!=null&&web.getUrl()!=null&&trusted(Uri.parse(web.getUrl()));}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);
 root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(c("#1B111D"));
 root.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()),k=insets.getInsets(WindowInsets.Type.ime());v.setPadding(i.left,i.top,i.right,Math.max(i.bottom,k.bottom));}else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
 if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);else root.setFitsSystemWindows(true);
 top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(14),dp(8),dp(10),dp(8));
 title=new TextView(this);title.setText("Moncy ♡");title.setTextSize(24);title.setTextColor(c("#F2D9C7"));title.setTypeface(Typeface.create("serif",0));title.setGravity(Gravity.CENTER_VERTICAL);
 top.addView(title,new LinearLayout.LayoutParams(0,dp(44),1));Button settings=btn("App settings");settings.setOnClickListener(v->settings());top.addView(settings);root.addView(top);
 progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
 web=new WebView(this);web.setBackgroundColor(c("#1B111D"));root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
 nav=new LinearLayout(this);nav.setPadding(dp(7),dp(7),dp(7),dp(9));String[] labels={"⌂\nHome","▤\nJournal","♡\nHealth","▦\nPlanner","⋯\nMore"};
 for(int i=0;i<5;i++){final String dest=views[i];Button b=btn(labels[i]);tabs[i]=b;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(56),1);lp.setMargins(dp(2),0,dp(2),0);nav.addView(b,lp);b.setOnClickListener(v->{if(dest.equals("settings"))more();else navigate(dest);});}
 root.addView(nav);nav.setVisibility(View.GONE);setContentView(root);
 WebSettings w=web.getSettings();w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);w.setAllowFileAccess(false);w.setAllowContentAccess(true);w.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);w.setSafeBrowsingEnabled(true);w.setMediaPlaybackRequiresUserGesture(true);w.setJavaScriptCanOpenWindowsAutomatically(false);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){if(!req.isForMainFrame())return false;if(trusted(req.getUrl()))return false;if("https".equals(req.getUrl().getScheme()))external(req.getUrl());return true;}
 @Override public void onPageFinished(WebView v,String url){sync();}
 @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError error){if(req.isForMainFrame())Toast.makeText(MainActivity.this,"Connection interrupted. Retry in App settings.",Toast.LENGTH_LONG).show();}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public void onProgressChanged(WebView v,int p){progress.setProgress(p);progress.setVisibility(p<100?View.VISIBLE:View.GONE);}
 @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(picker!=null)picker.onReceiveValue(null);picker=cb;try{startActivityForResult(p.createIntent(),900);}catch(Exception e){picker.onReceiveValue(null);picker=null;}return true;}
 });
 if(state==null||web.restoreState(state)==null)web.loadUrl(SITE);
 }
 private void external(Uri u){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show();}}
 private void navigate(String dest){if(!trustedPage()||!java.util.Arrays.asList(views).contains(dest))return;web.evaluateJavascript("(function(){var b=document.querySelector('#nav [data-view=\""+dest+"\"]');if(b){b.click();return true;}return false;})()",r->{if("false".equals(r))Toast.makeText(this,"Use the website menu.",Toast.LENGTH_SHORT).show();});}
 private void sync(){if(destroyed||!trustedPage())return;web.evaluateJavascript("(function(){var a=document.getElementById('appView'),v=document.querySelector('.view.active-view');return {ready:!!a&&!a.hidden&&!a.classList.contains('hidden')&&!a.inert,view:v?v.id:'',space:document.body.dataset.skin==='space'};})()",r->{if(destroyed)return;try{JSONObject o=new JSONObject(r);boolean ready=o.optBoolean("ready"),space=o.optBoolean("space");active=o.optString("view");boolean journal=ready&&active.equals("journal");top.setVisibility(journal?View.GONE:View.VISIBLE);nav.setVisibility(ready&&!journal?View.VISIBLE:View.GONE);root.setBackgroundColor(c(space?"#121C32":"#1B111D"));title.setTextColor(c(space?"#E1E8F9":"#F2D9C7"));for(int i=0;i<5;i++)tabs[i].setBackground(bg(views[i].equals(active)?(space?"#3E4F77":"#644054"):(space?"#202D48":"#392735")));}catch(Exception e){nav.setVisibility(View.GONE);}});}
 private final Runnable tick=new Runnable(){public void run(){if(resumed&&!destroyed){sync();handler.postDelayed(this,850);}}};
 private void more(){new AlertDialog.Builder(this).setTitle("More").setItems(new String[]{"Wellness settings","App settings"},(d,i)->{if(i==0)navigate("settings");else settings();}).show();}
 private void settings(){new AlertDialog.Builder(this).setTitle("Moncy Wellness · "+BuildConfig.VERSION_NAME).setItems(new String[]{"Check for updates","Retry connection","Website settings"},(d,i)->{if(i==0)updates();else if(i==1)new AlertDialog.Builder(this).setTitle("Reload website?").setMessage("Save your journal draft first.").setNegativeButton("Cancel",null).setPositiveButton("Reload",(q,j)->web.reload()).show();else navigate("settings");}).setNegativeButton("Close",null).show();}
 private void updates(){new AlertDialog.Builder(this).setTitle("Software update").setMessage("Installed version: "+BuildConfig.VERSION_NAME+"\nThe release repository is private. Sign in to GitHub in your browser to see available releases.").setPositiveButton("Check releases",(d,i)->external(Uri.parse("https://github.com/"+BuildConfig.RELEASE_REPO+"/releases"))).setNegativeButton("Cancel",null).show();}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==900&&picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));picker=null;}}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);web.saveState(b);}
 @Override protected void onResume(){super.onResume();resumed=true;if(web!=null)web.onResume();handler.removeCallbacks(tick);handler.post(tick);}
 @Override protected void onPause(){resumed=false;handler.removeCallbacks(tick);if(web!=null)web.onPause();super.onPause();}
 @Override public void onBackPressed(){if(!active.isEmpty()&&!active.equals("home"))navigate("home");else if(web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){destroyed=true;handler.removeCallbacksAndMessages(null);if(picker!=null)picker.onReceiveValue(null);web.destroy();super.onDestroy();}
}
