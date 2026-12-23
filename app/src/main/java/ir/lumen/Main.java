package ir.lumen;
import android.app.*;import android.os.*;import android.net.Uri;import android.view.*;import android.webkit.*;import android.widget.FrameLayout;import android.content.*;import android.util.*;import android.graphics.Bitmap;
import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;import java.nio.charset.StandardCharsets;import org.json.JSONObject;
public class Main extends Activity {
 FrameLayout root; WebView ui; volatile boolean block=true; final Map<Integer,WebView> tabs=new HashMap<>(); final ExecutorService pool=Executors.newFixedThreadPool(8);
 ValueCallback<Uri[]> pickCb; WebView active; boolean images=true; View full; WebChromeClient.CustomViewCallback fullDone;
 @Override protected void onCreate(Bundle b){super.onCreate(b);root=new FrameLayout(this);ui=web();ui.addJavascriptInterface(new Bridge(),"Android");
  ui.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}});
  root.addView(ui);setContentView(root);ui.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){return choose(cb,p);}});ui.loadUrl("file:///android_asset/index.html");}
 WebView web(){WebView w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);return w;}
 void js(String code){runOnUiThread(()->ui.evaluateJavascript(code,null));}
 static String q(String s){return JSONObject.quote(s==null?"":s);}
 void ev(int id,String name,WebView w,String extra){js("__ev("+id+","+q(name)+",{back:"+w.canGoBack()+",fwd:"+w.canGoForward()+extra+"})");}
 WebView tab(int id){WebView w=tabs.get(id);if(w!=null)return w;final WebView t=web();tabs.put(id,t);t.setVisibility(View.GONE);root.addView(t);
  t.getSettings().setUseWideViewPort(true);t.getSettings().setLoadWithOverviewMode(true);
  t.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(u.startsWith("http"))return false;if(u.startsWith("lumen:"))ev(id,"navigate",v,",url:"+q(u));
    else if(r.hasGesture()&&u.matches("(tel|mailto|sms|geo|tg|market|whatsapp):.*"))try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));}catch(ActivityNotFoundException e){}
    return true;}
   @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){tabs.remove(id);root.removeView(v);v.destroy();js("closeTab(tabs.find(x=>x.view&&!x.view.classList.contains('hide'))||cur)");return true;}
   @Override public void onPageStarted(WebView v,String u,Bitmap i){ev(id,"did-start-loading",v,"");}
   @Override public void doUpdateVisitedHistory(WebView v,String u,boolean r){if(u.startsWith("http")&&!u.startsWith("https://lumen.local"))ev(id,"did-navigate",v,",url:"+q(u));}
   @Override public void onPageFinished(WebView v,String u){ev(id,"did-stop-loading",v,"");brand(v,u);}
   @Override public void onPageCommitVisible(WebView v,String u){brand(v,u);}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())ev(id,"did-fail-load",v,",isMainFrame:true,errorCode:"+e.getErrorCode()+",validatedURL:"+q(r.getUrl().toString()));}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String h=r.getUrl().getHost();
    if(block&&h!=null&&h.matches("(.*\\.)?(doubleclick\\.net|googlesyndication\\.com|googleadservices\\.com|google-analytics\\.com|taboola\\.com|criteo\\.com)"))return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));return null;}});
  t.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){return choose(cb,p);}
   @Override public void onReceivedTitle(WebView v,String s){ev(id,"page-title-updated",v,",title:"+q(s));}
   @Override public void onShowCustomView(View v,CustomViewCallback c){full=v;fullDone=c;root.addView(v);v.bringToFront();}
   @Override public void onHideCustomView(){if(full!=null){root.removeView(full);full=null;}}});
  t.setDownloadListener((u,agent,disp,mime,len)->{if(!u.startsWith("http"))return;try{DownloadManager.Request r=new DownloadManager.Request(Uri.parse(u));
   r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,URLUtil.guessFileName(u,disp,mime));((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(r.addRequestHeader("User-Agent",agent));android.widget.Toast.makeText(this,"دانلود شروع شد",0).show();}catch(Exception e){android.widget.Toast.makeText(this,"دانلود ناموفق بود",0).show();}});
  t.getSettings().setLoadsImagesAutomatically(images);
  return t;}
 boolean choose(ValueCallback<Uri[]> cb,WebChromeClient.FileChooserParams p){if(pickCb!=null)pickCb.onReceiveValue(null);pickCb=cb;try{startActivityForResult(p.createIntent(),7);}catch(ActivityNotFoundException e){pickCb=null;return false;}return true;}
 @Override protected void onActivityResult(int r,int c,Intent d){if(r==8&&c==RESULT_OK&&d!=null){ArrayList<String> x=d.getStringArrayListExtra("android.speech.extra.RESULTS");if(x!=null&&!x.isEmpty())js("__voice("+q(x.get(0))+")");}
  if(r==7&&pickCb!=null){pickCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));pickCb=null;}}
 void brand(WebView v,String u){String h=Uri.parse(u).getHost();if(h!=null&&h.matches("(www\\.)?google\\.[a-z.]+"))v.evaluateJavascript("(function(){if(window.__lm)return;window.__lm=1;var f=function(){document.querySelectorAll('[aria-label=Google],[aria-label=گوگل],img[alt=Google],#hplogo,#logo,.logo').forEach(function(e){if(e.dataset.lm||e.closest('[data-lm]'))return;var b=document.createElement('span');b.dataset.lm=1;b.textContent='Lumen';b.style.cssText='display:inline-block;font:900 30px sans-serif;background:linear-gradient(90deg,#00c2d1,#6a5cff,#ff5fc4);-webkit-background-clip:text;color:transparent';e.dataset.lm=1;e.style.display='none';e.parentNode.insertBefore(b,e)})};f();new MutationObserver(f).observe(document.documentElement,{childList:true,subtree:true})})()",null);}
 static byte[] bytes(InputStream in,int max)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while(o.size()<max&&(n=in.read(b))>0)o.write(b,0,n);in.close();return o.toByteArray();}
 class Bridge{
  @JavascriptInterface public void tool(String k,String a){runOnUiThread(()->{WebView w=active;
    if(k.equals("share")){startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,a),"Lumen"));return;}
    if(k.equals("voice")){try{startActivityForResult(new Intent("android.speech.action.RECOGNIZE_SPEECH").putExtra("android.speech.extra.LANGUAGE_MODEL","free_form").putExtra("android.speech.extra.LANGUAGE","fa-IR"),8);}catch(ActivityNotFoundException e){android.widget.Toast.makeText(Main.this,"جستجوی صوتی روی این گوشی نیست",0).show();}return;}
    if(w==null)return;if(k.equals("js"))w.evaluateJavascript(a,null);else if(k.equals("desk")){WebSettings s=w.getSettings();s.setUserAgentString(a.equals("1")?"Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Safari/537.36":null);w.reload();}
    else if(k.equals("copy"))((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("url",a));
    else if(k.equals("img")){images=a.equals("1");for(WebView t:tabs.values())t.getSettings().setLoadsImagesAutomatically(images);}
    else if(k.equals("pdf"))((android.print.PrintManager)getSystemService(PRINT_SERVICE)).print("Lumen",w.createPrintDocumentAdapter("Lumen"),null);});}
  @JavascriptInterface public String asset(String n){try{return new String(bytes(getAssets().open(n),9000000),StandardCharsets.UTF_8);}catch(IOException e){return "";}}
  @JavascriptInterface public String read(){try{return new String(bytes(openFileInput("index.json"),50000000),StandardCharsets.UTF_8);}catch(IOException e){return "[]";}}
  @JavascriptInterface public void write(String s){try(OutputStream o=openFileOutput("index.json",0)){o.write(s.getBytes(StandardCharsets.UTF_8));}catch(IOException e){Log.w("lumen",e);}}
  @JavascriptInterface public void fetch(int id,String u){pool.execute(()->{int code=0;String url=u,body="";try{HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);
     code=c.getResponseCode();url=c.getURL().toString();if(code<400&&code!=204)body=android.util.Base64.encodeToString(bytes(c.getInputStream(),900000),android.util.Base64.NO_WRAP);}catch(Exception e){code=0;}
    js("__f("+id+","+code+","+q(url)+","+q(body)+")");});}
  @JavascriptInterface public void open(int id,String u){runOnUiThread(()->{WebView w=tab(id);if(!u.isEmpty())w.loadUrl(u);});}
  @JavascriptInterface public void render(int id,String u,String html,boolean first){runOnUiThread(()->{WebView w=tabs.get(id);if(w==null)return;
    if(first)w.loadDataWithBaseURL("https://lumen.local/?"+Uri.encode(u),html,"text/html","utf-8",null);
    else w.postDelayed(()->w.evaluateJavascript("document.querySelector('main').insertAdjacentHTML('beforeend',"+q(html)+")",null),500);});}
  @JavascriptInterface public void act(int id,String a){runOnUiThread(()->{WebView w=tabs.get(id);if(w==null)return;if(a.equals("back"))w.goBack();else if(a.equals("fwd"))w.goForward();else w.reload();});}
  @JavascriptInterface public void zoom(int id,int z){runOnUiThread(()->{WebView w=tabs.get(id);if(w!=null)w.getSettings().setTextZoom(z);});}
  @JavascriptInterface public void find(int id,String s){runOnUiThread(()->{WebView w=tabs.get(id);if(w!=null)w.findAllAsync(s);});}
  @JavascriptInterface public void layout(int id,boolean show,int top,int bottom){runOnUiThread(()->{WebView w=tabs.get(id);if(w==null)return;if(show)active=w;w.setVisibility(show?View.VISIBLE:View.GONE);
    FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)w.getLayoutParams();int m=Math.round(top*getResources().getDisplayMetrics().density);int n=Math.round(bottom*getResources().getDisplayMetrics().density);if(p.topMargin!=m||p.bottomMargin!=n){p.topMargin=m;p.bottomMargin=n;w.setLayoutParams(p);}});}
  @JavascriptInterface public void close(int id){runOnUiThread(()->{WebView w=tabs.remove(id);if(w!=null){root.removeView(w);w.destroy();}});}
  @JavascriptInterface public void block(boolean v){block=v;}
  @JavascriptInterface public void clear(){runOnUiThread(()->{android.webkit.CookieManager.getInstance().removeAllCookies(null);ui.clearCache(true);});}
  @JavascriptInterface public void exit(){runOnUiThread(Main.this::finish);}
 }
 @Override public void onBackPressed(){if(full!=null){fullDone.onCustomViewHidden();root.removeView(full);full=null;}else js("__back()");}
}
