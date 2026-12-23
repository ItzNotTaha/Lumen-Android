package ir.lumen;
import android.app.*;import android.os.*;import android.net.Uri;import android.view.*;import android.view.inputmethod.*;import android.webkit.*;import android.widget.*;
import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.text.*;import java.io.*;import java.net.*;import java.util.*;import org.json.*;

public class Main extends Ui {
 static class Tab{WebView w;String url="",title="",query;boolean priv,desktop;Bitmap shot;}
 final List<Tab> tabs=new ArrayList<>();Tab cur;final ArrayList<String> closed=new ArrayList<>();
 SharedPreferences sp;volatile boolean block,indexing;volatile int blocked;
 static final Map<String,Bitmap> icons=Collections.synchronizedMap(new HashMap<>());
 final java.util.concurrent.ExecutorService io=java.util.concurrent.Executors.newFixedThreadPool(4);
 final Handler ui=new Handler(Looper.getMainLooper());Runnable pending;
 FrameLayout page;LinearLayout suggest,dock,findRow;EditText omni;ProgressBar bar;TextView count;ImageView backBtn,fwdBtn,reload;
 View full;WebChromeClient.CustomViewCallback fullDone;ValueCallback<Uri[]> pick;android.speech.tts.TextToSpeech tts;
 static final String PRIVACY="تاریخچه، نشانک‌ها و تنظیمات فقط روی گوشی شما می‌مانند و Lumen سروری ندارد. متن ترجمه به Google Translate، عبارت‌های تایپ‌شده برای پیشنهاد جستجو (وقتی موتور گوگل است) و دامنه سایت‌ها برای آیکون به گوگل فرستاده می‌شوند. سایت‌ها و موتور جستجو سیاست خودشان را دارند. جستجوی صوتی را سرویس گفتار گوشی انجام می‌دهد.";
 static final String[][] ENGINES={{"Google","https://www.google.com/search?q="},{"نت ملی (لومن)","lumen:search?q="},{"Bing","https://www.bing.com/search?q="},{"DuckDuckGo","https://duckduckgo.com/?q="},{"Brave","https://search.brave.com/search?q="},{"Yahoo","https://search.yahoo.com/search?p="},{"Yandex","https://yandex.com/search/?text="}};
 static final Set<String> ADS=new HashSet<>(Arrays.asList("doubleclick.net googlesyndication.com googleadservices.com google-analytics.com googletagmanager.com googletagservices.com taboola.com outbrain.com criteo.com adnxs.com scorecardresearch.com hotjar.com yektanet.com tapsell.ir mediaad.org adservice.google.com popads.net popcash.net propellerads.com adcolony.com".split(" ")));
 static final String SITES="farsnews.ir isna.ir irna.ir tasnimnews.com mehrnews.com yjc.ir ilna.ir iribnews.ir khabaronline.ir tabnak.ir entekhab.ir asriran.com mashreghnews.ir hamshahrionline.ir donya-e-eqtesad.com eghtesadnews.com tejaratnews.com ecoiran.com boursenews.ir sena.ir shana.ir ana.ir snn.ir borna.news iqna.ir ibna.ir imna.ir chtn.ir mizanonline.ir icana.ir dolat.ir leader.ir president.ir jamejamonline.ir kayhan.ir etemadnewspaper.ir sharghdaily.com vatanemrooz.ir javanonline.ir khorasannews.com rajanews.com jahannews.com alef.ir fararu.com rouydad24.ir faradeed.ir bartarinha.ir namnak.com beytoote.com setare.com salamatnews.com hidoctor.ir varzesh3.com khabarvarzeshi.com footballi.net tarafdari.com zoomit.ir digiato.com itmen.ir itiran.com peivast.com citna.ir ictnews.ir zoomg.ir gamefa.com zoomji.ir filimo.com caffecinema.com banifilm.ir musicema.com virgool.io ninisite.com chetor.com faradars.org maktabkhooneh.org blog.faradars.org kojaro.com alibaba.ir pedal.ir asbe-bokhar.com digikala.com torob.com divar.ir sheypoor.com tgju.org bonbast.com time.ir sanjesh.org medu.ir msrt.ir behdasht.gov.ir irimo.ir rahvar120.ir arzdigital.com ramzarz.news nabzebourse.com bourse24.ir ettelaat.com iran-newspaper.com aftabnews.ir shabestan.ir defapress.ir sobhe.ir parsine.com rokna.net ghatreh.com akharinkhabar.ir niniban.com ensafnews.com didarnews.ir tinn.ir tnews.ir aparat.com telewebion.com namasha.com filmnet.ir snapp.ir tapsi.ir snappfood.ir basalam.com jobinja.ir jobvision.ir taghche.com fidibo.com neshan.org balad.ir cafebazaar.ir myket.ir eitaa.com ble.ir rubika.ir flytoday.ir";

 @Override protected void onCreate(Bundle b){super.onCreate(b);
  sp=getSharedPreferences("lumen",0);block=sp.getBoolean("block",true);initLook(sp.getInt("theme",0));
  root=new FrameLayout(this);root.setBackground(wallpaper());root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  LinearLayout all=col();content=all;all.setBackground(wallpaper());
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));all.addView(bar,-1,dp(3));
  FrameLayout area=new FrameLayout(this);page=new FrameLayout(this);suggest=col();suggest.setBackground(wallpaper());suggest.setClickable(true);suggest.setVisibility(View.GONE);suggest.setPadding(dp(10),dp(8),dp(10),0);
  area.addView(page);area.addView(suggest);all.addView(area,new LinearLayout.LayoutParams(-1,0,1));
  findRow=row();findRow.setVisibility(View.GONE);all.addView(findRow,margins(-1,-2,10,4,10,0));
  buildDock();all.addView(dock,margins(-1,-2,10,6,10,8));root.addView(all);setContentView(root);
  try{JSONArray a=new JSONArray(sp.getString("session","[]"));for(int i=0;i<a.length();i++){Tab t=new Tab();t.title=a.getJSONArray(i).getString(0);t.url=a.getJSONArray(i).getString(1);tabs.add(t);}}catch(JSONException e){}
  if(tabs.isEmpty())newTab("",false);else show(tabs.get(Math.max(0,Math.min(sp.getInt("at",0),tabs.size()-1))));
  if(b==null)handle(getIntent());
 }
 void handle(Intent i){CharSequence sel=i.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);if(sel!=null)translator(sel.toString());else if(i.getData()!=null){dismissAll();newTab(i.getData().toString(),false);}}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);handle(i);}
 @Override protected void onPause(){super.onPause();JSONArray a=new JSONArray();int at=0;for(Tab t:tabs)if(!t.priv){if(t==cur)at=a.length();a.put(pair(t.title,t.url));}
  sp.edit().putString("session",a.toString()).putInt("at",at).apply();if(cur!=null&&cur.w!=null)cur.w.onPause();}
 @Override protected void onResume(){super.onResume();if(cur!=null&&cur.w!=null)cur.w.onResume();}
 @Override protected void onDestroy(){if(isFinishing()&&sp.getBoolean("wipe",false))wipe();if(tts!=null)tts.shutdown();io.shutdown();super.onDestroy();}
 @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=TRIM_MEMORY_RUNNING_LOW)for(Tab t:tabs)if(t!=cur&&t.w!=null){t.w.destroy();t.w=null;}}

 // ---- bottom dock
 void buildDock(){
  dock=col();dock.setBackground(glass(30));dock.setPadding(dp(8),dp(8),dp(8),dp(2));dock.setElevation(dp(2));
  LinearLayout addr=row();addr.setBackground(glass(24));addr.setPadding(dp(4),0,dp(4),0);
  addr.addView(icon(R.drawable.i_translate,v->translator("")),dp(40),dp(44));
  omni=new EditText(this);omni.setSingleLine();omni.setTextSize(15);omni.setTypeface(font);omni.setTextColor(fg);omni.setHintTextColor(dim);omni.setHint("جستجو یا نشانی");omni.setBackground(null);omni.setGravity(17);omni.setSelectAllOnFocus(true);
  omni.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);omni.setImeOptions(EditorInfo.IME_ACTION_GO);
  omni.setOnEditorActionListener((v,a,e)->{go(omni.getText().toString());return true;});
  omni.setOnFocusChangeListener((v,f)->{if(f){omni.setText(cur.url.startsWith("lumen:")?cur.query:cur.url);omni.selectAll();suggestions("");}else{suggest.setVisibility(View.GONE);update();}});
  onText(omni,s->{if(omni.hasFocus())suggestions(s);});
  // swipe across the address bar to move between tabs
  float[] down=new float[1];omni.setOnTouchListener((v,e)->{if(e.getAction()==0)down[0]=e.getX();else if(e.getAction()==1&&!omni.hasFocus()&&Math.abs(e.getX()-down[0])>dp(70)){int i=tabs.indexOf(cur)+(e.getX()<down[0]?1:-1);if(i>=0&&i<tabs.size())show(tabs.get(i));return true;}return false;});
  addr.addView(omni,new LinearLayout.LayoutParams(0,dp(44),1));
  reload=icon(R.drawable.i_reload,v->{if(cur.w==null||cur.url.isEmpty())return;if(bar.getVisibility()==View.VISIBLE)cur.w.stopLoading();else cur.w.reload();});addr.addView(reload,dp(40),dp(44));
  dock.addView(addr,-1,dp(46));
  LinearLayout nav=row();backBtn=icon(R.drawable.i_back,v->back());fwdBtn=icon(R.drawable.i_fwd,v->forward());
  count=text("1",12);count.setGravity(17);count.setTypeface(bold);count.setPadding(0,0,0,0);GradientDrawable box=round(0,7);box.setStroke(dp(2),fg);count.setBackground(box);
  FrameLayout tb=new FrameLayout(this);tb.addView(count,new FrameLayout.LayoutParams(dp(23),dp(23),17));tb.setBackground(ripple(null,22));tb.setOnClickListener(v->switcher());tb.setOnLongClickListener(v->{newTab("",cur.priv);return true;});
  for(View v:new View[]{backBtn,fwdBtn,icon(R.drawable.i_home,x->home()),tb,icon(R.drawable.i_menu,x->menu())})nav.addView(v,new LinearLayout.LayoutParams(0,dp(46),1));
  dock.addView(nav);
 }

 // ---- navigation
 void newTab(String url,boolean priv){Tab t=new Tab();t.priv=priv;t.url=url;tabs.add(t);show(t);}
 void show(Tab t){if(cur!=null&&cur!=t&&cur.w!=null)cur.w.onPause();cur=t;page.removeAllViews();omni.clearFocus();findRow.setVisibility(View.GONE);
  if(t.url.isEmpty())page.addView(startPage());
  else if(t.url.startsWith("lumen:")){t.query=Uri.decode(t.url.substring(t.url.indexOf('=')+1));page.addView(results(t.query));}
  else{if(t.w==null){t.w=web(t);t.w.loadUrl(t.url);}t.w.onResume();page.addView(t.w);}
  bar.setVisibility(View.INVISIBLE);update();}
 void update(){count.setText(String.valueOf(tabs.size()));
  if(!omni.hasFocus()){String h=Uri.parse(cur.url).getHost();omni.setText(h==null?(cur.url.startsWith("lumen:")?cur.query:""):(cur.url.startsWith("https")?"🔒 ":"")+h.replaceFirst("^www\\.",""));}
  omni.setHint(cur.priv?"جستجوی خصوصی":"جستجو یا نشانی");
  backBtn.setAlpha(cur.url.isEmpty()?.35f:1f);fwdBtn.setAlpha(cur.w!=null&&(cur.url.isEmpty()||cur.w.canGoForward())?1f:.35f);}
 void go(String s){s=s.trim();if(s.isEmpty())return;dismissAll();if(s.equals("lumen:translate")){omni.clearFocus();translator("");return;}
  String u=s.matches("(?i)https?://\\S+")?s:s.matches("(?i)[^\\s/]+\\.[a-z]{2,}(:\\d+)?(/\\S*)?")?"https://"+s:ENGINES[engine()][1]+Uri.encode(s);
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(omni.getWindowToken(),0);
  if(u.startsWith("lumen:")){cur.query=Uri.decode(u.substring(u.indexOf('=')+1));cur.url=u;show(cur);return;}
  load(u);}
 void load(String u){cur.url=u;if(cur.w==null)cur.w=web(cur);cur.w.loadUrl(u);show(cur);}
 void back(){if(cur.url.isEmpty())return;boolean web=cur.url.startsWith("http")&&cur.w!=null;if(web&&cur.w.canGoBack())cur.w.goBack();else if(web&&cur.query!=null){cur.url="lumen:search?q="+Uri.encode(cur.query);show(cur);}else home();}
 void forward(){if(cur.w==null||cur.url.startsWith("lumen:"))return;if(cur.url.isEmpty()){if(cur.w.getUrl()!=null){cur.url=cur.w.getUrl();show(cur);}}else cur.w.goForward();}
 void home(){cur.query=null;cur.url="";cur.title="";show(cur);}
 void close(Tab t){if(!t.priv&&t.url.startsWith("http"))closed.add(t.url);int i=tabs.indexOf(t);tabs.remove(t);page.removeAllViews();if(t.w!=null)t.w.destroy();
  if(t==cur)cur=null;if(tabs.isEmpty())newTab("",false);else show(cur==null?tabs.get(Math.max(0,i-1)):cur);}
 @Override public void onBackPressed(){if(full!=null)exitFull();else if(root.getChildCount()>1)dismiss();else if(dock.getVisibility()==View.GONE)bars(true);else if(findRow.getVisibility()==View.VISIBLE){findRow.setVisibility(View.GONE);if(cur.w!=null)cur.w.clearMatches();}
  else if(omni.hasFocus())omni.clearFocus();else if(!cur.url.isEmpty())back();else if(tabs.size()>1)close(cur);else super.onBackPressed();}

 // ---- web view
 WebView web(Tab t){WebView w=new WebView(this);WebSettings s=w.getSettings();s.setDomStorageEnabled(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);
  s.setMediaPlaybackRequiresUserGesture(true);apply(w,t);w.setOnLongClickListener(v->hold(w));
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(u.startsWith("http"))return false;
    if(r.hasGesture()&&u.matches("(tel|mailto|sms|geo|tg|market|myket|whatsapp):.*"))open(new Intent(Intent.ACTION_VIEW,r.getUrl()));return true;}
   public void doUpdateVisitedHistory(WebView v,String u,boolean again){if(t.url.isEmpty()||!u.startsWith("http"))return;t.url=u;if(t==cur)update();}
   public void onPageCommitVisible(WebView v,String u){style(v);}
   public void onPageFinished(WebView v,String u){style(v);if(!t.priv&&u.startsWith("http"))record("history",v.getTitle(),u);if(t==cur)update();}
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&t==cur&&!t.url.isEmpty())offline();}
   public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){page.removeView(v);v.destroy();t.w=null;if(t==cur){t.url="";show(t);}return true;}
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String h=r.getUrl().getHost();if(h==null)return null;
    if(h.equals("lumen-font.invalid")){WebResourceResponse f=new WebResourceResponse("font/ttf",null,getResources().openRawResource(r.getUrl().getPath().contains("bold")?R.font.vazir_bold:R.font.vazir_regular));
     f.setResponseHeaders(Collections.singletonMap("Access-Control-Allow-Origin","*"));return f;}
    if(block&&!r.isForMainFrame())for(String d=h;d.indexOf('.')>0;d=d.substring(d.indexOf('.')+1))if(ADS.contains(d)){blocked++;return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));}
    return null;}});
  w.setWebChromeClient(new WebChromeClient(){
   public void onProgressChanged(WebView v,int p){if(t!=cur||t.url.isEmpty())return;bar.setProgress(p,true);bar.setVisibility(p<100?View.VISIBLE:View.INVISIBLE);reload.setImageResource(p<100?R.drawable.i_close:R.drawable.i_reload);}
   public void onReceivedTitle(WebView v,String s){t.title=s;}
   public void onShowCustomView(View v,CustomViewCallback c){full=v;fullDone=c;v.setBackgroundColor(0xff000000);((ViewGroup)getWindow().getDecorView()).addView(v);getWindow().getDecorView().setSystemUiVisibility(IMMERSIVE);}
   public void onHideCustomView(){exitFull();}
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(pick!=null)pick.onReceiveValue(null);pick=cb;
    try{startActivityForResult(p.createIntent(),1);}catch(ActivityNotFoundException e){pick=null;return false;}return true;}});
  w.setDownloadListener((u,agent,disp,mime,len)->download(u,URLUtil.guessFileName(u,disp,mime),agent));
  return w;}
 void apply(WebView w,Tab t){WebSettings s=w.getSettings();s.setJavaScriptEnabled(sp.getBoolean("js",true));s.setLoadsImagesAutomatically(!sp.getBoolean("lite",false));s.setTextZoom(sp.getInt("zoom",100));
  s.setCacheMode(t.priv?WebSettings.LOAD_NO_CACHE:sp.getBoolean("fast",false)?WebSettings.LOAD_CACHE_ELSE_NETWORK:WebSettings.LOAD_DEFAULT);
  s.setUserAgentString(t.desktop?"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0 Safari/537.36":null);
  android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(w,sp.getBoolean("cookies",false));}
 void applyAll(){block=sp.getBoolean("block",true);for(Tab t:tabs)if(t.w!=null)apply(t.w,t);}
 /** Vazirmatn on Persian pages (icon fonts left alone) and optional night mode. */
 void style(WebView v){String js="(function(){var d=document,h=d.documentElement,s=d.getElementById('lumen-css');if(!s){s=d.createElement('style');s.id='lumen-css';(d.head||h).appendChild(s)}var c='';";
  if(sp.getBoolean("webfont",true))js+="if(/^(fa|ar)/i.test(h.lang)||/[\\u0600-\\u06FF]{3}/.test((d.body&&d.body.textContent||'').slice(0,3000)))c+=\"@font-face{font-family:LumenVazir;src:url(https://lumen-font.invalid/regular)}@font-face{font-family:LumenVazir;font-weight:600 900;src:url(https://lumen-font.invalid/bold)}body,body *:not(i):not(svg):not(pre):not(code):not([class*=icon]):not([class*=Icon]):not([class*=fa-]):not([class*=symbol]){font-family:LumenVazir,sans-serif!important}\";";
  if(sp.getBoolean("night",false))js+="c+='html{filter:invert(.92) hue-rotate(180deg);background:#fff}img,video,picture,canvas,iframe{filter:invert(1) hue-rotate(180deg)}picture img{filter:none}';";
  v.evaluateJavascript(js+"s.textContent=c})()",null);}
 void offline(){LinearLayout c=col();c.setBackground(wallpaper());c.setGravity(17);c.setPadding(dp(32),0,dp(32),0);c.setClickable(true);
  TextView h=text("صفحه باز نشد",21);h.setTypeface(bold);h.setGravity(17);c.addView(h,-1,-2);TextView m=text("اینترنت یا نشانی سایت را بررسی کنید.",14);m.setGravity(17);m.setTextColor(dim);c.addView(m,-1,-2);
  c.addView(pill("تلاش دوباره",true,()->{if(cur.w!=null)cur.w.reload();show(cur);}),margins(dp(180),-2,0,20,0,0));
  if(cur.query!=null||cur.url.contains("google.com/search")){String q=cur.query!=null?cur.query:Uri.parse(cur.url).getQueryParameter("q");if(q!=null)c.addView(pill("جستجو در نت ملی",false,()->{cur.query=q;cur.url="lumen:search?q="+Uri.encode(q);show(cur);}),margins(dp(180),-2,0,10,0,0));}
  page.addView(c);}
 boolean hold(WebView w){WebView.HitTestResult h=w.getHitTestResult();int type=h.getType();String u=h.getExtra();
  if(u==null||!u.startsWith("http")||(type!=WebView.HitTestResult.SRC_ANCHOR_TYPE&&type!=WebView.HitTestResult.IMAGE_TYPE&&type!=WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE))return false;
  choose(Uri.parse(u).getHost(),new String[]{"باز کردن در زبانه جدید","باز کردن در زبانه خصوصی","کپی نشانی","اشتراک‌گذاری","دانلود"},-1,i->{if(i<2)newTab(u,i==1||cur.priv);else if(i==2)copy(u);else if(i==3)share(u);else download(u,URLUtil.guessFileName(u,null,null),w.getSettings().getUserAgentString());});return true;}
 void download(String u,String name,String agent){if(!u.startsWith("http")){toast("این فایل قابل دانلود نیست");return;}
  DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));r.setNotificationVisibility(1);r.setTitle(name);r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);
  String c=android.webkit.CookieManager.getInstance().getCookie(u);if(c!=null)r.addRequestHeader("Cookie",c);if(agent!=null)r.addRequestHeader("User-Agent",agent);
  ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(r);toast("دانلود شروع شد");}

 // ---- start page
 View startPage(){LinearLayout c=col();c.setPadding(dp(16),dp(36),dp(16),dp(16));
  TextView logo=text(cur.priv?"حالت خصوصی":"Lumen",cur.priv?28:46);logo.setTypeface(bold);logo.setGravity(17);c.addView(logo,-1,-2);
  int hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
  TextView hi=text(cur.priv?"تاریخچه ذخیره نمی‌شود (کوکی‌ها مشترک‌اند).":hour<5?"شب بخیر":hour<12?"صبح بخیر":hour<17?"ظهر بخیر":"عصر بخیر",14);hi.setTextColor(dim);hi.setGravity(17);c.addView(hi,-1,-2);
  LinearLayout search=row();search.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);search.setBackground(glass(30));search.setPadding(dp(18),0,dp(6),0);
  TextView hint=text("در وب جستجو کنید",15);hint.setTextColor(dim);search.addView(hint,flex());search.addView(icon(R.drawable.i_mic,v->voice()));
  search.setOnClickListener(v->{omni.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(omni,0);});
  c.addView(search,margins(-1,dp(56),0,22,0,18));
  GridLayout g=new GridLayout(this);g.setColumnCount(4);g.setBackground(glass(26));g.setPadding(0,dp(6),0,dp(6));int wide=(getResources().getDisplayMetrics().widthPixels-dp(32))/4;
  JSONArray sites=shortcuts();for(int n=0;n<=sites.length();n++){int at=n;boolean add=n==sites.length();String name=add?"افزودن":sites.optJSONArray(n).optString(0),url=add?"":sites.optJSONArray(n).optString(1);
   LinearLayout cell=col();cell.setGravity(1);cell.setPadding(0,dp(10),0,dp(8));ImageView o=new ImageView(this);o.setBackground(glass(18));o.setPadding(dp(13),dp(13),dp(13),dp(13));
   if(add){o.setImageResource(R.drawable.i_add);o.setColorFilter(accent);}else fav(o,url.startsWith("lumen:")?null:Uri.parse(url.contains("://")?url:"https://"+url).getHost());
   TextView l=line(name,12);l.setGravity(17);cell.addView(o,dp(54),dp(54));cell.addView(l,-1,-2);cell.setOnClickListener(v->{if(add)addShortcut();else go(url);});
   if(!add)cell.setOnLongClickListener(v->{confirm("حذف «"+name+"»؟","حذف",()->{sites.remove(at);sp.edit().putString("shortcuts",sites.toString()).apply();show(cur);});return true;});
   g.addView(cell,new ViewGroup.LayoutParams(wide,-2));}
  c.addView(g);
  if(block&&blocked>0){TextView b=text("🛡 "+blocked+" تبلیغ و ردیاب مسدود شد",13);b.setGravity(17);b.setBackground(glass(20));b.setPadding(0,dp(12),0,dp(12));c.addView(b,margins(-1,-2,0,14,0,0));}
  ScrollView sc=new ScrollView(this);sc.addView(c);return sc;}
 void addShortcut(){LinearLayout c=sheet();EditText n=field("نام"),u=field("نشانی سایت");c.addView(n,-1,-2);c.addView(u,margins(-1,-2,0,8,0,8));
  c.addView(pill("افزودن",true,()->{String url=u.getText().toString().trim();if(url.isEmpty())return;pinHome(n.getText().toString().trim().isEmpty()?url:n.getText().toString(),url);dismiss();show(cur);}),-1,-2);}
 void pinHome(String name,String url){sp.edit().putString("shortcuts",shortcuts().put(pair(name,url)).toString()).apply();}
 JSONArray shortcuts(){if(sp.contains("shortcuts"))return list("shortcuts");JSONArray a=new JSONArray();
  String[] d={"Google","google.com","YouTube","youtube.com","ویکی‌پدیا","fa.wikipedia.org","دیجی‌کالا","digikala.com","آپارات","aparat.com","مایکت","myket.ir","ترجمه","lumen:translate"};
  for(int i=0;i<d.length;i+=2)a.put(pair(d[i],d[i+1]));return a;}
 void fav(ImageView v,String host){v.setImageResource(R.drawable.i_globe);v.setColorFilter(accent);if(host==null){v.setImageResource(R.drawable.i_translate);return;}
  Bitmap b=icons.get(host);if(b!=null){v.clearColorFilter();v.setImageBitmap(b);return;}
  io.execute(()->{try{File f=new File(getCacheDir(),"fav_"+host);if(!f.exists()){URLConnection c=new URL("https://www.google.com/s2/favicons?sz=96&domain="+host).openConnection();c.setConnectTimeout(3000);c.setReadTimeout(3000);
      try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(f)){byte[] buf=new byte[4096];for(int n;(n=in.read(buf))>0;)out.write(buf,0,n);}}
    Bitmap m=BitmapFactory.decodeFile(f.getPath());if(m!=null){icons.put(host,m);ui.post(()->{v.clearColorFilter();v.setImageBitmap(m);});}else f.delete();}catch(IOException e){new File(getCacheDir(),"fav_"+host).delete();}});}
 void voice(){try{startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form").putExtra("android.speech.extra.LANGUAGE","fa-IR"),2);}catch(ActivityNotFoundException e){toast("جستجوی صوتی در دسترس نیست");}}
 @Override protected void onActivityResult(int q,int r,Intent d){if(q==2&&r==RESULT_OK&&d!=null){ArrayList<String> a=d.getStringArrayListExtra("android.speech.extra.RESULTS");if(a!=null&&!a.isEmpty())go(a.get(0));}
  if(q==1&&pick!=null){pick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r,d));pick=null;}}

 // ---- tabs
 void switcher(){omni.clearFocus();if(cur.w!=null&&!cur.url.isEmpty()&&cur.w.getWidth()>0){cur.shot=Bitmap.createBitmap(cur.w.getWidth()/3,cur.w.getHeight()/3,Bitmap.Config.RGB_565);
    Canvas k=new Canvas(cur.shot);k.scale(1/3f,1/3f);k.translate(0,-cur.w.getScrollY());cur.w.draw(k);}
  LinearLayout s=screen(tabs.size()+" زبانه",icon(R.drawable.i_trash,v->confirm("همه زبانه‌ها بسته شوند؟","بستن همه",()->{dismissAll();page.removeAllViews();for(Tab t:tabs){if(!t.priv&&t.url.startsWith("http"))closed.add(t.url);if(t.w!=null)t.w.destroy();}tabs.clear();cur=null;newTab("",false);})));
  LinearLayout actions=row();actions.addView(pill("＋ زبانه جدید",true,()->{dismissAll();newTab("",false);}),flex());actions.addView(pill("زبانه خصوصی",false,()->{dismissAll();newTab("",true);}),margins(0,-2,8,0,0,0));((LinearLayout.LayoutParams)actions.getChildAt(1).getLayoutParams()).weight=1;s.addView(actions,-1,-2);
  EditText q=field("جستجو در زبانه‌ها");s.addView(q,margins(-1,-2,0,10,0,10));
  List<Tab> shown=new ArrayList<>(tabs);GridView g=new GridView(this);g.setNumColumns(2);g.setVerticalSpacing(dp(10));g.setHorizontalSpacing(dp(10));g.setVerticalScrollBarEnabled(false);
  BaseAdapter ad=new BaseAdapter(){public int getCount(){return shown.size();}public Object getItem(int i){return shown.get(i);}public long getItemId(int i){return i;}
   public View getView(int i,View old,ViewGroup par){Tab t=shown.get(i);LinearLayout c=col();c.setBackground(t==cur?round(0x550a84ff,22):glass(22));c.setPadding(dp(6),dp(2),dp(6),dp(6));
    LinearLayout h=row();TextView n=line((t.priv?"🕶 ":"")+(t.url.isEmpty()?"زبانه جدید":t.title.isEmpty()?t.url:t.title),13);n.setPadding(dp(6),0,0,0);h.addView(n,flex());h.addView(icon(R.drawable.i_close,v->{dismissAll();close(t);switcher();}),dp(36),dp(36));c.addView(h);
    ImageView im=new ImageView(Main.this);im.setImageBitmap(t.shot);im.setScaleType(ImageView.ScaleType.CENTER_CROP);im.setBackground(round(dark?0xff1c1d24:0xffffffff,16));im.setClipToOutline(true);c.addView(im,-1,dp(180));
    c.setOnClickListener(v->{dismissAll();show(t);});return c;}};
  g.setAdapter(ad);onText(q,x->{shown.clear();for(Tab t:tabs)if((t.title+t.url).toLowerCase().contains(x.toLowerCase()))shown.add(t);ad.notifyDataSetChanged();});s.addView(g,new LinearLayout.LayoutParams(-1,0,1));}

 // ---- menu
 void menu(){omni.clearFocus();LinearLayout c=sheet();boolean web=cur.url.startsWith("http")&&cur.w!=null;
  LinearLayout g=null;List<Object[]> m=new ArrayList<>();
  m.add(new Object[]{R.drawable.i_star,"نشانک‌ها",(Runnable)()->records("نشانک‌ها","bookmarks")});
  m.add(new Object[]{R.drawable.i_history,"تاریخچه",(Runnable)()->records("تاریخچه","history")});
  m.add(new Object[]{R.drawable.i_download,"دانلودها",(Runnable)this::downloads});
  m.add(new Object[]{R.drawable.i_translate,"مترجم",(Runnable)()->translator("")});
  m.add(new Object[]{R.drawable.i_add,"زبانه جدید",(Runnable)()->newTab("",false)});
  m.add(new Object[]{R.drawable.i_lock,"خصوصی",(Runnable)()->newTab("",true)});
  m.add(new Object[]{R.drawable.i_moon,sp.getBoolean("night",false)?"شب: روشن":"حالت شب",(Runnable)()->{sp.edit().putBoolean("night",!sp.getBoolean("night",false)).apply();for(Tab t:tabs)if(t.w!=null)style(t.w);}});
  m.add(new Object[]{R.drawable.i_gear,"تنظیمات",(Runnable)this::settings});
  if(!closed.isEmpty())m.add(new Object[]{R.drawable.i_reload,"بازیابی زبانه",(Runnable)()->newTab(closed.remove(closed.size()-1),false)});
  if(web){
   m.add(new Object[]{R.drawable.i_star,"نشانک کردن",(Runnable)()->{record("bookmarks",cur.title,cur.url);toast("نشانک شد");}});
   m.add(new Object[]{R.drawable.i_share,"اشتراک",(Runnable)()->share(cur.url)});
   m.add(new Object[]{R.drawable.i_book,"حالت مطالعه",(Runnable)this::reader});
   m.add(new Object[]{R.drawable.i_search,"جستجو در صفحه",(Runnable)this::find});
   m.add(new Object[]{R.drawable.i_desktop,cur.desktop?"نسخه موبایل":"نسخه دسکتاپ",(Runnable)()->{cur.desktop=!cur.desktop;apply(cur.w,cur);cur.w.reload();}});
   m.add(new Object[]{R.drawable.i_home,"به صفحه اصلی",(Runnable)()->{pinHome(cur.title.isEmpty()?Uri.parse(cur.url).getHost():cur.title,cur.url);toast("اضافه شد");}});
   m.add(new Object[]{R.drawable.i_add,"میانبر گوشی",(Runnable)this::pin});
   m.add(new Object[]{R.drawable.i_download,"ذخیره PDF",(Runnable)()->((android.print.PrintManager)getSystemService(PRINT_SERVICE)).print("Lumen",cur.w.createPrintDocumentAdapter("Lumen"),null)});}
  m.add(new Object[]{R.drawable.i_desktop,"تمام‌صفحه",(Runnable)()->bars(false)});
  for(int i=0;i<m.size();i++){if(i%4==0){g=row();g.setGravity(Gravity.TOP);g.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);c.addView(g,-1,-2);}
   Object[] a=m.get(i);LinearLayout cell=col();cell.setGravity(1);cell.setPadding(0,dp(8),0,dp(8));ImageView im=new ImageView(this);im.setImageResource((Integer)a[0]);im.setColorFilter(fg);im.setPadding(dp(14),dp(14),dp(14),dp(14));im.setBackground(glass(18));
   cell.addView(im,dp(52),dp(52));TextView l=line((String)a[1],11);l.setGravity(17);cell.addView(l,-1,-2);cell.setBackground(ripple(null,16));cell.setOnClickListener(v->{dismiss();((Runnable)a[2]).run();});g.addView(cell,new LinearLayout.LayoutParams(0,-2,1));}
  while(g.getChildCount()<4)g.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}

 void find(){findRow.removeAllViews();findRow.setVisibility(View.VISIBLE);findRow.setBackground(glass(26));EditText e=field("جستجو در صفحه");e.setSingleLine();WebView w=cur.w;TextView n=text("",12);
  w.setFindListener((i,total,done)->n.setText(total==0?"۰":(i+1)+"/"+total));onText(e,w::findAllAsync);
  findRow.addView(e,flex());findRow.addView(n);findRow.addView(icon(R.drawable.i_back,v->w.findNext(false)));findRow.addView(icon(R.drawable.i_fwd,v->w.findNext(true)));
  findRow.addView(icon(R.drawable.i_close,v->{w.clearMatches();findRow.setVisibility(View.GONE);}));e.requestFocus();}

 void reader(){cur.w.evaluateJavascript("(function(){var r=document.querySelector('article')||document.querySelector('main')||document.body;return Array.from(r.querySelectorAll('h1,h2,h3,p,li')).map(e=>e.innerText.trim()).filter(t=>t.length>30).join('\\n\\n').slice(0,60000)})()",v->{
   String x;try{x=new JSONArray("["+v+"]").getString(0);}catch(JSONException e){x="";}if(x.isEmpty()){toast("متنی برای مطالعه پیدا نشد");return;}String body=x;
   LinearLayout s=screen("حالت مطالعه",icon(R.drawable.i_mic,a->speak(body,body.matches("(?s).*[\\u0600-\\u06FF].*")?"fa":"en")),icon(R.drawable.i_translate,a->translator(body.substring(0,Math.min(4000,body.length())))));
   LinearLayout c=scroll(s);TextView h=text(cur.title,20);h.setTypeface(bold);h.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);c.addView(h,-1,-2);
   TextView t=text(body,17);t.setLineSpacing(0,1.35f);t.setTextIsSelectable(true);t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);t.setPadding(dp(18),dp(18),dp(18),dp(18));t.setBackground(glass(22));c.addView(t,margins(-1,-2,0,12,0,0));});}

 // ---- history and bookmarks
 void records(String title,String key){LinearLayout s=screen(title,icon(R.drawable.i_trash,v->confirm("همه «"+title+"» پاک شود؟","پاک کن",()->{sp.edit().remove(key).apply();dismiss();})));
  EditText q=field("جستجو");q.setSingleLine();s.addView(q,margins(-1,-2,0,0,0,8));LinearLayout c=scroll(s);fill(c,key,"");onText(q,x->fill(c,key,x));}
 void fill(LinearLayout c,String key,String q){c.removeAllViews();JSONArray a=list(key);String day="";LinearLayout box=null;int n=0;
  for(int i=0;i<a.length()&&n<100;i++){JSONArray p=a.optJSONArray(i);String name=p.optString(0),url=p.optString(1);if(!(name+url).toLowerCase().contains(q.toLowerCase()))continue;n++;
   String d=day(p.optLong(2));if(box==null||!d.equals(day)){day=d;box=group(c,d);}
   LinearLayout r=item(R.drawable.i_globe,name.isEmpty()?url:name,Uri.parse(url).getHost(),()->{dismissAll();go(url);});fav((ImageView)r.getChildAt(0),Uri.parse(url).getHost());
   r.setOnLongClickListener(v->{confirm("این مورد حذف شود؟","حذف",()->{JSONArray now=list(key);for(int j=0;j<now.length();j++)if(now.optJSONArray(j).optString(1).equals(url)){now.remove(j);break;}sp.edit().putString(key,now.toString()).apply();fill(c,key,q);});return true;});box.addView(r);}
  if(n==0)empty(c,"هنوز چیزی اینجا نیست");}
 LinearLayout group(LinearLayout c,String title){TextView h=text(title,13);h.setTextColor(dim);h.setPadding(dp(8),dp(14),dp(8),dp(6));h.setTextDirection(View.TEXT_DIRECTION_RTL);c.addView(h,-1,-2);LinearLayout box=card();c.addView(box,-1,-2);return box;}
 void empty(LinearLayout c,String s){TextView e=text(s,15);e.setTextColor(dim);e.setGravity(17);c.addView(e,-1,dp(180));}
 static String day(long t){if(t==0)return"قدیمی‌تر";if(android.text.format.DateUtils.isToday(t))return"امروز";if(android.text.format.DateUtils.isToday(t+86400000L))return"دیروز";return java.text.DateFormat.getDateInstance(java.text.DateFormat.LONG,new Locale("fa","IR")).format(new Date(t));}

 // ---- downloads
 void downloads(){LinearLayout s=screen("دانلودها",icon(R.drawable.i_gear,v->open(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))));
  StatFs f=new StatFs(Environment.getExternalStorageDirectory().getPath());
  TextView use=text("فضای استفاده‌شده: "+size(f.getTotalBytes()-f.getAvailableBytes())+" از "+size(f.getTotalBytes()),13);use.setTextColor(dim);use.setTextDirection(View.TEXT_DIRECTION_RTL);s.addView(use,-1,-2);
  LinearLayout chips=row();chips.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);s.addView(chips,margins(-1,-2,0,8,0,0));LinearLayout c=scroll(s);
  String[] names={"همه","صدا","ویدیو","عکس","دیگر"};int[] sel={0};DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
  Runnable tick=new Runnable(){public void run(){ui.removeCallbacks(this);if(!s.isAttachedToWindow())return;chips.removeAllViews();for(int i=0;i<names.length;i++){int n=i;chips.addView(pill(names[i],sel[0]==i,()->{sel[0]=n;run();}),margins(-2,-2,3,0,3,0));}
    c.removeAllViews();boolean active=false;String day="";LinearLayout box=null;
    try(android.database.Cursor q=dm.query(new DownloadManager.Query())){while(q.moveToNext()){long id=num(q,DownloadManager.COLUMN_ID),done=num(q,DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),total=num(q,DownloadManager.COLUMN_TOTAL_SIZE_BYTES),when=num(q,DownloadManager.COLUMN_LAST_MODIFIED_TIMESTAMP);int st=(int)num(q,DownloadManager.COLUMN_STATUS);
       String name=str(q,DownloadManager.COLUMN_TITLE),mime=str(q,DownloadManager.COLUMN_MEDIA_TYPE);int kind=mime.startsWith("audio")?1:mime.startsWith("video")?2:mime.startsWith("image")?3:4;
       boolean running=st!=DownloadManager.STATUS_SUCCESSFUL&&st!=DownloadManager.STATUS_FAILED;active|=running;if(sel[0]!=0&&sel[0]!=kind)continue;
       String d=day(when);if(box==null||!d.equals(day)){day=d;box=group(c,d);}
       String info=(st==DownloadManager.STATUS_SUCCESSFUL?"":st==DownloadManager.STATUS_FAILED?"ناموفق • ":st==DownloadManager.STATUS_PAUSED?"در انتظار شبکه • ":total>0?(done*100/total)+"٪ • ":"در حال دانلود • ")+size(done);
       Uri file=dm.getUriForDownloadedFile(id);
       LinearLayout r=item(kind==1?R.drawable.i_mic:R.drawable.i_download,name,info,()->{if(file!=null)open(new Intent(Intent.ACTION_VIEW).setDataAndType(file,mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));});
       Runnable self=this;r.addView(icon(R.drawable.i_more,v->choose(name,new String[]{"اشتراک‌گذاری","حذف فایل"},-1,i->{if(i==1){dm.remove(id);self.run();}else if(file!=null)open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM,file).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),null));})));box.addView(r);}}
    if(box==null)empty(c,"دانلودی ندارید");if(active)ui.postDelayed(this,1200);}};
  s.post(tick);}
 static long num(android.database.Cursor q,String c){return q.getLong(q.getColumnIndexOrThrow(c));}
 static String str(android.database.Cursor q,String c){String s=q.getString(q.getColumnIndexOrThrow(c));return s==null?"":s;}
 String size(long b){return android.text.format.Formatter.formatShortFileSize(this,Math.max(0,b));}

 // ---- settings
 void settings(){LinearLayout s=screen("تنظیمات");EditText q=field("جستجو در تنظیمات");q.setSingleLine();s.addView(q,margins(-1,-2,0,0,0,4));LinearLayout c=scroll(s);fillSettings(c,"");onText(q,x->fillSettings(c,x.trim()));}
 void fillSettings(LinearLayout c,String q){c.removeAllViews();String[] themes={"مثل گوشی","روشن","تاریک"};
  Object[][] all={
   {"عمومی"},
   {R.drawable.i_search,"موتور جستجو",ENGINES[engine()][0],(Runnable)()->{String[] n=new String[ENGINES.length];for(int i=0;i<n.length;i++)n[i]=ENGINES[i][0];choose("موتور جستجو",n,engine(),i->{sp.edit().putInt("engine",i).apply();fillSettings(c,q);});}},
   {R.drawable.i_globe,"مرورگر پیش‌فرض","باز کردن لینک‌ها با Lumen",(Runnable)()->open(new Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))},
   {"ظاهر"},
   {R.drawable.i_moon,"پوسته",themes[sp.getInt("theme",0)],(Runnable)()->choose("پوسته",themes,sp.getInt("theme",0),i->{sp.edit().putInt("theme",i).apply();recreate();})},
   {R.drawable.i_book,"اندازه متن صفحه‌ها",sp.getInt("zoom",100)+"٪",(Runnable)()->{int[] z={80,90,100,115,130,150};choose("اندازه متن",new String[]{"۸۰٪","۹۰٪","۱۰۰٪","۱۱۵٪","۱۳۰٪","۱۵۰٪"},-1,i->{sp.edit().putInt("zoom",z[i]).apply();applyAll();fillSettings(c,q);});}},
   {"webfont","فونت وزیر در سایت‌ها",true},{"night","حالت شب سایت‌ها",false},
   {"حریم خصوصی و امنیت"},
   {"block","مسدودساز تبلیغ و ردیاب",true},{"cookies","کوکی شخص ثالث",false},{"js","جاوااسکریپت",true},{"wipe","پاک‌کردن تاریخچه هنگام خروج",false},
   {R.drawable.i_trash,"پاک‌کردن داده‌های مرور","تاریخچه، کوکی و کش",(Runnable)()->confirm("همه داده‌های مرور پاک شود؟","پاک کن",()->{wipe();toast("پاک شد");})},
   {"سرعت و اینترنت"},
   {"fast","حالت سریع (اول کش)",false},{"lite","بدون عکس (کم‌مصرف)",false},
   {R.drawable.i_reload,"به‌روزرسانی فهرست نت ملی","جستجو در سایت‌های داخلی",(Runnable)this::index},
   {"درباره"},
   {R.drawable.i_shield,"حریم خصوصی","",(Runnable)()->{TextView t=text(PRIVACY,14);t.setTextDirection(View.TEXT_DIRECTION_RTL);sheet().addView(t);}},
   {R.drawable.i_star,"نسخه Lumen","1 آلفا",(Runnable)()->{}}};
  String head="";LinearLayout box=null;
  for(Object[] a:all){if(a.length==1){head=(String)a[0];box=null;continue;}boolean flag=a.length==3;String name=(String)a[1];if(!name.contains(q))continue;if(box==null)box=group(c,head);
   if(flag){String key=(String)a[0];boolean def=(Boolean)a[2];Switch w=new Switch(this);w.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);w.setText(name);w.setTypeface(font);w.setTextSize(15);w.setTextColor(fg);w.setPadding(dp(18),dp(14),dp(18),dp(14));w.setChecked(sp.getBoolean(key,def));
     w.setOnCheckedChangeListener((b,on)->{sp.edit().putBoolean(key,on).apply();applyAll();if(key.equals("night")||key.equals("webfont"))for(Tab t:tabs)if(t.w!=null)style(t.w);});box.addView(w,-1,-2);}
   else box.addView(item((Integer)a[0],name,(String)a[2],(Runnable)a[3]));}}
 void wipe(){sp.edit().remove("history").apply();android.webkit.CookieManager.getInstance().removeAllCookies(null);WebStorage.getInstance().deleteAllData();for(Tab t:tabs)if(t.w!=null)t.w.clearCache(true);}

 // ---- Google Translate with a native screen (no web page to load)
 void translator(String start){omni.clearFocus();LinearLayout s=screen("مترجم گوگل");
  String[] names={"تشخیص خودکار","فارسی","انگلیسی","عربی","ترکی","آلمانی","فرانسوی","روسی","چینی"},codes={"auto","fa","en","ar","tr","de","fr","ru","zh-CN"};
  int[] lang={0,start.matches("(?s).*[\\u0600-\\u06FF].*")?2:1},seq={0};
  LinearLayout c=scroll(s),top=row();top.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);c.addView(top,-1,-2);
  EditText in=field("متن را بنویسید یا جای‌گذاری کنید");in.setMinLines(5);in.setGravity(Gravity.TOP);in.setText(start);in.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);c.addView(in,margins(-1,-2,0,10,0,8));
  TextView out=text("",18);out.setMinLines(5);out.setTextIsSelectable(true);out.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);out.setBackground(glass(24));out.setPadding(dp(18),dp(16),dp(18),dp(16));
  Runnable run=()->{int n=++seq[0];String x=in.getText().toString().trim();if(x.isEmpty()){out.setText("");return;}String from=codes[lang[0]],to=codes[lang[1]];out.setAlpha(.5f);
   io.execute(()->{String r=translate(x,from,to);ui.post(()->{if(n!=seq[0])return;out.setAlpha(1);out.setText(r==null?"ترجمه انجام نشد. اینترنت را بررسی کنید یا دکمه «سایت گوگل» را بزنید.":r);});});};
  Runnable[] bars=new Runnable[1];bars[0]=()->{top.removeAllViews();
   top.addView(pill(names[lang[0]],false,()->choose("زبان مبدأ",names,lang[0],i->{lang[0]=i;bars[0].run();run.run();})),flex());
   top.addView(pill("⇄",false,()->{if(lang[0]==0){toast("اول زبان مبدأ را انتخاب کنید");return;}int a=lang[0];lang[0]=lang[1];lang[1]=a;bars[0].run();String o=out.getText().toString();if(!o.isEmpty())in.setText(o);}),margins(-2,-2,6,0,6,0));
   top.addView(pill(names[lang[1]],true,()->choose("زبان مقصد",Arrays.copyOfRange(names,1,names.length),lang[1]-1,i->{lang[1]=i+1;bars[0].run();run.run();})),flex());};
  bars[0].run();
  Runnable later=run;onText(in,x->{if(pending!=null)ui.removeCallbacks(pending);pending=later;ui.postDelayed(later,350);});
  c.addView(out,-1,-2);LinearLayout acts=row();acts.setGravity(17);
  acts.addView(pill("کپی",false,()->copy(out.getText().toString())),margins(-2,-2,3,0,3,0));
  acts.addView(pill("خواندن",false,()->speak(out.getText().toString(),codes[lang[1]])),margins(-2,-2,3,0,3,0));
  acts.addView(pill("جای‌گذاری",false,()->{ClipData d=((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).getPrimaryClip();if(d!=null&&d.getItemCount()>0)in.setText(d.getItemAt(0).coerceToText(this));}),margins(-2,-2,3,0,3,0));
  acts.addView(pill("سایت گوگل",false,()->{dismissAll();load("https://translate.google.com/?sl="+codes[lang[0]]+"&tl="+codes[lang[1]]+"&text="+Uri.encode(in.getText().toString()));}),margins(-2,-2,3,0,3,0));
  c.addView(acts,margins(-1,-2,0,10,0,0));run.run();}
 static String translate(String x,String from,String to){try{HttpURLConnection k=(HttpURLConnection)new URL("https://translate.googleapis.com/translate_a/single?client=gtx&dt=t&sl="+from+"&tl="+to).openConnection();
   k.setConnectTimeout(5000);k.setReadTimeout(8000);k.setDoOutput(true);k.setRequestProperty("Content-Type","application/x-www-form-urlencoded;charset=UTF-8");
   try(OutputStream o=k.getOutputStream()){o.write(("q="+URLEncoder.encode(x,"UTF-8")).getBytes("UTF-8"));}
   try(Scanner r=new Scanner(k.getInputStream(),"UTF-8")){JSONArray a=new JSONArray(r.useDelimiter("\\A").next()).getJSONArray(0);StringBuilder b=new StringBuilder();for(int i=0;i<a.length();i++)b.append(a.getJSONArray(i).optString(0));return b.toString();}
  }catch(Exception e){return null;}}
 void speak(String x,String l){if(x.isEmpty())return;if(tts!=null)tts.shutdown();tts=new android.speech.tts.TextToSpeech(this,st->{if(st!=0||tts.setLanguage(Locale.forLanguageTag(l))<0)toast("صدای این زبان روی گوشی نصب نیست");else tts.speak(x.substring(0,Math.min(x.length(),3900)),0,null,"t");});}

 // ---- national-net search
 static String norm(String x){return x.toLowerCase().replace('ي','ی').replace('ك','ک').replace('\u200c',' ');}
 File indexFile(){return new File(getFilesDir(),"index.tsv");}
 void index(){if(indexing)return;indexing=true;toast("در حال ساخت فهرست سایت‌ها…");new Thread(()->{
   java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(12);Set<String> out=java.util.Collections.synchronizedSet(new LinkedHashSet<>());
   java.util.regex.Pattern link=java.util.regex.Pattern.compile("(?is)<a\\s[^>]*?href=[\"']([^\"'#]+)[\"'][^>]*>(.*?)</a>");
   for(String host:SITES.split(" "))pool.execute(()->{try{URL base=new URL("https://"+host+"/");HttpURLConnection c=(HttpURLConnection)base.openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);
     try(Scanner in=new Scanner(c.getInputStream(),"UTF-8")){String html=in.useDelimiter("\\A").next();java.util.regex.Matcher m=link.matcher(html);int n=0;
      while(n<60&&m.find()){String title=Html.fromHtml(m.group(2).replaceAll("(?is)<[^>]+>"," "),0).toString().replaceAll("\\s+"," ").trim();if(title.length()<12)continue;URL u=new URL(base,m.group(1));if(u.getProtocol().startsWith("http")&&u.getHost().endsWith(host)){out.add(u+"\t"+title);n++;}}}
    }catch(Exception e){}});
   pool.shutdown();try{pool.awaitTermination(2,java.util.concurrent.TimeUnit.MINUTES);}catch(InterruptedException e){}
   if(!out.isEmpty())try(PrintWriter w=new PrintWriter(indexFile(),"UTF-8")){for(String l:new ArrayList<>(out))w.println(l);}catch(IOException e){}
   indexing=false;runOnUiThread(()->{toast(out.isEmpty()?"اتصال به سایت‌ها برقرار نشد":out.size()+" صفحه فهرست شد");if(cur.url.startsWith("lumen:"))show(cur);});}).start();}
 View results(String q){LinearLayout c=col();String[] words=norm(q).trim().split("\\s+");List<String[]> hits=new ArrayList<>();
  if(!indexFile().exists()||System.currentTimeMillis()-indexFile().lastModified()>21600000L)index();
  try(BufferedReader in=new BufferedReader(new InputStreamReader(new FileInputStream(indexFile()),"UTF-8"))){String l;while((l=in.readLine())!=null){String[] f=l.split("\t",2);if(f.length<2)continue;String t=norm(f[1]);int score=0;for(String w:words)if(t.contains(w))score++;if(score>0)hits.add(new String[]{f[0],f[1],String.valueOf(score)});}}catch(IOException e){}
  hits.sort((x,y)->Integer.parseInt(y[2])-Integer.parseInt(x[2]));
  TextView head=text(hits.isEmpty()?(indexing?"در حال ساخت فهرست، کمی صبر کنید…":"نتیجه‌ای پیدا نشد"):"نتایج نت ملی",14);head.setTextColor(dim);head.setPadding(dp(18),dp(14),dp(18),dp(8));c.addView(head);
  for(int i=0;i<Math.min(40,hits.size());i++){String[] h=hits.get(i);LinearLayout r=col();r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);r.setPadding(dp(18),dp(12),dp(18),dp(12));r.setBackground(ripple(glass(18),18));
   TextView host=text(Uri.parse(h[0]).getHost(),12);host.setTextColor(dim);r.addView(host);TextView t=text(h[1],17);t.setTextColor(accent);r.addView(t);
   r.setOnClickListener(v->{load(h[0]);});c.addView(r,margins(-1,-2,10,4,10,4));}
  ScrollView sc=new ScrollView(this);sc.addView(c);return sc;}

 // ---- suggestions
 void suggestions(String q){suggest.removeAllViews();suggest.setVisibility(View.VISIBLE);if(pending!=null)ui.removeCallbacks(pending);LinearLayout box=card();suggest.addView(box,-1,-2);
  int n=0;JSONArray h=list("history");String low=q.toLowerCase();
  for(int i=0;i<h.length()&&n<3;i++){JSONArray p=h.optJSONArray(i);if((p.optString(0)+p.optString(1)).toLowerCase().contains(low)){String u=p.optString(1);box.addView(item(R.drawable.i_history,p.optString(0),u,()->go(u)));n++;}}
  if(q.length()<2||cur.priv||engine()!=0)return;
  pending=()->io.execute(()->{try{HttpURLConnection c=(HttpURLConnection)new URL("https://suggestqueries.google.com/complete/search?client=firefox&ie=utf-8&oe=utf-8&q="+Uri.encode(q)).openConnection();c.setConnectTimeout(2000);c.setReadTimeout(2000);
    try(Scanner s=new Scanner(c.getInputStream(),"UTF-8")){JSONArray r=new JSONArray(s.useDelimiter("\\A").next()).getJSONArray(1);
     ui.post(()->{if(omni.hasFocus()&&omni.getText().toString().equals(q))for(int i=0;i<Math.min(5,r.length());i++){String w=r.optString(i);box.addView(item(R.drawable.i_search,w,null,()->go(w)));}});}}catch(Exception e){}});
  ui.postDelayed(pending,150);}

 // ---- helpers
 static final int IMMERSIVE=View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
 void exitFull(){if(full==null)return;((ViewGroup)full.getParent()).removeView(full);full=null;fullDone.onCustomViewHidden();getWindow().getDecorView().setSystemUiVisibility(dock.getVisibility()==View.VISIBLE?lightBars():IMMERSIVE);}
 void bars(boolean show){dock.setVisibility(show?View.VISIBLE:View.GONE);getWindow().getDecorView().setSystemUiVisibility(show?lightBars():IMMERSIVE);if(!show)toast("برای خروج دکمه برگشت را بزنید");}
 void pin(){android.content.pm.ShortcutManager m=getSystemService(android.content.pm.ShortcutManager.class);String name=cur.title.isEmpty()?"Lumen":cur.title;
  m.requestPinShortcut(new android.content.pm.ShortcutInfo.Builder(this,cur.url).setShortLabel(name).setIcon(Icon.createWithResource(this,R.drawable.ic)).setIntent(new Intent(Intent.ACTION_VIEW,Uri.parse(cur.url),this,Main.class)).build(),null);}
 void copy(String x){((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("lumen",x));toast("کپی شد");}
 void share(String u){open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,u),null));}
 void open(Intent i){try{startActivity(i);}catch(ActivityNotFoundException e){toast("برنامه‌ای پیدا نشد");}}
 int engine(){return Math.min(sp.getInt("engine",0),ENGINES.length-1);}
 JSONArray list(String k){try{return new JSONArray(sp.getString(k,"[]"));}catch(JSONException e){return new JSONArray();}}
 static JSONArray pair(String a,String b){return new JSONArray().put(a==null?"":a).put(b);}
 void record(String k,String title,String url){JSONArray old=list(k),a=new JSONArray().put(pair(title,url).put(System.currentTimeMillis()));for(int i=0;i<old.length()&&a.length()<300;i++)if(!old.optJSONArray(i).optString(1).equals(url))a.put(old.optJSONArray(i));sp.edit().putString(k,a.toString()).apply();}
}
