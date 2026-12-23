package ir.lumen;
import android.app.*;import android.os.*;import android.net.Uri;import android.view.*;import android.view.inputmethod.*;import android.webkit.*;import android.widget.*;
import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.text.*;import java.io.*;import java.net.*;import java.util.*;import org.json.*;

public class Main extends Activity {
 static class Tab{WebView w;String url="",title="";boolean priv,desktop;String query;Bitmap shot;}
 final List<Tab> tabs=new ArrayList<>();Tab cur;
 SharedPreferences sp;boolean dark;volatile boolean block;int bg,fg,soft,accent=0xff1a73e8;
 FrameLayout page,root;static final Map<String,Bitmap> icons=new HashMap<>();LinearLayout suggest;EditText omni;ProgressBar bar;TextView count;
 View full;WebChromeClient.CustomViewCallback fullDone;ValueCallback<Uri[]> pick;
 static final String PRIVACY="تاریخچه، نشانک‌ها و تنظیمات روی گوشی شما ذخیره می‌شوند و Lumen سروری ندارد. عبارت‌های تایپ‌شده برای پیشنهاد جستجو (وقتی موتور گوگل است) و دامنه سایت‌ها برای گرفتن آیکون به گوگل فرستاده می‌شوند. متنی که در مترجم می‌نویسید به سرویس MyMemory فرستاده می‌شود. سایت‌ها و موتور جستجو سیاست خودشان را دارند. جستجوی صوتی را سرویس گفتار گوشی انجام می‌دهد.";
 static final String[][] ENGINES={{"Google","https://www.google.com/search?q="},{"نت ملی (لومن)","lumen:search?q="},{"Bing","https://www.bing.com/search?q="},{"DuckDuckGo","https://duckduckgo.com/?q="},{"Brave","https://search.brave.com/search?q="},{"Yahoo","https://search.yahoo.com/search?p="},{"Yandex","https://yandex.com/search/?text="}};
 static final String SITES="farsnews.ir isna.ir irna.ir tasnimnews.com mehrnews.com yjc.ir ilna.ir iribnews.ir khabaronline.ir tabnak.ir entekhab.ir asriran.com mashreghnews.ir hamshahrionline.ir donya-e-eqtesad.com eghtesadnews.com tejaratnews.com ecoiran.com boursenews.ir sena.ir shana.ir ana.ir snn.ir borna.news iqna.ir ibna.ir imna.ir chtn.ir mizanonline.ir icana.ir dolat.ir leader.ir president.ir jamejamonline.ir kayhan.ir etemadnewspaper.ir sharghdaily.com vatanemrooz.ir javanonline.ir khorasannews.com rajanews.com jahannews.com alef.ir fararu.com rouydad24.ir faradeed.ir bartarinha.ir namnak.com beytoote.com setare.com salamatnews.com hidoctor.ir varzesh3.com khabarvarzeshi.com footballi.net tarafdari.com zoomit.ir digiato.com itmen.ir itiran.com peivast.com citna.ir ictnews.ir zoomg.ir gamefa.com zoomji.ir filimo.com caffecinema.com banifilm.ir musicema.com virgool.io ninisite.com chetor.com faradars.org maktabkhooneh.org blog.faradars.org kojaro.com alibaba.ir pedal.ir asbe-bokhar.com digikala.com torob.com divar.ir sheypoor.com tgju.org bonbast.com time.ir sanjesh.org medu.ir msrt.ir behdasht.gov.ir irimo.ir rahvar120.ir arzdigital.com ramzarz.news nabzebourse.com bourse24.ir ettelaat.com iran-newspaper.com aftabnews.ir shabestan.ir defapress.ir sobhe.ir parsine.com rokna.net ghatreh.com akharinkhabar.ir niniban.com ensafnews.com didarnews.ir tinn.ir tnews.ir aparat.com telewebion.com namasha.com filmnet.ir snapp.ir tapsi.ir snappfood.ir basalam.com jobinja.ir jobvision.ir taghche.com fidibo.com neshan.org balad.ir cafebazaar.ir myket.ir eitaa.com ble.ir rubika.ir flytoday.ir";final ArrayList<String> closed=new ArrayList<>();volatile boolean indexing;

 @Override protected void onCreate(Bundle b){super.onCreate(b);requestWindowFeature(Window.FEATURE_NO_TITLE);
  sp=getSharedPreferences("lumen",0);block=sp.getBoolean("block",true);
  int theme=sp.getInt("theme",0);dark=theme==0?(getResources().getConfiguration().uiMode&48)==32:theme==2;
  bg=dark?0xff1f1f1f:0xffffffff;fg=dark?0xffe8eaed:0xff202124;soft=dark?0xff303134:0xffe9eef6;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  LinearLayout all=col();all.setBackgroundColor(bg);all.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  LinearLayout top=row();top.setPadding(dp(4),dp(6),dp(4),dp(4));top.addView(icon(R.drawable.i_home,v->home()),dp(44),dp(44));
  omni=new EditText(this);omni.setSingleLine();omni.setTextSize(16);omni.setTextColor(fg);omni.setHintTextColor(0xff80868b);omni.setHint("جستجو یا نشانی سایت");
  omni.setBackground(round(soft,24));omni.setPadding(dp(14),0,dp(14),0);omni.setCompoundDrawablePadding(dp(10));omni.setGravity(Gravity.CENTER_VERTICAL);omni.setSelectAllOnFocus(true);
  omni.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);omni.setImeOptions(EditorInfo.IME_ACTION_GO);
  omni.setOnEditorActionListener((v,a,e)->{go(omni.getText().toString());return true;});
  omni.setOnFocusChangeListener((v,f)->{if(f){omni.setText(cur.url.startsWith("lumen:")?cur.query:cur.url);omni.selectAll();suggestions("");}else{suggest.setVisibility(View.GONE);update();}});
  omni.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int d){}public void afterTextChanged(Editable e){}
   public void onTextChanged(CharSequence s,int a,int c,int d){if(omni.hasFocus())suggestions(s.toString());}});
  top.addView(omni,new LinearLayout.LayoutParams(0,dp(46),1));
  top.addView(icon(R.drawable.i_add,v->newTab("",cur.priv)),dp(44),dp(44));
  count=text("1",12);count.setGravity(17);count.setTypeface(Typeface.DEFAULT_BOLD);GradientDrawable box=round(0,5);box.setStroke(dp(2),fg);count.setBackground(box);
  FrameLayout tb=new FrameLayout(this);tb.addView(count,new FrameLayout.LayoutParams(dp(20),dp(20),17));tb.setOnClickListener(v->switcher());top.addView(tb,dp(44),dp(44));
  top.addView(icon(R.drawable.i_menu,this::menu),dp(40),dp(44));
  all.addView(top);
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
  all.addView(bar,-1,dp(2));
  root=new FrameLayout(this);page=new FrameLayout(this);suggest=col();suggest.setBackgroundColor(bg);suggest.setClickable(true);suggest.setVisibility(View.GONE);
  root.addView(page);root.addView(suggest);all.addView(root,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(all);
  try{JSONArray a=new JSONArray(sp.getString("session","[]"));for(int i=0;i<a.length();i++){Tab t=new Tab();t.title=a.getJSONArray(i).getString(0);t.url=a.getJSONArray(i).getString(1);tabs.add(t);}}catch(JSONException e){}
  Uri in=getIntent().getData();
  if(in!=null)newTab(in.toString(),false);else if(tabs.isEmpty())newTab("",false);else show(tabs.get(Math.max(0,Math.min(sp.getInt("at",0),tabs.size()-1))));
 }
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);if(i.getData()!=null)newTab(i.getData().toString(),false);}
 @Override protected void onPause(){super.onPause();JSONArray a=new JSONArray();int at=0;for(Tab t:tabs)if(!t.priv){if(t==cur)at=a.length();a.put(pair(t.title,t.url));}
  sp.edit().putString("session",a.toString()).putInt("at",at).apply();}

 // ---- navigation
 void newTab(String url,boolean priv){Tab t=new Tab();t.priv=priv;t.url=url;tabs.add(t);show(t);}
 void show(Tab t){cur=t;page.removeAllViews();omni.clearFocus();
  if(t.url.isEmpty())page.addView(startPage());
  else if(t.url.startsWith("lumen:")){t.query=Uri.decode(t.url.substring(t.url.indexOf('=')+1));page.addView(results(t.query));}
  else{if(t.w==null){t.w=web(t);t.w.loadUrl(t.url);}page.addView(t.w);}
  bar.setVisibility(View.INVISIBLE);update();
  page.setAlpha(0);page.setScaleX(.93f);page.setScaleY(.93f);page.setTranslationY(dp(24));page.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(280).setInterpolator(new android.view.animation.PathInterpolator(.2f,0,0,1)).withLayer();}
 void update(){count.setText(String.valueOf(tabs.size()));if(!omni.hasFocus()){String h=Uri.parse(cur.url).getHost();omni.setText(h==null?(cur.url.startsWith("lumen:")?cur.query:""):h.replaceFirst("^www\\.",""));}
  omni.setBackground(round(cur.priv?0xff5f6368:soft,24));omni.setTextColor(cur.priv?-1:fg);
  Drawable d=getDrawable(cur.url.startsWith("https")?R.drawable.i_lock:R.drawable.i_search);d.setTint(cur.priv?-1:0xff80868b);d.setBounds(0,0,dp(18),dp(18));omni.setCompoundDrawables(d,null,null,null);}
 void go(String s){s=s.trim();if(s.isEmpty())return;if(s.equals("lumen:translate")){translator("");return;}
  String u=s.matches("(?i)https?://\\S+")?s:s.matches("(?i)[^\\s/]+\\.[a-z]{2,}(:\\d+)?(/\\S*)?")?"https://"+s:ENGINES[engine()][1]+Uri.encode(s);
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(omni.getWindowToken(),0);
  if(u.startsWith("lumen:")){cur.query=Uri.decode(u.substring(u.indexOf('=')+1));cur.url=u;show(cur);return;}
  cur.url=u;if(cur.w==null)cur.w=web(cur);cur.w.loadUrl(u);show(cur);}
 void back(){if(cur.url.isEmpty())return;if(cur.url.startsWith("http")&&cur.w.canGoBack())cur.w.goBack();else if(cur.url.startsWith("http")&&cur.query!=null){cur.url="lumen:search?q="+Uri.encode(cur.query);show(cur);}else home();}
 void forward(){if(cur.w==null||cur.url.startsWith("lumen:"))return;if(cur.url.isEmpty()){if(cur.w.getUrl()!=null){cur.url=cur.w.getUrl();show(cur);}}else cur.w.goForward();}
 void home(){cur.query=null;cur.url="";cur.title="";show(cur);}
 void close(Tab t){if(!t.priv&&t.url.startsWith("http"))closed.add(t.url);int i=tabs.indexOf(t);tabs.remove(t);page.removeAllViews();if(t.w!=null)t.w.destroy();
  if(tabs.isEmpty())newTab("",false);else show(t==cur?tabs.get(Math.max(0,i-1)):cur);}
 @Override public void onBackPressed(){if(((View)omni.getParent()).getVisibility()==View.GONE)bars(true);else if(full!=null)exitFull();else if(omni.hasFocus())omni.clearFocus();else if(!cur.url.isEmpty())back();else if(tabs.size()>1)close(cur);else super.onBackPressed();}

 WebView web(Tab t){WebView w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);
  if(Build.VERSION.SDK_INT>=33)s.setAlgorithmicDarkeningAllowed(true);
  s.setJavaScriptEnabled(sp.getBoolean("js",true));android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(w,sp.getBoolean("cookies",false));s.setLoadsImagesAutomatically(!sp.getBoolean("lite",false));if(sp.getBoolean("fast",false))s.setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);w.setOnLongClickListener(v->hold(w));
  if(t.priv)s.setCacheMode(WebSettings.LOAD_NO_CACHE);
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(u.startsWith("http"))return false;
    if(r.hasGesture()&&u.matches("(tel|mailto|sms|geo|tg|market|whatsapp):.*"))open(new Intent(Intent.ACTION_VIEW,r.getUrl()));return true;}
   public void doUpdateVisitedHistory(WebView v,String u,boolean again){if(t.url.isEmpty()||!u.startsWith("http"))return;t.url=u;if(t==cur)update();}
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&t==cur&&!t.url.isEmpty()){String q=t.url.contains("google.com/search")?Uri.parse(t.url).getQueryParameter("q"):null;if(q!=null){v.stopLoading();t.query=q;t.url="lumen:search?q="+Uri.encode(q);show(t);}else offline();}}
   public void onPageFinished(WebView v,String u){scale(v);if(!t.priv&&u.startsWith("http"))save("history",v.getTitle(),u);}
   public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){page.removeView(v);v.destroy();t.w=null;if(t==cur){t.url="";show(t);}return true;}
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String h=r.getUrl().getHost();
    if(block&&h!=null&&h.matches("(.*\\.)?(doubleclick\\.net|googlesyndication\\.com|googleadservices\\.com|google-analytics\\.com|taboola\\.com|criteo\\.com|adnxs\\.com|scorecardresearch\\.com|hotjar\\.com|yektanet\\.com|tapsell\\.ir|mediaad\\.org)"))
     return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));return null;}});
  w.setWebChromeClient(new WebChromeClient(){
   public void onProgressChanged(WebView v,int p){if(t!=cur||t.url.isEmpty())return;bar.setProgress(p,true);bar.setVisibility(p<100?View.VISIBLE:View.INVISIBLE);}
   public void onReceivedTitle(WebView v,String s){t.title=s;}
   public void onShowCustomView(View v,CustomViewCallback c){full=v;fullDone=c;v.setBackgroundColor(0xff000000);((ViewGroup)getWindow().getDecorView()).addView(v);}
   public void onHideCustomView(){exitFull();}
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(pick!=null)pick.onReceiveValue(null);pick=cb;
    try{startActivityForResult(p.createIntent(),1);}catch(ActivityNotFoundException e){pick=null;return false;}return true;}});
  w.setDownloadListener((u,agent,disp,mime,len)->{if(!u.startsWith("http"))return;DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));
   r.setNotificationVisibility(1);r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(u,disp,mime));
   String c=android.webkit.CookieManager.getInstance().getCookie(u);if(c!=null)r.addRequestHeader("Cookie",c);r.addRequestHeader("User-Agent",agent);
   ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(r);toast("دانلود شروع شد");});
  return w;}
 void offline(){LinearLayout c=col();c.setBackgroundColor(bg);c.setGravity(17);c.setPadding(dp(32),0,dp(32),0);c.setClickable(true);
  ImageView i=new ImageView(this);i.setImageResource(R.drawable.i_globe);i.setColorFilter(0xff80868b);c.addView(i,dp(72),dp(72));
  TextView h=text("صفحه باز نشد",22);h.setGravity(17);h.setPadding(0,dp(16),0,dp(8));c.addView(h);TextView m=text("اینترنت یا نشانی سایت را بررسی کنید.",14);m.setGravity(17);c.addView(m);
  Button b=new Button(this);b.setText("تلاش دوباره");b.setTextColor(-1);b.setBackground(round(accent,24));b.setOnClickListener(v->{cur.w.reload();show(cur);});
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(180),dp(48));lp.topMargin=dp(24);c.addView(b,lp);page.addView(c);}
 boolean hold(WebView w){WebView.HitTestResult h=w.getHitTestResult();int type=h.getType();String u=h.getExtra();
  if(u==null||!u.startsWith("http")||(type!=WebView.HitTestResult.SRC_ANCHOR_TYPE&&type!=WebView.HitTestResult.IMAGE_TYPE&&type!=WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE))return false;
  String[] a={"باز کردن در زبانه جدید","باز کردن در زبانه خصوصی","کپی نشانی","اشتراک‌گذاری","دانلود"};
  new AlertDialog.Builder(this).setTitle(u).setItems(a,(d,i)->{if(i<2)newTab(u,i==1||cur.priv);
   else if(i==2)((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("url",u));
   else if(i==3)share(u);else{DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));r.setNotificationVisibility(1);r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(u,null,null));((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(r);toast("دانلود شروع شد");}}).show();return true;}
 void share(String u){open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,u),null));}
 void exitFull(){if(full==null)return;((ViewGroup)full.getParent()).removeView(full);full=null;fullDone.onCustomViewHidden();}
 @Override protected void onActivityResult(int q,int r,Intent d){if(q==2&&r==RESULT_OK&&d!=null){ArrayList<String> a=d.getStringArrayListExtra("android.speech.extra.RESULTS");if(a!=null&&!a.isEmpty())go(a.get(0));}
  if(q==1&&pick!=null){pick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r,d));pick=null;}}

 // ---- screens
 View startPage(){LinearLayout c=col();c.setGravity(1);c.setPadding(dp(16),dp(48),dp(16),0);
  TextView logo=text(cur.priv?"حالت خصوصی":"Lumen",cur.priv?24:52);logo.setTypeface(Typeface.create("sans-serif-medium",0));logo.setLetterSpacing(-0.03f);logo.setGravity(17);if(!cur.priv)logo.setTextColor(accent);c.addView(logo,-1,-2);
  if(cur.priv){TextView n=text("تاریخچه ذخیره نمی‌شود؛ کوکی‌ها مشترک‌اند.",14);n.setGravity(17);c.addView(n,-1,dp(80));return c;}
  LinearLayout pill=row();pill.setBackground(round(soft,30));pill.setElevation(dp(1));pill.setPadding(dp(18),0,dp(6),0);
  ImageView g1=icon(R.drawable.i_search,null);g1.setBackground(null);g1.setClickable(false);pill.addView(g1,dp(24),dp(24));
  TextView hint=text("جستجو یا نشانی سایت",16);hint.setTextColor(0xff80868b);hint.setPadding(dp(14),0,0,0);pill.addView(hint,new LinearLayout.LayoutParams(0,-2,1));
  pill.addView(icon(R.drawable.i_mic,v->voice()));
  pill.setOnClickListener(v->{omni.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(omni,0);});
  LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-1,dp(56));sl.setMargins(0,dp(28),0,dp(24));c.addView(pill,sl);
  GridLayout g=new GridLayout(this);g.setColumnCount(4);int wide=(getResources().getDisplayMetrics().widthPixels-dp(32))/4;
  JSONArray sites=shortcuts();for(int n=0;n<sites.length();n++){int at=n;String[] s={sites.optJSONArray(n).optString(0),sites.optJSONArray(n).optString(1)};LinearLayout cell=col();cell.setGravity(1);cell.setPadding(0,dp(10),0,dp(10));ImageView o=new ImageView(this);o.setBackground(round(soft,28));o.setPadding(dp(14),dp(14),dp(14),dp(14));fav(o,s[1]);
   TextView l=text(s[0],12);l.setGravity(17);l.setSingleLine();l.setPadding(0,dp(8),0,0);cell.addView(o,dp(56),dp(56));cell.addView(l,-1,-2);cell.setOnClickListener(v->go(s[1]));cell.setOnLongClickListener(v->{new AlertDialog.Builder(this).setMessage("حذف «"+s[0]+"»؟").setNegativeButton("نه",null).setPositiveButton("حذف",(d,w)->{sites.remove(at);sp.edit().putString("shortcuts",sites.toString()).apply();show(cur);}).show();return true;});g.addView(cell,new ViewGroup.LayoutParams(wide,-2));}
  c.addView(g);c.setAlpha(0);c.animate().alpha(1).setDuration(180);ScrollView sc=new ScrollView(this);sc.addView(c);return sc;}
 JSONArray shortcuts(){if(sp.contains("shortcuts"))return load("shortcuts");JSONArray a=new JSONArray();
  String[] d={"Google","google.com","YouTube","youtube.com","ویکی‌پدیا","fa.wikipedia.org","دیجی‌کالا","digikala.com","آپارات","aparat.com","GitHub","github.com","Gmail","mail.google.com","ترجمه","lumen:translate"};
  for(int i=0;i<d.length;i+=2)a.put(pair(d[i],d[i+1]));return a;}
 void fav(ImageView v,String host){v.setImageResource(R.drawable.i_globe);v.setColorFilter(0xff80868b);if(host==null)return;Bitmap b=icons.get(host);if(b!=null){v.clearColorFilter();v.setImageBitmap(b);return;}
  new Thread(()->{try(InputStream in=new URL("https://www.google.com/s2/favicons?sz=128&domain="+host).openStream()){Bitmap m=BitmapFactory.decodeStream(in);if(m!=null)runOnUiThread(()->{icons.put(host,m);v.clearColorFilter();v.setImageBitmap(m);});}catch(IOException e){}}).start();}
 void voice(){try{startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form").putExtra("android.speech.extra.LANGUAGE","fa-IR"),2);}catch(ActivityNotFoundException e){toast("جستجوی صوتی در دسترس نیست");}}
 void switcher(){if(cur.w!=null&&!cur.url.isEmpty()&&cur.w.getWidth()>0){cur.shot=Bitmap.createBitmap(cur.w.getWidth()/3,cur.w.getHeight()/3,Bitmap.Config.RGB_565);
    Canvas k=new Canvas(cur.shot);k.scale(1/3f,1/3f);k.translate(0,-cur.w.getScrollY());cur.w.draw(k);}
  Dialog d=new Dialog(this,android.R.style.Theme_DeviceDefault_DayNight);LinearLayout c=col();c.setBackgroundColor(bg);
  LinearLayout h=row();h.setPadding(dp(8),dp(8),dp(8),dp(8));h.addView(icon(R.drawable.i_add,v->{d.dismiss();newTab("",false);}));TextView p=text("خصوصی +",15);p.setPadding(dp(16),dp(14),dp(16),dp(14));p.setOnClickListener(v->{d.dismiss();newTab("",true);});h.addView(p);TextView title=text(tabs.size()+" زبانه",18);title.setGravity(Gravity.END);title.setPadding(0,0,dp(12),0);h.addView(title,new LinearLayout.LayoutParams(0,-2,1));c.addView(h);
  GridView g=new GridView(this);g.setNumColumns(2);g.setPadding(dp(8),0,dp(8),0);g.setVerticalSpacing(dp(10));g.setHorizontalSpacing(dp(10));
  g.setAdapter(new BaseAdapter(){public int getCount(){return tabs.size();}public Object getItem(int i){return tabs.get(i);}public long getItemId(int i){return i;}
   public View getView(int i,View old,ViewGroup par){Tab t=tabs.get(i);LinearLayout card=col();GradientDrawable r=round(soft,14);if(t==cur)r.setStroke(dp(3),accent);card.setBackground(r);card.setPadding(dp(4),dp(4),dp(4),dp(4));
    LinearLayout head=row();TextView n=text(t.url.isEmpty()?"زبانه جدید":t.title.isEmpty()?t.url:t.title,13);n.setSingleLine();n.setPadding(dp(8),0,0,0);head.addView(n,new LinearLayout.LayoutParams(0,-2,1));
    head.addView(icon(R.drawable.i_close,v->card.animate().translationX(-card.getWidth()).alpha(0).setDuration(200).withEndAction(()->{d.dismiss();close(t);switcher();})),dp(40),dp(40));card.addView(head);
    ImageView im=new ImageView(Main.this);im.setImageBitmap(t.shot);im.setScaleType(ImageView.ScaleType.CENTER_CROP);im.setBackgroundColor(bg);card.addView(im,-1,dp(190));
    card.setOnClickListener(v->{d.dismiss();show(t);});card.setScaleX(.85f);card.setScaleY(.85f);card.setAlpha(0);card.animate().scaleX(1).scaleY(1).alpha(1).setStartDelay(Math.min(i,6)*35).setDuration(220);return card;}});
  c.addView(g);d.setContentView(c);d.getWindow().setWindowAnimations(android.R.style.Animation_Dialog);d.show();}
 void menu(View anchor){LinearLayout c=col();c.setPadding(0,dp(4),0,dp(8));ScrollView holder=new ScrollView(this);holder.addView(c);PopupWindow m=new PopupWindow(holder,dp(270),Math.min(dp(620),getResources().getDisplayMetrics().heightPixels-dp(80)),true);
  m.setBackgroundDrawable(round(dark?0xff2b2c2f:0xffffffff,18));m.setElevation(dp(12));m.setAnimationStyle(android.R.style.Animation_Dialog);boolean web=cur.url.startsWith("http");
  LinearLayout quick=row();int[] q={R.drawable.i_back,R.drawable.i_fwd,R.drawable.i_star,R.drawable.i_share,bar.getVisibility()==View.VISIBLE?R.drawable.i_close:R.drawable.i_reload};
  for(int k=0;k<5;k++){int i=k;quick.addView(icon(q[k],v->{m.dismiss();if(i==0)back();else if(i==1)forward();else if(!web)toast("اول یک صفحه باز کنید");
    else if(i==2){save("bookmarks",cur.title,cur.url);toast("نشانک شد");}else if(i==3)open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,cur.url),null));
    else if(bar.getVisibility()==View.VISIBLE)cur.w.stopLoading();else cur.w.reload();}),new LinearLayout.LayoutParams(0,dp(48),1));}
  c.addView(quick);View sep=new View(this);sep.setBackgroundColor(0x33808080);c.addView(sep,-1,dp(1));
  item(c,m,R.drawable.i_add,"زبانه جدید",()->newTab("",false));item(c,m,R.drawable.i_lock,"زبانه خصوصی",()->newTab("",true));
  item(c,m,R.drawable.i_history,"تاریخچه",()->list("تاریخچه","history"));item(c,m,R.drawable.i_star,"نشانک‌ها",()->list("نشانک‌ها","bookmarks"));
  item(c,m,R.drawable.i_download,"دانلودها",this::downloads);
  if(!closed.isEmpty())item(c,m,R.drawable.i_reload,"بازکردن زبانه بسته‌شده",()->newTab(closed.remove(closed.size()-1),false));
  item(c,m,R.drawable.i_globe,"به‌روزکردن فهرست نت ملی",this::index);
  toggle(c,m,"fast","حالت سریع (اول کش)");toggle(c,m,"lite","حالت کم‌مصرف (بدون عکس)");
  if(web)item(c,m,R.drawable.i_download,"ذخیره PDF / چاپ",()->((android.print.PrintManager)getSystemService(PRINT_SERVICE)).print("Lumen",cur.w.createPrintDocumentAdapter("Lumen"),null));
  if(web){item(c,m,R.drawable.i_search,"جستجو در صفحه",this::find);item(c,m,R.drawable.i_desktop,cur.desktop?"نسخه موبایل":"نسخه دسکتاپ",()->{cur.desktop=!cur.desktop;cur.w.getSettings().setUserAgentString(cur.desktop?"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/130.0 Safari/537.36":null);cur.w.reload();});}
  item(c,m,R.drawable.i_globe,"مترجم فارسی ⇄ انگلیسی",()->translator(""));
  if(web)item(c,m,R.drawable.i_globe,"ترجمه متن این صفحه",()->cur.w.evaluateJavascript("document.body.innerText.slice(0,1500)",v->{try{translator(new JSONArray("["+v+"]").getString(0));}catch(JSONException e){toast("متنی پیدا نشد");}}));
  item(c,m,R.drawable.i_desktop,"تمام‌صفحه (خروج با دکمه برگشت)",()->bars(false));
  if(web)item(c,m,R.drawable.i_share,"کپی نشانی",()->copy(cur.url));
  if(web)item(c,m,R.drawable.i_add,"میانبر روی گوشی",this::pin);
  if(web){
   item(c,m,R.drawable.i_home,"افزودن به صفحه اصلی",()->{sp.edit().putString("shortcuts",shortcuts().put(pair(cur.title.isEmpty()?Uri.parse(cur.url).getHost():cur.title,cur.url)).toString()).apply();toast("اضافه شد");});}
  item(c,m,R.drawable.i_shield,"تنظیمات",this::settings);
  m.showAsDropDown(anchor,0,-dp(44),Gravity.END);}
 void item(LinearLayout c,PopupWindow m,int res,String label,Runnable run){LinearLayout r=entry(res,label);r.setOnClickListener(v->{m.dismiss();run.run();});c.addView(r,-1,dp(46));}
 LinearLayout entry(int res,String label){LinearLayout r=row();r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);r.setPadding(dp(18),0,dp(18),0);r.setBackgroundResource(ripple(android.R.attr.selectableItemBackground));
  ImageView i=new ImageView(this);i.setImageResource(res);i.setColorFilter(0xff80868b);r.addView(i,dp(22),dp(22));TextView t=text(label,15);t.setSingleLine();t.setPadding(dp(16),0,dp(16),0);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));return r;}
 int ripple(int attr){android.util.TypedValue v=new android.util.TypedValue();getTheme().resolveAttribute(attr,v,true);return v.resourceId;}
 void find(){EditText e=new EditText(this);e.setSingleLine();WebView w=cur.w;
  AlertDialog d=new AlertDialog.Builder(this).setTitle("جستجو در صفحه").setView(e).setPositiveButton("بعدی",null).setNegativeButton("بستن",null).create();
  d.getWindow().setGravity(Gravity.TOP);d.setOnDismissListener(x->w.clearMatches());d.show();
  d.getButton(-1).setOnClickListener(v->w.findNext(true));
  e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int n){}public void onTextChanged(CharSequence s,int a,int c,int n){}public void afterTextChanged(Editable s){w.findAllAsync(s.toString());}});}
 void list(String title,String key){Dialog d=new Dialog(this,android.R.style.Theme_DeviceDefault_DayNight);LinearLayout c=col();c.setBackgroundColor(bg);
  LinearLayout h=row();h.setPadding(dp(8),dp(8),dp(16),dp(8));h.addView(icon(R.drawable.i_back,v->d.dismiss()));TextView n=text(title,20);n.setPadding(dp(8),0,0,0);h.addView(n,new LinearLayout.LayoutParams(0,-2,1));
  h.addView(icon(R.drawable.i_trash,v->{sp.edit().remove(key).apply();d.dismiss();}));c.addView(h);LinearLayout rows=col();JSONArray a=load(key);
  for(int i=0;i<a.length();i++){JSONArray p=a.optJSONArray(i);String url=p.optString(1);LinearLayout r=entry(R.drawable.i_globe,p.optString(0));ImageView im=(ImageView)r.getChildAt(0);fav(im,Uri.parse(url).getHost());r.setOnClickListener(v->{d.dismiss();go(url);});rows.addView(r,-1,dp(56));}
  if(a.length()==0){TextView e=text("هنوز چیزی اینجا نیست",15);e.setGravity(17);rows.addView(e,-1,dp(200));}
  ScrollView sc=new ScrollView(this);sc.addView(rows);c.addView(sc);d.setContentView(c);d.show();}

 int engine(){return Math.min(sp.getInt("engine",0),ENGINES.length-1);}
 String[] names(){String[] n=new String[ENGINES.length];for(int i=0;i<n.length;i++)n[i]=ENGINES[i][0];return n;}
 void toggle(LinearLayout c,PopupWindow m,String key,String label){boolean on=sp.getBoolean(key,false);item(c,m,R.drawable.i_shield,label+(on?" ✓":""),()->{sp.edit().putBoolean(key,!on).apply();for(Tab t:tabs)if(t.w!=null){WebSettings s=t.w.getSettings();s.setLoadsImagesAutomatically(!sp.getBoolean("lite",false));s.setCacheMode(sp.getBoolean("fast",false)?WebSettings.LOAD_CACHE_ELSE_NETWORK:t.priv?WebSettings.LOAD_NO_CACHE:WebSettings.LOAD_DEFAULT);}});}

 void scale(WebView v){v.evaluateJavascript("document.documentElement.style.zoom='"+sp.getInt("zoom",100)+"%'",null);}

 // ---- settings
 void settings(){Dialog d=new Dialog(this,android.R.style.Theme_DeviceDefault_DayNight);LinearLayout c=col();c.setBackgroundColor(bg);
  LinearLayout h=row();h.setPadding(dp(8),dp(8),dp(16),dp(8));h.addView(icon(R.drawable.i_back,v->d.dismiss()));TextView title=text("تنظیمات",22);title.setPadding(dp(8),0,0,0);h.addView(title);c.addView(h);
  LinearLayout l=col();l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);ScrollView sc=new ScrollView(this);sc.addView(l);c.addView(sc);
  section(l,"عمومی");
  option(l,"موتور جستجو",ENGINES[engine()][0],t->new AlertDialog.Builder(this).setSingleChoiceItems(names(),engine(),(x,i)->{sp.edit().putInt("engine",i).apply();t.setText(ENGINES[i][0]);x.dismiss();}).show());
  option(l,"مرورگر پیش‌فرض","باز کردن لینک‌ها با Lumen",t->open(new Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)));
  section(l,"ظاهر");String[] themes={"مثل گوشی","روشن","تاریک"};
  option(l,"پوسته",themes[sp.getInt("theme",0)],t->new AlertDialog.Builder(this).setSingleChoiceItems(themes,sp.getInt("theme",0),(x,i)->{sp.edit().putInt("theme",i).apply();x.dismiss();d.dismiss();recreate();}).show());
  TextView size=text("اندازه صفحه: "+sp.getInt("zoom",100)+"٪",16);size.setPadding(dp(20),dp(14),dp(20),dp(4));l.addView(size);
  SeekBar bar2=new SeekBar(this);bar2.setMax(20);bar2.setProgress((sp.getInt("zoom",100)-50)/5);l.addView(bar2,-1,dp(44));
  bar2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){for(Tab t:tabs)if(t.w!=null)scale(t.w);}
   public void onProgressChanged(SeekBar b,int p,boolean user){int z=50+p*5;sp.edit().putInt("zoom",z).apply();size.setText("اندازه صفحه: "+z+"٪");}});
  section(l,"حریم خصوصی و امنیت");
  flag(l,"block","مسدودساز تبلیغ",true);flag(l,"cookies","کوکی شخص ثالث",false);flag(l,"js","جاوااسکریپت",true);
  option(l,"پاک‌کردن داده‌های مرور","تاریخچه، کوکی و کش",t->new AlertDialog.Builder(this).setMessage("پاک شود؟").setNegativeButton("نه",null).setPositiveButton("پاک کن",(x,i)->{sp.edit().remove("history").apply();android.webkit.CookieManager.getInstance().removeAllCookies(null);WebStorage.getInstance().deleteAllData();for(Tab q:tabs)if(q.w!=null)q.w.clearCache(true);toast("پاک شد");}).show());
  section(l,"سرعت و اینترنت");
  flag(l,"fast","حالت سریع (اول کش)",false);flag(l,"lite","بدون عکس (کم‌مصرف)",false);
  option(l,"فهرست نت ملی","به‌روزرسانی سایت‌ها",t->index());
  section(l,"درباره");option(l,"حریم خصوصی","",t->new AlertDialog.Builder(this).setMessage(PRIVACY).setPositiveButton("باشه",null).show());
  option(l,"نسخه Lumen","7.0",t->{});
  d.setContentView(c);d.getWindow().setWindowAnimations(android.R.style.Animation_InputMethod);d.show();}
 void section(LinearLayout l,String name){TextView t=text(name,14);t.setTextColor(accent);t.setPadding(dp(20),dp(22),dp(20),dp(6));l.addView(t);}
 void option(LinearLayout l,String name,String value,java.util.function.Consumer<TextView> click){LinearLayout r=col();r.setPadding(dp(20),dp(12),dp(20),dp(12));r.setBackgroundResource(ripple(android.R.attr.selectableItemBackground));
  r.addView(text(name,16));TextView v=text(value,13);v.setTextColor(0xff80868b);if(!value.isEmpty())r.addView(v);r.setOnClickListener(x->click.accept(v));l.addView(r,-1,-2);}
 void flag(LinearLayout l,String key,String name,boolean def){Switch w=new Switch(this);w.setText(name);w.setTextSize(16);w.setTextColor(fg);w.setPadding(dp(20),dp(12),dp(20),dp(12));w.setChecked(sp.getBoolean(key,def));
  w.setOnCheckedChangeListener((b,on)->{sp.edit().putBoolean(key,on).apply();block=sp.getBoolean("block",true);for(Tab t:tabs)if(t.w!=null){WebSettings s=t.w.getSettings();s.setJavaScriptEnabled(sp.getBoolean("js",true));s.setLoadsImagesAutomatically(!sp.getBoolean("lite",false));
     s.setCacheMode(sp.getBoolean("fast",false)?WebSettings.LOAD_CACHE_ELSE_NETWORK:t.priv?WebSettings.LOAD_NO_CACHE:WebSettings.LOAD_DEFAULT);android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(t.w,sp.getBoolean("cookies",false));}});l.addView(w,-1,-2);}

 android.speech.tts.TextToSpeech tts;
 void copy(String x){((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("lumen",x));toast("کپی شد");}
 void bars(boolean show){((View)omni.getParent()).setVisibility(show?View.VISIBLE:View.GONE);getWindow().getDecorView().setSystemUiVisibility(show?(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR):View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);}
 void pin(){android.content.pm.ShortcutManager m=getSystemService(android.content.pm.ShortcutManager.class);String name=cur.title.isEmpty()?"Lumen":cur.title;
  m.requestPinShortcut(new android.content.pm.ShortcutInfo.Builder(this,cur.url).setShortLabel(name).setIcon(Icon.createWithResource(this,R.drawable.ic)).setIntent(new Intent(Intent.ACTION_VIEW,Uri.parse(cur.url),this,Main.class)).build(),null);}

 // ---- translator
 void translator(String start){Dialog d=new Dialog(this,android.R.style.Theme_DeviceDefault_DayNight);LinearLayout c=col();c.setBackgroundColor(bg);c.setPadding(dp(16),dp(8),dp(16),dp(16));
  LinearLayout h=row();h.addView(icon(R.drawable.i_back,v->d.dismiss()));TextView title=text("مترجم لومن",20);h.addView(title);c.addView(h);
  boolean[] toFa={!start.matches("(?s).*[\\u0600-\\u06FF].*")};
  Button dir=new Button(this);dir.setText(toFa[0]?"انگلیسی ← به ← فارسی":"فارسی ← به ← انگلیسی");c.addView(dir);
  dir.setOnClickListener(v->{toFa[0]=!toFa[0];dir.setText(toFa[0]?"انگلیسی ← به ← فارسی":"فارسی ← به ← انگلیسی");});
  EditText in=new EditText(this);in.setHint("متن را بنویسید");in.setText(start);in.setTextColor(fg);in.setMinLines(4);in.setMaxLines(8);in.setGravity(Gravity.TOP);in.setBackground(round(soft,16));in.setPadding(dp(14),dp(14),dp(14),dp(14));c.addView(in,-1,-2);
  Button run=new Button(this);run.setText("ترجمه کن");run.setTextColor(-1);run.setBackground(round(accent,24));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(0,dp(12),0,dp(12));c.addView(run,lp);
  TextView out=text("",17);out.setTextIsSelectable(true);ScrollView sc=new ScrollView(this);sc.addView(out);c.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout acts=row();Button cp=new Button(this);cp.setText("کپی");cp.setOnClickListener(v->copy(out.getText().toString()));acts.addView(cp);
  Button say=new Button(this);say.setText("خواندن");say.setOnClickListener(v->speak(out.getText().toString(),toFa[0]?"fa":"en"));acts.addView(say);c.addView(acts);
  run.setOnClickListener(v->{String text=in.getText().toString().trim();if(text.isEmpty())return;String pair=toFa[0]?"en|fa":"fa|en";out.setText("در حال ترجمه…");run.setEnabled(false);
   new Thread(()->{StringBuilder all=new StringBuilder();try{for(String part:chunks(text)){
       HttpURLConnection k=(HttpURLConnection)new URL("https://api.mymemory.translated.net/get?q="+Uri.encode(part)+"&langpair="+Uri.encode(pair)).openConnection();k.setConnectTimeout(8000);k.setReadTimeout(8000);
       try(Scanner r=new Scanner(k.getInputStream(),"UTF-8")){JSONObject j=new JSONObject(r.useDelimiter("\\A").next());if(j.optInt("responseStatus")!=200)throw new IOException();all.append(j.getJSONObject("responseData").getString("translatedText")).append(' ');}}
     }catch(Exception e){all.append("\nترجمه انجام نشد. اینترنت را بررسی کنید؛ شاید سهمیه روزانه هم تمام شده باشد.");}
     runOnUiThread(()->{out.setText(all.toString().trim());run.setEnabled(true);});}).start();});
  d.setContentView(c);d.show();}
 static List<String> chunks(String x){List<String> l=new ArrayList<>();StringBuilder b=new StringBuilder();for(String w:x.split("\\s+")){if(b.length()>0&&(b+" "+w).getBytes(java.nio.charset.StandardCharsets.UTF_8).length>450){l.add(b.toString());b.setLength(0);}if(b.length()>0)b.append(' ');b.append(w.length()>110?w.substring(0,110):w);}l.add(b.toString());return l;}
 void speak(String x,String lang){if(tts!=null)tts.shutdown();tts=new android.speech.tts.TextToSpeech(this,st->{if(st!=0||tts.setLanguage(new Locale(lang))<0)toast("صدای این زبان روی گوشی نصب نیست");else tts.speak(x,0,null,"t");});}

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
 View results(String q){LinearLayout c=col();c.setBackgroundColor(bg);String[] words=norm(q).trim().split("\\s+");List<String[]> hits=new ArrayList<>();
  if(!indexFile().exists()||System.currentTimeMillis()-indexFile().lastModified()>21600000L)index();
  try(BufferedReader in=new BufferedReader(new InputStreamReader(new FileInputStream(indexFile()),"UTF-8"))){String l;while((l=in.readLine())!=null){String[] f=l.split("\t",2);if(f.length<2)continue;String t=norm(f[1]);int score=0;for(String w:words)if(t.contains(w))score++;if(score>0)hits.add(new String[]{f[0],f[1],String.valueOf(score)});}}catch(IOException e){}
  hits.sort((x,y)->Integer.parseInt(y[2])-Integer.parseInt(x[2]));
  TextView head=text(hits.isEmpty()?(indexing?"در حال ساخت فهرست، کمی صبر کنید…":"نتیجه‌ای پیدا نشد"):"نتایج نت ملی",14);head.setTextColor(0xff80868b);head.setPadding(dp(18),dp(14),dp(18),dp(8));c.addView(head);
  for(int i=0;i<Math.min(40,hits.size());i++){String[] h=hits.get(i);LinearLayout r=col();r.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);r.setPadding(dp(18),dp(12),dp(18),dp(12));r.setBackgroundResource(ripple(android.R.attr.selectableItemBackground));
   TextView host=text(Uri.parse(h[0]).getHost(),12);host.setTextColor(0xff80868b);r.addView(host);TextView t=text(h[1],17);t.setTextColor(accent);r.addView(t);
   r.setOnClickListener(v->{cur.url=h[0];if(cur.w==null)cur.w=web(cur);cur.w.loadUrl(h[0]);show(cur);});c.addView(r);}
  ScrollView sc=new ScrollView(this);sc.addView(c);return sc;}

 // ---- downloads
 void downloads(){Dialog d=new Dialog(this,android.R.style.Theme_DeviceDefault_DayNight);LinearLayout c=col();c.setBackgroundColor(bg);
  LinearLayout h=row();h.setPadding(dp(8),dp(8),dp(16),dp(8));h.addView(icon(R.drawable.i_back,v->d.dismiss()));TextView title=text("دانلودها",20);title.setPadding(dp(8),0,0,0);h.addView(title);c.addView(h);
  LinearLayout rows=col();ScrollView sc=new ScrollView(this);sc.addView(rows);c.addView(sc);DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
  Runnable tick=new Runnable(){public void run(){rows.removeAllViews();boolean active=false;try(android.database.Cursor q=dm.query(new DownloadManager.Query())){while(q.moveToNext()){
      long id=q.getLong(q.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)),done=q.getLong(q.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),total=q.getLong(q.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
      int st=q.getInt(q.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));String name=q.getString(q.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)),mime=q.getString(q.getColumnIndexOrThrow(DownloadManager.COLUMN_MEDIA_TYPE));
      LinearLayout r=row();r.setPadding(dp(18),dp(8),dp(8),dp(8));LinearLayout info=col();TextView n=text(name,15);n.setSingleLine();info.addView(n);
      TextView sub=text((st==DownloadManager.STATUS_SUCCESSFUL?"تمام شد":st==DownloadManager.STATUS_FAILED?"ناموفق":st==DownloadManager.STATUS_PAUSED?"در انتظار شبکه":"در حال دانلود")+"  "+android.text.format.Formatter.formatShortFileSize(Main.this,done),12);sub.setTextColor(0xff80868b);info.addView(sub);
      if(st!=DownloadManager.STATUS_SUCCESSFUL&&total>0){ProgressBar pb=new ProgressBar(Main.this,null,android.R.attr.progressBarStyleHorizontal);pb.setProgress((int)(done*100/total));info.addView(pb,-1,-2);}
      active|=st!=DownloadManager.STATUS_SUCCESSFUL&&st!=DownloadManager.STATUS_FAILED;
      r.addView(info,new LinearLayout.LayoutParams(0,-2,1));r.addView(icon(R.drawable.i_close,v->{dm.remove(id);run();}));
      r.setOnClickListener(v->{Uri u=dm.getUriForDownloadedFile(id);if(u!=null)open(new Intent(Intent.ACTION_VIEW).setDataAndType(u,mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));});rows.addView(r);}}
    if(rows.getChildCount()==0){TextView e=text("دانلودی ندارید",15);e.setGravity(17);rows.addView(e,-1,dp(200));}
    rows.removeCallbacks(this);if(active&&d.isShowing())rows.postDelayed(this,1000);}};
  d.setContentView(c);d.getWindow().setWindowAnimations(android.R.style.Animation_InputMethod);d.show();tick.run();}

 // ---- suggestions
 void suggestions(String q){suggest.removeAllViews();suggest.setVisibility(View.VISIBLE);int n=0;JSONArray h=load("history");String low=q.toLowerCase();
  for(int i=0;i<h.length()&&n<4;i++){JSONArray p=h.optJSONArray(i);if((p.optString(0)+p.optString(1)).toLowerCase().contains(low)){line(p.optString(0),p.optString(1));n++;}}
  if(q.length()<2||cur.priv||engine()!=0)return;
  new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL("https://suggestqueries.google.com/complete/search?client=firefox&ie=utf-8&oe=utf-8&q="+Uri.encode(q)).openConnection();c.setConnectTimeout(3000);c.setReadTimeout(3000);
    try(Scanner s=new Scanner(c.getInputStream(),"UTF-8")){JSONArray r=new JSONArray(s.useDelimiter("\\A").next()).getJSONArray(1);
     runOnUiThread(()->{if(omni.hasFocus()&&omni.getText().toString().equals(q))for(int i=0;i<Math.min(6,r.length());i++)line(r.optString(i),r.optString(i));});}
   }catch(Exception e){}}).start();}
 void line(String label,String target){LinearLayout r=entry(label.equals(target)?R.drawable.i_search:R.drawable.i_history,label);r.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);r.setOnClickListener(x->go(target));suggest.addView(r,-1,dp(52));}

 // ---- helpers
 JSONArray load(String k){try{return new JSONArray(sp.getString(k,"[]"));}catch(JSONException e){return new JSONArray();}}
 static JSONArray pair(String a,String b){return new JSONArray().put(a==null?"":a).put(b);}
 void save(String k,String title,String url){JSONArray old=load(k),a=new JSONArray().put(pair(title,url));for(int i=0;i<old.length()&&a.length()<200;i++)if(!old.optJSONArray(i).optString(1).equals(url))a.put(old.optJSONArray(i));sp.edit().putString(k,a.toString()).apply();}
 void open(Intent i){try{startActivity(i);}catch(ActivityNotFoundException e){toast("برنامه‌ای پیدا نشد");}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(fg);return t;}
 GradientDrawable round(int color,int r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;}
 ImageView icon(int res,View.OnClickListener click){ImageView i=new ImageView(this);i.setImageResource(res);i.setColorFilter(fg);i.setScaleType(ImageView.ScaleType.CENTER);i.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46)));
  i.setBackgroundResource(ripple(android.R.attr.selectableItemBackgroundBorderless));i.setOnClickListener(click);return i;}
}
