package ir.lumen;
import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import android.graphics.*;import android.graphics.drawable.*;import android.text.*;
import java.util.function.Consumer;

/** Liquid-glass look: drawables, fonts, full screens and bottom sheets. */
public class Ui extends Activity {
 boolean dark;int fg,dim;final int accent=0xff0a84ff;
 FrameLayout root;View content;Typeface font,bold;

 void initLook(int theme){
  dark=theme==0?(getResources().getConfiguration().uiMode&48)==32:theme==2;
  fg=dark?0xfff5f5f7:0xff1c1c1e;dim=dark?0xff9a9aa2:0xff6e6e76;
  font=getResources().getFont(R.font.vazir_regular);bold=getResources().getFont(R.font.vazir_bold);
  Window w=getWindow();w.setStatusBarColor(top());w.setNavigationBarColor(bottom());
  w.getDecorView().setSystemUiVisibility(lightBars());
 }
 int lightBars(){return dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;}
 int top(){return dark?0xff141626:0xffe8efff;}
 int bottom(){return dark?0xff1b1424:0xfff6ecf7;}
 Drawable wallpaper(){return new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{top(),dark?0xff101c24:0xffedf8fb,bottom()});}

 /** Translucent body, bright upper sheen and a thin rim that catches light. */
 Drawable glass(int radius){return glass(radius,dark?0x22ffffff:0x99ffffff);}
 Drawable glass(int radius,int body){
  GradientDrawable base=round(body,radius);
  GradientDrawable sheen=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{dark?0x1cffffff:0x80ffffff,0x00ffffff,dark?0x08ffffff:0x22ffffff});
  sheen.setCornerRadius(dp(radius));
  GradientDrawable rim=round(0,radius);rim.setStroke(Math.max(1,dp(1)),dark?0x38ffffff:0xd0ffffff);
  return new LayerDrawable(new Drawable[]{base,sheen,rim});
 }
 GradientDrawable round(int color,int r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(r));return g;}
 Drawable ripple(Drawable d,int radius){return new RippleDrawable(android.content.res.ColorStateList.valueOf(0x220a84ff),d,round(-1,radius));}

 int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 LinearLayout.LayoutParams flex(){return new LinearLayout.LayoutParams(0,-2,1);}
 LinearLayout.LayoutParams margins(int w,int h,int l,int t,int r,int b){LinearLayout.LayoutParams p=lp(w,h);p.setMargins(dp(l),dp(t),dp(r),dp(b));return p;}
 TextView text(CharSequence s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(fg);t.setTypeface(font);t.setIncludeFontPadding(false);t.setPadding(0,dp(3),0,dp(3));return t;}
 TextView line(CharSequence s,int size){TextView t=text(s,size);t.setSingleLine();t.setEllipsize(TextUtils.TruncateAt.END);return t;}
 EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextColor(fg);e.setHintTextColor(dim);e.setTypeface(font);e.setTextSize(15);e.setBackground(glass(24));e.setPadding(dp(18),dp(8),dp(18),dp(8));return e;}
 void onText(EditText e,Consumer<String> c){e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int d){}public void onTextChanged(CharSequence s,int a,int b,int d){c.accept(s.toString());}public void afterTextChanged(Editable x){}});}
 ImageView icon(int res,View.OnClickListener click){ImageView i=new ImageView(this);i.setImageResource(res);i.setColorFilter(fg);i.setScaleType(ImageView.ScaleType.CENTER);
  i.setLayoutParams(lp(dp(44),dp(44)));i.setBackground(ripple(null,22));i.setOnClickListener(click);return i;}
 TextView pill(String s,boolean on,Runnable r){TextView t=line(s,14);t.setGravity(17);t.setPadding(dp(16),dp(9),dp(16),dp(9));
  if(on){t.setTextColor(-1);t.setBackground(round(accent,22));}else t.setBackground(ripple(glass(22),22));t.setOnClickListener(v->r.run());return t;}
 LinearLayout card(){LinearLayout c=col();c.setBackground(glass(22));c.setClipToOutline(true);return c;}
 /** Right-to-left list row: icon bubble, title, optional second line. */
 LinearLayout item(int res,String title,String sub,Runnable r){LinearLayout l=row();l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);l.setPadding(dp(14),dp(9),dp(14),dp(9));l.setMinimumHeight(dp(56));
  ImageView i=new ImageView(this);i.setImageResource(res);i.setColorFilter(accent);i.setPadding(dp(8),dp(8),dp(8),dp(8));i.setBackground(round(0x1a0a84ff,12));l.addView(i,dp(38),dp(38));
  LinearLayout t=col();t.setPadding(dp(14),0,dp(8),0);t.addView(line(title,15));if(sub!=null&&!sub.isEmpty()){TextView s=line(sub,12);s.setTextColor(dim);t.addView(s);}l.addView(t,flex());
  l.setBackground(ripple(null,0));if(r!=null)l.setOnClickListener(v->r.run());return l;}

 // ---- layers (screens and sheets live inside the activity, so system bars never turn black)
 void blur(){if(Build.VERSION.SDK_INT>=31)content.setRenderEffect(root.getChildCount()>1?RenderEffect.createBlurEffect(dp(18),dp(18),Shader.TileMode.CLAMP):null);}
 void dismiss(){if(root.getChildCount()>1){root.removeViewAt(root.getChildCount()-1);blur();if(root.getChildCount()==1)content.setVisibility(View.VISIBLE);}}
 void dismissAll(){while(root.getChildCount()>1)dismiss();}
 /** A full page with a large title; returns the column to fill. */
 LinearLayout screen(String title,View... actions){
  LinearLayout s=col();s.setBackground(wallpaper());s.setClickable(true);s.setPadding(dp(14),dp(8),dp(14),0);
  LinearLayout h=row();h.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  ImageView back=icon(R.drawable.i_fwd,v->dismiss());back.setBackground(ripple(glass(22),22));h.addView(back);
  TextView t=line(title,22);t.setTypeface(bold);t.setPadding(dp(14),0,dp(14),0);h.addView(t,flex());for(View a:actions)h.addView(a);
  s.addView(h,margins(-1,dp(52),0,0,0,8));
  root.addView(s);content.setVisibility(View.INVISIBLE);s.setAlpha(0);s.setTranslationY(dp(20));s.animate().alpha(1).translationY(0).setDuration(160);return s;
 }
 LinearLayout scroll(LinearLayout parent){ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);LinearLayout c=col();c.setPadding(0,0,0,dp(24));sc.addView(c);parent.addView(sc,new LinearLayout.LayoutParams(-1,0,1));return c;}
 /** Floating glass panel over a blurred page. */
 LinearLayout sheet(){
  FrameLayout shade=new FrameLayout(this);shade.setBackgroundColor(Build.VERSION.SDK_INT>=31?0x33000000:0x77000000);shade.setOnClickListener(v->dismiss());
  LinearLayout c=col();c.setPadding(dp(10),dp(14),dp(10),dp(14));c.setClickable(true);c.setBackground(glass(30,dark?0xd9242630:0xd9f7f8fc));
  ScrollView sc=new ScrollView(this);sc.addView(c);sc.setVerticalScrollBarEnabled(false);
  FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);p.setMargins(dp(10),dp(40),dp(10),dp(10));shade.addView(sc,p);
  root.addView(shade);blur();sc.setTranslationY(dp(120));sc.setAlpha(0);sc.animate().translationY(0).alpha(1).setDuration(180);return c;
 }
 void choose(String title,String[] names,int at,Consumer<Integer> pick){LinearLayout c=sheet();TextView t=text(title,17);t.setTypeface(bold);t.setGravity(17);c.addView(t,-1,-2);
  for(int i=0;i<names.length;i++){int n=i;TextView p=pill(names[i],i==at,()->{dismiss();pick.accept(n);});c.addView(p,margins(-1,-2,4,8,4,0));}}
 void confirm(String question,String yes,Runnable r){choose(question,new String[]{yes,"انصراف"},-1,i->{if(i==0)r.run();});}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
