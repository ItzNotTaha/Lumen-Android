package ir.lumen;
import android.app.*;import android.os.*;import android.net.Uri;import android.view.*;import android.webkit.*;import android.widget.FrameLayout;import android.content.*;import android.util.*;import android.widget.Toast;import android.graphics.Bitmap;
import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;import java.nio.charset.StandardCharsets;import org.json.JSONObject;
public class Main extends Activity {
 FrameLayout root; WebView ui; volatile boolean block=true; final Map<Integer,WebView> tabs=new HashMap<>(); final ExecutorService pool=Executors.newFixedThreadPool(16);
 View full; WebChromeClient.CustomViewCallback fullDone;
 @Override protected void onCreate(Bundle b){super.onCreate(b);root=new FrameLayout(this);ui=web();ui.addJavascriptInterface(new Bridge(),"Android");
  ui.setWebViewClient(new WebViewClient(){@Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){root.removeView(v);v.destroy();recreate();return true;}@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  ui.setWebChromeClient(new Chrome());root.addView(ui);setContentView(root);ui.loadUrl("file:///android_asset/index.html");}
 WebView web(){WebView w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);return w;}
 void js(String code){runOnUiThread(()->{if(ui!=null)ui.evaluateJavascript(code,null);});}
 static String q(String s){return JSONObject.quote(s==null?"":s);}
 void ev(int id,String name,WebView w,String extra){js("__ev("+id+","+q(name)+",{back:"+w.canGoBack()+",fwd:"+w.canGoForward()+extra+"})");}
 WebView tab(int id){WebView w=tabs.get(id);if(w!=null)return w;final WebView t=web();tabs.put(id,t);t.setVisibility(View.GONE);root.addView(t);
  t.getSettings().setUseWideViewPort(true);t.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);t.getSettings().setLoadWithOverviewMode(true);
  t.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(u.startsWith("http"))return false;if(u.startsWith("lumen:"))ev(id,"navigate",v,",url:"+q(u));else if(r.hasGesture())external(u);return true;}
   @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){tabs.remove(id);root.removeView(v);v.destroy();Toast.makeText(Main.this,"صفحه متوقف شد؛ دوباره بارگذاری کنید",Toast.LENGTH_LONG).show();js("cmd('home')");return true;}
   @Override public void onPageStarted(WebView v,String u,Bitmap i){ev(id,"did-start-loading",v,"");}
   @Override public void doUpdateVisitedHistory(WebView v,String u,boolean r){if(u.startsWith("http")&&!u.startsWith("https://lumen.local"))ev(id,"did-navigate",v,",url:"+q(u));}
   @Override public void onPageFinished(WebView v,String u){ev(id,"did-stop-loading",v,"");}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())ev(id,"did-fail-load",v,",isMainFrame:true,errorCode:"+e.getErrorCode()+",validatedURL:"+q(r.getUrl().toString()));}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String h=r.getUrl().getHost();
    if(block&&h!=null&&h.matches("(.*\\.)?(doubleclick\\.net|googlesyndication\\.com|googleadservices\\.com|google-analytics\\.com|taboola\\.com|criteo\\.com)"))return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));return null;}});
  t.setWebChromeClient(new Chrome(){
   @Override public void onReceivedTitle(WebView v,String s){ev(id,"page-title-updated",v,",title:"+q(s));}
   @Override public void onShowCustomView(View v,CustomViewCallback c){full=v;fullDone=c;root.addView(v);v.bringToFront();}
   @Override public void onHideCustomView(){if(full!=null){root.removeView(full);full=null;}}});
  t.setDownloadListener((u,agent,disp,mime,len)->{if(!u.startsWith("http")){Toast.makeText(this,"این نوع دانلود پشتیبانی نمی‌شود",Toast.LENGTH_LONG).show();return;}
   try{DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));String name=URLUtil.guessFileName(u,disp,mime);
    String c=android.webkit.CookieManager.getInstance().getCookie(u);if(c!=null)r.addRequestHeader("Cookie",c);r.addRequestHeader("User-Agent",agent);r.setMimeType(mime);
    r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);
    downloads.put(dm().enqueue(r),name);h.removeCallbacks(poll);h.post(poll);}catch(Exception e){Toast.makeText(this,"دانلود شروع نشد",Toast.LENGTH_LONG).show();}});
  return t;}
 final Handler h=new Handler(Looper.getMainLooper()); final Map<Long,String> downloads=new HashMap<>(); ValueCallback<Uri[]> picker;
 DownloadManager dm(){return (DownloadManager)getSystemService(DOWNLOAD_SERVICE);}
 final Runnable poll=new Runnable(){public void run(){for(Long id:new ArrayList<>(downloads.keySet())){String state="cancelled";long got=0,total=0;
   try(android.database.Cursor c=dm().query(new DownloadManager.Query().setFilterById(id))){if(c.moveToFirst()){int s=c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
     got=c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));total=Math.max(0,c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)));
     state=s==DownloadManager.STATUS_SUCCESSFUL?"completed":s==DownloadManager.STATUS_FAILED?"interrupted":"progressing";}}
   js("__dl({id:"+id+",name:"+q(downloads.get(id))+",state:"+q(state)+",got:"+got+",total:"+total+",speed:0})");if(!state.equals("progressing"))downloads.remove(id);}
  if(!downloads.isEmpty())h.postDelayed(this,1000);}};
 void external(String u){try{Intent i=u.startsWith("intent:")?Intent.parseUri(u,Intent.URI_INTENT_SCHEME):new Intent(Intent.ACTION_VIEW,Uri.parse(u));
   if(!u.matches("(?i)(intent|tel|mailto|sms|geo|market|tg):.*"))return;i.addCategory(Intent.CATEGORY_BROWSABLE);i.setComponent(null);i.setSelector(null);startActivity(i);}
  catch(Exception e){Toast.makeText(this,"برنامه‌ای برای این لینک پیدا نشد",Toast.LENGTH_SHORT).show();}}
 class Chrome extends WebChromeClient{@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(picker!=null)picker.onReceiveValue(null);picker=cb;
   try{startActivityForResult(p.createIntent(),1);}catch(Exception e){picker=null;return false;}return true;}}
 @Override protected void onActivityResult(int req,int res,Intent data){if(req==1&&picker!=null){picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res,data));picker=null;}}
 @Override protected void onPause(){super.onPause();for(WebView w:tabs.values())w.onPause();android.webkit.CookieManager.getInstance().flush();}
 @Override protected void onResume(){super.onResume();for(WebView w:tabs.values())w.onResume();}
 @Override protected void onDestroy(){h.removeCallbacksAndMessages(null);pool.shutdownNow();for(WebView w:tabs.values()){root.removeView(w);w.destroy();}tabs.clear();root.removeView(ui);ui.destroy();ui=null;super.onDestroy();}
 static byte[] bytes(InputStream in,int max)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while(o.size()<max&&(n=in.read(b))>0)o.write(b,0,n);in.close();return o.toByteArray();}
 class Bridge{
  @JavascriptInterface public String asset(String n){try{return new String(bytes(getAssets().open(n),9000000),StandardCharsets.UTF_8);}catch(IOException e){return "";}}
  @JavascriptInterface public String read(){try{return new String(bytes(openFileInput("index.json"),50000000),StandardCharsets.UTF_8);}catch(IOException e){return "[]";}}
  @JavascriptInterface public void write(String s){try(OutputStream o=openFileOutput("index.json",0)){o.write(s.getBytes(StandardCharsets.UTF_8));}catch(IOException e){Log.w("lumen",e);}}
  @JavascriptInterface public void fetch(int id,String u){pool.execute(()->{int code=0;String url=u,body="";try{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);
     code=c.getResponseCode();url=c.getURL().toString();if(code<400&&code!=204)body=android.util.Base64.encodeToString(bytes(c.getInputStream(),900000),android.util.Base64.NO_WRAP);}catch(Exception e){code=0;}
    js("__f("+id+","+code+","+q(url)+","+q(body)+")");});}
  @JavascriptInterface public void open(int id,String u){runOnUiThread(()->{WebView w=tab(id);if(!u.isEmpty())w.loadUrl(u);});}
  @JavascriptInterface public void render(int id,String u,String html,boolean first){runOnUiThread(()->{WebView w=tabs.get(id);if(w==null)return;
    if(first)w.loadDataWithBaseURL("https://lumen.local/?"+Uri.encode(u),html,"text/html","utf-8",null);
    else w.postDelayed(()->w.evaluateJavascript("(function f(n){var m=document.querySelector('main');if(m)m.insertAdjacentHTML('beforeend',"+q(html)+");else if(n<30)setTimeout(function(){f(n+1)},200)})(0)",null),50);});}
  @JavascriptInterface public void act(int id,String a){runOnUiThread(()->{WebView w=tabs.get(id);if(w==null)return;if(a.equals("back"))w.goBack();else if(a.equals("fwd"))w.goForward();else w.reload();});}
  @JavascriptInterface public void zoom(int id,int z){runOnUiThread(()->{WebView w=tabs.get(id);if(w!=null)w.getSettings().setTextZoom(z);});}
  @JavascriptInterface public void find(int id,String s){runOnUiThread(()->{WebView w=tabs.get(id);if(w!=null)w.findAllAsync(s);});}
  @JavascriptInterface public void layout(int id,boolean show,int top){runOnUiThread(()->{WebView w=tabs.get(id);if(w==null)return;w.setVisibility(show?View.VISIBLE:View.GONE);
    FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)w.getLayoutParams();int m=Math.round(top*getResources().getDisplayMetrics().density);if(p.topMargin!=m){p.topMargin=m;w.setLayoutParams(p);}});}
  @JavascriptInterface public void close(int id){runOnUiThread(()->{WebView w=tabs.remove(id);if(w!=null){root.removeView(w);w.destroy();}});}
  @JavascriptInterface public void block(boolean v){block=v;}
  @JavascriptInterface public void clear(){runOnUiThread(()->{android.webkit.CookieManager.getInstance().removeAllCookies(null);ui.clearCache(true);});}
  @JavascriptInterface public void toast(String s){runOnUiThread(()->Toast.makeText(Main.this,s,Toast.LENGTH_SHORT).show());}
  @JavascriptInterface public void dl(String a,String s){runOnUiThread(()->{try{long id=Long.parseLong(s);if(a.equals("cancel"))dm().remove(id);
    else if(a.equals("folder"))startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
    else{Uri u=dm().getUriForDownloadedFile(id);startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(u,dm().getMimeTypeForDownloadedFile(id)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));}}
   catch(Exception e){Toast.makeText(Main.this,"باز نشد",Toast.LENGTH_SHORT).show();}});}
  @JavascriptInterface public void exit(){runOnUiThread(Main.this::finish);}
 }
 @Override public void onBackPressed(){if(full!=null){fullDone.onCustomViewHidden();root.removeView(full);full=null;}else js("__back()");}
}
