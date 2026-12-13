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
 private ValueCallback<Uri[]> picker; private boolean checkingUpdate=false; private LinearLayout nativeHome; private FrameLayout content; private boolean nativeVisible=true; private PremiumHome premium; private boolean spaceTheme; private String pendingView=null;
 private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private int c(String x){return Color.parseColor(x);}
 private GradientDrawable bg(String x){GradientDrawable d=new GradientDrawable();d.setColor(c(x));d.setCornerRadius(dp(13));return d;}
 private Button btn(String x){Button b=new Button(this);b.setText(x);b.setAllCaps(false);b.setTextSize(12);b.setTextColor(c("#F3E1D6"));b.setBackground(bg("#392735"));b.setMinimumWidth(0);b.setMinHeight(dp(44));return b;}
 private boolean trusted(Uri u){return "https".equalsIgnoreCase(u.getScheme())&&HOST.equalsIgnoreCase(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&u.getPath()!=null&&u.getPath().startsWith(PATH);}
 private boolean trustedPage(){return web!=null&&web.getUrl()!=null&&trusted(Uri.parse(web.getUrl()));}
 @Override public void onCreate(Bundle state){
 super.onCreate(state);spaceTheme=getPreferences(0).getBoolean("nativeSpace",false);
 root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(c("#1B111D"));
 root.setOnApplyWindowInsetsListener((v,insets)->{if(Build.VERSION.SDK_INT>=30){android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()),k=insets.getInsets(WindowInsets.Type.ime());v.setPadding(i.left,i.top,i.right,Math.max(i.bottom,k.bottom));}else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
 if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);else root.setFitsSystemWindows(true);
 top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(14),dp(8),dp(10),dp(8));
 title=new TextView(this);title.setText("Moncy ♡");title.setTextSize(24);title.setTextColor(c("#F2D9C7"));title.setTypeface(Typeface.create("serif",0));title.setGravity(Gravity.CENTER_VERTICAL);
 top.addView(title,new LinearLayout.LayoutParams(0,dp(44),1));Button settings=btn("Settings  ⚙");settings.setOnClickListener(v->settings());top.addView(settings);root.addView(top);
 progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
 content=new FrameLayout(this);root.addView(content,new LinearLayout.LayoutParams(-1,0,1));web=new WebView(this);web.setBackgroundColor(c("#1B111D"));content.addView(web,new FrameLayout.LayoutParams(-1,-1));makeHome();
 nav=new LinearLayout(this);nav.setPadding(dp(7),dp(7),dp(7),dp(9));String[] labels={"Home","Journal","Health","Planner","More"};
 for(int i=0;i<5;i++){final String dest=views[i];Button b=btn(labels[i]);tabs[i]=b;b.setTextSize(11);b.setPadding(dp(2),dp(6),dp(2),dp(5));b.setCompoundDrawablePadding(dp(3));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(56),1);lp.setMargins(dp(2),0,dp(2),0);nav.addView(b,lp);b.setOnClickListener(v->{b.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);if(dest.equals("settings"))more();else navigate(dest);});}
 root.addView(nav);setContentView(root);showHome();
 WebSettings w=web.getSettings();w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);w.setAllowFileAccess(false);w.setAllowContentAccess(true);w.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);w.setSafeBrowsingEnabled(true);w.setMediaPlaybackRequiresUserGesture(true);w.setJavaScriptCanOpenWindowsAutomatically(false);
 web.setWebViewClient(new WebViewClient(){
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){if(!req.isForMainFrame())return false;if(trusted(req.getUrl()))return false;if("https".equals(req.getUrl().getScheme()))external(req.getUrl());return true;}
 @Override public void onPageFinished(WebView v,String url){sync();}
 @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError error){if(req.isForMainFrame())Toast.makeText(MainActivity.this,"Connection interrupted. Retry in App settings.",Toast.LENGTH_LONG).show();}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public void onProgressChanged(WebView v,int p){progress.setProgress(p);progress.setVisibility(!nativeVisible&&p<100?View.VISIBLE:View.GONE);}
 @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(picker!=null)picker.onReceiveValue(null);picker=cb;try{startActivityForResult(p.createIntent(),900);}catch(Exception e){picker.onReceiveValue(null);picker=null;}return true;}
 });
 if(state==null||web.restoreState(state)==null)web.loadUrl(SITE);
 }

 private void makeHome(){
  nativeHome=new LinearLayout(this);nativeHome.setOrientation(LinearLayout.VERTICAL);content.addView(nativeHome,new FrameLayout.LayoutParams(-1,-1));
  premium=new PremiumHome(this,spaceTheme,new PremiumHome.Actions(){
   public void open(String dest){if(dest.equals("updates"))updates();else openOnline(dest);}
   public void theme(boolean space){spaceTheme=space;getPreferences(0).edit().putBoolean("nativeSpace",space).apply();premium.setSpace(space);paintChrome();}
  });nativeHome.addView(premium,new LinearLayout.LayoutParams(-1,-1));
 }
 private void showHome(){nativeVisible=true;pendingView=null;nativeHome.setVisibility(View.VISIBLE);web.setVisibility(View.GONE);progress.setVisibility(View.GONE);top.setVisibility(View.VISIBLE);nav.setVisibility(View.VISIBLE);active="home";premium.refreshGreeting();paintChrome();}
 private void paintChrome(){
  boolean space=nativeVisible?spaceTheme:onlineSpace;int accent=c(space?"#D2CCFF":"#F1C1AD");int muted=c(space?"#B3B9D5":"#C2A7B6");int base=c(space?"#111628":"#20131F");
  root.setBackgroundColor(base);top.setBackgroundColor(base);nav.setBackgroundColor(base);title.setTextColor(accent);title.setText("Moncy  ♡");
  for(int i=0;i<5;i++){boolean selected=views[i].equals(nativeVisible?"home":active);Button b=tabs[i];if(b==null)continue;b.setTextColor(selected?accent:muted);b.setBackground(PremiumHome.surface(selected?(space?"#343653":"#543346"):(space?"#161C30":"#271A28"),selected?(space?"#5D5D83":"#805367"):(space?"#252B40":"#392735"),dp(15)));PremiumHome.NavIcon icon=new PremiumHome.NavIcon(i,selected?accent:muted);icon.setBounds(0,0,dp(23),dp(23));b.setCompoundDrawables(null,icon,null,null);}
 }
 private boolean onlineSpace=false;
 private void openOnline(String dest){
  if(!java.util.Arrays.asList("home","journal","health","planner","settings","selfcare","garden","comfort","museum","letters","goals","books").contains(dest))return;
  nativeVisible=false;nativeHome.setVisibility(View.GONE);web.setVisibility(View.VISIBLE);top.setVisibility(View.VISIBLE);nav.setVisibility(View.VISIBLE);pendingView=dest;paintChrome();sync();
 }
 private void dispatchPending(){if(pendingView==null||!trustedPage())return;String dest=pendingView;web.evaluateJavascript("(function(){var a=document.getElementById('appView');if(!a||a.hidden||a.inert||a.classList.contains('hidden')||getComputedStyle(a).display==='none')return false;var b=document.querySelector('#nav [data-view=\""+dest+"\"]');if(b){b.click();return true;}return false;})()",r->{if("true".equals(r)&&dest.equals(pendingView))pendingView=null;});}
 private void external(Uri u){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(this,"No browser available",Toast.LENGTH_SHORT).show();}}
 private void navigate(String dest){if(dest.equals("home"))showHome();else openOnline(dest);}
 private void sync(){if(destroyed||!trustedPage()||nativeVisible)return;web.evaluateJavascript("(function(){var a=document.getElementById('appView'),v=document.querySelector('.view.active-view');return {ready:!!a&&!a.hidden&&!a.classList.contains('hidden')&&!a.inert&&getComputedStyle(a).display!=='none',view:v?v.id:'',space:document.body.dataset.skin==='space'};})()",r->{if(destroyed||nativeVisible)return;try{JSONObject o=new JSONObject(r);boolean ready=o.optBoolean("ready");onlineSpace=o.optBoolean("space");active=o.optString("view");boolean journal=ready&&active.equals("journal");top.setVisibility(journal?View.GONE:View.VISIBLE);nav.setVisibility(journal?View.GONE:View.VISIBLE);paintChrome();if(ready)dispatchPending();}catch(Exception e){nav.setVisibility(View.VISIBLE);}});}
 private final Runnable tick=new Runnable(){public void run(){if(resumed&&!destroyed){sync();handler.postDelayed(this,850);}}};

 private void sheet(String heading,String subtitle,String[] labels,String[] notes,Runnable[] actions){
  Dialog d=new Dialog(this);LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(20),dp(14),dp(20),dp(22));boolean space=nativeVisible?spaceTheme:onlineSpace;panel.setBackground(PremiumHome.surface(space?"#1C2239":"#2D1C2B",space?"#494B70":"#69445A",dp(24)));
  TextView handle=new TextView(this);handle.setBackground(PremiumHome.surface(space?"#656582":"#95697E",space?"#656582":"#95697E",dp(3)));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(dp(38),dp(4));hp.gravity=Gravity.CENTER_HORIZONTAL;hp.bottomMargin=dp(12);panel.addView(handle,hp);
  TextView h=new TextView(this);h.setText(heading);h.setTextSize(25);h.setTypeface(Typeface.create("serif",0));h.setTextColor(c(space?"#E7E3FF":"#F5D9C5"));panel.addView(h);
  TextView sub=new TextView(this);sub.setText(subtitle);sub.setTextSize(13);sub.setTextColor(c(space?"#B9BFDA":"#CBB1BE"));sub.setPadding(0,dp(4),0,dp(14));panel.addView(sub);
  for(int i=0;i<labels.length;i++){final int j=i;LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.VERTICAL);item.setPadding(dp(13),dp(9),dp(13),dp(9));item.setBackground(PremiumHome.surface(space?"#282D45":"#392636",space?"#3C4260":"#54394E",dp(14)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(7);panel.addView(item,lp);TextView t=new TextView(this);t.setText(labels[i]+"  ›");t.setTextSize(16);t.setTextColor(c("#F4E6E5"));item.addView(t);TextView n=new TextView(this);n.setText(notes[i]);n.setTextSize(12);n.setTextColor(c(space?"#BEC3DA":"#CCB4C1"));item.addView(n);item.setFocusable(true);item.setOnClickListener(v->{d.dismiss();actions[j].run();});}
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);d.setContentView(scroll);android.view.Window win=d.getWindow();if(win!=null){win.setBackgroundDrawableResource(android.R.color.transparent);win.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);win.setDimAmount(.55f);win.setGravity(Gravity.BOTTOM);}d.show();if(win!=null)win.setLayout(-1,-2);
 }
 private void more(){sheet("Your little universe","More places to make your own.",new String[]{"Shared wellness home","Self care","Secret garden","Comfort corner","Letters to yourself","Little things museum","App settings"},new String[]{"Open the original dashboard and cat companion","A gentler daily routine","Watch your little garden grow","Make room for how you feel","Words for your future self","Keep little memories","Appearance and software updates"},new Runnable[]{()->openOnline("home"),()->openOnline("selfcare"),()->openOnline("garden"),()->openOnline("comfort"),()->openOnline("letters"),()->openOnline("museum"),()->settings()});}
 private void settings(){sheet("App settings","Moncy Wellness · "+BuildConfig.VERSION_NAME,new String[]{"Appearance","Software update","Connection","Wellness settings"},new String[]{"Choose Bloom or Space","Check the latest release","Reload the shared wellness experience","Manage your existing website preferences"},new Runnable[]{()->new AlertDialog.Builder(this).setTitle("Choose your universe").setSingleChoiceItems(new String[]{"Bloom · warm burgundy","Space · midnight indigo"},spaceTheme?1:0,(d,i)->{spaceTheme=i==1;getPreferences(0).edit().putBoolean("nativeSpace",spaceTheme).apply();premium.setSpace(spaceTheme);paintChrome();d.dismiss();}).setNegativeButton("Cancel",null).show(),()->updates(),()->new AlertDialog.Builder(this).setTitle("Reload shared experience?").setMessage("Save any unfinished journal work first.").setNegativeButton("Cancel",null).setPositiveButton("Reload",(q,j)->web.reload()).show(),()->openOnline("settings")});}
 private void updates(){if(checkingUpdate)return;checkingUpdate=true;Toast.makeText(this,"Checking for updates…",Toast.LENGTH_SHORT).show();new Thread(()->{ReleaseChecker.Result result=ReleaseChecker.check(BuildConfig.RELEASE_REPO,BuildConfig.VERSION_NAME);runOnUiThread(()->{checkingUpdate=false;if(destroyed||isFinishing())return;AlertDialog.Builder d=new AlertDialog.Builder(this).setTitle("Software update").setMessage(result.message).setNegativeButton("Close",null);if(result.apk!=null)d.setPositiveButton("Download update",(q,i)->external(Uri.parse(result.apk)));else if(result.error)d.setPositiveButton("View releases",(q,i)->external(Uri.parse("https://github.com/"+BuildConfig.RELEASE_REPO+"/releases")));d.show();});},"release-check").start();}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==900&&picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));picker=null;}}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);web.saveState(b);}
 @Override protected void onResume(){super.onResume();resumed=true;if(web!=null)web.onResume();handler.removeCallbacks(tick);handler.post(tick);}
 @Override protected void onPause(){resumed=false;handler.removeCallbacks(tick);if(web!=null)web.onPause();super.onPause();}
 @Override public void onBackPressed(){if(!nativeVisible)showHome();else super.onBackPressed();}
 @Override protected void onDestroy(){destroyed=true;handler.removeCallbacksAndMessages(null);if(picker!=null)picker.onReceiveValue(null);web.destroy();super.onDestroy();}
}
