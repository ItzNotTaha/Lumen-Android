package ir.lumen;
import android.app.*;import android.os.*;import android.net.Uri;import android.view.*;import android.view.inputmethod.*;import android.webkit.*;import android.widget.*;
import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.text.*;import java.io.*;import java.net.*;import java.util.*;import org.json.*;

public class Main extends Activity {
 static class Tab{WebView w;String url="",title="";boolean priv,desktop;Bitmap shot;}
 final List<Tab> tabs=new ArrayList<>();Tab cur;
 SharedPreferences sp;boolean dark;volatile boolean block;int bg,fg,soft,accent=0xff1a73e8;
 FrameLayout page,root;static final Map<String,Bitmap> icons=new HashMap<>();LinearLayout suggest;EditText omni;ProgressBar bar;TextView count;
 View full;WebChromeClient.CustomViewCallback fullDone;ValueCallback<Uri[]> pick;
 static final String PRIVACY="تاریخچه، نشانک‌ها و تنظیمات روی گوشی شما ذخیره می‌شوند و Lumen سروری ندارد. عبارت‌های تایپ‌شده برای پیشنهاد جستجو (وقتی موتور گوگل است) و دامنه سایت‌ها برای گرفتن آیکون به گوگل فرستاده می‌شوند. سایت‌ها و موتور جستجو سیاست خودشان را دارند. جستجوی صوتی را سرویس گفتار گوشی انجام می‌دهد.";
 static final String[][] ENGINES={{"Google","https://www.google.com/search?q="},{"Bing","https://www.bing.com/search?q="},{"DuckDuckGo","https://duckduckgo.com/?q="}};

 @Override protected void onCreate(Bundle b){super.onCreate(b);requestWindowFeature(Window.FEATURE_NO_TITLE);
  sp=getSharedPreferences("lumen",0);block=sp.getBoolean("block",true);
  dark=(getResources().getConfiguration().uiMode&48)==32;
  bg=dark?0xff1f1f1f:0xffffffff;fg=dark?0xffe8eaed:0xff202124;soft=dark?0xff303134:0xffe9eef6;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  LinearLayout all=col();all.setBackgroundColor(bg);all.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  LinearLayout top=row();top.setPadding(dp(4),dp(6),dp(4),dp(4));top.addView(icon(R.drawable.i_home,v->home()),dp(44),dp(44));
  omni=new EditText(this);omni.setSingleLine();omni.setTextSize(16);omni.setTextColor(fg);omni.setHintTextColor(0xff80868b);omni.setHint("جستجو یا نشانی سایت");
  omni.setBackground(round(soft,24));omni.setPadding(dp(14),0,dp(14),0);omni.setCompoundDrawablePadding(dp(10));omni.setGravity(Gravity.CENTER_VERTICAL);omni.setSelectAllOnFocus(true);
  omni.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);omni.setImeOptions(EditorInfo.IME_ACTION_GO);
  omni.setOnEditorActionListener((v,a,e)->{go(omni.getText().toString());return true;});
  omni.setOnFocusChangeListener((v,f)->{if(f){omni.setText(cur.url);omni.selectAll();suggestions("");}else{suggest.setVisibility(View.GONE);update();}});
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
  else{if(t.w==null){t.w=web(t);t.w.loadUrl(t.url);}page.addView(t.w);}
  bar.setVisibility(View.INVISIBLE);update();}
 void update(){count.setText(String.valueOf(tabs.size()));if(!omni.hasFocus()){String h=Uri.parse(cur.url).getHost();omni.setText(h==null?"":h.replaceFirst("^www\\.",""));}
  omni.setBackground(round(cur.priv?0xff5f6368:soft,24));omni.setTextColor(cur.priv?-1:fg);
  Drawable d=getDrawable(cur.url.startsWith("https")?R.drawable.i_lock:R.drawable.i_search);d.setTint(cur.priv?-1:0xff80868b);d.setBounds(0,0,dp(18),dp(18));omni.setCompoundDrawables(d,null,null,null);}
 void go(String s){s=s.trim();if(s.isEmpty())return;
  String u=s.matches("(?i)https?://\\S+")?s:s.matches("(?i)[^\\s/]+\\.[a-z]{2,}(:\\d+)?(/\\S*)?")?"https://"+s:ENGINES[sp.getInt("engine",0)][1]+Uri.encode(s);
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(omni.getWindowToken(),0);
  cur.url=u;if(cur.w==null)cur.w=web(cur);cur.w.loadUrl(u);show(cur);}
 void back(){if(cur.url.isEmpty())return;if(cur.w.canGoBack())cur.w.goBack();else home();}
 void forward(){if(cur.w==null)return;if(cur.url.isEmpty()){if(cur.w.getUrl()!=null){cur.url=cur.w.getUrl();show(cur);}}else cur.w.goForward();}
 void home(){cur.url="";cur.title="";show(cur);}
 void close(Tab t){int i=tabs.indexOf(t);tabs.remove(t);page.removeAllViews();if(t.w!=null)t.w.destroy();
  if(tabs.isEmpty())newTab("",false);else show(t==cur?tabs.get(Math.max(0,i-1)):cur);}
 @Override public void onBackPressed(){if(full!=null)exitFull();else if(omni.hasFocus())omni.clearFocus();else if(!cur.url.isEmpty())back();else if(tabs.size()>1)close(cur);else super.onBackPressed();}

 WebView web(Tab t){WebView w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
  s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);
  if(Build.VERSION.SDK_INT>=33)s.setAlgorithmicDarkeningAllowed(true);
  s.setTextZoom(sp.getInt("zoom",100));w.setOnLongClickListener(v->hold(w));
  if(t.priv)s.setCacheMode(WebSettings.LOAD_NO_CACHE);
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(u.startsWith("http"))return false;
    if(r.hasGesture()&&u.matches("(tel|mailto|sms|geo|tg|market|whatsapp):.*"))open(new Intent(Intent.ACTION_VIEW,r.getUrl()));return true;}
   public void doUpdateVisitedHistory(WebView v,String u,boolean again){if(t.url.isEmpty()||!u.startsWith("http"))return;t.url=u;if(t==cur)update();}
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&t==cur&&!t.url.isEmpty())offline();}
   public void onPageFinished(WebView v,String u){if(!t.priv&&u.startsWith("http"))save("history",v.getTitle(),u);}
   public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){page.removeView(v);v.destroy();t.w=null;if(t==cur){t.url="";show(t);}return true;}
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String h=r.getUrl().getHost();
    if(block&&h!=null&&h.matches("(.*\\.)?(doubleclick\\.net|googlesyndication\\.com|googleadservices\\.com|google-analytics\\.com|taboola\\.com|criteo\\.com)"))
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
  String[] d={"Google","google.com","YouTube","youtube.com","ویکی‌پدیا","fa.wikipedia.org","دیجی‌کالا","digikala.com","آپارات","aparat.com","GitHub","github.com","Gmail","mail.google.com","ترجمه","translate.google.com"};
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
    head.addView(icon(R.drawable.i_close,v->{d.dismiss();close(t);switcher();}),dp(40),dp(40));card.addView(head);
    ImageView im=new ImageView(Main.this);im.setImageBitmap(t.shot);im.setScaleType(ImageView.ScaleType.CENTER_CROP);im.setBackgroundColor(bg);card.addView(im,-1,dp(190));
    card.setOnClickListener(v->{d.dismiss();show(t);});return card;}});
  c.addView(g);d.setContentView(c);d.show();}
 void menu(View anchor){LinearLayout c=col();c.setPadding(0,dp(4),0,dp(8));ScrollView holder=new ScrollView(this);holder.addView(c);PopupWindow m=new PopupWindow(holder,dp(270),Math.min(dp(620),getResources().getDisplayMetrics().heightPixels-dp(80)),true);
  m.setBackgroundDrawable(round(dark?0xff2b2c2f:0xffffffff,18));m.setElevation(dp(12));m.setAnimationStyle(android.R.style.Animation_Dialog);boolean web=!cur.url.isEmpty();
  LinearLayout quick=row();int[] q={R.drawable.i_back,R.drawable.i_fwd,R.drawable.i_star,R.drawable.i_share,bar.getVisibility()==View.VISIBLE?R.drawable.i_close:R.drawable.i_reload};
  for(int k=0;k<5;k++){int i=k;quick.addView(icon(q[k],v->{m.dismiss();if(i==0)back();else if(i==1)forward();else if(!web)toast("اول یک صفحه باز کنید");
    else if(i==2){save("bookmarks",cur.title,cur.url);toast("نشانک شد");}else if(i==3)open(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,cur.url),null));
    else if(bar.getVisibility()==View.VISIBLE)cur.w.stopLoading();else cur.w.reload();}),new LinearLayout.LayoutParams(0,dp(48),1));}
  c.addView(quick);View sep=new View(this);sep.setBackgroundColor(0x33808080);c.addView(sep,-1,dp(1));
  item(c,m,R.drawable.i_add,"زبانه جدید",()->newTab("",false));item(c,m,R.drawable.i_lock,"زبانه خصوصی",()->newTab("",true));
  item(c,m,R.drawable.i_history,"تاریخچه",()->list("تاریخچه","history"));item(c,m,R.drawable.i_star,"نشانک‌ها",()->list("نشانک‌ها","bookmarks"));
  item(c,m,R.drawable.i_download,"دانلودها",()->open(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)));
  if(web){item(c,m,R.drawable.i_search,"جستجو در صفحه",this::find);item(c,m,R.drawable.i_desktop,cur.desktop?"نسخه موبایل":"نسخه دسکتاپ",()->{cur.desktop=!cur.desktop;cur.w.getSettings().setUserAgentString(cur.desktop?"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/130.0 Safari/537.36":null);cur.w.reload();});}
  item(c,m,R.drawable.i_globe,"موتور: "+ENGINES[sp.getInt("engine",0)][0],()->new AlertDialog.Builder(this).setItems(new String[]{"Google","Bing","DuckDuckGo"},(d,w)->sp.edit().putInt("engine",w).apply()).show());
  item(c,m,R.drawable.i_shield,block?"مسدودساز تبلیغ: روشن":"مسدودساز تبلیغ: خاموش",()->{block=!block;sp.edit().putBoolean("block",block).apply();if(web)cur.w.reload();});
  if(web){item(c,m,R.drawable.i_globe,"ترجمه به فارسی",()->go("https://translate.google.com/translate?sl=auto&tl=fa&u="+Uri.encode(cur.url)));
   item(c,m,R.drawable.i_home,"افزودن به صفحه اصلی",()->{sp.edit().putString("shortcuts",shortcuts().put(pair(cur.title.isEmpty()?Uri.parse(cur.url).getHost():cur.title,cur.url)).toString()).apply();toast("اضافه شد");});}
  item(c,m,R.drawable.i_search,"اندازه متن",()->new AlertDialog.Builder(this).setItems(new String[]{"85%","100%","115%","130%","150%"},(d,w)->{int z=new int[]{85,100,115,130,150}[w];sp.edit().putInt("zoom",z).apply();for(Tab t:tabs)if(t.w!=null)t.w.getSettings().setTextZoom(z);}).show());
  item(c,m,R.drawable.i_star,"مرورگر پیش‌فرض",()->open(new Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)));
  item(c,m,R.drawable.i_shield,"حریم خصوصی",()->new AlertDialog.Builder(this).setTitle("حریم خصوصی").setMessage(PRIVACY).setPositiveButton("باشه",null).show());
  item(c,m,R.drawable.i_trash,"پاک‌کردن داده‌ها",()->new AlertDialog.Builder(this).setMessage("تاریخچه، کوکی و کش پاک شود؟").setNegativeButton("نه",null).setPositiveButton("پاک کن",(d,w)->{sp.edit().remove("history").apply();android.webkit.CookieManager.getInstance().removeAllCookies(null);WebStorage.getInstance().deleteAllData();for(Tab t:tabs)if(t.w!=null)t.w.clearCache(true);toast("پاک شد");}).show());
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

 // ---- suggestions
 void suggestions(String q){suggest.removeAllViews();suggest.setVisibility(View.VISIBLE);int n=0;JSONArray h=load("history");String low=q.toLowerCase();
  for(int i=0;i<h.length()&&n<4;i++){JSONArray p=h.optJSONArray(i);if((p.optString(0)+p.optString(1)).toLowerCase().contains(low)){line(p.optString(0),p.optString(1));n++;}}
  if(q.length()<2||cur.priv||sp.getInt("engine",0)!=0)return;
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
